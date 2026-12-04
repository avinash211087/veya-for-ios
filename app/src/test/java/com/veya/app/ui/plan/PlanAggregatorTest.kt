package com.veya.app.ui.plan

import com.veya.app.data.db.entity.BillCadence
import com.veya.app.data.db.entity.BudgetEntity
import com.veya.app.data.db.entity.SplitEntity
import com.veya.app.data.db.entity.SplitPerson
import com.veya.app.data.db.entity.TransactionEntity
import com.veya.app.data.db.entity.TxDirection
import com.veya.app.data.db.entity.TxSource
import com.veya.app.data.sample.SampleData
import com.veya.app.data.seed.DefaultCategories
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth

class PlanAggregatorTest {

    private val cats = DefaultCategories.all
    private val month = YearMonth.of(2026, 11)
    private val txs = SampleData.transactions(anchorMonth = month)
    private val today = LocalDate.of(2026, 11, 15)

    @Test
    fun overallBudgetUsesPeriodSpending() {
        val cards = PlanAggregator.budgetCards(
            today = today,
            payday = 1,
            budgets = listOf(SampleData.overallBudget()),
            periodTxs = txs.filter { it.date.monthValue == 11 && it.date.year == 2026 },
            categories = cats,
        )
        assertEquals(1, cards.size)
        assertEquals(BigDecimal("5036.00"), cards.first().spent)
        assertEquals(BigDecimal("24964.00"), cards.first().remaining)
        assertEquals("November", cards.first().periodLabel)
    }

    @Test
    fun categoryBudgetSpendsOnlyThatCategory() {
        val foodBudget = BudgetEntity(
            id = "b-food",
            categoryId = "food_dining",
            amount = BigDecimal("2000.00"),
            createdAt = Instant.EPOCH,
        )
        val periodTxs = txs.filter { it.date.monthValue == 11 && it.date.year == 2026 }
        val cards = PlanAggregator.budgetCards(
            today = today,
            payday = 1,
            budgets = listOf(SampleData.overallBudget(), foodBudget),
            periodTxs = periodTxs,
            categories = cats,
        )
        val food = cards.first { it.categoryId == "food_dining" }
        assertEquals(BigDecimal("349.00"), food.spent)
        assertEquals(BigDecimal("1651.00"), food.remaining)
    }

    @Test
    fun billsSortedByDueDate() {
        val bills = SampleData.bills()
        val rows = PlanAggregator.billRows(today, bills)
        assertEquals(2, rows.size)
        assertTrue(rows[0].dueDate <= rows[1].dueDate)
        assertTrue(rows.any { it.name == "Netflix" && it.autopay })
    }

    @Test
    fun subscriptionSuggestionsNeedTwoMonthsSameAmount() {
        val existing = SampleData.bills()
        // Netflix already a bill — excluded. Add a recurring merchant across months.
        val extra = listOf(
            tx("m1", LocalDate.of(2026, 10, 5), "199.00", "JioFiber"),
            tx("m2", LocalDate.of(2026, 11, 5), "199.00", "JioFiber"),
        )
        val suggestions = PlanAggregator.subscriptionSuggestions(txs + extra, existing)
        assertTrue(suggestions.any { it.merchant == "JioFiber" })
        assertEquals(BigDecimal("199.00"), suggestions.first { it.merchant == "JioFiber" }.amount)
        assertTrue(suggestions.none { it.merchant.equals("Netflix", ignoreCase = true) })
    }

    @Test
    fun goalMonthlyNeededFromDeadline() {
        val goals = listOf(SampleData.goal())
        val cards = PlanAggregator.goalCards(today, goals)
        assertEquals(1, cards.size)
        assertEquals(0.25f, cards.first().progress, 0.001f)
        // remaining 75000 over months Nov26→Mar27 = 4 months → 18750
        assertEquals(BigDecimal("18750.00"), cards.first().monthlyNeeded)
    }

    @Test
    fun youAreOwedSumsUnsettledOthers() {
        val splits = listOf(SampleData.split())
        assertEquals(BigDecimal("600.00"), PlanAggregator.youAreOwed(splits))
        val settled = SplitEntity(
            id = "s2",
            title = "Taxi",
            total = BigDecimal("400.00"),
            date = today,
            people = listOf(
                SplitPerson("You", BigDecimal("200.00"), settled = false),
                SplitPerson("Ravi", BigDecimal("200.00"), settled = true),
            ),
        )
        assertEquals(BigDecimal("600.00"), PlanAggregator.youAreOwed(splits + settled))
    }

    @Test
    fun markPaidAdvancesMonthlyDue() {
        val due = PlanAggregator.nextDueDate(
            today = LocalDate.of(2026, 11, 5),
            dueDay = 4,
            cadence = BillCadence.Monthly,
            lastPaidOn = LocalDate.of(2026, 11, 4),
        )
        assertEquals(LocalDate.of(2026, 12, 4), due)
    }

    private fun tx(
        id: String,
        date: LocalDate,
        amount: String,
        merchant: String,
    ) = TransactionEntity(
        id = id,
        accountId = SampleData.ACCOUNT_ID,
        date = date,
        amount = BigDecimal(amount),
        direction = TxDirection.Debit,
        rawNarration = merchant,
        cleanMerchant = merchant,
        categoryId = "bills_utilities",
        source = TxSource.Manual,
        dedupeHash = id,
        createdAt = Instant.EPOCH,
        updatedAt = Instant.EPOCH,
    )
}
