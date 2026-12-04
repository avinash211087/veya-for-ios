package com.veya.app.ui.plan

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.veya.app.R
import com.veya.app.data.money.MoneyFormat
import com.veya.app.ui.components.AmountKind
import com.veya.app.ui.components.AmountText
import com.veya.app.ui.components.SecondaryButton
import com.veya.app.ui.components.SectionHeader
import com.veya.app.ui.components.SecureFlagEffect
import com.veya.app.ui.components.SegmentedControl
import com.veya.app.ui.components.VProgressBar
import com.veya.app.ui.theme.CategoryTint
import com.veya.app.ui.theme.VeyaColors
import com.veya.app.ui.theme.VeyaRadius
import com.veya.app.ui.theme.VeyaSizes
import com.veya.app.ui.theme.VeyaSpacing
import com.veya.app.ui.theme.VeyaType
import com.veya.app.ui.theme.veyaStaggerEnter

@Composable
fun PlanRoute(
    viewModel: PlanViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    PlanScreen(
        state = state,
        onSelectSegment = viewModel::selectSegment,
        onAddBudget = viewModel::openNewBudget,
        onEditBudget = viewModel::openEditBudget,
        onDismissBudget = viewModel::dismissBudgetSheet,
        onBudgetCategory = viewModel::setBudgetCategory,
        onBudgetAmount = viewModel::setBudgetAmount,
        onSaveBudget = viewModel::saveBudget,
        onMarkPaid = viewModel::markBillPaid,
        onAddSuggestion = viewModel::addSuggestedBill,
        onAddGoal = viewModel::openAddGoal,
        onDismissGoalAdd = viewModel::dismissGoalAdd,
        onGoalName = viewModel::setNewGoalName,
        onGoalTarget = viewModel::setNewGoalTarget,
        onGoalDeadline = viewModel::setNewGoalDeadline,
        onSaveGoal = viewModel::saveNewGoal,
        onAddMoney = viewModel::openAddMoney,
        onDismissGoalMoney = viewModel::dismissGoalMoney,
        onGoalMoneyAmount = viewModel::setGoalMoneyAmount,
        onSaveGoalMoney = viewModel::saveGoalMoney,
        onAddSplit = viewModel::openAddSplit,
        onDismissSplit = viewModel::dismissSplitSheet,
        onSplitTitle = viewModel::setNewSplitTitle,
        onSplitTotal = viewModel::setNewSplitTotal,
        onSplitOther = viewModel::setNewSplitOtherName,
        onSaveSplit = viewModel::saveNewSplit,
        onToggleSettled = viewModel::toggleSettled,
    )
}

