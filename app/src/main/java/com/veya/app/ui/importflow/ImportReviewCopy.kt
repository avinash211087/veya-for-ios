package com.veya.app.ui.importflow

import com.veya.app.data.db.entity.TxDirection
import com.veya.app.data.importing.ImportReview
import com.veya.app.data.importing.ParsedRow
import java.math.BigDecimal

/** Exact Review / Done copy helpers (brief S07d counts). */
object ImportReviewCopy {

    fun spentExcludingTransfers(rows: Iterable<ParsedRow>): BigDecimal =
        rows.filter { it.direction == TxDirection.Debit && !it.isTransfer && it.amount != null }
            .fold(BigDecimal.ZERO) { acc, row -> acc + row.amount!! }

    fun receivedExcludingTransfers(rows: Iterable<ParsedRow>): BigDecimal =
        rows.filter { it.direction == TxDirection.Credit && !it.isTransfer && it.amount != null }
            .fold(BigDecimal.ZERO) { acc, row -> acc + row.amount!! }

    fun countsLines(review: ImportReview): List<String> {
        val ready = review.ready.size
        val skipped = review.provenDuplicates.size
        val needs = review.needsCorrection.size
        val possible = review.possibleDuplicates.size
        val excluded = review.excluded.size
        return listOf(
            "$ready transactions ready to import.",
            "$skipped duplicates will be skipped.",
            "$needs transaction rows need correction and will not be imported.",
            "$possible may already be saved in this or another account.",
            "$excluded failed, cancelled or reversed excluded.",
        )
    }

    fun importButtonLabel(readyCount: Int): String = "Import $readyCount transactions"

    fun doneSummary(saved: Int, accountName: String, skipped: Int): String =
        "$saved transactions saved to $accountName · $skipped duplicates skipped"
}
