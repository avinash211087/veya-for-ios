package com.veya.app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.veya.app.data.dates.StatementDateParser
import com.veya.app.data.db.dao.AccountDao
import com.veya.app.data.db.dao.BillDao
import com.veya.app.data.db.dao.BudgetDao
import com.veya.app.data.db.dao.CategoryDao
import com.veya.app.data.db.dao.TransactionDao
import com.veya.app.data.db.entity.AccountEntity
import com.veya.app.data.db.entity.BillEntity
import com.veya.app.data.db.entity.BudgetEntity
import com.veya.app.data.db.entity.CategoryEntity
import com.veya.app.data.db.entity.TransactionEntity
import com.veya.app.data.math.FinanceMath
import com.veya.app.data.settings.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val transactionDao: TransactionDao,
    accountDao: AccountDao,
    categoryDao: CategoryDao,
    budgetDao: BudgetDao,
    billDao: BillDao,
) : ViewModel() {

    private val dateFormatter = DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.ENGLISH)

    private val accountsCategories = combine(
        accountDao.observeAll(),
        categoryDao.observeAll(),
        ::Pair,
    )

    private val billsBudgets = combine(
        billDao.observeAll(),
        budgetDao.observeAll(),
        ::Pair,
    )

    /**
     * Home never observes the full lifetime table. Room returns only the budget-
     * period ∪ rolling-2-week window (plus a LIMIT 5 recent query). Amounts are
     * BigDecimal-as-text so SQL SUM is unsafe; date filters + Default dispatcher
     * keep unlock→Home under the 300 ms budget with ~10k stored rows.
     */
    val state = settingsRepository.settings.flatMapLatest { settings ->
        val today = StatementDateParser.todayInIndia()
        val period = FinanceMath.budgetPeriod(today, settings.payday)
        val weekLookbackStart = today.minusDays(13)
        val windowStart = minOf(period.start, weekLookbackStart)
        val windowEnd = maxOf(period.endInclusive, today)

        val txs = combine(
            transactionDao.observeBetween(windowStart, windowEnd),
            transactionDao.observeRecent(5),
            transactionDao.observeHasAny(),
        ) { windowTxs, recentTxs, hasAny ->
            Triple(windowTxs, recentTxs, hasAny)
        }

        combine(txs, accountsCategories, billsBudgets) { txBundle, ac, bb ->
            val (windowTxs, recentTxs, hasAny) = txBundle
            val (accounts, categories) = ac
            val (bills, budgets) = bb
            buildState(
                settingsName = settings.name,
                hideAmounts = settings.hideAmounts,
                payday = settings.payday,
                today = today,
                period = period,
                windowTxs = windowTxs,
                recentTxs = recentTxs,
                hasAny = hasAny,
                accounts = accounts,
                categories = categories,
                bills = bills,
                budgets = budgets,
            )
        }
    }
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = HomeUiState(),
        )

    fun toggleHideAmounts() {
        viewModelScope.launch {
            settingsRepository.update { it.copy(hideAmounts = !it.hideAmounts) }
        }
    }

    private fun buildState(
        settingsName: String,
        hideAmounts: Boolean,
        payday: Int,
        today: java.time.LocalDate,
        period: com.veya.app.data.math.BudgetPeriod,
        windowTxs: List<TransactionEntity>,
        recentTxs: List<TransactionEntity>,
        hasAny: Boolean,
        accounts: List<AccountEntity>,
        categories: List<CategoryEntity>,
        bills: List<BillEntity>,
        budgets: List<BudgetEntity>,
    ): HomeUiState {
        val name = settingsName.ifBlank { "there" }
        val periodTxs = windowTxs.filter { period.contains(it.date) }
        val overallBudget = budgets.firstOrNull { it.categoryId == null }
        return HomeUiState(
            name = settingsName,
            dateLabel = today.format(dateFormatter),
            greeting = "${greetingFor(LocalTime.now(StatementDateParser.indiaZone))}, $name",
            hideAmounts = hideAmounts,
            hasTransactions = hasAny,
            hero = if (hasAny) {
                HomeAggregator.hero(today, payday, overallBudget, periodTxs, accounts)
            } else {
                null
            },
            week = if (hasAny) {
                HomeAggregator.weekSection(today, windowTxs)
            } else {
                null
            },
            subscriptions = HomeAggregator.subscriptions(today, bills),
            whereItWent = if (hasAny) {
                HomeAggregator.whereItWent(periodTxs, categories)
            } else {
                null
            },
            recent = HomeAggregator.recent(recentTxs, categories),
        )
    }

    private fun greetingFor(time: LocalTime): String = when (time.hour) {
        in 5..11 -> "Morning"
        in 12..16 -> "Afternoon"
        else -> "Evening"
    }
}
