package com.veya.app.ui.insights

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.veya.app.data.dates.StatementDateParser
import com.veya.app.data.db.dao.CategoryDao
import com.veya.app.data.db.dao.TransactionDao
import com.veya.app.data.settings.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import javax.inject.Inject

@HiltViewModel
class InsightsViewModel @Inject constructor(
    settingsRepository: SettingsRepository,
    transactionDao: TransactionDao,
    categoryDao: CategoryDao,
) : ViewModel() {

    private val grain = MutableStateFlow(InsightsGrain.Month)
    private val anchor = MutableStateFlow(StatementDateParser.todayInIndia())

    val state = combine(
        grain,
        anchor,
        settingsRepository.settings,
        transactionDao.observeAll(),
        categoryDao.observeAll(),
    ) { g, a, settings, txs, categories ->
        val fy = settings.financialYearStartMonth
        val period = InsightsAggregator.currentPeriod(g, a, fy)
        val periodTxs = txs.filter { !it.date.isBefore(period.start) && !it.date.isAfter(period.endInclusive) }
        val (whereTotal, whereRows) = InsightsAggregator.whereItWent(periodTxs, categories)
        InsightsUiState(
            grain = g,
            anchor = a,
            period = period,
            periodLabel = period.label,
            hasData = txs.isNotEmpty(),
            moneyInOut = InsightsAggregator.moneyInOutSeries(g, a, txs, fy),
            whereTotal = whereTotal,
            whereRows = whereRows,
            topMerchants = InsightsAggregator.topMerchants(periodTxs),
            weekdaySpend = InsightsAggregator.weekdaySpend(periodTxs),
        )
    }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), InsightsUiState())

    fun selectGrain(index: Int) {
        val next = InsightsGrain.entries.getOrElse(index) { InsightsGrain.Month }
        grain.value = next
    }

    fun shiftPeriod(delta: Long) {
        anchor.update { InsightsAggregator.shiftAnchor(grain.value, it, delta) }
    }
}
