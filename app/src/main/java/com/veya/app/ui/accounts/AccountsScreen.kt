package com.veya.app.ui.accounts

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.veya.app.data.db.entity.AccountType
import com.veya.app.ui.components.AmountKind
import com.veya.app.ui.components.AmountText
import com.veya.app.ui.components.PrimaryButton
import com.veya.app.ui.components.SecondaryButton
import com.veya.app.ui.components.SectionHeader
import com.veya.app.ui.theme.VeyaColors
import com.veya.app.ui.theme.VeyaRadius
import com.veya.app.ui.theme.VeyaSizes
import com.veya.app.ui.theme.VeyaSpacing
import com.veya.app.ui.theme.VeyaType

@Composable
fun AccountsRoute(
    onBack: () -> Unit,
    viewModel: AccountsViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    AccountsScreen(
        state = state,
        onBack = onBack,
        onAdd = viewModel::openAdd,
        onEdit = viewModel::openEdit,
        onDismissEditor = viewModel::dismissEditor,
        onName = viewModel::setName,
        onBank = viewModel::setBank,
        onLast4 = viewModel::setLast4,
        onType = viewModel::setType,
        onSave = viewModel::save,
        onRequestDelete = viewModel::requestDelete,
        onDismissDelete = viewModel::dismissDelete,
        onDeleteWithTx = viewModel::deleteWithTransactions,
        onDeleteMove = viewModel::deleteAndMove,
    )
}

@Composable
fun AccountsScreen(
    state: AccountsUiState,
    onBack: () -> Unit,
    onAdd: () -> Unit,
    onEdit: (AccountCard) -> Unit,
    onDismissEditor: () -> Unit,
    onName: (String) -> Unit,
    onBank: (String) -> Unit,
    onLast4: (String) -> Unit,
    onType: (AccountType) -> Unit,
    onSave: () -> Unit,
    onRequestDelete: (String) -> Unit,
    onDismissDelete: () -> Unit,
    onDeleteWithTx: () -> Unit,
    onDeleteMove: (String) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = VeyaSpacing.screenHorizontal)
            .padding(bottom = VeyaSpacing.xl),
    ) {
        SecondaryButton(label = "Back", onClick = onBack)
        Spacer(Modifier.height(VeyaSpacing.md))
        SectionHeader(title = "Accounts", rightLabel = "Add", onRightClick = onAdd)
        Text(
            text = "This period · ${state.periodLabel}",
            style = VeyaType.caption.copy(color = VeyaColors.text3),
        )
        Spacer(Modifier.height(VeyaSpacing.md))
        if (state.cards.isEmpty()) {
            Text(text = "No accounts yet.", style = VeyaType.body.copy(color = VeyaColors.text2))
        }
        state.cards.forEach { card ->
            AccountCardView(card = card, onClick = { onEdit(card) })
            Spacer(Modifier.height(VeyaSpacing.md))
        }
    }

    if (state.showEditor) {
        AccountEditorSheet(
            state = state,
            onDismiss = onDismissEditor,
            onName = onName,
            onBank = onBank,
            onLast4 = onLast4,
            onType = onType,
            onSave = onSave,
            onDelete = { state.editingId?.let(onRequestDelete) },
        )
    }
    if (state.showDelete) {
        DeleteAccountSheet(
            moveTargets = state.moveTargets,
            onDismiss = onDismissDelete,
            onDeleteWithTx = onDeleteWithTx,
            onDeleteMove = onDeleteMove,
        )
    }
}

@Composable
private fun AccountCardView(card: AccountCard, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(VeyaColors.surface, RoundedCornerShape(VeyaRadius.card))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(VeyaSpacing.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(VeyaSizes.touchTarget)
                .clip(CircleShape)
                .background(VeyaColors.surfaceRaised),
        ) {
            Text(text = card.monogram, style = VeyaType.section)
        }
        Spacer(Modifier.size(VeyaSpacing.md))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = card.name, style = VeyaType.section)
            Text(
                text = buildString {
                    append(card.typeLabel)
                    if (!card.last4.isNullOrBlank()) append(" · ••${card.last4}")
                },
                style = VeyaType.caption.copy(color = VeyaColors.text3),
            )
            Spacer(Modifier.height(VeyaSpacing.xs))
            Row(horizontalArrangement = Arrangement.spacedBy(VeyaSpacing.lg)) {
                Column {
                    Text(text = "Spent", style = VeyaType.caption.copy(color = VeyaColors.text3))
                    AmountText(amount = card.spent, kind = AmountKind.Spending, style = VeyaType.caption)
                }
                Column {
                    Text(text = "Received", style = VeyaType.caption.copy(color = VeyaColors.text3))
                    AmountText(amount = card.received, kind = AmountKind.Income, style = VeyaType.caption)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AccountEditorSheet(
    state: AccountsUiState,
    onDismiss: () -> Unit,
    onName: (String) -> Unit,
    onBank: (String) -> Unit,
    onLast4: (String) -> Unit,
    onType: (AccountType) -> Unit,
    onSave: () -> Unit,
    onDelete: () -> Unit,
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
                text = if (state.editingId == null) "Add account" else "Edit account",
                style = VeyaType.title,
            )
            Spacer(Modifier.height(VeyaSpacing.md))
            Field("Name", state.name, onName)
            Spacer(Modifier.height(VeyaSpacing.sm))
            Field("Bank", state.bank, onBank)
            Spacer(Modifier.height(VeyaSpacing.sm))
            Field("Last 4 digits", state.last4, onLast4)
            Spacer(Modifier.height(VeyaSpacing.sm))
            Text(text = "Type", style = VeyaType.caption.copy(color = VeyaColors.text3))
            AccountType.entries.forEach { type ->
                Text(
                    text = type.name,
                    style = VeyaType.body.copy(
                        color = if (type == state.type) VeyaColors.accent else VeyaColors.text2,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(role = Role.Button) { onType(type) }
                        .padding(vertical = VeyaSpacing.xs),
                )
            }
            Spacer(Modifier.height(VeyaSpacing.lg))
            PrimaryButton(label = "Save", onClick = onSave)
            if (state.editingId != null) {
                Spacer(Modifier.height(VeyaSpacing.sm))
                SecondaryButton(label = "Delete account", onClick = onDelete)
            }
            Spacer(Modifier.height(VeyaSpacing.sm))
            SecondaryButton(label = "Cancel", onClick = onDismiss)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DeleteAccountSheet(
    moveTargets: List<AccountCard>,
    onDismiss: () -> Unit,
    onDeleteWithTx: () -> Unit,
    onDeleteMove: (String) -> Unit,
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
            Text(text = "Delete account", style = VeyaType.title)
            Spacer(Modifier.height(VeyaSpacing.sm))
            Text(
                text = "What should happen to its transactions?",
                style = VeyaType.body.copy(color = VeyaColors.text2),
            )
            Spacer(Modifier.height(VeyaSpacing.md))
            PrimaryButton(label = "Delete them too", onClick = onDeleteWithTx)
            Spacer(Modifier.height(VeyaSpacing.sm))
            moveTargets.forEach { target ->
                SecondaryButton(
                    label = "Move to ${target.name}",
                    onClick = { onDeleteMove(target.id) },
                )
                Spacer(Modifier.height(VeyaSpacing.sm))
            }
            SecondaryButton(label = "Cancel", onClick = onDismiss)
        }
    }
}

@Composable
private fun Field(label: String, value: String, onValueChange: (String) -> Unit) {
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
