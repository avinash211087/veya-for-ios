package com.veya.app.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.veya.app.data.db.dao.AccountDao
import com.veya.app.data.db.dao.CategoryDao
import com.veya.app.data.db.dao.TransactionDao
import com.veya.app.data.search.SearchHistoryRepository
import com.veya.app.ui.activity.TxDayGroup
import com.veya.app.ui.activity.TxListAggregator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SearchUiState(
    val query: String = "",
    val recent: List<String> = emptyList(),
    val groups: List<TxDayGroup> = emptyList(),
    val searching: Boolean = false,
)

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val searchHistoryRepository: SearchHistoryRepository,
    transactionDao: TransactionDao,
    accountDao: AccountDao,
    categoryDao: CategoryDao,
) : ViewModel() {

    private val query = MutableStateFlow("")

    val state = combine(
        query,
        searchHistoryRepository.recent,
        transactionDao.observeAll(),
        accountDao.observeAll(),
        categoryDao.observeAll(),
    ) { q, recent, txs, accounts, categories ->
        val catMap = categories.associateBy { it.id }
        val acctMap = accounts.associateBy { it.id }
        val groups = if (q.isBlank()) {
            emptyList()
        } else {
            TxListAggregator.search(txs, catMap, acctMap, q)
        }
        SearchUiState(
            query = q,
            recent = recent,
            groups = groups,
            searching = q.isNotBlank(),
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SearchUiState(),
    )

    fun setQuery(value: String) {
        query.value = value
    }

    fun submit(queryText: String = query.value) {
        viewModelScope.launch {
            val cleaned = queryText.trim()
            if (cleaned.isEmpty()) return@launch
            query.value = cleaned
            searchHistoryRepository.remember(cleaned)
        }
    }

    fun pickRecent(value: String) {
        setQuery(value)
        submit(value)
    }
}