@Composable
fun PlanScreen(
    state: PlanUiState,
    onSelectSegment: (Int) -> Unit,
    onAddBudget: () -> Unit,
    onEditBudget: (BudgetCard) -> Unit,
    onDismissBudget: () -> Unit,
    onBudgetCategory: (String?) -> Unit,
    onBudgetAmount: (String) -> Unit,
    onSaveBudget: () -> Unit,
    onMarkPaid: (String) -> Unit,
    onAddSuggestion: (BillSuggestion) -> Unit,
    onAddGoal: () -> Unit,
    onDismissGoalAdd: () -> Unit,
    onGoalName: (String) -> Unit,
    onGoalTarget: (String) -> Unit,
    onGoalDeadline: (String) -> Unit,
    onSaveGoal: () -> Unit,
    onAddMoney: (String) -> Unit,
    onDismissGoalMoney: () -> Unit,
    onGoalMoneyAmount: (String) -> Unit,
    onSaveGoalMoney: () -> Unit,
    onAddSplit: () -> Unit,
    onDismissSplit: () -> Unit,
    onSplitTitle: (String) -> Unit,
    onSplitTotal: (String) -> Unit,
    onSplitOther: (String) -> Unit,
    onSaveSplit: () -> Unit,
    onToggleSettled: (String, String) -> Unit,
) {
    SecureFlagEffect()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = VeyaSpacing.screenHorizontal),
    ) {
        Text(
            text = stringResource(R.string.nav_plan),
            style = VeyaType.largeTitle,
            modifier = Modifier
                .veyaStaggerEnter(0)
                .padding(vertical = VeyaSpacing.md),
        )
        SegmentedControl(
            options = listOf("Budgets", "Bills", "Goals", "Splits"),
            selectedIndex = state.segment.ordinal,
            onSelect = onSelectSegment,
            modifier = Modifier.veyaStaggerEnter(1),
        )
        Spacer(Modifier.height(VeyaSpacing.md))
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(bottom = VeyaSpacing.scrollBottomClearance),
        ) {
            when (state.segment) {
                PlanSegment.Budgets -> BudgetsSegment(
                    state = state,
                    onAdd = onAddBudget,
                    onEdit = onEditBudget,
                )
                PlanSegment.Bills -> BillsSegment(
                    state = state,
                    onMarkPaid = onMarkPaid,
                    onAddSuggestion = onAddSuggestion,
                )
                PlanSegment.Goals -> GoalsSegment(
                    state = state,
                    onAdd = onAddGoal,
                    onAddMoney = onAddMoney,
                )
                PlanSegment.Splits -> SplitsSegment(
                    state = state,
                    onAdd = onAddSplit,
                    onToggleSettled = onToggleSettled,
                )
            }
        }
    }

    if (state.showBudgetSheet) {
        BudgetEditSheet(
            state = state,
            onDismiss = onDismissBudget,
            onCategory = onBudgetCategory,
            onAmount = onBudgetAmount,
            onSave = onSaveBudget,
        )
    }
    if (state.showGoalAddSheet) {
        GoalAddSheet(
            state = state,
            onDismiss = onDismissGoalAdd,
            onName = onGoalName,
            onTarget = onGoalTarget,
            onDeadline = onGoalDeadline,
            onSave = onSaveGoal,
        )
    }
    if (state.showGoalMoneySheet) {
        GoalMoneySheet(
            state = state,
            onDismiss = onDismissGoalMoney,
            onAmount = onGoalMoneyAmount,
            onSave = onSaveGoalMoney,
        )
    }
    if (state.showSplitSheet) {
        SplitAddSheet(
            state = state,
            onDismiss = onDismissSplit,
            onTitle = onSplitTitle,
            onTotal = onSplitTotal,
            onOtherName = onSplitOther,
            onSave = onSaveSplit,
        )
    }
}

@Composable
private fun BudgetsSegment(
    state: PlanUiState,
    onAdd: () -> Unit,
    onEdit: (BudgetCard) -> Unit,
) {
    SectionHeader(title = "Budgets", rightLabel = "Add", onRightClick = onAdd)
    Spacer(Modifier.height(VeyaSpacing.sm))
    if (state.budgets.isEmpty()) {
        Text(
            text = "No budgets yet — set an overall or category amount.",
            style = VeyaType.body.copy(color = VeyaColors.text2),
        )
        return
    }
    state.budgets.forEach { card ->
        BudgetCardView(card = card, onClick = { onEdit(card) })
        Spacer(Modifier.height(VeyaSpacing.md))
    }
}

