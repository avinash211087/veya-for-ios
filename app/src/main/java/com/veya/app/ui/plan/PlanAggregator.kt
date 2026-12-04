package com.veya.app.ui.plan

import com.veya.app.data.db.entity.BillCadence
import com.veya.app.data.db.entity.BillEntity
import com.veya.app.data.db.entity.BudgetEntity
import com.veya.app.data.db.entity.CategoryEntity
import com.veya.app.data.db.entity.CategoryKind
import com.veya.app.data.db.entity.GoalEntity
import com.veya.app.data.db.entity.SplitEntity
import com.veya.app.data.db.entity.TransactionEntity
import com.veya.app.data.math.FinanceMath
import com.veya.app.ui.home.HomeAggregator
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit

/**
 * Pure Plan aggregates from stored rows — no invented amounts.
 */
object PlanAggregator {

    fun budgetCards(
        today: LocalDate,
        payday: Int,
        budgets: List<BudgetEntity>,
        periodTxs: List<TransactionEntity>,
        categories: List<CategoryEntity>,
    ): List<BudgetCard> {
        val period = FinanceMath.budgetPeriod(today, payday)
        val periodLabel = HomeAggregator.periodLabel(period, payday)
        val overall = budgets.firstOrNull { it.categoryId == null }
        val cards = mutableListOf<BudgetCard>()
        if (overall != null) {
            val spent = FinanceMath.spending(periodTxs)
            cards += BudgetCard(
                id = overall.id,
                categoryId = null,
                title = "Overall",
                periodLabel = periodLabel,
                amount = overall.amount,
                spent = spent,
                remaining = overall.amount.subtract(spent),
                colourToken = null,
                isOverall = true,
            )
        }
        budgets.filter { it.categoryId != null }.sortedBy { it.createdAt }.forEach { budget ->
            val cat = categories.firstOrNull { it.id == budget.categoryId }
            val spent = FinanceMath.spending(
                periodTxs.filter { it.categoryId == budget.categoryId },
            )
            cards += BudgetCard(
                id = budget.id,
                categoryId = budget.categoryId,
                title = cat?.name ?: "Category",
                periodLabel = periodLabel,
                amount = budget.amount,
                spent = spent,
                remaining = budget.amount.subtract(spent),
                colourToken = cat?.colourToken,
                isOverall = false,
            )
        }
        return cards
    }

    fun billRows(today: LocalDate, bills: List<BillEntity>): List<BillRow> =
        bills.map { bill ->
            val due = nextDueDate(today, bill.dueDay, bill.cadence, bill.lastPaidOn)
            val days = ChronoUnit.DAYS.between(today, due)
            val dueLabel = when {
                days == 0L -> "Due today"
                days == 1L -> "Due in 1 day"
                days > 1L -> "Due in $days days"
                else -> "Overdue"
            }
            BillRow(
                id = bill.id,
                name = bill.name,
                amount = bill.amount,
                dueLabel = dueLabel,
                dueDate = due,
                autopay = bill.autopay,
                lastPaidOn = bill.lastPaidOn,
            )
        }.sortedBy { it.dueDate }

    /**
     * Merchants with roughly the same debit amount in 2+ calendar months,
     * not already tracked as a bill.
     */
    fun subscriptionSuggestions(
        allTxs: List<TransactionEntity>,
        existingBills: List<BillEntity>,
        amountTolerance: BigDecimal = BigDecimal("0.05"),
    ): List<BillSuggestion> {
        val known = existingBills.map { it.name.lowercase() }.toSet()
        val spending = allTxs.filter(FinanceMath::isSpending)
        val byMerchant = spending.groupBy { it.cleanMerchant.ifBlank { it.rawNarration }.trim() }
        return byMerchant.mapNotNull { (merchant, txs) ->
            if (merchant.isBlank() || merchant.lowercase() in known) return@mapNotNull null
            val byMonth = txs.groupBy { YearMonth.from(it.date) }
            if (byMonth.size < 2) return@mapNotNull null
            val monthlyAmounts = byMonth.values.map { monthTxs ->
                monthTxs.map { it.amount }.groupingBy { it }.eachCount().maxBy { it.value }.key
            }
            val anchor = monthlyAmounts.first()
            val similar = monthlyAmounts.count { amount ->
                amountsClose(anchor, amount, amountTolerance)
            }
            if (similar < 2) return@mapNotNull null
            BillSuggestion(
                merchant = merchant,
                amount = anchor.setScale(2, RoundingMode.HALF_UP),
                monthsSeen = similar,
            )
        }.sortedByDescending { it.monthsSeen }
    }

