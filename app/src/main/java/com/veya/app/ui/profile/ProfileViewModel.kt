package com.veya.app.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.veya.app.data.db.dao.TransactionDao
import com.veya.app.data.settings.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfileUiState(
    val name: String = "",
    val payday: Int = 1,
    val transactionCount: Int = 0,
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    transactionDao: TransactionDao,
) : ViewModel() {

    val state = combine(
        settingsRepository.settings,
        transactionDao.observeCount(),
    ) { settings, count ->
        ProfileUiState(
            name = settings.name,
            payday = settings.payday,
            transactionCount = count,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProfileUiState())

    fun setName(value: String) {
        viewModelScope.launch {
            settingsRepository.update { it.copy(name = value.trim()) }
        }
    }

    fun setPayday(value: Int) {
        viewModelScope.launch {
            settingsRepository.update { it.copy(payday = value.coerceIn(1, 28)) }
        }
    }
}
