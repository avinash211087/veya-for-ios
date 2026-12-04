package com.veya.app.ui.ask

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.veya.app.ui.components.AmountKind
import com.veya.app.ui.components.AmountText
import com.veya.app.ui.components.GlassSurface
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
fun AskVeyaRoute(
    onBack: () -> Unit,
    onOpenAiSettings: () -> Unit,
    onOpenTransaction: (String) -> Unit,
    viewModel: AskVeyaViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    AskVeyaScreen(
        state = state,
        onBack = onBack,
        onOpenAiSettings = onOpenAiSettings,
        onDraftChange = viewModel::setDraft,
        onAsk = { viewModel.ask() },
        onSuggestion = viewModel::ask,
        onRetry = viewModel::retry,
        onOpenTransaction = onOpenTransaction,
    )
}

@Composable
fun AskVeyaScreen(
    state: AskVeyaUiState,
    onBack: () -> Unit,
    onOpenAiSettings: () -> Unit,
    onDraftChange: (String) -> Unit,
    onAsk: () -> Unit,
    onSuggestion: (String) -> Unit,
    onRetry: () -> Unit,
    onOpenTransaction: (String) -> Unit,
) {
    SecureFlagEffect()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = VeyaSpacing.screenHorizontal),
    ) {
        SecondaryButton(label = "Back", onClick = onBack)
        Spacer(Modifier.height(VeyaSpacing.md))
        Text(
            text = "Ask Veya",
            style = VeyaType.largeTitle,
            modifier = Modifier.veyaStaggerEnter(0),
        )
        Spacer(Modifier.height(VeyaSpacing.xs))
        Text(
            text = "Answers are calculated on your phone. Only your question is sent to Gemini.",
            style = VeyaType.caption.copy(color = VeyaColors.text3),
            modifier = Modifier.veyaStaggerEnter(1),
        )
        Spacer(Modifier.height(VeyaSpacing.md))

        if (!state.hasKey) {
            GlassSurface(
                modifier = Modifier
                    .fillMaxWidth()
                    .veyaStaggerEnter(2),
            ) {
                val pad = Modifier.padding(VeyaSpacing.md)
                Column(pad) {
                    Text(
                        text = "Add a Gemini API key to ask questions.",
                        style = VeyaType.body.copy(color = VeyaColors.text2),
                    )
                    Spacer(Modifier.height(VeyaSpacing.md))
                    PrimaryButton(label = "AI settings", onClick = onOpenAiSettings)
                }
            }
            return
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(VeyaSpacing.sm),
        ) {
            state.suggestions.forEach { chip ->
                Text(
                    text = chip,
                    style = VeyaType.caption.copy(color = VeyaColors.accent),
                    modifier = Modifier
                        .background(VeyaColors.surfaceRaised, RoundedCornerShape(VeyaRadius.pill))
                        .clickable(role = Role.Button, enabled = !state.loading) {
                            onSuggestion(chip)
                        }
                        .padding(horizontal = VeyaSpacing.md, vertical = VeyaSpacing.sm),
                )
            }
        }
        Spacer(Modifier.height(VeyaSpacing.md))

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(VeyaSpacing.sm),
        ) {
            items(state.messages, key = { it.id }) { message ->
                MessageBubble(
                    message = message,
                    onRetry = onRetry,
                    onOpenTransaction = onOpenTransaction,
                )
            }
            if (state.loading) {
                item {
                    Text(
                        text = "Thinking…",
                        style = VeyaType.caption.copy(color = VeyaColors.text3),
                    )
                }
            }
        }

        Spacer(Modifier.height(VeyaSpacing.sm))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
        ) {
            BasicTextField(
                value = state.draft,
                onValueChange = onDraftChange,
                singleLine = true,
                textStyle = VeyaType.body.copy(color = VeyaColors.text),
                cursorBrush = SolidColor(VeyaColors.accent),
                modifier = Modifier
                    .weight(1f)
                    .background(VeyaColors.surfaceRaised, RoundedCornerShape(VeyaRadius.input))
                    .border(VeyaSizes.strokeHairline, VeyaColors.stroke, RoundedCornerShape(VeyaRadius.input))
                    .padding(VeyaSpacing.md),
                decorationBox = { inner ->
                    if (state.draft.isEmpty()) {
                        Text(
                            text = "Ask about spending…",
                            style = VeyaType.body.copy(color = VeyaColors.text3),
                        )
                    }
                    inner()
                },
            )
            Spacer(Modifier.padding(VeyaSpacing.xs))
            Text(
                text = "Ask",
                style = VeyaType.section.copy(color = VeyaColors.accent),
                modifier = Modifier
                    .clickable(
                        role = Role.Button,
                        enabled = !state.loading && state.draft.isNotBlank(),
                        onClick = onAsk,
                    )
                    .padding(VeyaSpacing.sm),
            )
        }
        Spacer(Modifier.height(VeyaSpacing.md))
    }
}

@Composable
private fun MessageBubble(
    message: AskMessage,
    onRetry: () -> Unit,
    onOpenTransaction: (String) -> Unit,
) {
    val bg = if (message.fromUser) VeyaColors.surfaceRaised else VeyaColors.surface
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(bg, RoundedCornerShape(VeyaRadius.smallCard))
            .padding(VeyaSpacing.md),
    ) {
        Text(
            text = message.text,
            style = VeyaType.body.copy(
                color = if (message.fromUser) VeyaColors.text else VeyaColors.text2,
            ),
        )
        if (message.canRetry) {
            Spacer(Modifier.height(VeyaSpacing.sm))
            SecondaryButton(label = "Retry", onClick = onRetry)
        }
        if (message.matches.isNotEmpty()) {
            Spacer(Modifier.height(VeyaSpacing.sm))
            message.matches.forEach { tx ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(role = Role.Button) { onOpenTransaction(tx.id) }
                        .padding(vertical = VeyaSpacing.xs),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = tx.merchant, style = VeyaType.caption)
                        Text(
                            text = tx.date.toString(),
                            style = VeyaType.caption.copy(color = VeyaColors.text3),
                        )
                    }
                    AmountText(
                        amount = tx.amount,
                        kind = if (tx.isCredit) AmountKind.Income else AmountKind.Spending,
                        style = VeyaType.caption,
                    )
                }
            }
        }
    }
}
