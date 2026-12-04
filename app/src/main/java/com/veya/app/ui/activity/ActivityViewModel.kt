package com.veya.app.ui.activity

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.veya.app.data.db.dao.AccountDao
import com.veya.app.data.db.dao.CategoryDao
import com.veya.app.data.db.dao.TransactionDao
import com.veya.app.data.db.entity.AccountEntity
import com.veya.app.data.db.entity.CategoryEntity
import com.veya.app.data.db.entity.TransactionEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.time.LocalDate
import javax.inject.Inject

data class ActivityUiState(
    val accounts: List<AccountEntity> = emptyList(),
    val categories: List<CategoryEntity> = emptyList(),
    val filters: ActivityFilters = ActivityFilters(),
    val groups: List<TxDayGroup> = emptyList(),
    val hasAnyTransactions: Boolean = false,
    val showFilterSheet: Boolean = false,
)

@HiltViewModel
class ActivityViewModel @Inject constructor(
    private val transactionDao: TransactionDao,
    accountDao: AccountDao,
    categoryDao: CategoryDao,
) : ViewModel() {

    private val filters = MutableStateFlow(ActivityFilters())
    private val showFilterSheet = MutableStateFlow(false)
    private var lastDeleted: TransactionEntity? = null

    val state = combine(
        transactionDao.observeAll(),
        accountDao.observeAll(),
        categoryDao.observeAll(),
        filters,
        showFilterSheet,
    ) { txs, accounts, categories, currentFilters, sheet ->
        val catMap = categories.associateBy { it.id }
        val acctMap = accounts.associateBy { it.id }
        val filtered = TxListAggregator.filter(txs, currentFilters)
        ActivityUiState(
            accounts = accounts,
            categories = categories,
            filters = currentFilters,
            groups = TxListAggregator.groupByDay(filtered, catMap, acctMap),
            hasAnyTransactions = txs.isNotEmpty(),
            showFilterSheet = sheet,
        )
    }
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ActivityUiState(),
        )

    fun selectAccount(accountId: String?) {
        filters.update { it.copy(accountId = accountId) }
    }

    fun toggleCategory(categoryId: String) {
        filters.update { current ->
            val next = current.categoryIds.toMutableSet()
            if (!next.add(categoryId)) next.remove(categoryId)
            current.copy(categoryIds = next)
        }
    }

    fun selectType(type: ActivityTypeFilter) {
        filters.update { it.copy(type = type) }
    }

    fun openFilterSheet() {
        showFilterSheet.value = true
    }

    fun dismissFilterSheet() {
        showFilterSheet.value = false
    }

    fun applySheetFilters(
        dateFrom: LocalDate?,
        dateTo: LocalDate?,
        amountMin: BigDecimal?,
        amountMax: BigDecimal?,
    ) {
        filters.update {
            it.copy(
                dateFrom = dateFrom,
                dateTo = dateTo,
                amountMin = amountMin,
                amountMax = amountMax,
            )
        }
        showFilterSheet.value = false
    }

    fun clearSheetFilters() {
        filters.update {
            it.copy(dateFrom = null, dateTo = null, amountMin = null, amountMax = null)
        }
        showFilterSheet.value = false
    }

    fun deleteTransaction(id: String, onDeleted: () -> Unit) {
        viewModelScope.launch {
            val existing = transactionDao.getById(id) ?: return@launch
            lastDeleted = existing
            transactionDao.deleteById(id)
            onDeleted()
        }
    }

    fun undoDelete() {
        viewModelScope.launch {
            val restored = lastDeleted ?: return@launch
            transactionDao.upsert(restored)
            lastDeleted = null
        }
    }
}
