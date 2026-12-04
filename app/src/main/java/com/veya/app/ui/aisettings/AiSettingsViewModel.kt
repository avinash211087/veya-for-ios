package com.veya.app.ui.aisettings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.veya.app.data.gemini.GeminiClient
import com.veya.app.data.gemini.GeminiKeyStore
import com.veya.app.data.gemini.GeminiModelResolver
import com.veya.app.data.gemini.GeminiResult
import com.veya.app.data.settings.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AiSettingsUiState(
    val keyInput: String = "",
    val maskedKey: String = "",
    val hasKey: Boolean = false,
    val model: String = GeminiModelResolver.DEFAULT_MODEL,
    val statusMessage: String? = null,
    val testing: Boolean = false,
)

@HiltViewModel
class AiSettingsViewModel @Inject constructor(
    private val keyStore: GeminiKeyStore,
    private val settingsRepository: SettingsRepository,
    private val geminiClient: GeminiClient,
) : ViewModel() {

    private val keyInput = MutableStateFlow("")
    private val status = MutableStateFlow<String?>(null)
    private val testing = MutableStateFlow(false)

    val state = combine(
        keyInput,
        status,
        testing,
        keyStore.hasKey,
        settingsRepository.settings,
    ) { input, message, isTesting, hasKey, settings ->
        AiSettingsUiState(
            keyInput = input,
            maskedKey = if (hasKey) keyStore.maskedKey() else "",
            hasKey = hasKey,
            model = settings.geminiModel.ifBlank { GeminiModelResolver.DEFAULT_MODEL },
            statusMessage = message,
            testing = isTesting,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AiSettingsUiState())

    fun setKeyInput(value: String) {
        keyInput.value = value
        status.value = null
    }

    fun saveKey() {
        val raw = keyInput.value.trim()
        if (raw.isBlank()) {
            status.value = "Paste your Gemini API key first."
            return
        }
        keyStore.saveKey(raw)
        keyInput.value = ""
        status.value = "Key saved on this phone."
        viewModelScope.launch { autoSelectModel(announce = true) }
    }

    fun removeKey() {
        keyStore.clearKey()
        keyInput.value = ""
        viewModelScope.launch {
            settingsRepository.update {
                it.copy(geminiModel = GeminiModelResolver.DEFAULT_MODEL)
            }
        }
        status.value = "Key removed."
    }

    fun testKey() {
        viewModelScope.launch {
            testing.value = true
            status.value = null
            if (!keyStore.hasKey.value && keyInput.value.isBlank()) {
                status.value = "Add a key first."
                testing.value = false
                return@launch
            }
            if (keyInput.value.isNotBlank()) {
                keyStore.saveKey(keyInput.value.trim())
                keyInput.value = ""
            }
            val model = autoSelectModel(announce = false)
            when (
                val result = geminiClient.generateJson(
                    model = model,
                    prompt = """Return JSON {"ok":true} only.""",
                )
            ) {
                is GeminiResult.Ok -> status.value = "Key works · using $model"
                is GeminiResult.Err -> status.value = result.message
            }
            testing.value = false
        }
    }

    private suspend fun autoSelectModel(announce: Boolean): String {
        val model = geminiClient.resolveBestModel()
        settingsRepository.update { it.copy(geminiModel = model) }
        if (announce) {
            status.value = "Key saved · using $model"
        }
        return model
    }
}
