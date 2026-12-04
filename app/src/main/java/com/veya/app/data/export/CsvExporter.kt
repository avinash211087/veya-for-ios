package com.veya.app.data.export

import com.veya.app.data.db.entity.AccountEntity
import com.veya.app.data.db.entity.CategoryEntity
import com.veya.app.data.db.entity.TransactionEntity
import com.veya.app.data.db.entity.TxDirection

/**
 * Builds a CSV of stored transactions for the share sheet — no invented rows.
 */
object CsvExporter {

    fun export(
        transactions: List<TransactionEntity>,
        accounts: List<AccountEntity>,
        categories: List<CategoryEntity>,
    ): String {
        val accountNames = accounts.associate { it.id to it.name }
        val categoryNames = categories.associate { it.id to it.name }
        val header = "date,direction,amount,merchant,category,account,note,reference"
        val rows = transactions
            .sortedWith(
                compareByDescending<TransactionEntity> { it.date }
                    .thenByDescending { it.createdAt },
            )
            .map { tx ->
                listOf(
                    tx.date.toString(),
                    if (tx.direction == TxDirection.Credit) "credit" else "debit",
                    tx.amount.toPlainString(),
                    csv(tx.cleanMerchant.ifBlank { tx.rawNarration }),
                    csv(categoryNames[tx.categoryId].orEmpty()),
                    csv(accountNames[tx.accountId].orEmpty()),
                    csv(tx.note.orEmpty()),
                    csv(tx.reference.orEmpty()),
                ).joinToString(",")
            }
        return (listOf(header) + rows).joinToString("\n")
    }

    private fun csv(value: String): String {
        if (value.isEmpty()) return ""
        val escaped = value.replace("\"", "\"\"")
        return if (escaped.any { it == ',' || it == '"' || it == '\n' }) {
            "\"$escaped\""
        } else {
            escaped
        }
    }
}
