package com.veya.app.ui.insights

import com.veya.app.data.db.entity.BudgetEntity
import com.veya.app.data.db.entity.CategoryEntity
import com.veya.app.data.db.entity.TransactionEntity
import com.veya.app.data.math.FinanceMath
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

/**
 * Pure Insights / Recap aggregates from stored rows — no invented amounts.
 */
object InsightsAggregator {

    private val monthFmt = DateTimeFormatter.ofPattern("MMM yyyy", Locale.ENGLISH)
    private val longMonthFmt = DateTimeFormatter.ofPattern("MMMM", Locale.ENGLISH)
    private val dayFmt = DateTimeFormatter.ofPattern("d MMM", Locale.ENGLISH)

    fun currentPeriod(
        grain: InsightsGrain,
        anchor: LocalDate,
        fyStartMonth: Int = 4,
    ): DateRange = when (grain) {
        InsightsGrain.Month -> {
            val ym = YearMonth.from(anchor)
            DateRange(ym.atDay(1), ym.atEndOfMonth(), ym.format(monthFmt))
        }
        InsightsGrain.Quarter -> {
            val q = (anchor.monthValue - 1) / 3
            val startMonth = q * 3 + 1
            val start = LocalDate.of(anchor.year, startMonth, 1)
            val end = start.plusMonths(3).minusDays(1)
            DateRange(start, end, "Q${q + 1} ${anchor.year}")
        }
        InsightsGrain.Year -> {
            val start = LocalDate.of(anchor.year, 1, 1)
            DateRange(start, LocalDate.of(anchor.year, 12, 31), anchor.year.toString())
        }
        InsightsGrain.Fy -> {
            val startMonth = fyStartMonth.coerceIn(1, 12)
            val fyStartYear = if (anchor.monthValue >= startMonth) anchor.year else anchor.year - 1
            val start = LocalDate.of(fyStartYear, startMonth, 1)
            val end = start.plusYears(1).minusDays(1)
            val label = "FY ${fyStartYear}-${(fyStartYear + 1).toString().takeLast(2)}"
            DateRange(start, end, label)
        }
    }

    fun shiftAnchor(grain: InsightsGrain, anchor: LocalDate, delta: Long): LocalDate = when (grain) {
        InsightsGrain.Month -> anchor.plusMonths(delta)
        InsightsGrain.Quarter -> anchor.plusMonths(delta * 3)
        InsightsGrain.Year -> anchor.plusYears(delta)
        InsightsGrain.Fy -> anchor.plusYears(delta)
    }

    fun moneyInOutSeries(
        grain: InsightsGrain,
        anchor: LocalDate,
        allTxs: List<TransactionEntity>,
        fyStartMonth: Int = 4,
        count: Int = 6,
    ): List<PeriodBar> {
        val periods = (count - 1 downTo 0).map { offset ->
            currentPeriod(grain, shiftAnchor(grain, anchor, -offset.toLong()), fyStartMonth)
        }
        return periods.map { range ->
            val inRange = allTxs.filter { range.contains(it.date) }
            PeriodBar(
                label = shortLabel(grain, range),
                income = FinanceMath.income(inRange),
                spending = FinanceMath.spending(inRange),
            )
        }
    }

    fun whereItWent(
        periodTxs: List<TransactionEntity>,
        categories: List<CategoryEntity>,
    ): Pair<BigDecimal, List<WhereCategoryRow>> {
        val spending = periodTxs.filter(FinanceMath::isSpending)
        val total = FinanceMath.spending(spending)
        if (total.signum() == 0) return total to emptyList()
        val rows = spending.groupBy { it.categoryId }.map { (id, txs) ->
            val cat = categories.firstOrNull { it.id == id }
            WhereCategoryRow(
                categoryId = id ?: "uncategorised",
                name = cat?.name ?: "Uncategorised",
                amount = FinanceMath.spending(txs),
                colourToken = cat?.colourToken ?: "uncategorised",
            )
        }.sortedByDescending { it.amount }
        return total to rows
    }

    fun topMerchants(periodTxs: List<TransactionEntity>, limit: Int = 5): List<MerchantSpend> =
        periodTxs.filter(FinanceMath::isSpending)
            .groupBy { it.cleanMerchant.ifBlank { it.rawNarration } }
            .map { (merchant, txs) ->
                MerchantSpend(
                    merchant = merchant,
                    amount = FinanceMath.spending(txs),
                    count = txs.size,
                )
            }
            .sortedByDescending { it.amount }
            .take(limit)

    fun weekdaySpend(periodTxs: List<TransactionEntity>): List<BigDecimal> {
        val spending = periodTxs.filter(FinanceMath::isSpending)
        return DayOfWeek.entries.map { day ->
            FinanceMath.spending(spending.filter { it.date.dayOfWeek == day })
        }
    }

