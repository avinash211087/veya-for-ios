package com.veya.app.data.gemini

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Gemini API key in EncryptedSharedPreferences (Android Keystore-backed).
 * Never log the raw key.
 */
@Singleton
class GeminiKeyStore @Inject constructor(
    @ApplicationContext context: Context,
) {
    private val prefs: SharedPreferences = EncryptedSharedPreferences.create(
        context,
        PREFS_NAME,
        MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build(),
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
    )

    private val _hasKey = MutableStateFlow(prefs.contains(KEY_API) && !prefs.getString(KEY_API, null).isNullOrBlank())
    val hasKey: StateFlow<Boolean> = _hasKey.asStateFlow()

    fun readKey(): String? = prefs.getString(KEY_API, null)?.takeIf { it.isNotBlank() }

    fun saveKey(apiKey: String) {
        prefs.edit().putString(KEY_API, apiKey.trim()).apply()
        _hasKey.value = apiKey.trim().isNotEmpty()
    }

    fun clearKey() {
        prefs.edit().remove(KEY_API).apply()
        _hasKey.value = false
    }

    fun maskedKey(): String = maskApiKey(readKey())

    companion object {
        private const val PREFS_NAME = "veya_gemini_secure"
        private const val KEY_API = "gemini_api_key"

        /** Masks a key for display — never logs the raw value. */
        fun maskApiKey(key: String?): String {
            if (key.isNullOrBlank()) return ""
            if (key.length <= 8) return "••••••••"
            return key.take(4) + "••••" + key.takeLast(4)
        }
    }
}
