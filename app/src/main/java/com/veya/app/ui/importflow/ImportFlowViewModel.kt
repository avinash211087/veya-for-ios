package com.veya.app.ui.importflow

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.veya.app.data.db.dao.AccountDao
import com.veya.app.data.db.dao.CategoryDao
import com.veya.app.data.db.dao.MerchantRuleDao
import com.veya.app.data.db.entity.AccountEntity
import com.veya.app.data.db.entity.AccountType
import com.veya.app.data.db.entity.CategoryEntity
import com.veya.app.data.db.entity.MerchantRuleEntity
import com.veya.app.data.db.entity.TxDirection
import com.veya.app.data.importing.ImportEngine
import com.veya.app.data.importing.ImportErrorKind
import com.veya.app.data.importing.ImportException
import com.veya.app.data.importing.ImportProgress
import com.veya.app.data.importing.ImportRequest
import com.veya.app.data.importing.ImportReview
import com.veya.app.data.importing.ImportSaveResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate
import java.util.UUID
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject

enum class ImportBank(val label: String) {
    HDFC("HDFC"),
    SBI("SBI"),
    ICICI("ICICI"),
    Axis("Axis"),
    Kotak("Kotak"),
    Others("Others"),
}

sealed class ImportStep {
    data object Pick : ImportStep()
    data class Locked(val wrongPassword: Boolean = false) : ImportStep()
    data object Reading : ImportStep()
    data object Review : ImportStep()
    data object Done : ImportStep()
}

data class ImportFlowUiState(
    val step: ImportStep = ImportStep.Pick,
    val bank: ImportBank = ImportBank.HDFC,
    val fileName: String = "",
    val progressMessage: String = "",
    val pickError: String? = null,
    val password: String = "",
    val accounts: List<AccountEntity> = emptyList(),
    val categories: List<CategoryEntity> = emptyList(),
    val selectedAccountId: String? = null,
    val review: ImportReview? = null,
    val editingRowId: String? = null,
    val saveResult: ImportSaveResult? = null,
    val savedAccountName: String = "",
    val spentAdded: BigDecimal = BigDecimal.ZERO,
    val receivedAdded: BigDecimal = BigDecimal.ZERO,
)

