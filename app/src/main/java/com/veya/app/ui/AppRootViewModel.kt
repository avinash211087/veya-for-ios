package com.veya.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.veya.app.data.settings.SettingsRepository
import com.veya.app.data.share.ShareIntake
import com.veya.app.lock.AppLockController
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

sealed interface AppRootState {
    data object Loading : AppRootState
    data class Ready(
        val onboardingComplete: Boolean,
        val hideAmounts: Boolean,
        val locked: Boolean,
        val hasPendingShare: Boolean,
    ) : AppRootState
}

@HiltViewModel
class AppRootViewModel @Inject constructor(
    settingsRepository: SettingsRepository,
    private val appLockController: AppLockController,
    shareIntake: ShareIntake,
) : ViewModel() {

    init {
        appLockController.start()
    }

    val state = combine(
        settingsRepository.settings,
        appLockController.locked,
        shareIntake.pending,
    ) { settings, locked, pending ->
        AppRootState.Ready(
            onboardingComplete = settings.onboardingComplete,
            hideAmounts = settings.hideAmounts,
            locked = locked && settings.appLock && settings.onboardingComplete,
            hasPendingShare = pending != null,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AppRootState.Loading,
    )

    fun unlock() = appLockController.unlock()
}
