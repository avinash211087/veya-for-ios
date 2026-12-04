package com.veya.app.data.sample

import com.veya.app.data.math.FinanceMath
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal
import java.time.YearMonth

class SampleDataTest {

    @Test
    fun sampleMonthMatchesBriefTotals() {
        val txs = SampleData.transactions(anchorMonth = YearMonth.of(2026, 11))
        assertTrue(txs.all { it.isSample })
        assertEquals(SampleData.ACCOUNT_ID, SampleData.account().id)

        val november = txs.filter { it.date.year == 2026 && it.date.monthValue == 11 }
        // Spending excludes the ₹5,000 transfer
        val spent = FinanceMath.spending(november)
        val income = FinanceMath.income(november)
        assertEquals(BigDecimal("5036.00"), spent) // 349+612+168+649+119+1299+1840
        assertEquals(BigDecimal("45000.00"), income)
    }

    @Test
    fun includesPreviousMonthForComparisons() {
        val txs = SampleData.transactions(anchorMonth = YearMonth.of(2026, 11))
        assertTrue(txs.any { it.date.monthValue == 10 })
        assertTrue(txs.any { it.date.monthValue == 11 })
    }
}
