package com.veya.app.data

import androidx.room.withTransaction
import com.veya.app.data.db.VeyaDatabase
import com.veya.app.data.settings.SettingsRepository
import com.veya.app.data.settings.UserSettings
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DataClearer @Inject constructor(
    private val database: VeyaDatabase,
    private val settingsRepository: SettingsRepository,
) {
    suspend fun deleteAllUserData() {
        database.withTransaction {
            database.transactionDao().deleteAll()
            database.importBatchDao().deleteAll()
            database.merchantRuleDao().deleteAll()
            database.budgetDao().deleteAll()
            database.billDao().deleteAll()
            database.goalDao().deleteAll()
            database.splitDao().deleteAll()
            database.accountDao().deleteAll()
        }
        settingsRepository.update {
            UserSettings(
                name = it.name,
                payday = it.payday,
                currency = it.currency,
                financialYearStartMonth = it.financialYearStartMonth,
                appLock = it.appLock,
                autoLockDelay = it.autoLockDelay,
                hideAmounts = it.hideAmounts,
                onboardingComplete = it.onboardingComplete,
                geminiModel = it.geminiModel,
                sampleDataLoaded = false,
            )
        }
    }
}
