package com.veya.app.data.settings

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.veya.app.data.db.entity.AutoLockDelay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SettingsRepository @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) {
    val settings: Flow<UserSettings> = dataStore.data.map { prefs ->
        UserSettings(
            name = prefs[Keys.NAME].orEmpty(),
            payday = (prefs[Keys.PAYDAY] ?: 1).coerceIn(1, 28),
            currency = prefs[Keys.CURRENCY] ?: "INR",
            financialYearStartMonth = prefs[Keys.FY_START] ?: 4,
            appLock = prefs[Keys.APP_LOCK] ?: false,
            autoLockDelay = prefs[Keys.AUTO_LOCK]?.let {
                runCatching { AutoLockDelay.valueOf(it) }.getOrDefault(AutoLockDelay.Immediately)
            } ?: AutoLockDelay.Immediately,
            hideAmounts = prefs[Keys.HIDE_AMOUNTS] ?: false,
            onboardingComplete = prefs[Keys.ONBOARDING] ?: false,
            geminiModel = prefs[Keys.GEMINI_MODEL] ?: "gemini-2.0-flash",
            sampleDataLoaded = prefs[Keys.SAMPLE_LOADED] ?: false,
        )
    }

    suspend fun update(transform: (UserSettings) -> UserSettings) {
        dataStore.edit { prefs ->
            val current = UserSettings(
                name = prefs[Keys.NAME].orEmpty(),
                payday = (prefs[Keys.PAYDAY] ?: 1).coerceIn(1, 28),
                currency = prefs[Keys.CURRENCY] ?: "INR",
                financialYearStartMonth = prefs[Keys.FY_START] ?: 4,
                appLock = prefs[Keys.APP_LOCK] ?: false,
                autoLockDelay = prefs[Keys.AUTO_LOCK]?.let {
                    runCatching { AutoLockDelay.valueOf(it) }.getOrDefault(AutoLockDelay.Immediately)
                } ?: AutoLockDelay.Immediately,
                hideAmounts = prefs[Keys.HIDE_AMOUNTS] ?: false,
                onboardingComplete = prefs[Keys.ONBOARDING] ?: false,
                geminiModel = prefs[Keys.GEMINI_MODEL] ?: "gemini-2.0-flash",
                sampleDataLoaded = prefs[Keys.SAMPLE_LOADED] ?: false,
            )
            val next = transform(current)
            prefs[Keys.NAME] = next.name
            prefs[Keys.PAYDAY] = next.payday.coerceIn(1, 28)
            prefs[Keys.CURRENCY] = next.currency
            prefs[Keys.FY_START] = next.financialYearStartMonth
            prefs[Keys.APP_LOCK] = next.appLock
            prefs[Keys.AUTO_LOCK] = next.autoLockDelay.name
            prefs[Keys.HIDE_AMOUNTS] = next.hideAmounts
            prefs[Keys.ONBOARDING] = next.onboardingComplete
            prefs[Keys.GEMINI_MODEL] = next.geminiModel
            prefs[Keys.SAMPLE_LOADED] = next.sampleDataLoaded
        }
    }

    private object Keys {
        val NAME = stringPreferencesKey("name")
        val PAYDAY = intPreferencesKey("payday")
        val CURRENCY = stringPreferencesKey("currency")
        val FY_START = intPreferencesKey("fy_start_month")
        val APP_LOCK = booleanPreferencesKey("app_lock")
        val AUTO_LOCK = stringPreferencesKey("auto_lock_delay")
        val HIDE_AMOUNTS = booleanPreferencesKey("hide_amounts")
        val ONBOARDING = booleanPreferencesKey("onboarding_complete")
        val GEMINI_MODEL = stringPreferencesKey("gemini_model")
        val SAMPLE_LOADED = booleanPreferencesKey("sample_data_loaded")
    }
}
