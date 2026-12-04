package com.veya.app.lock

import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import com.veya.app.data.db.entity.AutoLockDelay
import com.veya.app.data.settings.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppLockController @Inject constructor(
    private val settingsRepository: SettingsRepository,
) : DefaultLifecycleObserver {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val _locked = MutableStateFlow(false)
    val locked: StateFlow<Boolean> = _locked.asStateFlow()

    private var lockJob: Job? = null
    private var started = false

    fun start() {
        if (started) return
        started = true
        ProcessLifecycleOwner.get().lifecycle.addObserver(this)
        scope.launch {
            val settings = settingsRepository.settings.first()
            if (settings.appLock && settings.onboardingComplete) {
                _locked.value = true
            }
        }
    }

    fun unlock() {
        lockJob?.cancel()
        _locked.value = false
    }

    fun lockNow() {
        lockJob?.cancel()
        scope.launch {
            val settings = settingsRepository.settings.first()
            if (settings.appLock && settings.onboardingComplete) {
                _locked.value = true
            }
        }
    }

    override fun onStop(owner: LifecycleOwner) {
        lockJob?.cancel()
        lockJob = scope.launch {
            val settings = settingsRepository.settings.first()
            if (!settings.appLock || !settings.onboardingComplete) return@launch
            delay(delayMillis(settings.autoLockDelay))
            _locked.value = true
        }
    }

    override fun onStart(owner: LifecycleOwner) {
        // Keep pending lock job if delay hasn't elapsed; Immediate already fired on stop.
    }

    companion object {
        fun delayMillis(delay: AutoLockDelay): Long = when (delay) {
            AutoLockDelay.Immediately -> 0L
            AutoLockDelay.OneMinute -> 60_000L
            AutoLockDelay.FiveMinutes -> 300_000L
            AutoLockDelay.FifteenMinutes -> 900_000L
        }
    }
}
