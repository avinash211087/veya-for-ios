package com.veya.app.data.importing

import com.veya.app.data.db.entity.MerchantRuleEntity
import com.veya.app.data.db.entity.TxDirection
import com.veya.app.data.seed.DefaultCategories

/**
 * First-match category assignment (brief §7.5).
 */
object Categoriser {

    private val knownMerchants: Map<String, String> = mapOf(
        "swiggy" to "Food & Dining",
        "zomato" to "Food & Dining",
        "blinkit" to "Groceries",
        "zepto" to "Groceries",
        "bigbasket" to "Groceries",
        "uber" to "Transport",
        "ola" to "Transport",
        "rapido" to "Transport",
        "amazon" to "Shopping",
        "flipkart" to "Shopping",
        "myntra" to "Shopping",
        "netflix" to "Entertainment",
        "spotify" to "Entertainment",
        "hotstar" to "Entertainment",
        "zerodha" to "Investments",
        "groww" to "Investments",
    )

    private val billKeywords = listOf("electricity", "broadband", "mobile recharge", "recharge")

    fun categorise(
        row: ParsedRow,
        rules: List<MerchantRuleEntity> = emptyList(),
        userCategoryId: String? = null,
    ): ParsedRow {
        userCategoryId?.let { return row.copy(categoryId = it) }

        val merchantKey = row.merchant.trim()
        rules.firstOrNull { it.matchPattern.equals(merchantKey, ignoreCase = true) }?.let {
            return row.copy(categoryId = it.categoryId)
        }

        val narrationLower = (row.narration + " " + row.merchant).lowercase()
        val transfer = isTransferEvidence(narrationLower)
        if (transfer) {
            return row.copy(
                categoryId = DefaultCategories.idForName("Transfers"),
                isTransfer = true,
            )
        }

        knownMerchants.entries.firstOrNull { narrationLower.contains(it.key) }?.let { entry ->
            return row.copy(categoryId = DefaultCategories.idForName(entry.value))
        }

        if (billKeywords.any { narrationLower.contains(it) }) {
            return row.copy(categoryId = DefaultCategories.idForName("Bills & Utilities"))
        }

        if (row.direction == TxDirection.Credit &&
            (narrationLower.contains("salary") || narrationLower.contains("interest"))
        ) {
            return row.copy(categoryId = DefaultCategories.idForName("Income"))
        }

        if (row.merchant.equals("ATM Withdrawal", ignoreCase = true) ||
            narrationLower.contains("atm")
        ) {
            return row.copy(categoryId = DefaultCategories.idForName("Cash Withdrawal"))
        }

        return row.copy(categoryId = DefaultCategories.idForName("Uncategorised"))
    }

    private fun isTransferEvidence(text: String): Boolean {
        if (text.contains("refund") || text.contains("reversal")) return true
        if (text.contains("self") || text.contains("own account") || text.contains("self-transfer")) return true
        if (text.contains("credit card payment") || text.contains("cc payment")) return true
        return false
    }
}
