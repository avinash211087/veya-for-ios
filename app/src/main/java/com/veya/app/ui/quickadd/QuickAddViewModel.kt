package com.veya.app.ui.quickadd

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.veya.app.data.dates.StatementDateParser
import com.veya.app.data.db.dao.AccountDao
import com.veya.app.data.db.dao.CategoryDao
import com.veya.app.data.db.dao.TransactionDao
import com.veya.app.data.db.entity.AccountEntity
import com.veya.app.data.db.entity.CategoryEntity
import com.veya.app.data.db.entity.CategoryKind
import com.veya.app.data.db.entity.TransactionEntity
import com.veya.app.data.db.entity.TxDirection
import com.veya.app.data.db.entity.TxSource
import com.veya.app.data.gemini.GeminiClient
import com.veya.app.data.gemini.GeminiKeyStore
import com.veya.app.data.gemini.GeminiPrompts
import com.veya.app.data.gemini.GeminiResult
import com.veya.app.data.gemini.VoiceParseResult
import com.veya.app.data.money.MoneyFormat
import com.veya.app.data.settings.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.Instant
import java.time.LocalDate
import java.time.format.DateTimeParseException
import java.util.UUID
import javax.inject.Inject

data class QuickAddForm(
    val amountDigits: String = "",
    val isCredit: Boolean = false,
    val merchant: String = "",
    val categoryId: String? = null,
    val accountId: String? = null,
    val date: LocalDate = StatementDateParser.todayInIndia(),
    val note: String = "",
)

data class QuickAddUiState(
    val form: QuickAddForm = QuickAddForm(),
    val accounts: List<AccountEntity> = emptyList(),
    val categories: List<CategoryEntity> = emptyList(),
    val merchantSuggestions: List<String> = emptyList(),
    val canSave: Boolean = false,
    val saved: Boolean = false,
    val showMic: Boolean = false,
    val voiceStatus: String? = null,
    val voiceListening: Boolean = false,
)