    fun categoryDetail(
        categoryId: String,
        categories: List<CategoryEntity>,
        allTxs: List<TransactionEntity>,
        grain: InsightsGrain,
        anchor: LocalDate,
        fyStartMonth: Int = 4,
    ): CategoryDetailState {
        val cat = categories.firstOrNull { it.id == categoryId }
        val name = cat?.name ?: "Uncategorised"
        val period = currentPeriod(grain, anchor, fyStartMonth)
        val prevAnchor = shiftAnchor(grain, anchor, -1)
        val prev = currentPeriod(grain, prevAnchor, fyStartMonth)
        fun inCat(txs: List<TransactionEntity>) =
            txs.filter { (it.categoryId ?: "uncategorised") == categoryId && FinanceMath.isSpending(it) }

        val periodTxs = inCat(allTxs.filter { period.contains(it.date) })
        val prevTxs = inCat(allTxs.filter { prev.contains(it.date) })
        val total = FinanceMath.spending(periodTxs)
        val prevTotal = FinanceMath.spending(prevTxs)
        val bars = (5 downTo 0).map { offset ->
            val a = shiftAnchor(grain, anchor, -offset.toLong())
            val range = currentPeriod(grain, a, fyStartMonth)
            val txs = inCat(allTxs.filter { range.contains(it.date) })
            PeriodBar(
                label = shortLabel(grain, range),
                income = BigDecimal.ZERO,
                spending = FinanceMath.spending(txs),
            )
        }
        val merchants = topMerchants(periodTxs, limit = 10)
        val transactions = periodTxs
            .sortedWith(compareByDescending<TransactionEntity> { it.date }.thenByDescending { it.createdAt })
            .map {
                CategoryTxRow(
                    id = it.id,
                    merchant = it.cleanMerchant,
                    date = it.date,
                    amount = it.amount,
                )
            }
        return CategoryDetailState(
            categoryId = categoryId,
            name = name,
            colourToken = cat?.colourToken ?: "uncategorised",
            total = total,
            changeVsLast = total.subtract(prevTotal),
            periodBars = bars,
            merchants = merchants,
            transactions = transactions,
        )
    }

    fun recap(
        month: YearMonth,
        allTxs: List<TransactionEntity>,
        categories: List<CategoryEntity>,
        overallBudget: BudgetEntity?,
    ): Triple<RecapPage1, RecapPage2, RecapPage3> {
        val range = DateRange(month.atDay(1), month.atEndOfMonth(), month.format(longMonthFmt))
        val prevMonth = month.minusMonths(1)
        val prevRange = DateRange(prevMonth.atDay(1), prevMonth.atEndOfMonth(), prevMonth.format(longMonthFmt))
        val txs = allTxs.filter { range.contains(it.date) }
        val prevTxs = allTxs.filter { prevRange.contains(it.date) }
        val spent = FinanceMath.spending(txs)
        val prevSpent = FinanceMath.spending(prevTxs)
        val page1 = RecapPage1(
            monthLabel = range.label,
            totalSpent = spent,
            changeVsPrevious = spent.subtract(prevSpent),
        )
        val (_, where) = whereItWent(txs, categories)
        val top3 = where.take(3)
        val maxAmt = top3.maxOfOrNull { it.amount }?.takeIf { it.signum() > 0 } ?: BigDecimal.ONE
        val page2 = RecapPage2(
            categories = top3.map {
                RecapCategoryBar(
                    name = it.name,
                    amount = it.amount,
                    colourToken = it.colourToken,
                    fraction = it.amount.divide(maxAmt, 4, RoundingMode.HALF_UP).toFloat().coerceIn(0.05f, 1f),
                )
            },
        )
        val byDay = txs.filter(FinanceMath::isSpending).groupBy { it.date }
        val biggest = byDay.maxByOrNull { FinanceMath.spending(it.value) }
        val merchants = topMerchants(txs, 1)
        val budgetAmt = overallBudget?.amount
        val saved = budgetAmt?.subtract(spent)
        val page3 = RecapPage3(
            biggestDayLabel = biggest?.key?.format(dayFmt) ?: "—",
            biggestDayAmount = biggest?.let { FinanceMath.spending(it.value) } ?: BigDecimal.ZERO,
            topMerchant = merchants.firstOrNull()?.merchant ?: "—",
            topMerchantCount = merchants.firstOrNull()?.count ?: 0,
            savedVsBudget = saved,
        )
        return Triple(page1, page2, page3)
    }

    private fun DateRange.contains(date: LocalDate): Boolean =
        !date.isBefore(start) && !date.isAfter(endInclusive)

    private fun shortLabel(grain: InsightsGrain, range: DateRange): String = when (grain) {
        InsightsGrain.Month -> range.start.month.getDisplayName(TextStyle.SHORT, Locale.ENGLISH)
        InsightsGrain.Quarter -> range.label.substringBefore(' ')
        InsightsGrain.Year -> range.start.year.toString().takeLast(2)
        InsightsGrain.Fy -> range.label.removePrefix("FY ")
    }
}
