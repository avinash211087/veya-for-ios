package com.veya.app.data.math

import com.veya.app.data.db.entity.TransactionEntity
import com.veya.app.data.db.entity.TxDirection
import com.veya.app.data.db.entity.TxSource
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate

class FinanceMathTest {

    @Test
    fun spendingExcludesTransfersAndExcluded() {
        val txs = listOf(
            tx("1", "100.00", TxDirection.Debit),
            tx("2", "50.00", TxDirection.Debit, isTransfer = true),
            tx("3", "25.00", TxDirection.Debit, excluded = true),
            tx("4", "10.00", TxDirection.Credit),
        )
        assertEquals(BigDecimal("100.00"), FinanceMath.spending(txs))
        assertTrue(FinanceMath.isSpending(txs[0]))
        assertFalse(FinanceMath.isSpending(txs[1]))
        assertFalse(FinanceMath.isSpending(txs[2]))
        assertFalse(FinanceMath.isSpending(txs[3]))
    }

    @Test
    fun incomeExcludesTransfersAndExcluded() {
        val txs = listOf(
            tx("1", "45000.00", TxDirection.Credit),
            tx("2", "5000.00", TxDirection.Credit, isTransfer = true),
            tx("3", "100.00", TxDirection.Credit, excluded = true),
            tx("4", "200.00", TxDirection.Debit),
        )
        assertEquals(BigDecimal("45000.00"), FinanceMath.income(txs))
    }

    @Test
    fun budgetPeriodForPaydayFirstIsCalendarMonth() {
        val period = FinanceMath.budgetPeriod(LocalDate.of(2026, 11, 15), payday = 1)
        assertEquals(LocalDate.of(2026, 11, 1), period.start)
        assertEquals(LocalDate.of(2026, 11, 30), period.endInclusive)
    }

    @Test
    fun budgetPeriodAroundMidMonthPayday() {
        // Payday 12: on 15 Nov → 12 Nov … 11 Dec
        val mid = FinanceMath.budgetPeriod(LocalDate.of(2026, 11, 15), payday = 12)
        assertEquals(LocalDate.of(2026, 11, 12), mid.start)
        assertEquals(LocalDate.of(2026, 12, 11), mid.endInclusive)

        // Before payday this month → previous payday
        val early = FinanceMath.budgetPeriod(LocalDate.of(2026, 11, 5), payday = 12)
        assertEquals(LocalDate.of(2026, 10, 12), early.start)
        assertEquals(LocalDate.of(2026, 11, 11), early.endInclusive)
    }

    @Test
    fun safeToSpendNeverNegative() {
        val period = FinanceMath.budgetPeriod(LocalDate.of(2026, 11, 1), payday = 1)
        val overspent = FinanceMath.safeToSpendToday(
            budget = BigDecimal("30000"),
            spentThisPeriod = BigDecimal("35000"),
            period = period,
            today = LocalDate.of(2026, 11, 1),
        )
        assertEquals(BigDecimal("0.00"), overspent)

        val ok = FinanceMath.safeToSpendToday(
            budget = BigDecimal("30000"),
            spentThisPeriod = BigDecimal("0"),
            period = period,
            today = LocalDate.of(2026, 11, 1),
        )
        // 30 days in Nov 2026 → 30000/30 = 1000
        assertEquals(BigDecimal("1000.00"), ok)
    }

    private fun tx(
        id: String,
        amount: String,
        direction: TxDirection,
        isTransfer: Boolean = false,
        excluded: Boolean = false,
    ) = TransactionEntity(
        id = id,
        accountId = "a",
        date = LocalDate.of(2026, 11, 1),
        amount = BigDecimal(amount),
        direction = direction,
        rawNarration = "x",
        cleanMerchant = "x",
        source = TxSource.Manual,
        isTransfer = isTransfer,
        isExcludedFromStats = excluded,
        dedupeHash = id,
        createdAt = Instant.EPOCH,
        updatedAt = Instant.EPOCH,
    )
}
