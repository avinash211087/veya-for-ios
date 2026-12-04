package com.veya.app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.veya.app.data.dates.StatementDateParser
import com.veya.app.data.db.dao.AccountDao
import com.veya.app.data.db.dao.BillDao
import com.veya.app.data.db.dao.BudgetDao
import com.veya.app.data.db.dao.CategoryDao
import com.veya.app.data.db.dao.TransactionDao
import com.veya.app.data.math.FinanceMath
import com.veya.app.data.settings.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    transactionDao: TransactionDao,
    accountDao: AccountDao,
    categoryDao: CategoryDao,
    budgetDao: BudgetDao,
    billDao: BillDao,
) : ViewModel() {

    private val dateFormatter = DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.ENGLISH)

    private val billsAndBudgets = combine(
        billDao.observeAll(),
        budgetDao.observeAll(),
        ::Pair,
    )

    /**
     * Aggregates on [Dispatchers.Default] so Home stays under ~300 ms after unlock
     * even with ~10,000 stored rows (never compute in composition).
     */
    val state = combine(
        settingsRepository.settings,
        transactionDao.observeAll(),
        accountDao.observeAll(),
        categoryDao.observeAll(),
        billsAndBudgets,
    ) { settings, transactions, accounts, categories, billsBudgets ->
        val (bills, budgets) = billsBudgets
        val today = StatementDateParser.todayInIndia()
        val name = settings.name.ifBlank { "there" }
        val period = FinanceMath.budgetPeriod(today, settings.payday)
        val periodTxs = transactions.filter { period.contains(it.date) }
        val overallBudget = budgets.firstOrNull { it.categoryId == null }

        HomeUiState(
            name = settings.name,
            dateLabel = today.format(dateFormatter),
            greeting = "${greetingFor(LocalTime.now(StatementDateParser.indiaZone))}, $name",
            hideAmounts = settings.hideAmounts,
            hasTransactions = transactions.isNotEmpty(),
            hero = if (transactions.isNotEmpty()) {
                HomeAggregator.hero(today, settings.payday, overallBudget, periodTxs, accounts)
            } else {
                null
            },
            week = if (transactions.isNotEmpty()) {
                HomeAggregator.weekSection(today, transactions)
            } else {
                null
            },
            subscriptions = HomeAggregator.subscriptions(today, bills),
            whereItWent = if (transactions.isNotEmpty()) {
                HomeAggregator.whereItWent(periodTxs, categories)
            } else {
                null
            },
            recent = HomeAggregator.recent(transactions, categories),
        )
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

    private fun greetingFor(time: LocalTime): String = when (time.hour) {
        in 5..11 -> "Morning"
        in 12..16 -> "Afternoon"
        else -> "Evening"
    }
}