    fun goalCards(today: LocalDate, goals: List<GoalEntity>): List<GoalCard> =
        goals.map { goal ->
            val progress = if (goal.target.signum() <= 0) {
                0f
            } else {
                goal.saved.divide(goal.target, 4, RoundingMode.HALF_UP).toFloat().coerceIn(0f, 1f)
            }
            val monthly = monthlyNeeded(today, goal)
            GoalCard(
                id = goal.id,
                name = goal.name,
                target = goal.target,
                saved = goal.saved,
                progress = progress,
                deadline = goal.deadline,
                monthlyNeeded = monthly,
                icon = goal.icon,
            )
        }

    fun splitCards(splits: List<SplitEntity>): List<SplitCard> =
        splits.map {
            SplitCard(
                id = it.id,
                title = it.title,
                total = it.total,
                date = it.date,
                people = it.people,
            )
        }

    /** Unsettled shares of people other than "You". */
    fun youAreOwed(splits: List<SplitEntity>): BigDecimal =
        splits.flatMap { it.people }
            .filter { !it.settled && !it.name.equals("You", ignoreCase = true) }
            .fold(BigDecimal.ZERO) { acc, person -> acc + person.share }
            .setScale(2, RoundingMode.HALF_UP)

    fun expenseCategories(categories: List<CategoryEntity>): List<CategoryEntity> =
        categories.filter { it.kind == CategoryKind.Expense }
            .sortedBy { it.sortOrder }

    fun nextDueDate(
        today: LocalDate,
        dueDay: Int,
        cadence: BillCadence = BillCadence.Monthly,
        lastPaidOn: LocalDate? = null,
    ): LocalDate {
        val base = when (cadence) {
            BillCadence.Monthly -> nextMonthlyDue(today, dueDay)
            BillCadence.Quarterly -> nextMonthlyDue(today, dueDay).let { first ->
                // Advance in 3-month steps from a stable anchor month
                var d = first
                while (lastPaidOn != null && !d.isAfter(lastPaidOn)) {
                    d = d.plusMonths(3)
                    d = d.withDayOfMonth(dueDay.coerceAtMost(d.lengthOfMonth()))
                }
                d
            }
            BillCadence.Yearly -> {
                var d = LocalDate.of(today.year, today.month, 1)
                    .withDayOfMonth(dueDay.coerceAtMost(today.lengthOfMonth()))
                if (d.isBefore(today)) d = d.plusYears(1)
                d = d.withDayOfMonth(dueDay.coerceAtMost(d.lengthOfMonth()))
                while (lastPaidOn != null && !d.isAfter(lastPaidOn)) {
                    d = d.plusYears(1).withDayOfMonth(dueDay.coerceAtMost(d.lengthOfMonth()))
                }
                d
            }
        }
        return if (cadence == BillCadence.Monthly && lastPaidOn != null && !base.isAfter(lastPaidOn)) {
            val next = base.plusMonths(1)
            next.withDayOfMonth(dueDay.coerceAtMost(next.lengthOfMonth()))
        } else {
            base
        }
    }

    private fun nextMonthlyDue(today: LocalDate, dueDay: Int): LocalDate {
        val day = dueDay.coerceIn(1, 28).coerceAtMost(today.lengthOfMonth())
        val thisMonth = today.withDayOfMonth(day)
        return if (!thisMonth.isBefore(today)) {
            thisMonth
        } else {
            val next = today.plusMonths(1)
            next.withDayOfMonth(dueDay.coerceAtMost(next.lengthOfMonth()))
        }
    }

    private fun monthlyNeeded(today: LocalDate, goal: GoalEntity): BigDecimal? {
        val deadline = goal.deadline ?: return null
        if (!deadline.isAfter(today)) return null
        val remaining = goal.target.subtract(goal.saved)
        if (remaining.signum() <= 0) return BigDecimal.ZERO.setScale(2)
        val months = ChronoUnit.MONTHS.between(YearMonth.from(today), YearMonth.from(deadline))
            .coerceAtLeast(1)
        return remaining.divide(BigDecimal.valueOf(months), 2, RoundingMode.HALF_UP)
    }

    private fun amountsClose(a: BigDecimal, b: BigDecimal, tolerance: BigDecimal): Boolean {
        if (a.compareTo(b) == 0) return true
        val base = a.abs().max(b.abs()).max(BigDecimal.ONE)
        val delta = a.subtract(b).abs().divide(base, 4, RoundingMode.HALF_UP)
        return delta <= tolerance
    }
}
