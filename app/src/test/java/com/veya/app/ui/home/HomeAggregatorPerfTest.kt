package com.veya.app.ui.home

import com.veya.app.data.db.entity.CategoryEntity
import com.veya.app.data.db.entity.CategoryKind
import com.veya.app.data.db.entity.TransactionEntity
import com.veya.app.data.db.entity.TxDirection
import com.veya.app.data.db.entity.TxSource
import com.veya.app.data.sample.SampleData
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import kotlin.system.measureTimeMillis

/**
 * Home aggregates ~10k rows off the UI thread (ViewModel uses Default dispatcher).
 * This unit test bounds pure aggregation time well under the 300 ms Home budget.
 */
class HomeAggregatorPerfTest {

    @Test
    fun aggregatesTenThousandRowsUnderBudget() {
        val today = LocalDate.of(2026, 11, 15)
        val categories = listOf(
            CategoryEntity("food_dining", "Food & Dining", CategoryKind.Expense, "foodDining", "x", true, 0),
            CategoryEntity("income", "Income", CategoryKind.Income, "income", "x", true, 1),
            CategoryEntity("transfers", "Transfers", CategoryKind.Transfer, "transfers", "x", true, 2),
        )
        val accounts = listOf(SampleData.account())
        val budget = SampleData.overallBudget()
        val txs = buildList {
            addAll(SampleData.transactions(anchorMonth = YearMonth.of(2026, 11)))
            for (i in 0 until 10_000) {
                add(
                    TransactionEntity(
                        id = "perf-$i",
                        accountId = accounts.first().id,
                        date = today.minusDays((i % 120).toLong()),
                        amount = BigDecimal((i % 500) + 1).setScale(2),
                        direction = if (i % 17 == 0) TxDirection.Credit else TxDirection.Debit,
                        rawNarration = "N$i",
                        cleanMerchant = "M${i % 40}",
                        categoryId = categories[i % categories.size].id,
                        source = TxSource.Manual,
                        isTransfer = i % 23 == 0,
                        dedupeHash = "perf-$i",
                        createdAt = Instant.EPOCH,
                        updatedAt = Instant.EPOCH,
                    ),
                )
            }
        }

        // Warm-up
        HomeAggregator.hero(today, 1, budget, txs, accounts)
        HomeAggregator.weekSection(today, txs)
        HomeAggregator.whereItWent(txs, categories)
        HomeAggregator.recent(txs, categories)

        val elapsed = measureTimeMillis {
            repeat(3) {
                val periodTxs = txs.filter {
                    it.date.monthValue == today.monthValue && it.date.year == today.year
                }
                HomeAggregator.hero(today, 1, budget, periodTxs, accounts)
                HomeAggregator.weekSection(today, txs)
                HomeAggregator.whereItWent(periodTxs, categories)
                HomeAggregator.recent(txs, categories)
            }
        }
        val perPass = elapsed / 3.0
        assertTrue(
            "Home aggregate for ~10k rows took ${perPass}ms (budget 300ms)",
            perPass < 300.0,
        )
    }
}
