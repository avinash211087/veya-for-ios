package com.veya.app.ui.accounts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.veya.app.data.dates.StatementDateParser
import com.veya.app.data.db.dao.AccountDao
import com.veya.app.data.db.dao.TransactionDao
import com.veya.app.data.db.entity.AccountEntity
import com.veya.app.data.db.entity.AccountType
import com.veya.app.data.math.FinanceMath
import com.veya.app.data.settings.SettingsRepository
import com.veya.app.ui.home.HomeAggregator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Instant
import java.util.UUID
import javax.inject.Inject

data class AccountsUiState(
    val periodLabel: String = "",
    val cards: List<AccountCard> = emptyList(),
    val showEditor: Boolean = false,
    val editingId: String? = null,
    val name: String = "",
    val bank: String = "",
    val last4: String = "",
    val type: AccountType = AccountType.Savings,
    val showDelete: Boolean = false,
    val deleteAccountId: String? = null,
    val moveTargets: List<AccountCard> = emptyList(),
)

@HiltViewModel
class AccountsViewModel @Inject constructor(
    private val accountDao: AccountDao,
    private val transactionDao: TransactionDao,
    settingsRepository: SettingsRepository,
) : ViewModel() {

    private val editor = MutableStateFlow(Editor())

    private data class Editor(
        val show: Boolean = false,
        val editingId: String? = null,
        val name: String = "",
        val bank: String = "",
        val last4: String = "",
        val type: AccountType = AccountType.Savings,
        val showDelete: Boolean = false,
        val deleteAccountId: String? = null,
    )

    val state = combine(
        settingsRepository.settings,
        accountDao.observeAll(),
        transactionDao.observeAll(),
        editor,
    ) { settings, accounts, txs, ed ->
        val today = StatementDateParser.todayInIndia()
        val period = FinanceMath.budgetPeriod(today, settings.payday)
        val periodTxs = txs.filter { period.contains(it.date) }
        val cards = AccountsAggregator.cards(accounts, periodTxs)
        AccountsUiState(
            periodLabel = HomeAggregator.periodLabel(period, settings.payday),
            cards = cards,
            showEditor = ed.show,
            editingId = ed.editingId,
            name = ed.name,
            bank = ed.bank,
            last4 = ed.last4,
            type = ed.type,
            showDelete = ed.showDelete,
            deleteAccountId = ed.deleteAccountId,
            moveTargets = cards.filter { it.id != ed.deleteAccountId },
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AccountsUiState())

    fun openAdd() {
        editor.value = Editor(show = true)
    }

    fun openEdit(card: AccountCard) {
        editor.value = Editor(
            show = true,
            editingId = card.id,
            name = card.name,
            bank = card.bank,
            last4 = card.last4.orEmpty(),
            type = runCatching { AccountType.valueOf(card.typeLabel) }.getOrDefault(AccountType.Savings),
        )
    }

    fun dismissEditor() {
        editor.update { it.copy(show = false) }
    }

    fun setName(v: String) = editor.update { it.copy(name = v) }
    fun setBank(v: String) = editor.update { it.copy(bank = v) }
    fun setLast4(v: String) = editor.update { it.copy(last4 = v.filter { ch -> ch.isDigit() }.take(4)) }
    fun setType(v: AccountType) = editor.update { it.copy(type = v) }

    fun save() {
        val ed = editor.value
        if (ed.name.isBlank()) return
        viewModelScope.launch {
            val existing = ed.editingId?.let { accountDao.getById(it) }
            accountDao.upsert(
                AccountEntity(
                    id = existing?.id ?: UUID.randomUUID().toString(),
                    name = ed.name.trim(),
                    bank = ed.bank.trim().ifBlank { ed.name.trim() },
                    type = ed.type,
                    last4 = ed.last4.takeIf { it.length == 4 },
                    colour = existing?.colour,
                    createdAt = existing?.createdAt ?: Instant.now(),
                    isSample = existing?.isSample ?: false,
                ),
            )
            editor.value = Editor()
        }
    }

    fun requestDelete(accountId: String) {
        editor.update { it.copy(show = false, showDelete = true, deleteAccountId = accountId) }
    }

    fun dismissDelete() {
        editor.update { it.copy(showDelete = false, deleteAccountId = null) }
    }

    fun deleteWithTransactions() {
        val id = editor.value.deleteAccountId ?: return
        viewModelScope.launch {
            // CASCADE also removes txs; explicit for clarity
            transactionDao.deleteByAccount(id)
            accountDao.deleteById(id)
            editor.value = Editor()
        }
    }

    fun deleteAndMove(toAccountId: String) {
        val from = editor.value.deleteAccountId ?: return
        viewModelScope.launch {
            transactionDao.reassignAccount(from, toAccountId, Instant.now())
            accountDao.deleteById(from)
            editor.value = Editor()
        }
    }
}
