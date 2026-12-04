package com.veya.app.data.importing

import com.veya.app.data.db.entity.TxDirection
import com.veya.app.data.importing.fixtures.StatementFixtures
import com.veya.app.data.importing.layout.BankColumnParser
import com.veya.app.data.importing.layout.CsvStatementParser
import com.veya.app.data.importing.layout.PaytmUpiParser
import com.veya.app.data.importing.layout.TextTableParser
import com.veya.app.data.importing.layout.UpiBlockParser
import com.veya.app.data.seed.DefaultCategories
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal

class LayoutParsersTest {

    @Test
    fun csvDebitCreditParsesSampleMonth() {
        val result = CsvStatementParser.parse(StatementFixtures.bankCsvDebitCredit())
        assertEquals(9, result.rows.size)
        assertFalse(result.rows.any { it.narration.contains("Total", ignoreCase = true) })
        val swiggy = result.rows.first { it.merchant.contains("Swiggy", ignoreCase = true) }
        assertEquals(BigDecimal("349.00"), swiggy.amount)
        assertEquals(TxDirection.Debit, swiggy.direction)
        assertEquals("412345678901", swiggy.reference)
        val salary = result.rows.first { it.merchant.contains("Salary", ignoreCase = true) }
        assertEquals(TxDirection.Credit, salary.direction)
        assertEquals(BigDecimal("45000.00"), salary.amount)
    }

    @Test
    fun csvNoDirectionLeavesDirectionNull() {
        val result = CsvStatementParser.parse(StatementFixtures.bankCsvNoDirection())
        assertTrue(result.rows.isNotEmpty())
        assertTrue(result.rows.all { it.direction == null })
        assertTrue(result.rows.all { it.needsCorrection })
    }

    @Test
    fun csvHeaderAliasesTxnDateAndAmountType() {
        val a = CsvStatementParser.parse(StatementFixtures.bankCsvTxnDateStyle())
        assertEquals(3, a.rows.size)
        val b = CsvStatementParser.parse(StatementFixtures.bankCsvAmountTypeStyle())
        assertEquals(2, b.rows.size)
        assertEquals(TxDirection.Debit, b.rows.first { it.merchant.contains("Swiggy", true) }.direction)
    }

    @Test
    fun bankColumnJoinsWrappedNarrationAndSkipsTotals() {
        val doc = StatementFixtures.bankColumnExtractedDocument()
        assertTrue(BankColumnParser.recognises(doc))
        val result = BankColumnParser.parse(doc)
        assertEquals(9, result.rows.size)
        val swiggy = result.rows.first { it.merchant.contains("Swiggy", true) }
        assertTrue(swiggy.narration.contains("UPI-SWIGGY ORDER") || swiggy.narration.contains("SWIGGY"))
        assertFalse(result.rows.any { it.narration.contains("Opening", true) })
        assertEquals(BigDecimal("349.00"), swiggy.amount)
        assertEquals(TxDirection.Debit, swiggy.direction)
    }

    @Test
    fun scannedFixtureMatchesBankColumnParse() {
        val text = BankColumnParser.parse(StatementFixtures.bankColumnExtractedDocument())
        val scanned = BankColumnParser.parse(StatementFixtures.scannedBankExtractedDocument())
        assertEquals(text.rows.size, scanned.rows.size)
        assertEquals(text.rows.map { it.amount }, scanned.rows.map { it.amount })
    }

    @Test
    fun paytmIgnoresUnsignedAmounts() {
        val result = PaytmUpiParser.parse(StatementFixtures.paytmExtractedDocument())
        assertEquals(3, result.rows.size)
        assertFalse(result.rows.any { it.amount?.compareTo(BigDecimal("99.00")) == 0 })
        assertEquals(TxDirection.Credit, result.rows.first { it.merchant.contains("Salary", true) }.direction)
    }

    @Test
    fun upiBlockMarksFailedAndIgnoresUnsigned() {
        val result = UpiBlockParser.parse(StatementFixtures.upiBlockExtractedDocument())
        assertEquals(2, result.rows.size)
        val failed = result.rows.first { it.status == RowStatus.Failed }
        assertTrue(failed.excluded)
        assertFalse(result.rows.any { it.amount?.compareTo(BigDecimal("250.00")) == 0 })
    }

    @Test
    fun textTableParsesDrCrLines() {
        val lines = StatementFixtures.textTableLines().lines()
        val doc = ExtractedDocument(
            pages = listOf(
                ExtractedPage(1, LineGrouper.fromPlainLines(lines)),
            ),
            sourceLabel = "text-table",
        )
        val result = TextTableParser.parse(doc)
        assertEquals(3, result.rows.size)
        assertEquals(TxDirection.Credit, result.rows[0].direction)
        assertEquals(TxDirection.Debit, result.rows[1].direction)
    }

    @Test
    fun categoriserMapsKnownMerchants() {
        val row = ParsedRow(
            amount = BigDecimal("349.00"),
            direction = TxDirection.Debit,
            narration = "SWIGGY",
            merchant = "Swiggy",
        )
        val out = Categoriser.categorise(row)
        assertEquals(DefaultCategories.idForName("Food & Dining"), out.categoryId)
    }
}
