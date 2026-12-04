package com.veya.app.ui.home

import com.veya.app.data.db.entity.CategoryEntity
import com.veya.app.data.db.entity.CategoryKind
import com.veya.app.data.db.entity.TransactionEntity
import com.veya.app.data.db.entity.TxDirection
import com.veya.app.data.db.entity.TxSource
import com.veya.app.data.math.FinanceMath
import com.veya.app.data.sample.SampleData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth

class HomeAggregatorTest {

    @Test
    fun heroUsesStoredBudgetAndSpendingOnly() {
        val today = LocalDate.of(2026, 11, 15)
        val txs = SampleData.transactions(anchorMonth = YearMonth.of(2026, 11))
        val period = FinanceMath.budgetPeriod(today, payday = 1)
        val periodTxs = txs.filter { period.contains(it.date) }
        val hero = HomeAggregator.hero(
            today = today,
            payday = 1,
            budget = SampleData.overallBudget(),
            periodTxs = periodTxs,
            accounts = listOf(SampleData.account()),
        )
        assertEquals(BigDecimal("5036.00"), hero.spent)
        assertEquals(BigDecimal("30000.00"), hero.budget)
        assertEquals("November", hero.periodLabel)
        assertTrue(hero.accountsLine.contains("4821"))
        // (30000 - 5036) / days left from Nov 15 inclusive
        val expectedSafe = FinanceMath.safeToSpendToday(
            hero.budget, hero.spent, period, today,
        )
        assertEquals(expectedSafe, hero.safeToSpend)
    }

    @Test
    fun weekChangeIsDifferenceOfStoredWeeks() {
        val today = LocalDate.of(2026, 11, 12)
        val txs = SampleData.transactions(anchorMonth = YearMonth.of(2026, 11))
        val week = HomeAggregator.weekSection(today, txs)
        assertEquals(7, week.daily.size)
        assertEquals(week.spent, week.daily.fold(BigDecimal.ZERO, BigDecimal::add))
    }

    @Test
    fun subscriptionsFromBillsOnly() {
        val today = LocalDate.of(2026, 11, 1)
        val section = HomeAggregator.subscriptions(today, SampleData.bills())
        assertNotNull(section)
        assertEquals(BigDecimal("768.00"), section!!.monthlyTotal)
        assertTrue(section.brands.contains("Netflix"))
        assertTrue(section.nextDueLabel!!.startsWith("Netflix due"))
    }

    @Test
    fun whereItWentExcludesTransfers() {
        val cats = listOf(
            CategoryEntity("food_dining", "Food & Dining", CategoryKind.Expense, "foodDining", "x", true, 0),
            CategoryEntity("transfers", "Transfers", CategoryKind.Transfer, "transfers", "x", true, 1),
        )
        val txs = listOf(
            tx("1", "100.00", TxDirection.Debit, "food_dining"),
            tx("2", "5000.00", TxDirection.Debit, "transfers", isTransfer = true),
        )
        val section = HomeAggregator.whereItWent(txs, cats)!!
        assertEquals(BigDecimal("100.00"), section.total)
        assertEquals(1, section.rows.size)
        assertFalse(section.rows.any { it.name == "Transfers" })
    }

    @Test
    fun recentTakesFiveNewest() {
        val txs = (1..7).map { i ->
            tx(
                id = "$i",
                amount = "10.00",
                direction = TxDirection.Debit,
                categoryId = null,
                date = LocalDate.of(2026, 11, i),
            )
        }
        val recent = HomeAggregator.recent(txs, emptyList())
        assertEquals(5, recent.size)
        assertEquals("7", recent.first().id)
    }

    @Test
    fun periodLabelForMidMonthPayday() {
        val period = FinanceMath.budgetPeriod(LocalDate.of(2026, 11, 15), payday = 12)
        val label = HomeAggregator.periodLabel(period, payday = 12)
        assertEquals("12 Nov – 11 Dec", label)
    }

    private fun tx(
        id: String,
        amount: String,
        direction: TxDirection,
        categoryId: String?,
        isTransfer: Boolean = false,
        date: LocalDate = LocalDate.of(2026, 11, 1),
    ) = TransactionEntity(
        id = id,
        accountId = "a",
        date = date,
        amount = BigDecimal(amount),
        direction = direction,
        rawNarration = "x",
        cleanMerchant = "x",
        categoryId = categoryId,
        source = TxSource.Manual,
        isTransfer = isTransfer,
        dedupeHash = id,
        createdAt = Instant.EPOCH,
        updatedAt = Instant.EPOCH,
    )
}
