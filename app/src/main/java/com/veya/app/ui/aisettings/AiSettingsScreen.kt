package com.veya.app.ui.aisettings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.veya.app.ui.components.GlassSurface
import com.veya.app.ui.components.PrimaryButton
import com.veya.app.ui.components.SecondaryButton
import com.veya.app.ui.theme.VeyaColors
import com.veya.app.ui.theme.VeyaRadius
import com.veya.app.ui.theme.VeyaSizes
import com.veya.app.ui.theme.VeyaSpacing
import com.veya.app.ui.theme.VeyaType
import com.veya.app.ui.theme.veyaStaggerEnter

@Composable
fun AiSettingsRoute(
    onBack: () -> Unit,
    viewModel: AiSettingsViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    AiSettingsScreen(
        state = state,
        onBack = onBack,
        onKeyChange = viewModel::setKeyInput,
        onSave = viewModel::saveKey,
        onRemove = viewModel::removeKey,
        onTest = viewModel::testKey,
    )
}

@Composable
fun AiSettingsScreen(
    state: AiSettingsUiState,
    onBack: () -> Unit,
    onKeyChange: (String) -> Unit,
    onSave: () -> Unit,
    onRemove: () -> Unit,
    onTest: () -> Unit,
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
            text = "AI settings",
            style = VeyaType.largeTitle,
            modifier = Modifier.veyaStaggerEnter(0),
        )
        Spacer(Modifier.height(VeyaSpacing.sm))
        Text(
            text = "Only your spoken text and Ask Veya questions are sent to Gemini — never statements or transactions. The key stays encrypted on this phone.",
            style = VeyaType.body.copy(color = VeyaColors.text2),
            modifier = Modifier.veyaStaggerEnter(1),
        )
        Spacer(Modifier.height(VeyaSpacing.lg))

        GlassSurface(
            modifier = Modifier
                .fillMaxWidth()
                .veyaStaggerEnter(2),
            raised = true,
        ) {
            val pad = Modifier.padding(VeyaSpacing.md)
            Column(pad) {
                Text(text = "Gemini API key", style = VeyaType.section)
                Spacer(Modifier.height(VeyaSpacing.xs))
                if (state.hasKey) {
                    Text(
                        text = "Saved · ${state.maskedKey}",
                        style = VeyaType.caption.copy(color = VeyaColors.text3),
                    )
                    Spacer(Modifier.height(VeyaSpacing.sm))
                }
                BasicTextField(
                    value = state.keyInput,
                    onValueChange = onKeyChange,
                    singleLine = true,
                    textStyle = VeyaType.body.copy(color = VeyaColors.text),
                    cursorBrush = SolidColor(VeyaColors.accent),
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(VeyaColors.surfaceRaised.copy(alpha = 0.7f), RoundedCornerShape(VeyaRadius.input))
                        .border(VeyaSizes.strokeHairline, VeyaColors.glassStroke, RoundedCornerShape(VeyaRadius.input))
                        .padding(VeyaSpacing.md),
                    decorationBox = { inner ->
                        if (state.keyInput.isEmpty()) {
                            Text(
                                text = if (state.hasKey) "Replace key…" else "Paste key",
                                style = VeyaType.body.copy(color = VeyaColors.text3),
                            )
                        }
                        inner()
                    },
                )
                Spacer(Modifier.height(VeyaSpacing.md))
                PrimaryButton(label = "Save key", onClick = onSave)
                Spacer(Modifier.height(VeyaSpacing.sm))
                SecondaryButton(
                    label = if (state.testing) "Testing…" else "Test key",
                    onClick = onTest,
                    enabled = !state.testing,
                )
                if (state.hasKey) {
                    Spacer(Modifier.height(VeyaSpacing.sm))
                    SecondaryButton(label = "Remove key", onClick = onRemove)
                }
            }
        }

        Spacer(Modifier.height(VeyaSpacing.lg))
        GlassSurface(
            modifier = Modifier
                .fillMaxWidth()
                .veyaStaggerEnter(3),
        ) {
            val pad = Modifier.padding(VeyaSpacing.md)
            Column(pad) {
                Text(text = "Model", style = VeyaType.section)
                Spacer(Modifier.height(VeyaSpacing.xs))
                Text(
                    text = "Veya picks the best available Gemini model automatically.",
                    style = VeyaType.caption.copy(color = VeyaColors.text2),
                )
                Spacer(Modifier.height(VeyaSpacing.sm))
                Text(
                    text = if (state.hasKey) "Using ${state.model}" else "Will auto-select after you save a key",
                    style = VeyaType.body.copy(color = VeyaColors.text),
                )
            }
        }

        state.statusMessage?.let {
            Spacer(Modifier.height(VeyaSpacing.md))
            Text(text = it, style = VeyaType.caption.copy(color = VeyaColors.text2))
        }
    }
}
