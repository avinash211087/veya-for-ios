package com.veya.app.ui.plan

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.veya.app.ui.components.PrimaryButton
import com.veya.app.ui.components.SecondaryButton
import com.veya.app.ui.theme.VeyaColors
import com.veya.app.ui.theme.VeyaRadius
import com.veya.app.ui.theme.VeyaSpacing
import com.veya.app.ui.theme.VeyaType
import com.veya.app.ui.theme.VeyaSizes
import com.veya.app.ui.theme.veyaStaggerEnter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BudgetEditSheet(
    state: PlanUiState,
    onDismiss: () -> Unit,
    onCategory: (String?) -> Unit,
    onAmount: (String) -> Unit,
    onSave: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = VeyaColors.glass,
        tonalElevation = 0.dp,
    ) {
        com.veya.app.ui.components.WindowBlurEffect()
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = VeyaSpacing.screenHorizontal)
                .padding(bottom = VeyaSpacing.xl),
        ) {
            Text(
                text = if (state.editingBudgetId == null) "Add budget" else "Edit budget",
                style = VeyaType.title,
                modifier = Modifier.veyaStaggerEnter(0),
            )
            Spacer(Modifier.height(VeyaSpacing.md))
            Column(modifier = Modifier.veyaStaggerEnter(1)) {
            Text(text = "Scope", style = VeyaType.caption.copy(color = VeyaColors.text3))
            Spacer(Modifier.height(VeyaSpacing.xs))
            CategoryChip(
                label = "Overall",
                selected = state.editingBudgetCategoryId == null,
                onClick = { onCategory(null) },
            )
            state.categories.forEach { cat ->
                Spacer(Modifier.height(VeyaSpacing.xs))
                CategoryChip(
                    label = cat.name,
                    selected = state.editingBudgetCategoryId == cat.id,
                    onClick = { onCategory(cat.id) },
                )
            }
            Spacer(Modifier.height(VeyaSpacing.md))
            PlanField(
                label = "Amount (₹)",
                value = state.editingBudgetAmount,
                onValueChange = onAmount,
            )
            Spacer(Modifier.height(VeyaSpacing.lg))
            PrimaryButton(label = "Save", onClick = onSave)
            Spacer(Modifier.height(VeyaSpacing.sm))
            SecondaryButton(label = "Cancel", onClick = onDismiss)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoalAddSheet(
    state: PlanUiState,
    onDismiss: () -> Unit,
    onName: (String) -> Unit,
    onTarget: (String) -> Unit,
    onDeadline: (String) -> Unit,
    onSave: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = VeyaColors.glass,
        tonalElevation = 0.dp,
    ) {
        com.veya.app.ui.components.WindowBlurEffect()
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = VeyaSpacing.screenHorizontal)
                .padding(bottom = VeyaSpacing.xl),
        ) {
            Text(
                text = "New goal",
                style = VeyaType.title,
                modifier = Modifier.veyaStaggerEnter(0),
            )
            Spacer(Modifier.height(VeyaSpacing.md))
            Column(modifier = Modifier.veyaStaggerEnter(1)) {
                PlanField(label = "Name", value = state.newGoalName, onValueChange = onName)
                Spacer(Modifier.height(VeyaSpacing.sm))
                PlanField(label = "Target (₹)", value = state.newGoalTarget, onValueChange = onTarget)
                Spacer(Modifier.height(VeyaSpacing.sm))
                PlanField(
                    label = "Deadline (YYYY-MM-DD, optional)",
                    value = state.newGoalDeadline,
                    onValueChange = onDeadline,
                )
                Spacer(Modifier.height(VeyaSpacing.lg))
                PrimaryButton(label = "Save", onClick = onSave)
                Spacer(Modifier.height(VeyaSpacing.sm))
                SecondaryButton(label = "Cancel", onClick = onDismiss)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoalMoneySheet(
    state: PlanUiState,
    onDismiss: () -> Unit,
    onAmount: (String) -> Unit,
    onSave: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = VeyaColors.glass,
        tonalElevation = 0.dp,
    ) {
        com.veya.app.ui.components.WindowBlurEffect()
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = VeyaSpacing.screenHorizontal)
                .padding(bottom = VeyaSpacing.xl),
        ) {
            Text(
                text = "Add money",
                style = VeyaType.title,
                modifier = Modifier.veyaStaggerEnter(0),
            )
            Spacer(Modifier.height(VeyaSpacing.md))
            Column(modifier = Modifier.veyaStaggerEnter(1)) {
                PlanField(label = "Amount (₹)", value = state.goalMoneyAmount, onValueChange = onAmount)
                Spacer(Modifier.height(VeyaSpacing.lg))
                PrimaryButton(label = "Add", onClick = onSave)
                Spacer(Modifier.height(VeyaSpacing.sm))
                SecondaryButton(label = "Cancel", onClick = onDismiss)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SplitAddSheet(
    state: PlanUiState,
    onDismiss: () -> Unit,
    onTitle: (String) -> Unit,
    onTotal: (String) -> Unit,
    onOtherName: (String) -> Unit,
    onSave: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = VeyaColors.glass,
        tonalElevation = 0.dp,
    ) {
        com.veya.app.ui.components.WindowBlurEffect()
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = VeyaSpacing.screenHorizontal)
                .padding(bottom = VeyaSpacing.xl),
        ) {
            Text(
                text = "New split",
                style = VeyaType.title,
                modifier = Modifier.veyaStaggerEnter(0),
            )
            Spacer(Modifier.height(VeyaSpacing.md))
            Column(modifier = Modifier.veyaStaggerEnter(1)) {
                PlanField(label = "Title", value = state.newSplitTitle, onValueChange = onTitle)
                Spacer(Modifier.height(VeyaSpacing.sm))
                PlanField(label = "Total (₹)", value = state.newSplitTotal, onValueChange = onTotal)
                Spacer(Modifier.height(VeyaSpacing.sm))
                PlanField(
                    label = "Other person",
                    value = state.newSplitOtherName,
                    onValueChange = onOtherName,
                )
                Spacer(Modifier.height(VeyaSpacing.xs))
                Text(
                    text = "Split equally between You and them",
                    style = VeyaType.caption.copy(color = VeyaColors.text3),
                )
                Spacer(Modifier.height(VeyaSpacing.lg))
                PrimaryButton(label = "Save", onClick = onSave)
                Spacer(Modifier.height(VeyaSpacing.sm))
                SecondaryButton(label = "Cancel", onClick = onDismiss)
            }
        }
    }
}

@Composable
private fun CategoryChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Text(
        text = label,
        style = VeyaType.body.copy(
            color = if (selected) VeyaColors.accent else VeyaColors.text2,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .background(
                if (selected) VeyaColors.surfaceRaised else VeyaColors.bg,
                RoundedCornerShape(VeyaRadius.input),
            )
            .clickable(role = Role.Button, onClick = onClick)
            .padding(VeyaSpacing.sm),
    )
}

@Composable
fun PlanField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
) {
    Text(text = label, style = VeyaType.caption.copy(color = VeyaColors.text3))
    Spacer(Modifier.height(VeyaSpacing.xs))
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        textStyle = VeyaType.body.copy(color = VeyaColors.text),
        cursorBrush = SolidColor(VeyaColors.accent),
        modifier = Modifier
            .fillMaxWidth()
            .background(VeyaColors.surfaceRaised, RoundedCornerShape(VeyaRadius.input))
            .border(VeyaSizes.strokeHairline, VeyaColors.stroke, RoundedCornerShape(VeyaRadius.input))
            .padding(VeyaSpacing.md),
    )
}
