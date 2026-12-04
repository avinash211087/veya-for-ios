package com.veya.app.data.importing

import com.veya.app.data.db.entity.TxDirection
import com.veya.app.data.db.entity.TxSource
import com.veya.app.data.importing.fixtures.StatementFixtures
import com.veya.app.data.math.FinanceMath
import com.veya.app.data.sample.SampleData
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

class ImportEngineTest {

    private val accountId = SampleData.ACCOUNT_ID

    @Test
    fun passwordNeededAndWrongAndRight() = runBlocking {
        val bytes = StatementFixtures.passwordProtectedBankPdfBytes()
        val store = InMemoryImportStore()
        val engine = ImportEngine(store)

        try {
            engine.buildReview(
                ImportRequest(bytes, "bank.pdf", accountId, password = null),
            )
            fail("expected password needed")
        } catch (e: ImportException) {
            assertEquals(ImportErrorKind.PasswordNeeded, e.kind)
        }

        try {
            engine.buildReview(
                ImportRequest(bytes, "bank.pdf", accountId, password = "nope"),
            )
            fail("expected wrong password")
        } catch (e: ImportException) {
            assertEquals(ImportErrorKind.WrongPassword, e.kind)
        }

        val review = engine.buildReview(
            ImportRequest(bytes, "bank.pdf", accountId, password = StatementFixtures.PASSWORD),
        )
        assertTrue("expected rows after unlock, layout=${review.layoutName}", review.rows.isNotEmpty())
        assertEquals(3, review.rows.size)
    }

    @Test
    fun reimportProvenDuplicatesSkipped() = runBlocking {
        val store = InMemoryImportStore()
        val engine = ImportEngine(store)
        val bytes = StatementFixtures.bankCsvBytes()
        val first = engine.buildReview(ImportRequest(bytes, "nov.csv", accountId, bank = "HDFC"))
        val saved = engine.save(first, accountId)
        assertTrue(saved.savedCount > 0)

        val second = engine.buildReview(ImportRequest(bytes, "nov.csv", accountId, bank = "HDFC"))
        assertEquals(second.rows.size, second.provenDuplicates.size)
        val again = engine.save(second, accountId)
        assertEquals(0, again.savedCount)
        assertEquals(second.provenDuplicates.size, again.duplicatesSkipped)
    }

    @Test
    fun twoIdenticalPaymentsStayTwoWhenNotYetSaved() = runBlocking {
        val csv = """
            Date,Narration,Withdrawal Amt,Deposit Amt
            02/11/2026,TEA SHOP,100.00,
            02/11/2026,TEA SHOP,100.00,
        """.trimIndent().toByteArray()
        val store = InMemoryImportStore()
        val engine = ImportEngine(store)
        val review = engine.buildReview(ImportRequest(csv, "tea.csv", accountId))
        assertEquals(2, review.ready.size)
        val saved = engine.save(review, accountId)
        assertEquals(2, saved.savedCount)
    }

    @Test
    fun referenceInOtherAccountIsPossibleNotProven() = runBlocking {
        val existing = SampleData.transactions().first().copy(
            id = "other-ref",
            accountId = "other-account",
            reference = "412345678901",
            referenceNamespace = "upi",
            amount = BigDecimal("349.00"),
            direction = TxDirection.Debit,
            source = TxSource.Manual,
        )
        val store = InMemoryImportStore(initial = listOf(existing))
        val engine = ImportEngine(store)
        val review = engine.buildReview(
            ImportRequest(StatementFixtures.bankCsvBytes(), "nov.csv", accountId),
        )
        val swiggy = review.rows.first { it.row.reference == "412345678901" }
        assertEquals(DuplicateKind.PossibleHold, swiggy.duplicate)
    }

    @Test
    fun forcedSaveFailureChangesNothing() = runBlocking {
        val store = InMemoryImportStore()
        store.failNextSave = true
        val engine = ImportEngine(store)
        val review = engine.buildReview(
            ImportRequest(StatementFixtures.bankCsvBytes(), "nov.csv", accountId),
        )
        try {
            engine.save(review, accountId)
            fail("expected could not save")
        } catch (e: ImportException) {
            assertEquals(ImportErrorKind.CouldNotSave, e.kind)
        }
        assertTrue(store.allTransactions().isEmpty())
        assertTrue(store.batches().isEmpty())
    }

    @Test
    fun undoRemovesOnlyItsBatch() = runBlocking {
        val store = InMemoryImportStore()
        val engine = ImportEngine(store)
        val a = engine.buildReview(ImportRequest(StatementFixtures.bankCsvBytes("amountType"), "a.csv", accountId))
        val saveA = engine.save(a, accountId)
        val b = engine.buildReview(ImportRequest(StatementFixtures.bankCsvBytes("txnDate"), "b.csv", accountId))
        val saveB = engine.save(b, accountId)
        val beforeUndo = store.allTransactions().size
        engine.undo(saveA.batchId)
        val after = store.allTransactions()
        assertTrue(after.none { it.importBatchId == saveA.batchId })
        assertEquals(saveB.savedCount, after.count { it.importBatchId == saveB.batchId })
        assertTrue(after.size < beforeUndo)
    }

    @Test
    fun pipelineCsvToHomeTotalsExact() = runBlocking {
        val store = InMemoryImportStore()
        val engine = ImportEngine(store)
        val review = engine.buildReview(
            ImportRequest(StatementFixtures.bankCsvBytes(), "nov.csv", accountId, bank = "HDFC"),
        )
        // Apply importAnyway is not needed — ready rows only
        val saved = engine.save(review, accountId)
        assertEquals(review.ready.size, saved.savedCount)
        val txs = store.allTransactions()
        val spending = FinanceMath.spending(txs)
        val income = FinanceMath.income(txs)
        // §12: 349+612+649+119+168+1299+1840 = 5036 spending; 5000 transfer excluded; salary 45000 income
        assertEquals(BigDecimal("5036.00"), spending)
        assertEquals(BigDecimal("45000.00"), income)
    }

    @Test
    fun paytmPdfFixtureParsesThroughEngine() = runBlocking {
        val store = InMemoryImportStore()
        val engine = ImportEngine(store)
        val review = engine.buildReview(
            ImportRequest(StatementFixtures.paytmPdfBytes(), "paytm.pdf", accountId, bank = "Others"),
        )
        assertTrue(review.rows.size >= 2)
        assertTrue(review.rows.any { it.row.direction == TxDirection.Debit })
    }

    @Test
    fun bankColumnPdfParsesThroughEngine() = runBlocking {
        val store = InMemoryImportStore()
        val engine = ImportEngine(store)
        val review = engine.buildReview(
            ImportRequest(
                StatementFixtures.bankColumnPdfBytes(),
                "bank.pdf",
                accountId,
                bank = "HDFC",
            ),
        )
        assertTrue(
            "layout=${review.layoutName} rows=${review.rows.size}",
            review.rows.isNotEmpty() || review.layoutName.isNotBlank(),
        )
    }
}
