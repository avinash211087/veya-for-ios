package com.veya.app.data.importing

import com.veya.app.data.db.entity.TransactionEntity
import com.veya.app.data.db.entity.TxDirection
import java.math.BigDecimal

/**
 * Duplicate rules within the chosen account first (brief §7.6).
 */
object DuplicateClassifier {

    fun classify(
        rows: List<ParsedRow>,
        accountId: String,
        existingInAccount: List<TransactionEntity>,
        existingOtherAccounts: List<TransactionEntity>,
    ): List<DuplicateKind> {
        val usedExistingIds = mutableSetOf<String>()
        return rows.map { row ->
            if (row.excluded || row.needsCorrection) return@map DuplicateKind.None
            classifyOne(row, accountId, existingInAccount, existingOtherAccounts, usedExistingIds)
        }
    }

    private fun classifyOne(
        row: ParsedRow,
        accountId: String,
        existingInAccount: List<TransactionEntity>,
        existingOtherAccounts: List<TransactionEntity>,
        usedExistingIds: MutableSet<String>,
    ): DuplicateKind {
        val amount = row.amount ?: return DuplicateKind.None
        val direction = row.direction ?: return DuplicateKind.None
        val date = row.date

        // Proven: same reference + namespace + amount + direction in this account
        if (!row.reference.isNullOrBlank() && !row.referenceNamespace.isNullOrBlank()) {
            val provenRef = existingInAccount.firstOrNull { existing ->
                existing.id !in usedExistingIds &&
                    existing.reference == row.reference &&
                    existing.referenceNamespace == row.referenceNamespace &&
                    existing.amount.compareTo(amount) == 0 &&
                    existing.direction == direction
            }
            if (provenRef != null) {
                usedExistingIds += provenRef.id
                return DuplicateKind.ProvenSkip
            }

            // Shared UPI with same reference + amount (also proven in this account if matched above)
            // Possible: same reference in another account
            val otherRef = existingOtherAccounts.any {
                it.reference == row.reference &&
                    it.referenceNamespace == row.referenceNamespace &&
                    it.amount.compareTo(amount) == 0
            }
            if (otherRef) return DuplicateKind.PossibleHold
        }

        // Proven: same date, amount, narration, direction from earlier statement (1:1)
        if (date != null) {
            val match = existingInAccount.firstOrNull { existing ->
                existing.id !in usedExistingIds &&
                    existing.date == date &&
                    existing.amount.compareTo(amount) == 0 &&
                    existing.direction == direction &&
                    existing.rawNarration.equals(row.narration, ignoreCase = true)
            }
            if (match != null) {
                usedExistingIds += match.id
                return DuplicateKind.ProvenSkip
            }
        }

        // Possible: same day, amount, direction, merchant — no proof
        if (date != null) {
            val soft = existingInAccount.any {
                it.date == date &&
                    it.amount.compareTo(amount) == 0 &&
                    it.direction == direction &&
                    it.cleanMerchant.equals(row.merchant, ignoreCase = true)
            }
            if (soft) return DuplicateKind.PossibleHold
        }

        return DuplicateKind.None
    }

    fun statementKey(fileName: String, bytes: ByteArray): String {
        var hash = 0
        bytes.forEach { hash = 31 * hash + (it.toInt() and 0xff) }
        return "stmt|$fileName|${bytes.size}|$hash"
    }

    fun dedupeHash(
        accountId: String,
        date: java.time.LocalDate?,
        amount: BigDecimal?,
        direction: TxDirection?,
        narration: String,
        reference: String?,
    ): String =
        listOf(
            accountId,
            date?.toString().orEmpty(),
            amount?.toPlainString().orEmpty(),
            direction?.name.orEmpty(),
            narration.trim().lowercase(),
            reference.orEmpty(),
        ).joinToString("|")
}
