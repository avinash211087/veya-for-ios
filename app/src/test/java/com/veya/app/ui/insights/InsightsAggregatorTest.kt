package com.veya.app.ui.insights

import com.veya.app.data.sample.SampleData
import com.veya.app.data.seed.DefaultCategories
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal
import java.time.LocalDate
import java.time.YearMonth

class InsightsAggregatorTest {

    private val cats = DefaultCategories.all
    private val month = YearMonth.of(2026, 11)
    private val txs = SampleData.transactions(anchorMonth = month)

    @Test
    fun monthPeriodIsCalendarMonth() {
        val range = InsightsAggregator.currentPeriod(
            InsightsGrain.Month,
            LocalDate.of(2026, 11, 15),
        )
        assertEquals(LocalDate.of(2026, 11, 1), range.start)
        assertEquals(LocalDate.of(2026, 11, 30), range.endInclusive)
        assertEquals("Nov 2026", range.label)
    }

    @Test
    fun fyAprilToMarch() {
        val range = InsightsAggregator.currentPeriod(
            InsightsGrain.Fy,
            LocalDate.of(2026, 11, 15),
            fyStartMonth = 4,
        )
        assertEquals(LocalDate.of(2026, 4, 1), range.start)
        assertEquals(LocalDate.of(2027, 3, 31), range.endInclusive)
        assertEquals("FY 2026-27", range.label)
    }

    @Test
    fun whereItWentUsesStoredSpendingOnly() {
        val period = InsightsAggregator.currentPeriod(InsightsGrain.Month, LocalDate.of(2026, 11, 15))
        val periodTxs = txs.filter { !it.date.isBefore(period.start) && !it.date.isAfter(period.endInclusive) }
        val (total, rows) = InsightsAggregator.whereItWent(periodTxs, cats)
        assertEquals(BigDecimal("5036.00"), total)
        assertTrue(rows.none { it.name == "Transfers" })
        assertTrue(rows.none { it.name == "Income" })
        assertEquals("Bills & Utilities", rows.first().name)
        assertEquals(BigDecimal("1840.00"), rows.first().amount)
    }

    @Test
    fun topMerchantsCapAtFive() {
        val period = InsightsAggregator.currentPeriod(InsightsGrain.Month, LocalDate.of(2026, 11, 15))
        val periodTxs = txs.filter { !it.date.isBefore(period.start) && !it.date.isAfter(period.endInclusive) }
        val merchants = InsightsAggregator.topMerchants(periodTxs)
        assertEquals(5, merchants.size)
        assertEquals("Electricity", merchants.first().merchant)
        assertEquals(BigDecimal("1840.00"), merchants.first().amount)
    }

    @Test
    fun weekdaySpendHasSevenBuckets() {
        val period = InsightsAggregator.currentPeriod(InsightsGrain.Month, LocalDate.of(2026, 11, 15))
        val periodTxs = txs.filter { !it.date.isBefore(period.start) && !it.date.isAfter(period.endInclusive) }
        val days = InsightsAggregator.weekdaySpend(periodTxs)
        assertEquals(7, days.size)
        assertEquals(BigDecimal("5036.00"), days.fold(BigDecimal.ZERO, BigDecimal::add))
    }

    @Test
    fun moneyInOutSeriesHasSixBars() {
        val bars = InsightsAggregator.moneyInOutSeries(
            InsightsGrain.Month,
            LocalDate.of(2026, 11, 15),
            txs,
        )
        assertEquals(6, bars.size)
        val nov = bars.last()
        assertEquals(BigDecimal("45000.00"), nov.income)
        assertEquals(BigDecimal("5036.00"), nov.spending)
    }

    @Test
    fun categoryDetailChangeVsPrevious() {
        val detail = InsightsAggregator.categoryDetail(
            categoryId = "shopping",
            categories = cats,
            allTxs = txs,
            grain = InsightsGrain.Month,
            anchor = LocalDate.of(2026, 11, 15),
        )
        assertEquals("Shopping", detail.name)
        assertEquals(BigDecimal("1299.00"), detail.total)
        // prev Amazon 999 → change 300
        assertEquals(BigDecimal("300.00"), detail.changeVsLast)
        assertEquals(6, detail.periodBars.size)
        assertEquals(1, detail.merchants.size)
        assertEquals("Amazon", detail.merchants.first().merchant)
    }

    @Test
    fun recapPagesFromStoredMonth() {
        val (p1, p2, p3) = InsightsAggregator.recap(
            month = month,
            allTxs = txs,
            categories = cats,
            overallBudget = SampleData.overallBudget(),
        )
        assertEquals("November", p1.monthLabel)
        assertEquals(BigDecimal("5036.00"), p1.totalSpent)
        // prev spending 1629
        assertEquals(BigDecimal("3407.00"), p1.changeVsPrevious)
        assertEquals(3, p2.categories.size)
        assertEquals("Bills & Utilities", p2.categories.first().name)
        assertEquals("12 Nov", p3.biggestDayLabel)
        assertEquals(BigDecimal("1840.00"), p3.biggestDayAmount)
        assertEquals("Electricity", p3.topMerchant)
        assertEquals(BigDecimal("24964.00"), p3.savedVsBudget)
    }
}
