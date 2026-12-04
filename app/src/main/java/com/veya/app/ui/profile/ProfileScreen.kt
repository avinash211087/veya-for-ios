package com.veya.app.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.veya.app.ui.components.SecondaryButton
import com.veya.app.ui.theme.VeyaColors
import com.veya.app.ui.theme.VeyaRadius
import com.veya.app.ui.theme.VeyaSpacing
import com.veya.app.ui.theme.VeyaType
import com.veya.app.ui.theme.VeyaSizes

@Composable
fun ProfileRoute(
    onBack: () -> Unit,
    onAccounts: () -> Unit,
    onSettings: () -> Unit,
    viewModel: ProfileViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    ProfileScreen(
        state = state,
        onBack = onBack,
        onAccounts = onAccounts,
        onSettings = onSettings,
        onName = viewModel::setName,
        onPayday = viewModel::setPayday,
    )
}

@Composable
fun ProfileScreen(
    state: ProfileUiState,
    onBack: () -> Unit,
    onAccounts: () -> Unit,
    onSettings: () -> Unit,
    onName: (String) -> Unit,
    onPayday: (Int) -> Unit,
) {
    var nameDraft by remember(state.name) { mutableStateOf(state.name) }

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
            text = state.name.ifBlank { "You" },
            style = VeyaType.largeTitle,
        )
        Text(
            text = "Private finance, on this phone",
            style = VeyaType.body.copy(color = VeyaColors.text2),
        )
        Spacer(Modifier.height(VeyaSpacing.xl))

        Text(text = "About you", style = VeyaType.section)
        Spacer(Modifier.height(VeyaSpacing.sm))
        Text(text = "Name", style = VeyaType.caption.copy(color = VeyaColors.text3))
        BasicTextField(
            value = nameDraft,
            onValueChange = {
                nameDraft = it
                onName(it)
            },
            singleLine = true,
            textStyle = VeyaType.body.copy(color = VeyaColors.text),
            cursorBrush = SolidColor(VeyaColors.accent),
            modifier = Modifier
                .fillMaxWidth()
                .background(VeyaColors.surfaceRaised, RoundedCornerShape(VeyaRadius.input))
                .border(VeyaSizes.strokeHairline, VeyaColors.stroke, RoundedCornerShape(VeyaRadius.input))
                .padding(VeyaSpacing.md),
        )
        Spacer(Modifier.height(VeyaSpacing.md))
        Text(text = "Payday", style = VeyaType.caption.copy(color = VeyaColors.text3))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "−",
                style = VeyaType.title,
                modifier = Modifier
                    .clickable(role = Role.Button) { onPayday(state.payday - 1) }
                    .padding(VeyaSpacing.sm),
            )
            Text(
                text = state.payday.toString(),
                style = VeyaType.section,
                modifier = Modifier.padding(horizontal = VeyaSpacing.md),
            )
            Text(
                text = "+",
                style = VeyaType.title,
                modifier = Modifier
                    .clickable(role = Role.Button) { onPayday(state.payday + 1) }
                    .padding(VeyaSpacing.sm),
            )
        }

        Spacer(Modifier.height(VeyaSpacing.xl))
        LinkRow(label = "Accounts", onClick = onAccounts)
        LinkRow(label = "Settings", onClick = onSettings)

        Spacer(Modifier.height(VeyaSpacing.xl))
        Text(
            text = "${state.transactionCount} transactions",
            style = VeyaType.caption.copy(color = VeyaColors.text3),
        )
    }
}

@Composable
private fun LinkRow(label: String, onClick: () -> Unit) {
    Text(
        text = label,
        style = VeyaType.section.copy(color = VeyaColors.accent),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = VeyaSpacing.md),
    )
}
