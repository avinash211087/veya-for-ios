package com.veya.app.data.sample

import com.veya.app.data.db.VeyaDatabase
import com.veya.app.data.db.entity.AccountEntity
import com.veya.app.data.db.entity.AccountType
import com.veya.app.data.db.entity.BillCadence
import com.veya.app.data.db.entity.BillEntity
import com.veya.app.data.db.entity.BudgetEntity
import com.veya.app.data.db.entity.GoalEntity
import com.veya.app.data.db.entity.SplitEntity
import com.veya.app.data.db.entity.SplitPerson
import com.veya.app.data.db.entity.TransactionEntity
import com.veya.app.data.db.entity.TxDirection
import com.veya.app.data.db.entity.TxSource
import com.veya.app.data.seed.CategorySeeder
import com.veya.app.data.seed.DefaultCategories
import com.veya.app.data.settings.SettingsRepository
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Loads / removes the §12 sample month. Rows are tagged [isSample] so Settings
 * can delete only these without touching real imports.
 */
@Singleton
class SampleDataLoader @Inject constructor(
    private val database: VeyaDatabase,
    private val settingsRepository: SettingsRepository,
    private val categorySeeder: CategorySeeder,
) {
    suspend fun load(anchorMonth: YearMonth = YearMonth.now()) {
        categorySeeder.seedIfEmpty()
        remove()

        val now = Instant.now()
        val account = SampleData.account(now)
        val budget = SampleData.overallBudget(now)
        val transactions = SampleData.transactions(account.id, anchorMonth, now)
        val bills = SampleData.bills()
        val goal = SampleData.goal()
        val split = SampleData.split()

        database.accountDao().upsert(account)
        database.budgetDao().upsert(budget)
        database.transactionDao().upsertAll(transactions)
        bills.forEach { database.billDao().upsert(it) }
        database.goalDao().upsert(goal)
        database.splitDao().upsert(split)

        settingsRepository.update {
            it.copy(
                payday = 1,
                sampleDataLoaded = true,
            )
        }
    }

    suspend fun remove() {
        database.transactionDao().deleteSample()
        database.budgetDao().deleteSample()
        database.billDao().deleteSample()
        database.goalDao().deleteSample()
        database.splitDao().deleteSample()
        database.accountDao().deleteSample()
        settingsRepository.update { it.copy(sampleDataLoaded = false) }
    }
}

object SampleData {
    const val ACCOUNT_ID = "sample-account-hdfc"
    const val BUDGET_ID = "sample-budget-overall"

    fun account(createdAt: Instant = Instant.parse("2026-01-01T00:00:00Z")) = AccountEntity(
        id = ACCOUNT_ID,
        name = "HDFC Savings",
        bank = "HDFC",
        type = AccountType.Savings,
        last4 = "4821",
        colour = null,
        createdAt = createdAt,
        isSample = true,
    )

    fun overallBudget(
        createdAt: Instant = Instant.parse("2026-01-01T00:00:00Z"),
        amount: BigDecimal = BigDecimal("30000.00"),
    ) = BudgetEntity(
        id = BUDGET_ID,
        categoryId = null,
        amount = amount,
        createdAt = createdAt,
        isSample = true,
    )

    fun goal() = GoalEntity(
        id = "sample-goal-emergency",
        name = "Emergency fund",
        target = BigDecimal("100000.00"),
        saved = BigDecimal("25000.00"),
        deadline = LocalDate.of(2027, 3, 31),
        icon = "flag",
        isSample = true,
    )

    fun split() = SplitEntity(
        id = "sample-split-dinner",
        title = "Dinner",
        total = BigDecimal("1200.00"),
        date = LocalDate.of(2026, 11, 10),
        people = listOf(
            SplitPerson(name = "You", share = BigDecimal("600.00"), settled = true),
            SplitPerson(name = "Asha", share = BigDecimal("600.00"), settled = false),
        ),
        isSample = true,
    )

