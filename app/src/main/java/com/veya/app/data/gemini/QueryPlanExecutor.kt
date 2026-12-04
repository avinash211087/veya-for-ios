package com.veya.app.data.gemini

import com.veya.app.data.db.entity.AccountEntity
import com.veya.app.data.db.entity.CategoryEntity
import com.veya.app.data.db.entity.TransactionEntity
import com.veya.app.data.db.entity.TxDirection
import com.veya.app.data.math.FinanceMath
import com.veya.app.data.money.MoneyFormat
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDate

data class AskMatchTx(
    val id: String,
    val merchant: String,
    val date: LocalDate,
    val amount: BigDecimal,
    val isCredit: Boolean,
)

data class AskAnswer(
    val text: String,
    val matches: List<AskMatchTx>,
)

/**
 * Runs a validated [QueryPlan] against local rows — never invents amounts.
 */
object QueryPlanExecutor {

    fun execute(
        plan: QueryPlan,
        transactions: List<TransactionEntity>,
        categories: List<CategoryEntity>,
        accounts: List<AccountEntity>,
        today: LocalDate,
    ): AskAnswer {
        val filtered = filter(plan, transactions, categories, accounts)
        val metric = plan.metric.lowercase().trim()
        val limit = (plan.limit ?: 5).coerceIn(1, 50)
        val matches = filtered
            .sortedWith(compareByDescending<TransactionEntity> { it.date }.thenByDescending { it.createdAt })
            .take(if (metric == "list" || metric == "top") limit else 8)
            .map {
                AskMatchTx(
                    id = it.id,
                    merchant = it.cleanMerchant.ifBlank { it.rawNarration },
                    date = it.date,
                    amount = it.amount,
                    isCredit = it.direction == TxDirection.Credit,
                )
            }

        val text = when (metric) {
            "sum" -> {
                val total = sumForPlan(plan, filtered)
                "Total: ${MoneyFormat.formatInrWithSymbol(total)} across ${filtered.size} transactions."
            }
            "count" -> "Count: ${filtered.size} transactions."
            "average" -> {
                if (filtered.isEmpty()) {
                    "No matching transactions."
                } else {
                    val total = sumForPlan(plan, filtered)
                    val avg = total.divide(BigDecimal.valueOf(filtered.size.toLong()), 2, RoundingMode.HALF_UP)
                    "Average: ${MoneyFormat.formatInrWithSymbol(avg)} over ${filtered.size} transactions."
                }
            }
            "list" -> {
                if (filtered.isEmpty()) "No matching transactions."
                else "Here are ${matches.size} matching transactions."
            }
            "top" -> {
                val groupBy = plan.groupBy?.lowercase()?.trim().orEmpty()
                when (groupBy) {
                    "merchant" -> topBy(
                        filtered.groupBy { it.cleanMerchant.ifBlank { it.rawNarration } },
                        limit,
                        "merchant",
                    )
                    "day" -> topBy(
                        filtered.groupBy { it.date.toString() },
                        limit,
                        "day",
                    )
                    else -> topBy(
                        filtered.groupBy { catName(it.categoryId, categories) },
                        limit,
                        "category",
                    )
                }
            }
            else -> "I couldn't work that out — try asking about a category, merchant or date range."
        }
        return AskAnswer(text = text, matches = matches)
    }

    fun filter(
        plan: QueryPlan,
        transactions: List<TransactionEntity>,
        categories: List<CategoryEntity>,
        accounts: List<AccountEntity>,
    ): List<TransactionEntity> {
        val from = plan.filters.dateFrom?.takeIf { it.isNotBlank() }?.let { LocalDate.parse(it.trim()) }
        val to = plan.filters.dateTo?.takeIf { it.isNotBlank() }?.let { LocalDate.parse(it.trim()) }
        val catNames = plan.filters.categories.map { it.lowercase() }.toSet()
        val catIds = if (catNames.isEmpty()) {
            emptySet()
        } else {
            categories.filter { it.name.lowercase() in catNames || it.id.lowercase() in catNames }
                .map { it.id }
                .toSet()
        }
        val merchants = plan.filters.merchants.map { it.lowercase() }.toSet()
        val accountNames = plan.filters.accounts.map { it.lowercase() }.toSet()
        val accountIds = if (accountNames.isEmpty()) {
            emptySet()
        } else {
            accounts.filter {
                it.name.lowercase() in accountNames || it.id.lowercase() in accountNames
            }.map { it.id }.toSet()
        }
        val direction = plan.filters.direction?.lowercase()?.trim()

        return transactions.filter { tx ->
            if (from != null && tx.date.isBefore(from)) return@filter false
            if (to != null && tx.date.isAfter(to)) return@filter false
            if (catIds.isNotEmpty() && tx.categoryId !in catIds) return@filter false
            if (merchants.isNotEmpty()) {
                val m = tx.cleanMerchant.lowercase()
                if (merchants.none { m.contains(it) }) return@filter false
            }
            if (accountIds.isNotEmpty() && tx.accountId !in accountIds) return@filter false
            when (direction) {
                null, "", "any" -> true
                "debit", "spending" -> FinanceMath.isSpending(tx) ||
                    (tx.direction == TxDirection.Debit && !tx.isTransfer)
                "credit", "income" -> FinanceMath.isIncome(tx) ||
                    (tx.direction == TxDirection.Credit && !tx.isTransfer)
                else -> true
            }
        }
    }

    private fun sumForPlan(plan: QueryPlan, txs: List<TransactionEntity>): BigDecimal {
        val direction = plan.filters.direction?.lowercase()?.trim()
        return when (direction) {
            "credit", "income" -> FinanceMath.income(txs)
            "debit", "spending", null, "", "any" -> {
                val spending = FinanceMath.spending(txs)
                if (spending.signum() == 0 && direction.isNullOrBlank()) {
                    txs.filter { !it.isTransfer && !it.isExcludedFromStats }
                        .fold(BigDecimal.ZERO) { acc, tx ->
                            if (tx.direction == TxDirection.Debit) acc + tx.amount else acc
                        }.setScale(2, RoundingMode.HALF_UP)
                } else {
                    spending
                }
            }
            else -> FinanceMath.spending(txs)
        }
    }

    private fun topBy(
        groups: Map<String, List<TransactionEntity>>,
        limit: Int,
        label: String,
    ): String {
        if (groups.isEmpty()) return "No matching transactions."
        val ranked = groups.map { (name, groupTxs) ->
            val spending = FinanceMath.spending(groupTxs)
            val amount = if (spending.signum() > 0) {
                spending
            } else {
                groupTxs.filter { !it.isTransfer }
                    .fold(BigDecimal.ZERO) { a, t -> a + t.amount }
                    .setScale(2, RoundingMode.HALF_UP)
            }
            name to amount
        }.sortedByDescending { it.second }.take(limit)
        val lines = ranked.mapIndexed { i, pair ->
            val (name, amount) = pair
            "${i + 1}. $name — ${MoneyFormat.formatInrWithSymbol(amount.setScale(2, RoundingMode.HALF_UP))}"
        }
        return "Top $label:\n" + lines.joinToString("\n")
    }

    private fun catName(id: String?, categories: List<CategoryEntity>): String =
        categories.firstOrNull { it.id == id }?.name ?: "Uncategorised"
}