@Composable
private fun BudgetCardView(
    card: BudgetCard,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(VeyaColors.surface, RoundedCornerShape(VeyaRadius.card))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(VeyaSpacing.md),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = card.title,
                style = VeyaType.section.copy(
                    color = card.colourToken?.let { CategoryTint.forToken(it) } ?: VeyaColors.text,
                ),
            )
            Text(text = card.periodLabel, style = VeyaType.caption.copy(color = VeyaColors.text3))
        }
        Spacer(Modifier.height(VeyaSpacing.sm))
        VProgressBar(spent = card.spent, budget = card.amount)
        Spacer(Modifier.height(VeyaSpacing.sm))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column {
                Text(text = "Spent", style = VeyaType.caption.copy(color = VeyaColors.text3))
                AmountText(amount = card.spent, kind = AmountKind.Spending, style = VeyaType.body)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(text = "Budget", style = VeyaType.caption.copy(color = VeyaColors.text3))
                AmountText(amount = card.amount, kind = AmountKind.Spending, style = VeyaType.body)
            }
        }
        Spacer(Modifier.height(VeyaSpacing.xs))
        val leftLabel = if (card.remaining.signum() >= 0) {
            "${MoneyFormat.formatInrWithSymbol(card.remaining)} left"
        } else {
            "${MoneyFormat.formatInrWithSymbol(card.remaining.abs())} over"
        }
        Text(
            text = leftLabel,
            style = VeyaType.caption.copy(
                color = if (card.remaining.signum() >= 0) VeyaColors.accent else VeyaColors.danger,
            ),
        )
    }
}

@Composable
private fun BillsSegment(
    state: PlanUiState,
    onMarkPaid: (String) -> Unit,
    onAddSuggestion: (BillSuggestion) -> Unit,
) {
    if (state.suggestions.isNotEmpty()) {
        SectionHeader(title = "Suggestions")
        Spacer(Modifier.height(VeyaSpacing.sm))
        state.suggestions.forEach { suggestion ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(VeyaColors.surface, RoundedCornerShape(VeyaRadius.card))
                    .padding(VeyaSpacing.md),
            ) {
                Text(
                    text = "Looks like a monthly bill — add it?",
                    style = VeyaType.caption.copy(color = VeyaColors.text2),
                )
                Spacer(Modifier.height(VeyaSpacing.xs))
                Text(text = suggestion.merchant, style = VeyaType.section)
                AmountText(
                    amount = suggestion.amount,
                    kind = AmountKind.Spending,
                    style = VeyaType.body,
                )
                Spacer(Modifier.height(VeyaSpacing.sm))
                SecondaryButton(label = "Add bill", onClick = { onAddSuggestion(suggestion) })
            }
            Spacer(Modifier.height(VeyaSpacing.md))
        }
    }

    SectionHeader(title = "Upcoming")
    Spacer(Modifier.height(VeyaSpacing.sm))
    if (state.bills.isEmpty()) {
        Text(
            text = "No bills yet.",
            style = VeyaType.body.copy(color = VeyaColors.text2),
        )
        return
    }
    state.bills.forEach { bill ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(VeyaColors.surface, RoundedCornerShape(VeyaRadius.card))
                .padding(VeyaSpacing.md),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = bill.name, style = VeyaType.section)
                    Text(
                        text = bill.dueLabel,
                        style = VeyaType.caption.copy(color = VeyaColors.text2),
                    )
                    if (bill.autopay) {
                        Text(
                            text = "Autopay",
                            style = VeyaType.caption.copy(color = VeyaColors.accent),
                        )
                    }
                }
                AmountText(amount = bill.amount, kind = AmountKind.Spending, style = VeyaType.body)
            }
            Spacer(Modifier.height(VeyaSpacing.sm))
            SecondaryButton(label = "Mark paid", onClick = { onMarkPaid(bill.id) })
        }
        Spacer(Modifier.height(VeyaSpacing.md))
    }
}

