package com.veya.app.data.math

import com.veya.app.data.db.entity.TransactionEntity
import com.veya.app.data.db.entity.TxDirection
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDate
import java.time.temporal.ChronoUnit

data class BudgetPeriod(
    val start: LocalDate,
    /** Inclusive end (day before next payday). */
    val endInclusive: LocalDate,
) {
    fun contains(date: LocalDate): Boolean =
        !date.isBefore(start) && !date.isAfter(endInclusive)

    /** Days left including [today], never below 1 when today is in the period. */
    fun daysLeftIncluding(today: LocalDate): Long {
        if (today.isAfter(endInclusive)) return 0
        if (today.isBefore(start)) return ChronoUnit.DAYS.between(start, endInclusive) + 1
        return ChronoUnit.DAYS.between(today, endInclusive) + 1
    }
}

/**
 * Shared money rules for every screen (brief §5).
 * Amounts are [BigDecimal] only — never Double/Float.
 */
object FinanceMath {

    fun isSpending(tx: TransactionEntity): Boolean =
        tx.direction == TxDirection.Debit && !tx.isTransfer && !tx.isExcludedFromStats

    fun isIncome(tx: TransactionEntity): Boolean =
        tx.direction == TxDirection.Credit && !tx.isTransfer && !tx.isExcludedFromStats

    fun spending(transactions: Iterable<TransactionEntity>): BigDecimal =
        transactions.filter(::isSpending).fold(BigDecimal.ZERO) { acc, tx -> acc + tx.amount }

    fun income(transactions: Iterable<TransactionEntity>): BigDecimal =
        transactions.filter(::isIncome).fold(BigDecimal.ZERO) { acc, tx -> acc + tx.amount }

    /**
     * Budget period = last payday → day before next payday.
     * If payday is the 1st, it is the calendar month of [today].
     */
    fun budgetPeriod(today: LocalDate, payday: Int): BudgetPeriod {
        require(payday in 1..28) { "payday must be 1–28" }
        if (payday == 1) {
            val start = today.withDayOfMonth(1)
            val end = start.plusMonths(1).minusDays(1)
            return BudgetPeriod(start, end)
        }

        val start = if (today.dayOfMonth >= payday) {
            today.withDayOfMonth(payday)
        } else {
            today.minusMonths(1).withDayOfMonth(payday)
        }
        val nextPayday = start.plusMonths(1).withDayOfMonth(payday)
        val end = nextPayday.minusDays(1)
        return BudgetPeriod(start, end)
    }

    /**
     * (budget − spent this period) ÷ days left including today; never below 0.
     */
    fun safeToSpendToday(
        budget: BigDecimal,
        spentThisPeriod: BigDecimal,
        period: BudgetPeriod,
        today: LocalDate,
    ): BigDecimal {
        val remaining = budget.subtract(spentThisPeriod)
        if (remaining.signum() <= 0) return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP)
        val days = period.daysLeftIncluding(today)
        if (days <= 0L) return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP)
        return remaining.divide(BigDecimal.valueOf(days), 2, RoundingMode.HALF_UP)
    }
}
