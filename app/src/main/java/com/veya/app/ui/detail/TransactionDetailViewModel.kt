package com.veya.app.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.veya.app.data.db.dao.AccountDao
import com.veya.app.data.db.dao.CategoryDao
import com.veya.app.data.db.dao.MerchantRuleDao
import com.veya.app.data.db.dao.TransactionDao
import com.veya.app.data.db.entity.CategoryEntity
import com.veya.app.data.db.entity.CategoryKind
import com.veya.app.data.db.entity.MerchantRuleEntity
import com.veya.app.data.db.entity.TransactionEntity
import com.veya.app.data.db.entity.TxSource
import com.veya.app.ui.activity.TxListAggregator
import com.veya.app.ui.activity.TxListRow
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Instant
import java.util.UUID
import javax.inject.Inject

data class TransactionDetailUiState(
    val row: TxListRow? = null,
    val categories: List<CategoryEntity> = emptyList(),
    val sourceLabel: String = "",
    val alwaysCategorise: Boolean = false,
    val showCategoryPicker: Boolean = false,
    val pendingApplyAll: PendingCategoryChange? = null,
    val missing: Boolean = false,
)

data class PendingCategoryChange(
    val categoryId: String,
    val categoryName: String,
    val merchant: String,
)

@HiltViewModel
class TransactionDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val transactionDao: TransactionDao,
    private val merchantRuleDao: MerchantRuleDao,
    accountDao: AccountDao,
    categoryDao: CategoryDao,
) : ViewModel() {

    private val transactionId: String = checkNotNull(savedStateHandle["transactionId"])
    private val showCategoryPicker = MutableStateFlow(false)
    private val pendingApplyAll = MutableStateFlow<PendingCategoryChange?>(null)

    private val txFlow = transactionDao.observeById(transactionId)

    val state = combine(
        txFlow,
        accountDao.observeAll(),
        categoryDao.observeAll(),
        merchantRuleDao.observeAll(),
        combine(showCategoryPicker, pendingApplyAll, ::Pair),
    ) { tx, accounts, categories, rules, sheetPair ->
        val (picker, pending) = sheetPair
        if (tx == null) {
            return@combine TransactionDetailUiState(missing = true, categories = categories)
        }
        val catMap = categories.associateBy { it.id }
        val acctMap = accounts.associateBy { it.id }
        val row = TxListAggregator.toRow(tx, catMap, acctMap)
        val rule = rules.firstOrNull {
            it.matchPattern.equals(tx.cleanMerchant, ignoreCase = true)
        }
        TransactionDetailUiState(
            row = row,
            categories = categories.filter { it.kind != CategoryKind.Transfer || tx.isTransfer },
            sourceLabel = sourceLabel(tx),
            alwaysCategorise = rule != null && rule.categoryId == tx.categoryId,
            showCategoryPicker = picker,
            pendingApplyAll = pending,
            missing = false,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TransactionDetailUiState(),
    )

    fun openCategoryPicker() {
        showCategoryPicker.value = true
    }

    fun dismissCategoryPicker() {
        showCategoryPicker.value = false
    }

    fun chooseCategory(categoryId: String, categoryName: String) {
        viewModelScope.launch {
            val tx = transactionDao.getById(transactionId) ?: return@launch
            showCategoryPicker.value = false
            pendingApplyAll.value = PendingCategoryChange(
                categoryId = categoryId,
                categoryName = categoryName,
                merchant = tx.cleanMerchant,
            )
        }
    }

    fun confirmCategoryChange(applyToAll: Boolean) {
        viewModelScope.launch {
            val pending = pendingApplyAll.value ?: return@launch
            val now = Instant.now()
            val tx = transactionDao.getById(transactionId) ?: return@launch
            if (applyToAll) {
                transactionDao.updateCategoryForMerchant(pending.merchant, pending.categoryId, now)
            } else {
                transactionDao.update(
                    tx.copy(categoryId = pending.categoryId, updatedAt = now),
                )
            }
            pendingApplyAll.value = null
        }
    }

    fun dismissApplyAll() {
        pendingApplyAll.value = null
    }

    fun setAlwaysCategorise(enabled: Boolean) {
        viewModelScope.launch {
            val tx = transactionDao.getById(transactionId) ?: return@launch
            val categoryId = tx.categoryId ?: return@launch
            val existing = merchantRuleDao.getByPattern(tx.cleanMerchant)
            if (enabled) {
                merchantRuleDao.upsert(
                    MerchantRuleEntity(
                        id = existing?.id ?: UUID.randomUUID().toString(),
                        matchPattern = tx.cleanMerchant,
                        categoryId = categoryId,
                        createdAt = existing?.createdAt ?: Instant.now(),
                    ),
                )
            } else if (existing != null) {
                merchantRuleDao.deleteById(existing.id)
            }
        }
    }

    fun toggleTransfer() {
        viewModelScope.launch {
            val tx = transactionDao.getById(transactionId) ?: return@launch
            transactionDao.update(
                tx.copy(isTransfer = !tx.isTransfer, updatedAt = Instant.now()),
            )
        }
    }

    fun toggleExcluded() {
        viewModelScope.launch {
            val tx = transactionDao.getById(transactionId) ?: return@launch
            transactionDao.update(
                tx.copy(
                    isExcludedFromStats = !tx.isExcludedFromStats,
                    updatedAt = Instant.now(),
                ),
            )
        }
    }

    fun delete(onDone: () -> Unit) {
        viewModelScope.launch {
            transactionDao.deleteById(transactionId)
            onDone()
        }
    }

    private fun sourceLabel(tx: TransactionEntity): String = when (tx.source) {
        TxSource.Manual -> "Manual"
        TxSource.Statement -> "Statement" + (tx.statementKey?.let { " · $it" } ?: "")
        TxSource.Share -> "Shared from UPI"
        TxSource.Voice -> "Voice"
    }
}
