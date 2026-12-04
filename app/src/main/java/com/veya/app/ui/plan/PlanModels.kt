package com.veya.app.ui.plan

import com.veya.app.data.db.entity.CategoryEntity
import com.veya.app.data.db.entity.SplitPerson
import java.math.BigDecimal
import java.time.LocalDate

enum class PlanSegment {
    Budgets, Bills, Goals, Splits,
}

data class BudgetCard(
    val id: String?,
    val categoryId: String?,
    val title: String,
    val periodLabel: String,
    val amount: BigDecimal,
    val spent: BigDecimal,
    val remaining: BigDecimal,
    val colourToken: String?,
    val isOverall: Boolean,
)

data class BillRow(
    val id: String,
    val name: String,
    val amount: BigDecimal,
    val dueLabel: String,
    val dueDate: LocalDate,
    val autopay: Boolean,
    val lastPaidOn: LocalDate?,
)

data class BillSuggestion(
    val merchant: String,
    val amount: BigDecimal,
    val monthsSeen: Int,
)

data class GoalCard(
    val id: String,
    val name: String,
    val target: BigDecimal,
    val saved: BigDecimal,
    val progress: Float,
    val deadline: LocalDate?,
    val monthlyNeeded: BigDecimal?,
    val icon: String,
)

data class SplitCard(
    val id: String,
    val title: String,
    val total: BigDecimal,
    val date: LocalDate,
    val people: List<SplitPerson>,
)

data class PlanUiState(
    val segment: PlanSegment = PlanSegment.Budgets,
    val periodLabel: String = "",
    val budgets: List<BudgetCard> = emptyList(),
    val bills: List<BillRow> = emptyList(),
    val suggestions: List<BillSuggestion> = emptyList(),
    val goals: List<GoalCard> = emptyList(),
    val splits: List<SplitCard> = emptyList(),
    val youAreOwed: BigDecimal = BigDecimal.ZERO,
    val categories: List<CategoryEntity> = emptyList(),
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
