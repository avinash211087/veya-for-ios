package com.veya.app.ui.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.veya.app.data.db.dao.BudgetDao
import com.veya.app.data.db.entity.BudgetEntity
import com.veya.app.data.money.MoneyFormat
import com.veya.app.data.sample.SampleDataLoader
import com.veya.app.data.settings.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID
import javax.inject.Inject

enum class OnboardingStep { Welcome, AboutYou, GetStarted }

enum class OnboardingChoice { ImportStatement, AddTransaction, ExploreSample }

data class OnboardingUiState(
    val step: OnboardingStep = OnboardingStep.Welcome,
    val name: String = "",
    val payday: Int = 1,
    val budgetText: String = "",
    val nameError: Boolean = false,
    val budgetError: Boolean = false,
    val busy: Boolean = false,
)

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val budgetDao: BudgetDao,
    private val sampleDataLoader: SampleDataLoader,
) : ViewModel() {

    private val _state = MutableStateFlow(OnboardingUiState())
    val state: StateFlow<OnboardingUiState> = _state.asStateFlow()

    fun onNameChange(value: String) {
        _state.update { it.copy(name = value, nameError = false) }
    }

    fun onPaydayChange(delta: Int) {
        _state.update {
            it.copy(payday = (it.payday + delta).coerceIn(1, 28))
        }
    }

    fun onBudgetChange(value: String) {
        _state.update { it.copy(budgetText = value, budgetError = false) }
    }

    fun goWelcomeNext() {
        _state.update { it.copy(step = OnboardingStep.AboutYou) }
    }

    fun goAboutNext(): Boolean {
        val current = _state.value
        val nameOk = current.name.trim().isNotEmpty()
        val budget = MoneyFormat.parseAmountOnly(current.budgetText)
        val budgetOk = budget != null && budget > BigDecimal.ZERO
        if (!nameOk || !budgetOk) {
            _state.update {
                it.copy(nameError = !nameOk, budgetError = !budgetOk)
            }
            return false
        }
        _state.update { it.copy(step = OnboardingStep.GetStarted) }
        return true
    }

    fun finish(choice: OnboardingChoice, onDone: (OnboardingChoice) -> Unit) {
        val current = _state.value
        val budget = MoneyFormat.parseAmountOnly(current.budgetText) ?: return
        viewModelScope.launch {
            _state.update { it.copy(busy = true) }
            settingsRepository.update {
                it.copy(
                    name = current.name.trim(),
                    payday = current.payday,
                    onboardingComplete = true,
                )
            }
            budgetDao.upsert(
                BudgetEntity(
                    id = UUID.randomUUID().toString(),
                    categoryId = null,
                    amount = budget,
                    createdAt = Instant.now(),
                    isSample = false,
                ),
            )
            if (choice == OnboardingChoice.ExploreSample) {
                sampleDataLoader.load()
            }
            _state.update { it.copy(busy = false) }
            onDone(choice)
        }
    }
}
