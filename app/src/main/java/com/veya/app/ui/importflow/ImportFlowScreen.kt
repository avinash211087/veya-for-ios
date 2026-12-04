package com.veya.app.ui.importflow

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.veya.app.ui.components.SecureFlagEffect
import com.veya.app.ui.theme.VeyaSpacing

@Composable
fun ImportFlowRoute(
    onBack: () -> Unit,
    onSeeDashboard: () -> Unit,
    viewModel: ImportFlowViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri: Uri? ->
        if (uri != null) viewModel.onFilePicked(uri)
    }

    ImportFlowScreen(
        state = state,
        onBack = onBack,
        onSeeDashboard = onSeeDashboard,
        onSelectBank = viewModel::selectBank,
        onBrowse = {
            picker.launch(arrayOf("application/pdf", "text/csv", "text/comma-separated-values", "text/plain"))
        },
        onPasswordChange = viewModel::setPassword,
        onUnlock = viewModel::unlock,
        onCancelLocked = viewModel::cancelLocked,
        onCancelReading = viewModel::cancelReading,
        onSelectAccount = viewModel::selectAccount,
        onCreateAccount = viewModel::createAccountForBank,
        onOpenRow = viewModel::openEditor,
        onDismissEditor = viewModel::dismissEditor,
        onApplyEditor = viewModel::applyEditor,
        onImport = viewModel::importReady,
        onBackFromReview = viewModel::backToPickFromReview,
        onUndo = { viewModel.undoImport(onBack) },
        onImportAnother = viewModel::importAnother,
    )
}

@Composable
fun ImportFlowScreen(
    state: ImportFlowUiState,
    onBack: () -> Unit,
    onSeeDashboard: () -> Unit,
    onSelectBank: (ImportBank) -> Unit,
    onBrowse: () -> Unit,
    onPasswordChange: (String) -> Unit,
    onUnlock: () -> Unit,
    onCancelLocked: () -> Unit,
    onCancelReading: () -> Unit,
    onSelectAccount: (String?) -> Unit,
    onCreateAccount: () -> Unit,
    onOpenRow: (String) -> Unit,
    onDismissEditor: () -> Unit,
    onApplyEditor: (
        String,
        String,
        java.math.BigDecimal?,
        com.veya.app.data.db.entity.TxDirection?,
        java.time.LocalDate?,
        String?,
        Boolean,
        Boolean,
    ) -> Unit,
    onImport: () -> Unit,
    onBackFromReview: () -> Unit,
    onUndo: () -> Unit,
    onImportAnother: () -> Unit,
) {
    SecureFlagEffect()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = VeyaSpacing.screenHorizontal)
            .padding(bottom = VeyaSpacing.xl),
    ) {
        when (val step = state.step) {
            ImportStep.Pick -> ImportPickScreen(
                bank = state.bank,
                error = state.pickError,
                onSelectBank = onSelectBank,
                onBrowse = onBrowse,
                onBack = onBack,
            )
            is ImportStep.Locked -> ImportLockedScreen(
                password = state.password,
                wrongPassword = step.wrongPassword,
                onPasswordChange = onPasswordChange,
                onUnlock = onUnlock,
                onCancel = onCancelLocked,
            )
            ImportStep.Reading -> ImportReadingScreen(
                fileName = state.fileName,
                progressMessage = state.progressMessage,
                onCancel = onCancelReading,
            )
            ImportStep.Review -> {
                val review = state.review
                if (review == null) {
                    ImportPickScreen(
                        bank = state.bank,
                        error = "could not open file",
                        onSelectBank = onSelectBank,
                        onBrowse = onBrowse,
                        onBack = onBack,
                    )
                } else {
                    ImportReviewScreen(
                        review = review,
                        accounts = state.accounts,
                        categories = state.categories,
                        selectedAccountId = state.selectedAccountId,
                        bank = state.bank,
                        editingRowId = state.editingRowId,
                        onSelectAccount = onSelectAccount,
                        onCreateAccount = onCreateAccount,
                        onOpenRow = onOpenRow,
                        onDismissEditor = onDismissEditor,
                        onApplyEditor = onApplyEditor,
                        onImport = onImport,
                        onBack = onBackFromReview,
                    )
                }
            }
            ImportStep.Done -> {
                val result = state.saveResult
                if (result != null) {
                    ImportDoneScreen(
                        result = result,
                        accountName = state.savedAccountName,
                        spentAdded = state.spentAdded,
                        receivedAdded = state.receivedAdded,
                        onSeeDashboard = onSeeDashboard,
                        onUndo = onUndo,
                        onImportAnother = onImportAnother,
                    )
                }
            }
        }
    }
}
