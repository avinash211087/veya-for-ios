package com.veya.app.ui.activity

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.veya.app.R
import com.veya.app.ui.components.EmptyState
import com.veya.app.ui.components.SecureFlagEffect
import com.veya.app.ui.theme.VeyaColors
import com.veya.app.ui.theme.VeyaRadius
import com.veya.app.ui.theme.VeyaSpacing
import com.veya.app.ui.theme.VeyaType
import com.veya.app.ui.theme.VeyaSizes
import com.veya.app.ui.theme.veyaStaggerEnter
import kotlinx.coroutines.launch

@Composable
fun ActivityRoute(
    onAdd: () -> Unit,
    onOpenTransaction: (String) -> Unit,
    viewModel: ActivityViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    ActivityScreen(
        state = state,
        onAdd = onAdd,
        onOpenTransaction = onOpenTransaction,
        onSelectAccount = viewModel::selectAccount,
        onToggleCategory = viewModel::toggleCategory,
        onSelectType = viewModel::selectType,
        onOpenFilterSheet = viewModel::openFilterSheet,
        onDismissFilterSheet = viewModel::dismissFilterSheet,
        onApplySheetFilters = viewModel::applySheetFilters,
        onClearSheetFilters = viewModel::clearSheetFilters,
        onDelete = viewModel::deleteTransaction,
        onUndoDelete = viewModel::undoDelete,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActivityScreen(
    state: ActivityUiState,
    onAdd: () -> Unit,
    onOpenTransaction: (String) -> Unit,
    onSelectAccount: (String?) -> Unit,
    onToggleCategory: (String) -> Unit,
    onSelectType: (ActivityTypeFilter) -> Unit,
    onOpenFilterSheet: () -> Unit,
    onDismissFilterSheet: () -> Unit,
    onApplySheetFilters: (java.time.LocalDate?, java.time.LocalDate?, java.math.BigDecimal?, java.math.BigDecimal?) -> Unit,
    onClearSheetFilters: () -> Unit,
    onDelete: (String, () -> Unit) -> Unit,
    onUndoDelete: () -> Unit,
) {
    SecureFlagEffect()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = VeyaSpacing.screenHorizontal),
        ) {
            Text(
                text = stringResource(R.string.nav_activity),
                style = VeyaType.largeTitle,
                modifier = Modifier
                    .veyaStaggerEnter(0)
                    .padding(vertical = VeyaSpacing.md),
            )

            if (!state.hasAnyTransactions) {
                EmptyState(
                    message = stringResource(R.string.nothing_here_yet),
                    actionLabel = stringResource(R.string.add_manually),
                    onAction = onAdd,
                )
            } else {
                FilterChipRow(
                    state = state,
                    onSelectAccount = onSelectAccount,
                    onToggleCategory = onToggleCategory,
                    onSelectType = onSelectType,
                    onOpenFilterSheet = onOpenFilterSheet,
                )
                Spacer(Modifier.height(VeyaSpacing.sm))

                if (state.groups.isEmpty()) {
                    Text(
                        text = "No transactions match these filters.",
                        style = VeyaType.body.copy(color = VeyaColors.text2),
                        modifier = Modifier.padding(top = VeyaSpacing.md),
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = VeyaSpacing.scrollBottomClearance),
                    ) {
                        state.groups.forEach { group ->
                            item(key = "h-${group.date}") {
                                TxDayHeader(group = group)
                            }
                            items(group.rows, key = { it.id }) { row ->
                                val dismissState = rememberSwipeToDismissBoxState(
                                    confirmValueChange = { value ->
                                        if (value == SwipeToDismissBoxValue.EndToStart) {
                                            onDelete(row.id) {
                                                scope.launch {
                                                    val result = snackbarHostState.showSnackbar(
                                                        message = "Transaction deleted",
                                                        actionLabel = "Undo",
                                                        duration = SnackbarDuration.Short,
                                                    )
                                                    if (result == SnackbarResult.ActionPerformed) {
                                                        onUndoDelete()
                                                    }
                                                }
                                            }
                                            true
                                        } else {
                                            false
                                        }
                                    },
                                )
                                SwipeToDismissBox(
                                    state = dismissState,
                                    enableDismissFromStartToEnd = false,
                                    backgroundContent = {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(VeyaColors.danger.copy(alpha = 0.25f))
                                                .padding(horizontal = VeyaSpacing.md),
                                            contentAlignment = Alignment.CenterEnd,
                                        ) {
                                            Text(
                                                text = "Delete",
                                                style = VeyaType.caption.copy(color = VeyaColors.danger),
                                            )
                                        }
                                    },
                                ) {
                                    TxRow(
                                        row = row,
                                        onClick = { onOpenTransaction(row.id) },
                                        modifier = Modifier.background(VeyaColors.bg),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = VeyaSpacing.scrollBottomClearance),
        )
    }

    if (state.showFilterSheet) {
        ActivityFilterSheet(
            filters = state.filters,
            onDismiss = onDismissFilterSheet,
            onApply = onApplySheetFilters,
            onClear = onClearSheetFilters,
        )
    }
}

@Composable
private fun FilterChipRow(
    state: ActivityUiState,
    onSelectAccount: (String?) -> Unit,
    onToggleCategory: (String) -> Unit,
    onSelectType: (ActivityTypeFilter) -> Unit,
    onOpenFilterSheet: () -> Unit,
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(VeyaSpacing.xs),
        ) {
            FilterChip(
                label = "All accounts",
                selected = state.filters.accountId == null,
                onClick = { onSelectAccount(null) },
            )
            state.accounts.forEach { account ->
                FilterChip(
                    label = account.name,
                    selected = state.filters.accountId == account.id,
                    onClick = { onSelectAccount(account.id) },
                )
            }
        }
        Spacer(Modifier.height(VeyaSpacing.xs))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(VeyaSpacing.xs),
        ) {
            ActivityTypeFilter.entries.forEach { type ->
                FilterChip(
                    label = when (type) {
                        ActivityTypeFilter.All -> "All"
                        ActivityTypeFilter.Spent -> "Spent"
                        ActivityTypeFilter.Received -> "Received"
                    },
                    selected = state.filters.type == type,
                    onClick = { onSelectType(type) },
                )
            }
            state.categories.filter { it.kind != com.veya.app.data.db.entity.CategoryKind.Transfer }.forEach { cat ->
                FilterChip(
                    label = cat.name,
                    selected = cat.id in state.filters.categoryIds,
                    onClick = { onToggleCategory(cat.id) },
                )
            }
            FilterChip(
                label = if (state.filters.hasSheetFilters) "Dates · amounts ●" else "Dates · amounts",
                selected = state.filters.hasSheetFilters,
                onClick = onOpenFilterSheet,
            )
        }
    }
}

@Composable
private fun FilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(VeyaRadius.pill)
    Text(
        text = label,
        style = VeyaType.caption.copy(
            color = if (selected) VeyaColors.primaryButtonText else VeyaColors.text2,
        ),
        modifier = Modifier
            .clip(shape)
            .background(if (selected) VeyaColors.primaryButton else VeyaColors.surfaceRaised)
            .border(VeyaSizes.strokeHairline, VeyaColors.stroke, shape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = VeyaSpacing.sm, vertical = VeyaSpacing.xs),
    )
}
