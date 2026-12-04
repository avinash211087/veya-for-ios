package com.veya.app.ui.insights

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.veya.app.data.dates.StatementDateParser
import com.veya.app.data.db.dao.BudgetDao
import com.veya.app.data.db.dao.CategoryDao
import com.veya.app.data.db.dao.TransactionDao
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import java.time.YearMonth
import javax.inject.Inject

data class RecapUiState(
    val page1: RecapPage1? = null,
    val page2: RecapPage2? = null,
    val page3: RecapPage3? = null,
    val month: YearMonth = YearMonth.now(),
)

@HiltViewModel
class RecapViewModel @Inject constructor(
    transactionDao: TransactionDao,
    categoryDao: CategoryDao,
    budgetDao: BudgetDao,
) : ViewModel() {

    private val month = YearMonth.from(StatementDateParser.todayInIndia())

    val state = combine(
        transactionDao.observeAll(),
        categoryDao.observeAll(),
        budgetDao.observeAll(),
    ) { txs, categories, budgets ->
        val overall = budgets.firstOrNull { it.categoryId == null }
        val (p1, p2, p3) = InsightsAggregator.recap(month, txs, categories, overall)
        RecapUiState(page1 = p1, page2 = p2, page3 = p3, month = month)
    }
        .flowOn(Dispatchers.Default)
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            RecapUiState(month = month),
        )
}
