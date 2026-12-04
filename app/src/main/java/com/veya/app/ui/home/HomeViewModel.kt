package com.veya.app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.veya.app.data.dates.StatementDateParser
import com.veya.app.data.db.dao.TransactionDao
import com.veya.app.data.settings.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.inject.Inject

data class HomeUiState(
    val name: String = "",
    val dateLabel: String = "",
    val greeting: String = "",
    val hideAmounts: Boolean = false,
    val hasTransactions: Boolean = false,
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    transactionDao: TransactionDao,
) : ViewModel() {

    private val dateFormatter = DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.ENGLISH)

    val state = combine(
        settingsRepository.settings,
        transactionDao.observeAll(),
    ) { settings, transactions ->
        val today = StatementDateParser.todayInIndia()
        val name = settings.name.ifBlank { "there" }
        HomeUiState(
            name = settings.name,
            dateLabel = today.format(dateFormatter),
            greeting = "${greetingFor(LocalTime.now(StatementDateParser.indiaZone))}, $name",
            hideAmounts = settings.hideAmounts,
            hasTransactions = transactions.isNotEmpty(),
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState(),
    )

    fun toggleHideAmounts() {
        viewModelScope.launch {
            settingsRepository.update { it.copy(hideAmounts = !it.hideAmounts) }
        }
    }

    private fun greetingFor(time: LocalTime): String = when (time.hour) {
        in 5..11 -> "Morning"
        in 12..16 -> "Afternoon"
        else -> "Evening"
    }
}