@HiltViewModel
class ImportFlowViewModel @Inject constructor(
    application: Application,
    private val importEngine: ImportEngine,
    private val accountDao: AccountDao,
    categoryDao: CategoryDao,
    private val merchantRuleDao: MerchantRuleDao,
) : AndroidViewModel(application) {

    private val flow = MutableStateFlow(ImportFlowUiState())
    private var pendingBytes: ByteArray? = null
    private var pendingPassword: String? = null
    private val cancelled = AtomicBoolean(false)
    private var readJob: Job? = null

    val state: StateFlow<ImportFlowUiState> = combine(
        flow,
        accountDao.observeAll(),
        categoryDao.observeAll(),
    ) { ui, accounts, categories ->
        ui.copy(accounts = accounts, categories = categories)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ImportFlowUiState())

    fun selectBank(value: ImportBank) {
        flow.update { it.copy(bank = value) }
    }

    fun onFilePicked(uri: Uri) {
        viewModelScope.launch {
            flow.update { it.copy(pickError = null) }
            val name = uri.lastPathSegment?.substringAfterLast('/') ?: "statement"
            val bytes = withContext(Dispatchers.IO) {
                runCatching {
                    getApplication<Application>().contentResolver.openInputStream(uri)?.use { it.readBytes() }
                }.getOrNull()
            }
            if (bytes == null) {
                flow.update { it.copy(pickError = "could not open file") }
                return@launch
            }
            pendingBytes = bytes
            pendingPassword = null
            flow.update { it.copy(fileName = name, password = "") }
            startReading()
        }
    }

    fun setPassword(value: String) {
        flow.update { it.copy(password = value) }
    }

    fun unlock() {
        pendingPassword = flow.value.password
        startReading()
    }

    fun cancelLocked() {
        resetToPick(clearError = true)
    }

    fun cancelReading() {
        cancelled.set(true)
        readJob?.cancel()
        resetToPick(clearError = true)
    }

    fun selectAccount(accountId: String?) {
        flow.update { it.copy(selectedAccountId = accountId) }
        val current = flow.value.review ?: return
        if (accountId.isNullOrBlank()) return
        viewModelScope.launch {
            val next = importEngine.reclassify(current, accountId)
            flow.update { it.copy(review = next) }
        }
    }

    fun createAccountForBank() {
        viewModelScope.launch {
            val b = flow.value.bank
            val id = UUID.randomUUID().toString()
            val name = if (b == ImportBank.Others) "New account" else "${b.label} Savings"
            accountDao.upsert(
                AccountEntity(
                    id = id,
                    name = name,
                    bank = b.label,
                    type = AccountType.Savings,
                    createdAt = Instant.now(),
                    isSample = false,
                ),
            )
            selectAccount(id)
        }
    }

    fun openEditor(rowId: String) {
        flow.update { it.copy(editingRowId = rowId) }
    }

    fun dismissEditor() {
        flow.update { it.copy(editingRowId = null) }
    }

    fun applyEditor(
        rowId: String,
        merchant: String,
        amount: BigDecimal?,
        direction: TxDirection?,
        date: LocalDate?,
        categoryId: String?,
        alwaysCategorise: Boolean,
        importAnyway: Boolean,
    ) {
        viewModelScope.launch {
            val current = flow.value.review ?: return@launch
            val updatedRows = current.rows.map { item ->
                if (item.id != rowId) return@map item
                item.copy(
                    row = item.row.copy(
                        merchant = merchant.trim().ifBlank { item.row.merchant },
                        narration = merchant.trim().ifBlank { item.row.narration },
                        amount = amount,
                        direction = direction,
                        date = date,
                        categoryId = categoryId,
                        importAnyway = importAnyway,
                    ),
                )
            }
            var next = current.copy(rows = updatedRows)
            if (alwaysCategorise && categoryId != null) {
                val merchantName = merchant.trim()
                val existing = merchantRuleDao.getByPattern(merchantName)
                merchantRuleDao.upsert(
                    MerchantRuleEntity(
                        id = existing?.id ?: UUID.randomUUID().toString(),
                        matchPattern = merchantName,
                        categoryId = categoryId,
                        createdAt = existing?.createdAt ?: Instant.now(),
                    ),
                )
            }
            flow.value.selectedAccountId?.let { acc ->
                next = importEngine.reclassify(next, acc)
            }
            flow.update { it.copy(review = next, editingRowId = null) }
        }
    }

    fun importReady() {
        val current = flow.value.review ?: return
        val accountId = flow.value.selectedAccountId
        if (accountId.isNullOrBlank() || accountId == PENDING_ACCOUNT) return
        if (current.ready.isEmpty()) return
        viewModelScope.launch {
            try {
                flow.update { it.copy(progressMessage = "Saving") }
                val result = importEngine.save(current, accountId)
                val account = accountDao.getById(accountId)
                flow.update {
                    it.copy(
                        saveResult = result,
                        savedAccountName = account?.name ?: "account",
                        spentAdded = ImportReviewCopy.spentExcludingTransfers(current.ready.map { r -> r.row }),
                        receivedAdded = ImportReviewCopy.receivedExcludingTransfers(current.ready.map { r -> r.row }),
                        step = ImportStep.Done,
                    )
                }
            } catch (e: ImportException) {
                flow.update {
                    it.copy(pickError = e.message, step = ImportStep.Review)
                }
            }
        }
    }

    fun undoImport(onDone: () -> Unit = {}) {
        viewModelScope.launch {
            val batchId = flow.value.saveResult?.batchId ?: return@launch
            importEngine.undo(batchId)
            resetToPick(clearError = true)
            onDone()
        }
    }

    fun importAnother() {
        resetToPick(clearError = true)
    }

    fun backToPickFromReview() {
        resetToPick(clearError = true)
    }

    private fun startReading() {
        val bytes = pendingBytes ?: return
        cancelled.set(false)
        flow.update {
            it.copy(step = ImportStep.Reading, progressMessage = "Opening file", pickError = null)
        }
        readJob = viewModelScope.launch {
            try {
                val accounts = accountDao.getAll()
                val bankLabel = flow.value.bank.label
                var accountId = flow.value.selectedAccountId
                    ?: accounts.firstOrNull { it.bank.equals(bankLabel, true) }?.id
                    ?: accounts.firstOrNull()?.id
                    ?: PENDING_ACCOUNT
                if (accountId != PENDING_ACCOUNT && flow.value.selectedAccountId == null) {
                    flow.update { it.copy(selectedAccountId = accountId) }
                }
                val built = importEngine.buildReview(
                    ImportRequest(
                        bytes = bytes,
                        fileName = flow.value.fileName,
                        accountId = accountId,
                        bank = bankLabel,
                        password = pendingPassword,
                        isCancelled = { cancelled.get() },
                    ),
                ) { progress: ImportProgress ->
                    flow.update { it.copy(progressMessage = progress.message) }
                }
                if (cancelled.get()) {
                    resetToPick(clearError = true)
                    return@launch
                }
                // Reclassify once we have a real account selection for Others
                val selected = flow.value.selectedAccountId
                val review = if (selected != null && selected != PENDING_ACCOUNT) {
                    importEngine.reclassify(built, selected)
                } else {
                    built
                }
                flow.update { it.copy(review = review, step = ImportStep.Review) }
            } catch (e: ImportException) {
                if (cancelled.get() || e.kind == ImportErrorKind.Cancelled) {
                    resetToPick(clearError = true)
                    return@launch
                }
                when (e.kind) {
                    ImportErrorKind.PasswordNeeded ->
                        flow.update { it.copy(step = ImportStep.Locked(wrongPassword = false)) }
                    ImportErrorKind.WrongPassword ->
                        flow.update { it.copy(step = ImportStep.Locked(wrongPassword = true)) }
                    else ->
                        flow.update {
                            it.copy(pickError = userMessage(e), step = ImportStep.Pick)
                        }
                }
            } catch (_: Exception) {
                if (!cancelled.get()) {
                    flow.update {
                        it.copy(pickError = "could not open file", step = ImportStep.Pick)
                    }
                }
            }
        }
    }

    private fun resetToPick(clearError: Boolean) {
        pendingBytes = null
        pendingPassword = null
        cancelled.set(false)
        flow.update {
            ImportFlowUiState(
                step = ImportStep.Pick,
                bank = it.bank,
                selectedAccountId = it.selectedAccountId,
                accounts = it.accounts,
                categories = it.categories,
                pickError = if (clearError) null else it.pickError,
            )
        }
    }

    private fun userMessage(e: ImportException): String = when (e.kind) {
        ImportErrorKind.FileEmpty -> "file is empty"
        ImportErrorKind.FileTooLarge -> "file too large"
        ImportErrorKind.DamagedPdf -> "damaged PDF"
        ImportErrorKind.NoReadableText -> "no readable text"
        ImportErrorKind.LayoutNotSupported -> e.message ?: "layout not supported — try CSV"
        ImportErrorKind.CouldNotSave -> "could not save"
        else -> e.message ?: "could not open file"
    }

    companion object {
        const val PENDING_ACCOUNT = "__pending__"
    }
}
