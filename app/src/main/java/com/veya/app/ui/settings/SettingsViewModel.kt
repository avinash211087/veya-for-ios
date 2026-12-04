package com.veya.app.ui.settings

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.veya.app.BuildConfig
import com.veya.app.data.DataClearer
import com.veya.app.data.db.dao.AccountDao
import com.veya.app.data.db.dao.CategoryDao
import com.veya.app.data.db.dao.ImportBatchDao
import com.veya.app.data.db.dao.TransactionDao
import com.veya.app.data.db.entity.AutoLockDelay
import com.veya.app.data.db.entity.ImportBatchEntity
import com.veya.app.data.db.entity.ImportBatchStatus
import com.veya.app.data.export.CsvExporter
import com.veya.app.data.importing.ImportStore
import com.veya.app.data.sample.SampleDataLoader
import com.veya.app.data.settings.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.inject.Inject

data class ImportHistoryRow(
    val id: String,
    val title: String,
    val subtitle: String,
    val canUndo: Boolean,
)

data class SettingsUiState(
    val appLock: Boolean = false,
    val autoLockDelay: AutoLockDelay = AutoLockDelay.Immediately,
    val hideAmounts: Boolean = false,
    val currency: String = "INR",
    val financialYearStartMonth: Int = 4,
    val payday: Int = 1,
    val sampleLoaded: Boolean = false,
    val importHistory: List<ImportHistoryRow> = emptyList(),
    val versionName: String = BuildConfig.VERSION_NAME,
    val confirmUndoBatchId: String? = null,
    val deleteStep: Int = 0,
    val statusMessage: String? = null,
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val settingsRepository: SettingsRepository,
    private val sampleDataLoader: SampleDataLoader,
    private val dataClearer: DataClearer,
    private val importStore: ImportStore,
    private val importBatchDao: ImportBatchDao,
    private val transactionDao: TransactionDao,
    private val accountDao: AccountDao,
    private val categoryDao: CategoryDao,
) : ViewModel() {

    private val confirmUndo = MutableStateFlow<String?>(null)
    private val deleteStep = MutableStateFlow(0)
    private val status = MutableStateFlow<String?>(null)

    private val importedFmt = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH)

    val state = combine(
        settingsRepository.settings,
        importBatchDao.observeAll(),
        confirmUndo,
        deleteStep,
        status,
    ) { settings, batches, undoId, delStep, message ->
        SettingsUiState(
            appLock = settings.appLock,
            autoLockDelay = settings.autoLockDelay,
            hideAmounts = settings.hideAmounts,
            currency = settings.currency,
            financialYearStartMonth = settings.financialYearStartMonth,
            payday = settings.payday,
            sampleLoaded = settings.sampleDataLoaded,
            importHistory = batches.map { it.toRow() },
            confirmUndoBatchId = undoId,
            deleteStep = delStep,
            statusMessage = message,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SettingsUiState())

    fun setAppLock(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.update { it.copy(appLock = enabled) } }
    }

    fun setAutoLock(delay: AutoLockDelay) {
        viewModelScope.launch { settingsRepository.update { it.copy(autoLockDelay = delay) } }
    }

    fun setHideAmounts(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.update { it.copy(hideAmounts = enabled) } }
    }

    fun setPayday(value: Int) {
        viewModelScope.launch {
            settingsRepository.update { it.copy(payday = value.coerceIn(1, 28)) }
        }
    }

    fun setFyStart(month: Int) {
        viewModelScope.launch {
            settingsRepository.update { it.copy(financialYearStartMonth = month.coerceIn(1, 12)) }
        }
    }

    fun exportCsv() {
        viewModelScope.launch {
            val txs = transactionDao.getAllOnce()
            val accounts = accountDao.getAll()
            val categories = categoryDao.getAll()
            val csv = CsvExporter.export(txs, accounts, categories)
            val dir = File(context.cacheDir, "share").apply { mkdirs() }
            val file = File(dir, "veya-export.csv")
            file.writeText(csv)
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/csv"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "veya export")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(Intent.createChooser(intent, "Export CSV").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            status.value = "Export ready."
        }
    }

    fun requestUndo(batchId: String) {
        confirmUndo.value = batchId
    }

    fun dismissUndo() {
        confirmUndo.value = null
    }

    fun confirmUndo() {
        val id = confirmUndo.value ?: return
        viewModelScope.launch {
            importStore.undoBatch(id)
            confirmUndo.value = null
            status.value = "Import undone."
        }
    }

    fun loadSample() {
        viewModelScope.launch {
            sampleDataLoader.load()
            status.value = "Sample data loaded."
        }
    }

    fun removeSample() {
        viewModelScope.launch {
            sampleDataLoader.remove()
            status.value = "Sample data removed."
        }
    }

    fun beginDeleteAll() {
        deleteStep.value = 1
    }

    fun confirmDeleteAllStep() {
        when (deleteStep.value) {
            1 -> deleteStep.value = 2
            2 -> viewModelScope.launch {
                dataClearer.deleteAllUserData()
                deleteStep.value = 0
                status.value = "All data deleted."
            }
            else -> deleteStep.value = 0
        }
    }

    fun cancelDeleteAll() {
        deleteStep.value = 0
    }

    private fun ImportBatchEntity.toRow(): ImportHistoryRow {
        val whenLabel = importedAt.atZone(ZoneId.of("Asia/Kolkata")).toLocalDate().format(importedFmt)
        return ImportHistoryRow(
            id = id,
            title = fileName.ifBlank { bank.ifBlank { "Statement" } },
            subtitle = "$whenLabel · $transactionCount transactions · ${status.name.lowercase()}",
            canUndo = status == ImportBatchStatus.Complete,
        )
    }
}
