package com.veya.app.ui.share

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.veya.app.ui.components.PrimaryButton
import com.veya.app.ui.components.SecondaryButton
import com.veya.app.ui.components.SecureFlagEffect
import com.veya.app.ui.theme.VeyaColors
import com.veya.app.ui.theme.VeyaRadius
import com.veya.app.ui.theme.VeyaSpacing
import com.veya.app.ui.theme.VeyaType
import com.veya.app.ui.theme.VeyaSizes
import com.veya.app.ui.theme.veyaStaggerEnter

@Composable
fun ShareConfirmRoute(
    onBack: () -> Unit,
    viewModel: ShareConfirmViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { viewModel.seedFromIntake() }
    LaunchedEffect(state.saved) {
        if (state.saved) onBack()
    }
    ShareConfirmScreen(
        state = state,
        onBack = {
            viewModel.dismiss()
            onBack()
        },
        onAmount = viewModel::setAmount,
        onPayee = viewModel::setPayee,
        onAccount = viewModel::setAccount,
        onSave = { viewModel.save(onBack) },
    )
}

@Composable
fun ShareConfirmScreen(
    state: ShareConfirmUiState,
    onBack: () -> Unit,
    onAmount: (String) -> Unit,
    onPayee: (String) -> Unit,
    onAccount: (String) -> Unit,
    onSave: () -> Unit,
) {
    SecureFlagEffect()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = VeyaSpacing.screenHorizontal)
            .padding(bottom = VeyaSpacing.xl),
    ) {
        Text(
            text = "Shared payment",
            style = VeyaType.largeTitle,
            modifier = Modifier.veyaStaggerEnter(0),
        )
        Spacer(Modifier.height(VeyaSpacing.xs))
        Text(
            text = "Confirm before saving. UPI reference is kept for duplicate detection.",
            modifier = Modifier.veyaStaggerEnter(1),
            style = VeyaType.caption.copy(color = VeyaColors.text3),
        )
        Spacer(Modifier.height(VeyaSpacing.lg))
        Column(modifier = Modifier.veyaStaggerEnter(2)) {
        Field("Amount (₹)", state.amountDigits, onAmount)
        Spacer(Modifier.height(VeyaSpacing.sm))
        Field("Payee", state.payee, onPayee)
        Spacer(Modifier.height(VeyaSpacing.sm))
        Text(
            text = "Date · ${state.date}",
            style = VeyaType.body.copy(color = VeyaColors.text2),
        )
        state.upiReference?.let {
            Text(
                text = "UPI ref · $it",
                style = VeyaType.caption.copy(color = VeyaColors.text3),
            )
        }
        Spacer(Modifier.height(VeyaSpacing.md))
        Text(text = "Account", style = VeyaType.caption.copy(color = VeyaColors.text3))
        state.accounts.forEach { account ->
            Text(
                text = account.name,
                style = VeyaType.body.copy(
                    color = if (account.id == state.accountId) VeyaColors.accent else VeyaColors.text2,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(role = Role.Button) { onAccount(account.id) }
                    .padding(vertical = VeyaSpacing.xs),
            )
        }
        Spacer(Modifier.height(VeyaSpacing.lg))
        PrimaryButton(label = "Save", onClick = onSave, enabled = state.canSave)
        Spacer(Modifier.height(VeyaSpacing.sm))
        SecondaryButton(label = "Cancel", onClick = onBack)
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
