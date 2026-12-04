package com.veya.app.data.gemini

import com.veya.app.data.sample.SampleData
import com.veya.app.data.seed.DefaultCategories
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal
import java.time.LocalDate
import java.time.YearMonth

class QueryPlanExecutorTest {

    private val cats = DefaultCategories.all
    private val txs = SampleData.transactions(anchorMonth = YearMonth.of(2026, 11))
    private val accounts = listOf(SampleData.account())
    private val today = LocalDate.of(2026, 11, 15)

    @Test
    fun sumFoodThisMonth() {
        val plan = QueryPlan(
            metric = "sum",
            filters = QueryPlanFilters(
                dateFrom = "2026-11-01",
                dateTo = "2026-11-30",
                categories = listOf("Food & Dining"),
                direction = "spending",
            ),
        )
        assertEquals(null, QueryPlanValidator.validate(plan))
        val answer = QueryPlanExecutor.execute(plan, txs, cats, accounts, today)
        assertTrue(answer.text.contains("349"))
        assertEquals(1, answer.matches.size)
        assertEquals("Swiggy", answer.matches.first().merchant)
    }

    @Test
    fun topMerchantsLastWeekStyleRange() {
        val plan = QueryPlan(
            metric = "top",
            filters = QueryPlanFilters(
                dateFrom = "2026-11-01",
                dateTo = "2026-11-30",
                direction = "spending",
            ),
            groupBy = "merchant",
            limit = 3,
        )
        val answer = QueryPlanExecutor.execute(plan, txs, cats, accounts, today)
        assertTrue(answer.text.startsWith("Top merchant"))
        assertTrue(answer.text.contains("Electricity"))
    }

    @Test
    fun invalidMetricRejected() {
        val plan = QueryPlan(metric = "explode")
        assertTrue(QueryPlanValidator.validate(plan)!!.contains("couldn't work"))
    }

    @Test
    fun countDebitsInNovember() {
        val plan = QueryPlan(
            metric = "count",
            filters = QueryPlanFilters(
                dateFrom = "2026-11-01",
                dateTo = "2026-11-30",
                direction = "debit",
            ),
        )
        val filtered = QueryPlanExecutor.filter(plan, txs, cats, accounts)
        // Spending debits only (transfer excluded)
        assertEquals(7, filtered.size)
        val answer = QueryPlanExecutor.execute(plan, txs, cats, accounts, today)
        assertTrue(answer.text.contains("7"))
    }
}
