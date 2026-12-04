package com.veya.app.ui.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.veya.app.ui.components.AmountKind
import com.veya.app.ui.components.AmountText
import com.veya.app.ui.components.CategoryChip
import com.veya.app.ui.components.SecondaryButton
import com.veya.app.ui.components.SecureFlagEffect
import com.veya.app.ui.theme.VeyaColors
import com.veya.app.ui.theme.VeyaRadius
import com.veya.app.ui.theme.VeyaSpacing
import com.veya.app.ui.theme.VeyaType
import com.veya.app.ui.theme.VeyaSizes
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun TransactionDetailRoute(
    onBack: () -> Unit,
    viewModel: TransactionDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    TransactionDetailScreen(
        state = state,
        onBack = onBack,
        onOpenCategoryPicker = viewModel::openCategoryPicker,
        onDismissCategoryPicker = viewModel::dismissCategoryPicker,
        onChooseCategory = viewModel::chooseCategory,
        onConfirmCategoryChange = viewModel::confirmCategoryChange,
        onDismissApplyAll = viewModel::dismissApplyAll,
        onAlwaysCategorise = viewModel::setAlwaysCategorise,
        onToggleTransfer = viewModel::toggleTransfer,
        onToggleExcluded = viewModel::toggleExcluded,
        onDelete = { viewModel.delete(onBack) },
    )
}

@Composable
fun TransactionDetailScreen(
    state: TransactionDetailUiState,
    onBack: () -> Unit,
    onOpenCategoryPicker: () -> Unit,
    onDismissCategoryPicker: () -> Unit,
    onChooseCategory: (String, String) -> Unit,
    onConfirmCategoryChange: (Boolean) -> Unit,
    onDismissApplyAll: () -> Unit,
    onAlwaysCategorise: (Boolean) -> Unit,
    onToggleTransfer: () -> Unit,
    onToggleExcluded: () -> Unit,
    onDelete: () -> Unit,
) {
    SecureFlagEffect()
    val row = state.row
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

        if (state.missing || row == null) {
            Text(text = "Transaction not found", style = VeyaType.title)
            return
        }

        Row(verticalAlignment = Alignment.Bottom) {
            if (!row.isCredit) {
                Text(text = "−", style = VeyaType.heroAmount)
            }
            AmountText(
                amount = row.amount,
                kind = if (row.isCredit) AmountKind.Income else AmountKind.Spending,
                style = VeyaType.heroAmount,
            )
        }
        Text(
            text = if (row.isCredit) "Received" else "Spent",
            style = VeyaType.caption.copy(color = VeyaColors.text2),
            modifier = Modifier.padding(top = VeyaSpacing.xxs),
        )
        Spacer(Modifier.height(VeyaSpacing.md))
        Text(text = row.merchant, style = VeyaType.title)
        Text(
            text = buildString {
                append(row.date.format(DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH)))
                row.time?.let {
                    append(" · ")
                    append(it.format(DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH)))
                }
            },
            style = VeyaType.body.copy(color = VeyaColors.text2),
            modifier = Modifier.padding(top = VeyaSpacing.xs),
        )
        Text(
            text = row.accountName.ifBlank { "Account" },
            style = VeyaType.caption.copy(color = VeyaColors.text3),
            modifier = Modifier.padding(top = VeyaSpacing.xxs),
        )
        Spacer(Modifier.height(VeyaSpacing.md))
        CategoryChip(name = row.categoryName, onClick = onOpenCategoryPicker)

        if (!row.note.isNullOrBlank()) {
            Spacer(Modifier.height(VeyaSpacing.md))
            Text(text = "Note", style = VeyaType.caption.copy(color = VeyaColors.text2))
            Text(text = row.note, style = VeyaType.body)
        }

        Spacer(Modifier.height(VeyaSpacing.md))
        Text(text = "Bank narration", style = VeyaType.caption.copy(color = VeyaColors.text2))
        SelectionContainer {
            Text(
                text = row.rawNarration,
                style = VeyaType.caption.copy(color = VeyaColors.text3),
            )
        }
        Spacer(Modifier.height(VeyaSpacing.sm))
        Text(
            text = "Source · ${state.sourceLabel}",
            style = VeyaType.caption.copy(color = VeyaColors.text3),
        )

        Spacer(Modifier.height(VeyaSpacing.lg))
        DetailToggleRow(
            label = "Always categorise ${row.merchant} as ${row.categoryName ?: "…"}",
            checked = state.alwaysCategorise,
            enabled = row.categoryId != null,
            onCheckedChange = onAlwaysCategorise,
        )
        Spacer(Modifier.height(VeyaSpacing.sm))
        SecondaryButton(
            label = if (row.isTransfer) "Not a transfer" else "Mark as transfer",
            onClick = onToggleTransfer,
        )
        Spacer(Modifier.height(VeyaSpacing.sm))
        SecondaryButton(
            label = if (row.isExcludedFromStats) "Include in totals" else "Exclude from totals",
            onClick = onToggleExcluded,
        )
        Spacer(Modifier.height(VeyaSpacing.sm))
        SecondaryButton(label = "Delete", onClick = onDelete)
    }

    if (state.showCategoryPicker) {
        CategoryPickerDialog(
            categories = state.categories,
            onDismiss = onDismissCategoryPicker,
            onChoose = onChooseCategory,
        )
    }

    state.pendingApplyAll?.let { pending ->
        AlertDialog(
            onDismissRequest = onDismissApplyAll,
            title = { Text("Apply category?") },
            text = {
                Text("Apply to all past ${pending.merchant} transactions too?")
            },
            confirmButton = {
                TextButton(onClick = { onConfirmCategoryChange(true) }) {
                    Text("All past")
                }
            },
            dismissButton = {
                TextButton(onClick = { onConfirmCategoryChange(false) }) {
                    Text("Only this one")
                }
            },
            containerColor = VeyaColors.surface,
        )
    }
}

@Composable
private fun DetailToggleRow(
    label: String,
    checked: Boolean,
    enabled: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = VeyaType.body,
            modifier = Modifier
                .weight(1f)
                .padding(end = VeyaSpacing.sm),
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
            colors = SwitchDefaults.colors(
                checkedTrackColor = VeyaColors.accent.copy(alpha = 0.5f),
                checkedThumbColor = VeyaColors.accent,
            ),
        )
    }
}

@Composable
private fun CategoryPickerDialog(
    categories: List<com.veya.app.data.db.entity.CategoryEntity>,
    onDismiss: () -> Unit,
    onChoose: (String, String) -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Category") },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(VeyaSpacing.xs),
                modifier = Modifier.verticalScroll(rememberScrollState()),
            ) {
                categories.forEach { cat ->
                    val shape = RoundedCornerShape(VeyaRadius.input)
                    Text(
                        text = cat.name,
                        style = VeyaType.body,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(shape)
                            .background(VeyaColors.surfaceRaised)
                            .border(VeyaSizes.strokeHairline, VeyaColors.stroke, shape)
                            .clickable(role = Role.Button) { onChoose(cat.id, cat.name) }
                            .padding(VeyaSpacing.md),
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
        containerColor = VeyaColors.surface,
    )
}
