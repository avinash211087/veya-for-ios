package com.veya.app.ui.activity

import com.veya.app.data.db.entity.AccountEntity
import com.veya.app.data.db.entity.CategoryEntity
import com.veya.app.data.db.entity.TransactionEntity
import com.veya.app.data.db.entity.TxDirection
import com.veya.app.data.money.MoneyFormat
import java.math.BigDecimal
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Pure Activity / Search list building — filters and day groups from stored rows only.
 */
object TxListAggregator {

    private val dayFormatter = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH)

    fun toRow(
        tx: TransactionEntity,
        categories: Map<String, CategoryEntity>,
        accounts: Map<String, AccountEntity>,
    ): TxListRow {
        val category = tx.categoryId?.let { categories[it] }
        val account = accounts[tx.accountId]
        return TxListRow(
            id = tx.id,
            merchant = tx.cleanMerchant.ifBlank { tx.rawNarration }.ifBlank { "Transaction" },
            categoryName = category?.name,
            categoryId = tx.categoryId,
            accountId = tx.accountId,
            accountName = account?.name.orEmpty(),
            date = tx.date,
            time = tx.time,
            amount = tx.amount,
            isCredit = tx.direction == TxDirection.Credit,
            direction = tx.direction,
            source = tx.source,
            note = tx.note,
            rawNarration = tx.rawNarration,
            isTransfer = tx.isTransfer,
            isExcludedFromStats = tx.isExcludedFromStats,
        )
    }

    fun filter(
        transactions: List<TransactionEntity>,
        filters: ActivityFilters,
    ): List<TransactionEntity> {
        return transactions.filter { tx ->
            if (filters.accountId != null && tx.accountId != filters.accountId) return@filter false
            if (filters.categoryIds.isNotEmpty() && tx.categoryId !in filters.categoryIds) return@filter false
            when (filters.type) {
                ActivityTypeFilter.All -> Unit
                ActivityTypeFilter.Spent -> if (tx.direction != TxDirection.Debit) return@filter false
                ActivityTypeFilter.Received -> if (tx.direction != TxDirection.Credit) return@filter false
            }
            if (filters.dateFrom != null && tx.date.isBefore(filters.dateFrom)) return@filter false
            if (filters.dateTo != null && tx.date.isAfter(filters.dateTo)) return@filter false
            if (filters.amountMin != null && tx.amount < filters.amountMin) return@filter false
            if (filters.amountMax != null && tx.amount > filters.amountMax) return@filter false
            true
        }
    }

    fun groupByDay(
        transactions: List<TransactionEntity>,
        categories: Map<String, CategoryEntity>,
        accounts: Map<String, AccountEntity>,
    ): List<TxDayGroup> {
        val sorted = transactions.sortedWith(
            compareByDescending<TransactionEntity> { it.date }
                .thenByDescending { it.time }
                .thenByDescending { it.createdAt },
        )
        return sorted.groupBy { it.date }.map { (date, dayTxs) ->
            val rows = dayTxs.map { toRow(it, categories, accounts) }
            val net = dayNet(dayTxs)
            val credit = net.signum() >= 0
            TxDayGroup(
                date = date,
                headerLabel = date.format(dayFormatter),
                netLabel = formatSignedNet(net.abs(), credit),
                netIsCredit = credit,
                rows = rows,
            )
        }
    }

    /** Credits minus debits for the day (absolute amounts). */
    fun dayNet(dayTxs: Iterable<TransactionEntity>): BigDecimal {
        var net = BigDecimal.ZERO
        dayTxs.forEach { tx ->
            net = when (tx.direction) {
                TxDirection.Credit -> net + tx.amount
                TxDirection.Debit -> net - tx.amount
            }
        }
        return net
    }

    fun formatSignedNet(amount: BigDecimal, isCredit: Boolean): String {
        val body = MoneyFormat.formatInrWithSymbol(amount)
        return if (isCredit) "+$body" else "−$body"
    }

    fun matchesSearch(
        tx: TransactionEntity,
        categoryName: String?,
        query: String,
    ): Boolean {
        val parsed = SearchQuery.parse(query) ?: return false
        return parsed.matches(tx, categoryName)
    }

    fun search(
        transactions: List<TransactionEntity>,
        categories: Map<String, CategoryEntity>,
        accounts: Map<String, AccountEntity>,
        query: String,
    ): List<TxDayGroup> {
        val filtered = transactions.filter { tx ->
            matchesSearch(tx, tx.categoryId?.let { categories[it]?.name }, query)
        }
        return groupByDay(filtered, categories, accounts)
    }
}

/**
 * Search query: free text across merchant / narration / note / category,
 * or amount patterns like `349`, `> 1000`, `<500`, `>=100`, `<=99.5`.
 */
data class SearchQuery(
    val text: String? = null,
    val amountGt: BigDecimal? = null,
    val amountLt: BigDecimal? = null,
    val amountGte: BigDecimal? = null,
    val amountLte: BigDecimal? = null,
) {
    fun matches(tx: TransactionEntity, categoryName: String?): Boolean {
        amountGt?.let { if (tx.amount <= it) return false }
        amountLt?.let { if (tx.amount >= it) return false }
        amountGte?.let { if (tx.amount < it) return false }
        amountLte?.let { if (tx.amount > it) return false }

        val needle = text?.trim()?.lowercase().orEmpty()
        if (needle.isEmpty()) {
            return amountGt != null || amountLt != null || amountGte != null || amountLte != null
        }
        val haystacks = listOf(
            tx.cleanMerchant,
            tx.rawNarration,
            tx.note.orEmpty(),
            categoryName.orEmpty(),
            MoneyFormat.formatInr(tx.amount),
            tx.amount.stripTrailingZeros().toPlainString(),
        )
        return haystacks.any { it.lowercase().contains(needle) }
    }

    companion object {
        private val amountCompare =
            Regex("""^\s*(>=|<=|>|<)\s*₹?\s*([0-9][0-9,]*(?:\.[0-9]+)?)\s*$""")

        fun parse(raw: String): SearchQuery? {
            val q = raw.trim()
            if (q.isEmpty()) return null

            amountCompare.matchEntire(q)?.let { m ->
                val op = m.groupValues[1]
                val amount = MoneyFormat.parseAmountOnly(m.groupValues[2]) ?: return SearchQuery(text = q)
                return when (op) {
                    ">" -> SearchQuery(amountGt = amount)
                    "<" -> SearchQuery(amountLt = amount)
                    ">=" -> SearchQuery(amountGte = amount)
                    "<=" -> SearchQuery(amountLte = amount)
                    else -> SearchQuery(text = q)
                }
            }

            return SearchQuery(text = q)
        }
    }
}
