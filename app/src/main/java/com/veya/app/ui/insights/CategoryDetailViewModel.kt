package com.veya.app.ui.insights

import androidx.lifecycle.SavedStateHandle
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
import javax.inject.Inject

@HiltViewModel
class CategoryDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    settingsRepository: SettingsRepository,
    transactionDao: TransactionDao,
    categoryDao: CategoryDao,
) : ViewModel() {

    private val categoryId: String = checkNotNull(savedStateHandle["categoryId"])
    private val grain = MutableStateFlow(InsightsGrain.Month)
    private val anchor = MutableStateFlow(StatementDateParser.todayInIndia())

    val state = combine(
        grain,
        anchor,
        settingsRepository.settings,
        transactionDao.observeAll(),
        categoryDao.observeAll(),
    ) { g, a, settings, txs, categories ->
        InsightsAggregator.categoryDetail(
            categoryId = categoryId,
            categories = categories,
            allTxs = txs,
            grain = g,
            anchor = a,
            fyStartMonth = settings.financialYearStartMonth,
        )
    }
        .flowOn(Dispatchers.Default)
        .stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        CategoryDetailState(
            categoryId = categoryId,
            name = "",
            colourToken = "uncategorised",
            total = java.math.BigDecimal.ZERO,
            changeVsLast = java.math.BigDecimal.ZERO,
            periodBars = emptyList(),
            merchants = emptyList(),
            transactions = emptyList(),
        ),
    )
}
