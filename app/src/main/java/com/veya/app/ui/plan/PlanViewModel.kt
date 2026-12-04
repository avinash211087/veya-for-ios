package com.veya.app.ui.plan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.veya.app.data.dates.StatementDateParser
import com.veya.app.data.db.dao.BillDao
import com.veya.app.data.db.dao.BudgetDao
import com.veya.app.data.db.dao.CategoryDao
import com.veya.app.data.db.dao.GoalDao
import com.veya.app.data.db.dao.SplitDao
import com.veya.app.data.db.dao.TransactionDao
import com.veya.app.data.db.entity.BillCadence
import com.veya.app.data.db.entity.BillEntity
import com.veya.app.data.db.entity.BudgetEntity
import com.veya.app.data.db.entity.GoalEntity
import com.veya.app.data.db.entity.SplitEntity
import com.veya.app.data.db.entity.SplitPerson
import com.veya.app.data.math.FinanceMath
import com.veya.app.data.settings.SettingsRepository
import com.veya.app.ui.home.HomeAggregator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.Instant
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class PlanViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val budgetDao: BudgetDao,
    private val billDao: BillDao,
    private val goalDao: GoalDao,
    private val splitDao: SplitDao,
    transactionDao: TransactionDao,
    categoryDao: CategoryDao,
) : ViewModel() {

    private val segment = MutableStateFlow(PlanSegment.Budgets)
    private val sheet = MutableStateFlow(SheetState())

    private data class SheetState(
        val showBudgetSheet: Boolean = false,
        val editingBudgetId: String? = null,
        val editingBudgetCategoryId: String? = null,
        val editingBudgetAmount: String = "",
        val showGoalAddSheet: Boolean = false,
        val showGoalMoneySheet: Boolean = false,
        val goalMoneyTargetId: String? = null,
        val goalMoneyAmount: String = "",
        val newGoalName: String = "",
        val newGoalTarget: String = "",
        val newGoalDeadline: String = "",
        val showSplitSheet: Boolean = false,
        val newSplitTitle: String = "",
        val newSplitTotal: String = "",
        val newSplitOtherName: String = "Friend",
    )

    private val planData = combine(
        budgetDao.observeAll(),
        billDao.observeAll(),
        goalDao.observeAll(),
        splitDao.observeAll(),
        ::PlanTables,
    )

    private val txsAndCats = combine(
        transactionDao.observeAll(),
        categoryDao.observeAll(),
        ::Pair,
    )

    val state = combine(
        segment,
        sheet,
        settingsRepository.settings,
        planData,
        txsAndCats,
    ) { seg, sheets, settings, tables, txsCats ->
        val (txs, categories) = txsCats
        val today = StatementDateParser.todayInIndia()
        val period = FinanceMath.budgetPeriod(today, settings.payday)
        val periodTxs = txs.filter { period.contains(it.date) }
        val periodLabel = HomeAggregator.periodLabel(period, settings.payday)
        PlanUiState(
            segment = seg,
            periodLabel = periodLabel,
            budgets = PlanAggregator.budgetCards(
                today, settings.payday, tables.budgets, periodTxs, categories,
            ),
            bills = PlanAggregator.billRows(today, tables.bills),
            suggestions = PlanAggregator.subscriptionSuggestions(txs, tables.bills),
            goals = PlanAggregator.goalCards(today, tables.goals),
            splits = PlanAggregator.splitCards(tables.splits),
            youAreOwed = PlanAggregator.youAreOwed(tables.splits),
            categories = PlanAggregator.expenseCategories(categories),
            showBudgetSheet = sheets.showBudgetSheet,
            editingBudgetId = sheets.editingBudgetId,
            editingBudgetCategoryId = sheets.editingBudgetCategoryId,
            editingBudgetAmount = sheets.editingBudgetAmount,
            showGoalAddSheet = sheets.showGoalAddSheet,
            showGoalMoneySheet = sheets.showGoalMoneySheet,
            goalMoneyTargetId = sheets.goalMoneyTargetId,
            goalMoneyAmount = sheets.goalMoneyAmount,
            newGoalName = sheets.newGoalName,
            newGoalTarget = sheets.newGoalTarget,
            newGoalDeadline = sheets.newGoalDeadline,
            showSplitSheet = sheets.showSplitSheet,
            newSplitTitle = sheets.newSplitTitle,
            newSplitTotal = sheets.newSplitTotal,
            newSplitOtherName = sheets.newSplitOtherName,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PlanUiState())

    fun selectSegment(index: Int) {
        segment.value = PlanSegment.entries.getOrElse(index) { PlanSegment.Budgets }
    }

    fun openNewBudget() {
        sheet.update {
            it.copy(
                showBudgetSheet = true,
                editingBudgetId = null,
                editingBudgetCategoryId = null,
                editingBudgetAmount = "",
            )
        }
    }

    fun openEditBudget(card: BudgetCard) {
        sheet.update {
            it.copy(
                showBudgetSheet = true,
                editingBudgetId = card.id,
                editingBudgetCategoryId = card.categoryId,
                editingBudgetAmount = card.amount.stripTrailingZeros().toPlainString(),
            )
        }
    }

    fun dismissBudgetSheet() {
        sheet.update { it.copy(showBudgetSheet = false) }
    }

    fun setBudgetCategory(categoryId: String?) {
        sheet.update { it.copy(editingBudgetCategoryId = categoryId) }
    }

    fun setBudgetAmount(text: String) {
        sheet.update { it.copy(editingBudgetAmount = text.filter { ch -> ch.isDigit() || ch == '.' }) }
    }

    fun saveBudget() {
        val current = sheet.value
        val amount = parseAmount(current.editingBudgetAmount) ?: return
        viewModelScope.launch {
            val categoryId = current.editingBudgetCategoryId
            val reuseId = when {
                current.editingBudgetId != null -> current.editingBudgetId
                categoryId == null -> budgetDao.getOverall()?.id
                else -> budgetDao.getForCategory(categoryId)?.id
            }
            val entity = BudgetEntity(
                id = reuseId ?: UUID.randomUUID().toString(),
                categoryId = categoryId,
                amount = amount,
                createdAt = Instant.now(),
            )
            budgetDao.upsert(entity)
            sheet.update { it.copy(showBudgetSheet = false) }
        }
    }

    fun markBillPaid(billId: String) {
        viewModelScope.launch {
            val bill = billDao.observeAll().first().firstOrNull { it.id == billId } ?: return@launch
            billDao.update(bill.copy(lastPaidOn = StatementDateParser.todayInIndia()))
        }
    }

    fun addSuggestedBill(suggestion: BillSuggestion) {
        viewModelScope.launch {
            billDao.upsert(
                BillEntity(
                    id = UUID.randomUUID().toString(),
                    name = suggestion.merchant,
                    amount = suggestion.amount,
                    dueDay = StatementDateParser.todayInIndia().dayOfMonth.coerceIn(1, 28),
                    cadence = BillCadence.Monthly,
                    categoryId = null,
                    autopay = false,
                ),
            )
        }
    }

    fun openAddGoal() {
        sheet.update {
            it.copy(
                showGoalAddSheet = true,
                newGoalName = "",
                newGoalTarget = "",
                newGoalDeadline = "",
            )
        }
    }

    fun dismissGoalAdd() {
        sheet.update { it.copy(showGoalAddSheet = false) }
    }

    fun setNewGoalName(v: String) = sheet.update { it.copy(newGoalName = v) }
    fun setNewGoalTarget(v: String) =
        sheet.update { it.copy(newGoalTarget = v.filter { ch -> ch.isDigit() || ch == '.' }) }
    fun setNewGoalDeadline(v: String) = sheet.update { it.copy(newGoalDeadline = v) }

    fun saveNewGoal() {
        val current = sheet.value
        val target = parseAmount(current.newGoalTarget) ?: return
        if (current.newGoalName.isBlank()) return
        val deadline = current.newGoalDeadline.takeIf { it.isNotBlank() }?.let {
            try {
                LocalDate.parse(it, DateTimeFormatter.ISO_LOCAL_DATE)
            } catch (_: DateTimeParseException) {
                null
            }
        }
        viewModelScope.launch {
            goalDao.upsert(
                GoalEntity(
                    id = UUID.randomUUID().toString(),
                    name = current.newGoalName.trim(),
                    target = target,
                    saved = BigDecimal.ZERO.setScale(2),
                    deadline = deadline,
                    icon = "flag",
                ),
            )
            sheet.update { it.copy(showGoalAddSheet = false) }
        }
    }

    fun openAddMoney(goalId: String) {
        sheet.update {
            it.copy(
                showGoalMoneySheet = true,
                goalMoneyTargetId = goalId,
                goalMoneyAmount = "",
            )
        }
    }

    fun dismissGoalMoney() {
        sheet.update { it.copy(showGoalMoneySheet = false) }
    }

    fun setGoalMoneyAmount(v: String) =
        sheet.update { it.copy(goalMoneyAmount = v.filter { ch -> ch.isDigit() || ch == '.' }) }

    fun saveGoalMoney() {
        val current = sheet.value
        val amount = parseAmount(current.goalMoneyAmount) ?: return
        val id = current.goalMoneyTargetId ?: return
        viewModelScope.launch {
            val goal = goalDao.observeAll().first().firstOrNull { it.id == id } ?: return@launch
            goalDao.update(goal.copy(saved = goal.saved.add(amount).setScale(2, RoundingMode.HALF_UP)))
            sheet.update { it.copy(showGoalMoneySheet = false) }
        }
    }

    fun openAddSplit() {
        sheet.update {
            it.copy(
                showSplitSheet = true,
                newSplitTitle = "",
                newSplitTotal = "",
                newSplitOtherName = "Friend",
            )
        }
    }

    fun dismissSplitSheet() {
        sheet.update { it.copy(showSplitSheet = false) }
    }

    fun setNewSplitTitle(v: String) = sheet.update { it.copy(newSplitTitle = v) }
    fun setNewSplitTotal(v: String) =
        sheet.update { it.copy(newSplitTotal = v.filter { ch -> ch.isDigit() || ch == '.' }) }
    fun setNewSplitOtherName(v: String) = sheet.update { it.copy(newSplitOtherName = v) }

    fun saveNewSplit() {
        val current = sheet.value
        val total = parseAmount(current.newSplitTotal) ?: return
        if (current.newSplitTitle.isBlank()) return
        val half = total.divide(BigDecimal(2), 2, RoundingMode.HALF_UP)
        val other = current.newSplitOtherName.ifBlank { "Friend" }
        viewModelScope.launch {
            splitDao.upsert(
                SplitEntity(
                    id = UUID.randomUUID().toString(),
                    title = current.newSplitTitle.trim(),
                    total = total,
                    date = StatementDateParser.todayInIndia(),
                    people = listOf(
                        SplitPerson(name = "You", share = half, settled = false),
                        SplitPerson(name = other, share = total.subtract(half), settled = false),
                    ),
                ),
            )
            sheet.update { it.copy(showSplitSheet = false) }
        }
    }

    fun toggleSettled(splitId: String, personName: String) {
        viewModelScope.launch {
            val split = splitDao.observeAll().first().firstOrNull { it.id == splitId } ?: return@launch
            val people = split.people.map {
                if (it.name == personName) it.copy(settled = !it.settled) else it
            }
            splitDao.update(split.copy(people = people))
        }
    }

    private fun parseAmount(text: String): BigDecimal? =
        text.trim().takeIf { it.isNotEmpty() }?.let {
            runCatching { BigDecimal(it).setScale(2, RoundingMode.HALF_UP) }.getOrNull()
                ?.takeIf { amount -> amount.signum() > 0 }
        }

    private data class PlanTables(
        val budgets: List<BudgetEntity>,
        val bills: List<BillEntity>,
        val goals: List<GoalEntity>,
        val splits: List<SplitEntity>,
    )
}
