package com.veya.app.ui.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.veya.app.data.db.entity.AutoLockDelay
import com.veya.app.ui.components.SecondaryButton
import com.veya.app.ui.theme.VeyaColors
import com.veya.app.ui.theme.VeyaSpacing
import com.veya.app.ui.theme.VeyaType
import com.veya.app.ui.theme.veyaStaggerEnter

@Composable
fun SettingsRoute(
    onBack: () -> Unit,
    onAiSettings: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    SettingsScreen(
        state = state,
        onBack = onBack,
        onAiSettings = onAiSettings,
        onAppLock = viewModel::setAppLock,
        onAutoLock = viewModel::setAutoLock,
        onHideAmounts = viewModel::setHideAmounts,
        onPayday = viewModel::setPayday,
        onFy = viewModel::setFyStart,
        onExport = viewModel::exportCsv,
        onRequestUndo = viewModel::requestUndo,
        onDismissUndo = viewModel::dismissUndo,
        onConfirmUndo = viewModel::confirmUndo,
        onLoadSample = viewModel::loadSample,
        onRemoveSample = viewModel::removeSample,
        onBeginDelete = viewModel::beginDeleteAll,
        onConfirmDelete = viewModel::confirmDeleteAllStep,
        onCancelDelete = viewModel::cancelDeleteAll,
    )
}