    /** Netflix / Spotify monthly bills from §12 for the Home subscriptions card. */
    fun bills(): List<BillEntity> = listOf(
        BillEntity(
            id = "sample-bill-netflix",
            name = "Netflix",
            amount = BigDecimal("649.00"),
            dueDay = 4,
            cadence = BillCadence.Monthly,
            categoryId = DefaultCategories.idForName("Entertainment"),
            autopay = true,
            isSample = true,
        ),
        BillEntity(
            id = "sample-bill-spotify",
            name = "Spotify",
            amount = BigDecimal("119.00"),
            dueDay = 4,
            cadence = BillCadence.Monthly,
            categoryId = DefaultCategories.idForName("Entertainment"),
            autopay = true,
            isSample = true,
        ),
    )

    /**
     * Current [anchorMonth] rows from §12, plus a lean previous month for comparisons.
     */
    fun transactions(
        accountId: String = ACCOUNT_ID,
        anchorMonth: YearMonth = YearMonth.of(2026, 11),
        now: Instant = Instant.parse("2026-11-15T10:00:00Z"),
    ): List<TransactionEntity> {
        val prev = anchorMonth.minusMonths(1)
        val current = listOf(
            tx(accountId, "sample-swiggy", date(anchorMonth, 2), "349.00", TxDirection.Debit, "Swiggy", "Food & Dining", now),
            tx(accountId, "sample-blinkit", date(anchorMonth, 3), "612.00", TxDirection.Debit, "Blinkit", "Groceries", now),
            tx(accountId, "sample-uber", date(anchorMonth, 5), "168.00", TxDirection.Debit, "Uber", "Transport", now),
            tx(accountId, "sample-netflix", date(anchorMonth, 4), "649.00", TxDirection.Debit, "Netflix", "Entertainment", now),
            tx(accountId, "sample-spotify", date(anchorMonth, 4), "119.00", TxDirection.Debit, "Spotify", "Entertainment", now),
            tx(accountId, "sample-salary", date(anchorMonth, 1), "45000.00", TxDirection.Credit, "Salary Acme", "Income", now),
            tx(
                accountId, "sample-cc-pay", date(anchorMonth, 8), "5000.00", TxDirection.Debit,
                "Credit card payment", "Transfers", now, isTransfer = true,
            ),
            tx(accountId, "sample-amazon", date(anchorMonth, 10), "1299.00", TxDirection.Debit, "Amazon", "Shopping", now),
            tx(accountId, "sample-electricity", date(anchorMonth, 12), "1840.00", TxDirection.Debit, "electricity", "Bills & Utilities", now),
        )
        val previous = listOf(
            tx(accountId, "sample-prev-swiggy", date(prev, 6), "420.00", TxDirection.Debit, "Swiggy", "Food & Dining", now),
            tx(accountId, "sample-prev-uber", date(prev, 9), "210.00", TxDirection.Debit, "Uber", "Transport", now),
            tx(accountId, "sample-prev-salary", date(prev, 1), "45000.00", TxDirection.Credit, "Salary Acme", "Income", now),
            tx(accountId, "sample-prev-amazon", date(prev, 15), "999.00", TxDirection.Debit, "Amazon", "Shopping", now),
        )
        return current + previous
    }

    private fun date(month: YearMonth, day: Int): LocalDate = month.atDay(day.coerceAtMost(month.lengthOfMonth()))

    private fun tx(
        accountId: String,
        id: String,
        date: LocalDate,
        amount: String,
        direction: TxDirection,
        merchant: String,
        categoryName: String,
        now: Instant,
        isTransfer: Boolean = false,
    ) = TransactionEntity(
        id = id,
        accountId = accountId,
        date = date,
        time = null,
        amount = BigDecimal(amount),
        direction = direction,
        rawNarration = merchant,
        cleanMerchant = merchant.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() },
        categoryId = DefaultCategories.idForName(categoryName),
        source = TxSource.Manual,
        note = null,
        isTransfer = isTransfer,
        pairedTransactionId = null,
        isExcludedFromStats = false,
        importBatchId = null,
        statementKey = null,
        reference = null,
        referenceNamespace = null,
        dedupeHash = "sample|$id",
        createdAt = now,
        updatedAt = now,
        isSample = true,
    )
}
