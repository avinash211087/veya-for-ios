package com.veya.app.ui.ask

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.veya.app.data.dates.StatementDateParser
import com.veya.app.data.db.dao.AccountDao
import com.veya.app.data.db.dao.CategoryDao
import com.veya.app.data.db.dao.TransactionDao
import com.veya.app.data.gemini.AskAnswer
import com.veya.app.data.gemini.AskMatchTx
import com.veya.app.data.gemini.GeminiClient
import com.veya.app.data.gemini.GeminiKeyStore
import com.veya.app.data.gemini.GeminiPrompts
import com.veya.app.data.gemini.GeminiResult
import com.veya.app.data.gemini.QueryPlanExecutor
import com.veya.app.data.gemini.QueryPlanValidator
import com.veya.app.data.settings.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AskMessage(
    val id: String,
    val fromUser: Boolean,
    val text: String,
    val matches: List<AskMatchTx> = emptyList(),
    val canRetry: Boolean = false,
)

data class AskVeyaUiState(
    val hasKey: Boolean = false,
    val draft: String = "",
    val loading: Boolean = false,
    val messages: List<AskMessage> = emptyList(),
    val suggestions: List<String> = AskVeyaViewModel.SUGGESTIONS,
)

@HiltViewModel
class AskVeyaViewModel @Inject constructor(
    private val keyStore: GeminiKeyStore,
    private val geminiClient: GeminiClient,
    private val settingsRepository: SettingsRepository,
    private val transactionDao: TransactionDao,
    private val categoryDao: CategoryDao,
    private val accountDao: AccountDao,
) : ViewModel() {

    private val draft = MutableStateFlow("")
    private val loading = MutableStateFlow(false)
    private val messages = MutableStateFlow<List<AskMessage>>(emptyList())
    private var lastQuestion: String? = null

    val state = combine(
        keyStore.hasKey,
        draft,
        loading,
        messages,
    ) { hasKey, text, isLoading, msgs ->
        AskVeyaUiState(
            hasKey = hasKey,
            draft = text,
            loading = isLoading,
            messages = msgs,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AskVeyaUiState())

    fun setDraft(value: String) {
        draft.value = value
    }

    fun ask(question: String = draft.value) {
        val q = question.trim()
        if (q.isBlank() || loading.value) return
        if (!keyStore.hasKey.value) return
        lastQuestion = q
        draft.value = ""
        messages.update {
            it + AskMessage(id = "u-${it.size}", fromUser = true, text = q)
        }
        viewModelScope.launch {
            loading.value = true
            val result = runAsk(q)
            messages.update { list ->
                list + AskMessage(
                    id = "a-${list.size}",
                    fromUser = false,
                    text = result.text,
                    matches = result.matches,
                    canRetry = result.canRetry,
                )
            }
            loading.value = false
        }
    }

    fun retry() {
        val q = lastQuestion ?: return
        ask(q)
    }

    private data class AskOutcome(
        val text: String,
        val matches: List<AskMatchTx> = emptyList(),
        val canRetry: Boolean = false,
    )

    private suspend fun runAsk(question: String): AskOutcome {
        val settings = settingsRepository.settings.first()
        val categories = categoryDao.observeAll().first()
        val today = StatementDateParser.todayInIndia()
        val prompt = GeminiPrompts.askVeyaPrompt(
            question = question,
            today = today,
            categoryNames = categories.map { it.name },
        )
        when (val raw = geminiClient.generateJson(settings.geminiModel, prompt)) {
            is GeminiResult.Err -> return AskOutcome(
                text = raw.message,
                canRetry = true,
            )
            is GeminiResult.Ok -> {
                when (val decoded = geminiClient.decodePlan(raw.value)) {
                    is GeminiResult.Err -> return AskOutcome(text = decoded.message)
                    is GeminiResult.Ok -> {
                        val invalid = QueryPlanValidator.validate(decoded.value)
                        if (invalid != null) return AskOutcome(text = invalid)
                        val txs = transactionDao.observeAll().first()
                        val accounts = accountDao.observeAll().first()
                        val answer: AskAnswer = QueryPlanExecutor.execute(
                            plan = decoded.value,
                            transactions = txs,
                            categories = categories,
                            accounts = accounts,
                            today = today,
                        )
                        return AskOutcome(text = answer.text, matches = answer.matches)
                    }
                }
            }
        }
    }

    companion object {
        val SUGGESTIONS = listOf(
            "How much did I spend on food this month?",
            "What were my biggest expenses last week?",
            "Am I on track this month?",
        )
    }
}