@Composable
fun SettingsScreen(
    state: SettingsUiState,
    onBack: () -> Unit,
    onAiSettings: () -> Unit,
    onAppLock: (Boolean) -> Unit,
    onAutoLock: (AutoLockDelay) -> Unit,
    onHideAmounts: (Boolean) -> Unit,
    onPayday: (Int) -> Unit,
    onFy: (Int) -> Unit,
    onExport: () -> Unit,
    onRequestUndo: (String) -> Unit,
    onDismissUndo: () -> Unit,
    onConfirmUndo: () -> Unit,
    onLoadSample: () -> Unit,
    onRemoveSample: () -> Unit,
    onBeginDelete: () -> Unit,
    onConfirmDelete: () -> Unit,
    onCancelDelete: () -> Unit,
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
        Text(
            text = "Settings",
            style = VeyaType.largeTitle,
            modifier = Modifier.veyaStaggerEnter(0),
        )
        Spacer(Modifier.height(VeyaSpacing.xl))

        Column(modifier = Modifier.veyaStaggerEnter(1)) {
            SectionTitle("Security")
            ToggleRow("App lock (biometric)", state.appLock, onAppLock)
            Spacer(Modifier.height(VeyaSpacing.sm))
            Text(text = "Auto-lock delay", style = VeyaType.caption.copy(color = VeyaColors.text3))
            AutoLockDelay.entries.forEach { delay ->
                Text(
                    text = delay.label(),
                    style = VeyaType.body.copy(
                        color = if (delay == state.autoLockDelay) VeyaColors.accent else VeyaColors.text2,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(role = Role.Button) { onAutoLock(delay) }
                        .padding(vertical = VeyaSpacing.xs),
                )
            }
            ToggleRow("Hide amounts", state.hideAmounts, onHideAmounts)
        }

        Spacer(Modifier.height(VeyaSpacing.xl))
        Column(modifier = Modifier.veyaStaggerEnter(2)) {
            SectionTitle("Preferences")
            Text(
                text = "Currency · ${state.currency}",
                style = VeyaType.body.copy(color = VeyaColors.text2),
            )
            Spacer(Modifier.height(VeyaSpacing.sm))
            Text(text = "Financial year", style = VeyaType.caption.copy(color = VeyaColors.text3))
            Text(
                text = if (state.financialYearStartMonth == 4) "April–March" else "Month ${state.financialYearStartMonth}",
                style = VeyaType.body.copy(color = VeyaColors.accent),
                modifier = Modifier
                    .clickable(role = Role.Button) { onFy(4) }
                    .padding(vertical = VeyaSpacing.xs),
            )
            Spacer(Modifier.height(VeyaSpacing.sm))
            Text(text = "Payday", style = VeyaType.caption.copy(color = VeyaColors.text3))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "−",
                    style = VeyaType.title,
                    modifier = Modifier
                        .clickable(role = Role.Button) { onPayday(state.payday - 1) }
                        .padding(VeyaSpacing.sm),
                )
                Text(text = state.payday.toString(), style = VeyaType.section)
                Text(
                    text = "+",
                    style = VeyaType.title,
                    modifier = Modifier
                        .clickable(role = Role.Button) { onPayday(state.payday + 1) }
                        .padding(VeyaSpacing.sm),
                )
            }
        }

        Spacer(Modifier.height(VeyaSpacing.xl))
        Column(modifier = Modifier.veyaStaggerEnter(3)) {
            SectionTitle("AI")
            Text(
                text = "Gemini settings",
                style = VeyaType.section.copy(color = VeyaColors.accent),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(role = Role.Button, onClick = onAiSettings)
                    .padding(vertical = VeyaSpacing.sm),
            )
        }

        Spacer(Modifier.height(VeyaSpacing.xl))
        Column(modifier = Modifier.veyaStaggerEnter(4)) {
            SectionTitle("Data")
            SecondaryButton(label = "Export CSV", onClick = onExport)
            Spacer(Modifier.height(VeyaSpacing.md))
            Text(text = "Import history", style = VeyaType.caption.copy(color = VeyaColors.text3))
            if (state.importHistory.isEmpty()) {
                Text(text = "No imports yet.", style = VeyaType.body.copy(color = VeyaColors.text2))
            } else {
                state.importHistory.forEach { row ->
                    Column(modifier = Modifier.padding(vertical = VeyaSpacing.sm)) {
                        Text(text = row.title, style = VeyaType.body)
                        Text(text = row.subtitle, style = VeyaType.caption.copy(color = VeyaColors.text3))
                        if (row.canUndo) {
                            Text(
                                text = "Undo import",
                                style = VeyaType.caption.copy(color = VeyaColors.danger),
                                modifier = Modifier
                                    .clickable(role = Role.Button) { onRequestUndo(row.id) }
                                    .padding(top = VeyaSpacing.xs),
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(VeyaSpacing.md))
            if (state.sampleLoaded) {
                SecondaryButton(label = "Remove sample data", onClick = onRemoveSample)
            } else {
                SecondaryButton(label = "Load sample data", onClick = onLoadSample)
            }
            Spacer(Modifier.height(VeyaSpacing.sm))
            SecondaryButton(label = "Delete all data", onClick = onBeginDelete)
        }

        Spacer(Modifier.height(VeyaSpacing.xl))
        Column(modifier = Modifier.veyaStaggerEnter(5)) {
            SectionTitle("About")
            Text(
                text = "veya ${state.versionName}",
                style = VeyaType.body.copy(color = VeyaColors.text2),
            )
            Text(
                text = "Private finance, on this phone. No analytics, no account, no cloud of your money.",
                style = VeyaType.caption.copy(color = VeyaColors.text3),
            )
            state.statusMessage?.let {
                Spacer(Modifier.height(VeyaSpacing.md))
                Text(text = it, style = VeyaType.caption.copy(color = VeyaColors.text2))
            }
        }
    }

    if (state.confirmUndoBatchId != null) {
        AlertDialog(
            onDismissRequest = onDismissUndo,
            title = {
                Text(
                    text = "Undo import?",
                    modifier = Modifier.veyaStaggerEnter(0, key = "undo"),
                )
            },
            text = {
                Text(
                    text = "This removes every transaction from this statement.",
                    modifier = Modifier.veyaStaggerEnter(1, key = "undo"),
                )
            },
            confirmButton = {
                TextButton(onClick = onConfirmUndo) { Text("Undo import") }
            },
            dismissButton = {
                TextButton(onClick = onDismissUndo) { Text("Cancel") }
            },
            containerColor = VeyaColors.surface,
        )
    }

    if (state.deleteStep > 0) {
        AlertDialog(
            onDismissRequest = onCancelDelete,
            title = {
                Text(
                    text = if (state.deleteStep == 1) "Delete all data?" else "Really delete everything?",
                    modifier = Modifier.veyaStaggerEnter(0, key = "delete-${state.deleteStep}"),
                )
            },
            text = {
                Text(
                    text = if (state.deleteStep == 1) {
                        "This clears accounts, transactions, budgets, bills, goals and splits on this phone."
                    } else {
                        "This cannot be undone. Export CSV first if you need a copy."
                    },
                    modifier = Modifier.veyaStaggerEnter(1, key = "delete-${state.deleteStep}"),
                )
            },
            confirmButton = {
                TextButton(onClick = onConfirmDelete) {
                    Text(if (state.deleteStep == 1) "Continue" else "Delete all data")
                }
            },
            dismissButton = {
                TextButton(onClick = onCancelDelete) { Text("Cancel") }
            },
            containerColor = VeyaColors.surface,
        )
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text = text, style = VeyaType.section)
    Spacer(Modifier.height(VeyaSpacing.sm))
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = label, style = VeyaType.body, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

private fun AutoLockDelay.label(): String = when (this) {
    AutoLockDelay.Immediately -> "Immediately"
    AutoLockDelay.OneMinute -> "1 minute"
    AutoLockDelay.FiveMinutes -> "5 minutes"
    AutoLockDelay.FifteenMinutes -> "15 minutes"
}
