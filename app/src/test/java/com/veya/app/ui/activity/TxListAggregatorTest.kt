package com.veya.app.ui.activity

import com.veya.app.data.db.entity.AccountEntity
import com.veya.app.data.db.entity.AccountType
import com.veya.app.data.db.entity.TxDirection
import com.veya.app.data.sample.SampleData
import com.veya.app.data.seed.DefaultCategories
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth

class TxListAggregatorTest {

    private val categories = DefaultCategories.all.associateBy { it.id }
    private val account = AccountEntity(
        id = SampleData.ACCOUNT_ID,
        name = "HDFC Savings",
        bank = "HDFC",
        type = AccountType.Savings,
        last4 = "4821",
        createdAt = Instant.parse("2026-11-01T00:00:00Z"),
        isSample = true,
    )
    private val accounts = mapOf(account.id to account)
    private val txs = SampleData.transactions(anchorMonth = YearMonth.of(2026, 11))

    @Test
    fun filterByTypeSpentExcludesCredits() {
        val filtered = TxListAggregator.filter(txs, ActivityFilters(type = ActivityTypeFilter.Spent))
        assertTrue(filtered.all { it.direction == TxDirection.Debit })
        assertFalse(filtered.any { it.cleanMerchant.contains("Salary", ignoreCase = true) })
    }

    @Test
    fun dayNetUsesCreditsMinusDebits() {
        val day = txs.filter { it.date == LocalDate.of(2026, 11, 4) }
        // Netflix 649 + Spotify 119 = 768 debit
        assertEquals(BigDecimal("-768.00"), TxListAggregator.dayNet(day).setScale(2))
    }

    @Test
    fun groupByDayOrdersNewestFirst() {
        val groups = TxListAggregator.groupByDay(txs, categories, accounts)
        assertTrue(groups.isNotEmpty())
        assertTrue(groups.zipWithNext().all { (a, b) -> !a.date.isBefore(b.date) })
    }

    @Test
    fun searchFindsMerchant() {
        val groups = TxListAggregator.search(txs, categories, accounts, "Swiggy")
        val merchants = groups.flatMap { it.rows }.map { it.merchant }
        assertEquals(listOf("Swiggy"), merchants.filter { it == "Swiggy" }.distinct())
        assertTrue(merchants.contains("Swiggy"))
    }

    @Test
    fun searchAmountGreaterThan() {
        val groups = TxListAggregator.search(txs, categories, accounts, "> 1000")
        val amounts = groups.flatMap { it.rows }.map { it.amount }
        assertTrue(amounts.isNotEmpty())
        assertTrue(amounts.all { it > BigDecimal("1000") })
    }

    @Test
    fun searchPlainAmountMatchesStoredValue() {
        val groups = TxListAggregator.search(txs, categories, accounts, "349")
        assertTrue(groups.flatMap { it.rows }.any { it.amount.compareTo(BigDecimal("349.00")) == 0 })
    }

    @Test
    fun emptySearchQueryReturnsNoGroups() {
        assertTrue(TxListAggregator.search(txs, categories, accounts, "   ").isEmpty())
    }

    @Test
    fun filterAmountAndDateRange() {
        val filtered = TxListAggregator.filter(
            txs,
            ActivityFilters(
                dateFrom = LocalDate.of(2026, 11, 1),
                dateTo = LocalDate.of(2026, 11, 5),
                amountMin = BigDecimal("300"),
                amountMax = BigDecimal("700"),
            ),
        )
        assertTrue(filtered.all { it.date in LocalDate.of(2026, 11, 1)..LocalDate.of(2026, 11, 5) })
        assertTrue(filtered.all { it.amount in BigDecimal("300")..BigDecimal("700") })
    }
}