@HiltViewModel
class QuickAddViewModel @Inject constructor(
    private val transactionDao: TransactionDao,
    private val categoryDao: CategoryDao,
    private val keyStore: GeminiKeyStore,
    private val geminiClient: GeminiClient,
    private val settingsRepository: SettingsRepository,
    accountDao: AccountDao,
) : ViewModel() {

    private val form = MutableStateFlow(QuickAddForm())
    private val saved = MutableStateFlow(false)
    private val voiceStatus = MutableStateFlow<String?>(null)
    private val voiceListening = MutableStateFlow(false)
    private val filledFromVoice = MutableStateFlow(false)

    private val voiceBits = combine(voiceStatus, voiceListening, keyStore.hasKey, filledFromVoice, ::VoiceBits)
    private val flags = combine(saved, voiceBits, ::Pair)

    val state = combine(
        form,
        flags,
        accountDao.observeAll(),
        categoryDao.observeAll(),
        transactionDao.observeAll(),
    ) { current, flagPair, accounts, categories, txs ->
        val (isSaved, voice) = flagPair
        val cats = categories
            .filter { cat ->
                if (current.isCredit) {
                    cat.kind == CategoryKind.Income || cat.id == "uncategorised"
                } else {
                    cat.kind == CategoryKind.Expense
                }
            }
            .sortedWith(
                compareByDescending<CategoryEntity> { cat ->
                    txs.count { it.categoryId == cat.id }
                }.thenBy { it.sortOrder },
            )
        val suggestions = txs
            .map { it.cleanMerchant }
            .filter { it.isNotBlank() }
            .distinct()
            .filter {
                current.merchant.isBlank() ||
                    it.contains(current.merchant, ignoreCase = true)
            }
            .take(8)
        val amount = parseAmountDigits(current.amountDigits)
        val accountId = current.accountId ?: accounts.firstOrNull()?.id
        QuickAddUiState(
            form = current.copy(accountId = accountId),
            accounts = accounts,
            categories = cats,
            merchantSuggestions = suggestions,
            canSave = amount != null &&
                amount.signum() > 0 &&
                current.merchant.isNotBlank() &&
                accountId != null,
            saved = isSaved,
            showMic = voice.hasKey,
            voiceStatus = voice.status,
            voiceListening = voice.listening,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = QuickAddUiState(),
    )

    fun appendDigit(digit: Char) {
        require(digit in '0'..'9' || digit == '.')
        form.update { current ->
            val next = when {
                digit == '.' && current.amountDigits.contains('.') -> current.amountDigits
                digit == '.' && current.amountDigits.isEmpty() -> "0."
                else -> {
                    val candidate = current.amountDigits + digit
                    val parts = candidate.split('.')
                    if (parts.size == 2 && parts[1].length > 2) current.amountDigits else candidate
                }
            }
            current.copy(amountDigits = next)
        }
    }

    fun backspace() {
        form.update { it.copy(amountDigits = it.amountDigits.dropLast(1)) }
    }

    fun setDirection(isCredit: Boolean) {
        form.update { it.copy(isCredit = isCredit, categoryId = null) }
    }

    fun setMerchant(value: String) {
        form.update { it.copy(merchant = value) }
    }

    fun setCategory(id: String) {
        form.update { it.copy(categoryId = id) }
    }

    fun setAccount(id: String) {
        form.update { it.copy(accountId = id) }
    }

    fun setNote(value: String) {
        form.update { it.copy(note = value) }
    }

    fun setListening(listening: Boolean) {
        voiceListening.value = listening
        if (listening) voiceStatus.value = "Listening…"
    }

    fun onVoiceText(spoken: String) {
        if (spoken.isBlank()) {
            voiceStatus.value = "Didn't catch that. Try again."
            voiceListening.value = false
            return
        }
        voiceListening.value = false
        voiceStatus.value = "Filling from voice…"
        viewModelScope.launch {
            val settings = settingsRepository.settings.first()
            val categories = categoryDao.observeAll().first()
            val today = StatementDateParser.todayInIndia()
            val prompt = GeminiPrompts.voicePrompt(spoken, today, categories.map { it.name })
            when (val raw = geminiClient.generateJson(settings.geminiModel, prompt)) {
                is GeminiResult.Err -> voiceStatus.value = raw.message
                is GeminiResult.Ok -> when (val parsed = geminiClient.decodeVoice(raw.value)) {
                    is GeminiResult.Err -> voiceStatus.value = parsed.message
                    is GeminiResult.Ok -> {
                        applyVoice(parsed.value, categories)
                        filledFromVoice.value = true
                        voiceStatus.value = "Check the fields, then save."
                    }
                }
            }
        }
    }

    fun onVoiceError(message: String) {
        voiceListening.value = false
        voiceStatus.value = message
    }

    fun save(onSaved: () -> Unit) {
        viewModelScope.launch {
            val current = form.value
            val amount = parseAmountDigits(current.amountDigits) ?: return@launch
            val accountId = current.accountId ?: return@launch
            if (current.merchant.isBlank()) return@launch
            val now = Instant.now()
            val id = UUID.randomUUID().toString()
            val merchant = current.merchant.trim()
            val direction = if (current.isCredit) TxDirection.Credit else TxDirection.Debit
            val source = if (filledFromVoice.value) TxSource.Voice else TxSource.Manual
            val prefix = if (source == TxSource.Voice) "voice" else "manual"
            val entity = TransactionEntity(
                id = id,
                accountId = accountId,
                date = current.date,
                time = null,
                amount = amount,
                direction = direction,
                rawNarration = merchant,
                cleanMerchant = merchant,
                categoryId = current.categoryId,
                source = source,
                note = current.note.trim().ifBlank { null },
                isTransfer = false,
                dedupeHash = "$prefix|$accountId|${current.date}|$direction|$amount|$merchant|$id",
                createdAt = now,
                updatedAt = now,
                isSample = false,
            )
            transactionDao.upsert(entity)
            saved.value = true
            onSaved()
        }
    }

    private fun applyVoice(result: VoiceParseResult, categories: List<CategoryEntity>) {
        val amount = result.amount?.let { MoneyFormat.parseAmountOnly(it) }
        val isCredit = result.direction?.equals("credit", ignoreCase = true) == true
        val date = result.date?.let {
            try {
                LocalDate.parse(it.trim())
            } catch (_: DateTimeParseException) {
                null
            }
        }
        val categoryId = result.category?.let { name ->
            categories.firstOrNull { it.name.equals(name, ignoreCase = true) }?.id
        }
        form.update { current ->
            current.copy(
                amountDigits = amount?.stripTrailingZeros()?.toPlainString()
                    ?: current.amountDigits,
                isCredit = isCredit,
                merchant = result.merchant?.trim()?.takeIf { it.isNotEmpty() } ?: current.merchant,
                categoryId = categoryId ?: current.categoryId,
                date = date ?: current.date,
                note = result.note?.trim().orEmpty().ifBlank { current.note },
            )
        }
    }

    private fun parseAmountDigits(raw: String): BigDecimal? {
        if (raw.isBlank() || raw == ".") return null
        return MoneyFormat.parseAmountOnly(raw)?.setScale(2, RoundingMode.HALF_UP)
    }

    private data class VoiceBits(
        val status: String?,
        val listening: Boolean,
        val hasKey: Boolean,
        val filledFromVoice: Boolean,
    )
}