@Composable
private fun GoalsSegment(
    state: PlanUiState,
    onAdd: () -> Unit,
    onAddMoney: (String) -> Unit,
) {
    SectionHeader(title = "Goals", rightLabel = "Add", onRightClick = onAdd)
    Spacer(Modifier.height(VeyaSpacing.sm))
    if (state.goals.isEmpty()) {
        Text(
            text = "No goals yet.",
            style = VeyaType.body.copy(color = VeyaColors.text2),
        )
        return
    }
    state.goals.forEach { goal ->
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(VeyaColors.surface, RoundedCornerShape(VeyaRadius.card))
                .padding(VeyaSpacing.md),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            GoalRing(progress = goal.progress)
            Spacer(Modifier.size(VeyaSpacing.md))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = goal.name, style = VeyaType.section)
                Text(
                    text = "${MoneyFormat.formatInrWithSymbol(goal.saved)} / ${MoneyFormat.formatInrWithSymbol(goal.target)}",
                    style = VeyaType.caption.copy(color = VeyaColors.text2),
                )
                goal.deadline?.let {
                    Text(
                        text = "By $it",
                        style = VeyaType.caption.copy(color = VeyaColors.text3),
                    )
                }
                goal.monthlyNeeded?.let { monthly ->
                    Text(
                        text = "${MoneyFormat.formatInrWithSymbol(monthly)} a month to reach it",
                        style = VeyaType.caption.copy(color = VeyaColors.accent),
                    )
                }
                Spacer(Modifier.height(VeyaSpacing.sm))
                SecondaryButton(label = "Add money", onClick = { onAddMoney(goal.id) })
            }
        }
        Spacer(Modifier.height(VeyaSpacing.md))
    }
}

@Composable
private fun GoalRing(progress: Float) {
    Canvas(modifier = Modifier.size(VeyaSizes.progressRing)) {
        val stroke = VeyaSizes.progressRingStroke.toPx()
        drawArc(
            color = VeyaColors.surfaceRaised,
            startAngle = -90f,
            sweepAngle = 360f,
            useCenter = false,
            style = Stroke(width = stroke, cap = StrokeCap.Round),
            size = Size(size.minDimension, size.minDimension),
            topLeft = Offset.Zero,
        )
        drawArc(
            color = VeyaColors.accent,
            startAngle = -90f,
            sweepAngle = 360f * progress.coerceIn(0f, 1f),
            useCenter = false,
            style = Stroke(width = stroke, cap = StrokeCap.Round),
            size = Size(size.minDimension, size.minDimension),
            topLeft = Offset.Zero,
        )
    }
}

@Composable
private fun SplitsSegment(
    state: PlanUiState,
    onAdd: () -> Unit,
    onToggleSettled: (String, String) -> Unit,
) {
    if (state.youAreOwed.signum() > 0) {
        Text(
            text = "You are owed ${MoneyFormat.formatInrWithSymbol(state.youAreOwed)}",
            style = VeyaType.section.copy(color = VeyaColors.accent),
        )
        Spacer(Modifier.height(VeyaSpacing.md))
    }
    SectionHeader(title = "Splits", rightLabel = "Add", onRightClick = onAdd)
    Spacer(Modifier.height(VeyaSpacing.sm))
    if (state.splits.isEmpty()) {
        Text(
            text = "No shared expenses yet.",
            style = VeyaType.body.copy(color = VeyaColors.text2),
        )
        return
    }
    state.splits.forEach { split ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(VeyaColors.surface, RoundedCornerShape(VeyaRadius.card))
                .padding(VeyaSpacing.md),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(text = split.title, style = VeyaType.section)
                AmountText(amount = split.total, kind = AmountKind.Spending, style = VeyaType.body)
            }
            Text(
                text = split.date.toString(),
                style = VeyaType.caption.copy(color = VeyaColors.text3),
            )
            Spacer(Modifier.height(VeyaSpacing.sm))
            split.people.forEach { person ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(role = Role.Button) {
                            onToggleSettled(split.id, person.name)
                        }
                        .padding(vertical = VeyaSpacing.xs),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "${person.name}${if (person.settled) " · settled" else ""}",
                        style = VeyaType.body.copy(
                            color = if (person.settled) VeyaColors.text3 else VeyaColors.text,
                        ),
                    )
                    Text(
                        text = MoneyFormat.formatInrWithSymbol(person.share),
                        style = VeyaType.body.copy(color = VeyaColors.text2),
                    )
                }
            }
        }
        Spacer(Modifier.height(VeyaSpacing.md))
    }
}
