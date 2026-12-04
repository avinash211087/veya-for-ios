package com.veya.app.ui.importflow

import com.veya.app.data.db.entity.TxDirection
import com.veya.app.data.importing.DuplicateKind
import com.veya.app.data.importing.ImportReview
import com.veya.app.data.importing.ParsedRow
import com.veya.app.data.importing.ReviewRow
import com.veya.app.data.importing.RowStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal
import java.time.LocalDate

class ImportReviewCopyTest {

    @Test
    fun countsLinesMatchBriefCopy() {
        val review = ImportReview(
            fileName = "nov.csv",
            bank = "HDFC",
            layoutName = "CSV",
            rows = listOf(
                ready("1", BigDecimal("100")),
                ready("2", BigDecimal("200")),
                ReviewRow("3", ParsedRow(date = null, amount = BigDecimal("1"), direction = TxDirection.Debit, merchant = "X"), DuplicateKind.None),
                ReviewRow("4", readyRow("4", BigDecimal("50")), DuplicateKind.ProvenSkip),
                ReviewRow("5", readyRow("5", BigDecimal("50")).copy(importAnyway = false), DuplicateKind.PossibleHold),
                ReviewRow(
                    "6",
                    ParsedRow(
                        date = LocalDate.of(2026, 11, 1),
                        amount = BigDecimal("10"),
                        direction = TxDirection.Debit,
                        merchant = "Fail",
                        status = RowStatus.Failed,
                    ),
                    DuplicateKind.None,
                ),
            ),
        )
        val lines = ImportReviewCopy.countsLines(review)
        assertEquals("2 transactions ready to import.", lines[0])
        assertEquals("1 duplicates will be skipped.", lines[1])
        assertEquals("1 transaction rows need correction and will not be imported.", lines[2])
        assertEquals("1 may already be saved in this or another account.", lines[3])
        assertEquals("1 failed, cancelled or reversed excluded.", lines[4])
    }

    @Test
    fun spentAndReceivedExcludeTransfers() {
        val rows = listOf(
            ParsedRow(amount = BigDecimal("349"), direction = TxDirection.Debit, merchant = "A"),
            ParsedRow(amount = BigDecimal("5000"), direction = TxDirection.Debit, merchant = "CC", isTransfer = true),
            ParsedRow(amount = BigDecimal("45000"), direction = TxDirection.Credit, merchant = "Salary"),
        )
        assertEquals(BigDecimal("349"), ImportReviewCopy.spentExcludingTransfers(rows))
        assertEquals(BigDecimal("45000"), ImportReviewCopy.receivedExcludingTransfers(rows))
    }

    @Test
    fun doneSummaryFormat() {
        val text = ImportReviewCopy.doneSummary(8, "HDFC Savings", 1)
        assertTrue(text.contains("8 transactions saved to HDFC Savings"))
        assertTrue(text.contains("1 duplicates skipped"))
    }

    private fun ready(id: String, amount: BigDecimal) =
        ReviewRow(id, readyRow(id, amount), DuplicateKind.None)

    private fun readyRow(id: String, amount: BigDecimal) = ParsedRow(
        date = LocalDate.of(2026, 11, 2),
        amount = amount,
        direction = TxDirection.Debit,
        merchant = "M$id",
        narration = "M$id",
    )
}
