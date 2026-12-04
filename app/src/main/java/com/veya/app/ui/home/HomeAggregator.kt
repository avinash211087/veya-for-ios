package com.veya.app.ui.home

import com.veya.app.data.db.entity.AccountEntity
import com.veya.app.data.db.entity.BillCadence
import com.veya.app.data.db.entity.BillEntity
import com.veya.app.data.db.entity.BudgetEntity
import com.veya.app.data.db.entity.CategoryEntity
import com.veya.app.data.db.entity.TransactionEntity
import com.veya.app.data.db.entity.TxDirection
import com.veya.app.data.math.BudgetPeriod
import com.veya.app.data.math.FinanceMath
import com.veya.app.data.money.MoneyFormat
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Pure Home aggregates from stored rows — no invented amounts.
 */
object HomeAggregator {

    private val monthFormatter = DateTimeFormatter.ofPattern("MMMM", Locale.ENGLISH)
    private val shortDayFormatter = DateTimeFormatter.ofPattern("d MMM", Locale.ENGLISH)
    private val dueFormatter = DateTimeFormatter.ofPattern("d MMM", Locale.ENGLISH)

    fun periodLabel(period: BudgetPeriod, payday: Int): String {
        if (payday == 1) {
            return period.start.format(monthFormatter)
        }
        return "${period.start.format(shortDayFormatter)} – ${period.endInclusive.format(shortDayFormatter)}"
    }

    fun daysToPaydayLabel(period: BudgetPeriod, today: LocalDate): String {
        val days = period.daysLeftIncluding(today)
        return if (days == 1L) "1 day" else "$days days"
    }

    fun accountsLine(accounts: List<AccountEntity>): String {
        if (accounts.isEmpty()) return "No accounts yet"
        return accounts.joinToString(" · ") { account ->
            buildString {
                append(account.name)
                if (!account.last4.isNullOrBlank()) append(" ••${account.last4}")
            }
        }
    }

    fun hero(
        today: LocalDate,
        payday: Int,
        budget: BudgetEntity?,
        periodTxs: List<TransactionEntity>,
        accounts: List<AccountEntity>,
    ): HeroSection {
        val period = FinanceMath.budgetPeriod(today, payday)
        val spent = FinanceMath.spending(periodTxs)
        val budgetAmount = budget?.amount ?: BigDecimal.ZERO.setScale(2)
        val safe = FinanceMath.safeToSpendToday(budgetAmount, spent, period, today)
        return HeroSection(
            safeToSpend = safe,
            periodLabel = periodLabel(period, payday),
            spent = spent,
            budget = budgetAmount,
            daysToPaydayLabel = daysToPaydayLabel(period, today),
            accountsLine = accountsLine(accounts),
        )
    }

    fun weekSection(today: LocalDate, allTxs: List<TransactionEntity>): WeekSection {
        val thisWeekStart = today.minusDays(6)
        val lastWeekStart = today.minusDays(13)
        val lastWeekEnd = today.minusDays(7)

        val thisWeekTxs = allTxs.filter { it.date in thisWeekStart..today }
        val lastWeekTxs = allTxs.filter { it.date in lastWeekStart..lastWeekEnd }
        val thisSpent = FinanceMath.spending(thisWeekTxs)
        val lastSpent = FinanceMath.spending(lastWeekTxs)

        val daily = (0L..6L).map { offset ->
            val day = thisWeekStart.plusDays(offset)
            FinanceMath.spending(thisWeekTxs.filter { it.date == day })
        }

        return WeekSection(
            spent = thisSpent,
            daily = daily,
            changeVsLastWeek = thisSpent.subtract(lastSpent),
        )
    }

    fun subscriptions(today: LocalDate, bills: List<BillEntity>): SubscriptionsSection? {
        if (bills.isEmpty()) return null
        val monthly = bills
            .filter { it.cadence == BillCadence.Monthly }
            .fold(BigDecimal.ZERO) { acc, bill -> acc + bill.amount }
            .setScale(2, RoundingMode.HALF_UP)
        val next = nextDueBill(today, bills)
        val nextLabel = next?.let { bill ->
            val due = nextDueDate(today, bill.dueDay)
            "${bill.name} due ${due.format(dueFormatter)}"
        }
        return SubscriptionsSection(
            monthlyTotal = monthly,
            brands = bills.map { it.name }.distinct(),
            nextDueLabel = nextLabel,
        )
    }

    fun whereItWent(
        periodTxs: List<TransactionEntity>,
        categories: List<CategoryEntity>,
    ): WhereItWentSection? {
        val spending = periodTxs.filter(FinanceMath::isSpending)
        if (spending.isEmpty()) return null
        val total = FinanceMath.spending(spending)
        if (total.signum() == 0) return null
        val byCategory = spending.groupBy { it.categoryId }
        val rows = byCategory.map { (categoryId, txs) ->
            val amount = FinanceMath.spending(txs)
            val category = categories.firstOrNull { it.id == categoryId }
            val name = category?.name ?: "Uncategorised"
            CategorySpendRow(
                categoryId = categoryId ?: "uncategorised",
                name = name,
                amount = amount,
                percent = amount.multiply(BigDecimal(100))
                    .divide(total, 1, RoundingMode.HALF_UP),
                colourToken = category?.colourToken ?: "uncategorised",
            )
        }.sortedByDescending { it.amount }
        return WhereItWentSection(total = total, rows = rows)
    }

    fun recent(allTxs: List<TransactionEntity>, categories: List<CategoryEntity>): List<RecentTx> =
        allTxs
            .sortedWith(
                compareByDescending<TransactionEntity> { it.date }
                    .thenByDescending { it.time }
                    .thenByDescending { it.createdAt },
            )
            .take(5)
            .map { tx ->
                RecentTx(
                    id = tx.id,
                    merchant = tx.cleanMerchant,
                    categoryName = categories.firstOrNull { it.id == tx.categoryId }?.name,
                    amount = tx.amount,
                    isCredit = tx.direction == TxDirection.Credit,
                    date = tx.date,
                    time = tx.time,
                )
            }

    fun weekChangeLabel(change: BigDecimal): String {
        val abs = MoneyFormat.formatInrWithSymbol(change.abs())
        return when {
            change.signum() > 0 -> "↑ $abs more than last week"
            change.signum() < 0 -> "↓ $abs less than last week"
            else -> "Same as last week"
        }
    }

    private fun nextDueBill(today: LocalDate, bills: List<BillEntity>): BillEntity? =
        bills.minByOrNull { daysUntilDue(today, it.dueDay) }

    private fun daysUntilDue(today: LocalDate, dueDay: Int): Long {
        val due = nextDueDate(today, dueDay)
        return java.time.temporal.ChronoUnit.DAYS.between(today, due)
    }

    private fun nextDueDate(today: LocalDate, dueDay: Int): LocalDate {
        val day = dueDay.coerceIn(1, today.lengthOfMonth())
        val thisMonth = today.withDayOfMonth(day.coerceAtMost(today.lengthOfMonth()))
        return if (!thisMonth.isBefore(today)) {
            thisMonth
        } else {
            val next = today.plusMonths(1)
            next.withDayOfMonth(dueDay.coerceAtMost(next.lengthOfMonth()))
        }
    }
}
