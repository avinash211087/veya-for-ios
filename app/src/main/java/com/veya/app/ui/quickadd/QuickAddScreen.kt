package com.veya.app.ui.quickadd

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.veya.app.R
import com.veya.app.ui.components.CategoryChip
import com.veya.app.ui.components.PrimaryButton
import com.veya.app.ui.components.SecondaryButton
import com.veya.app.ui.components.SecureFlagEffect
import com.veya.app.ui.components.SegmentedControl
import com.veya.app.ui.money.formatInrWithSymbol
import com.veya.app.ui.theme.VeyaColors
import com.veya.app.ui.theme.VeyaRadius
import com.veya.app.ui.theme.VeyaSpacing
import com.veya.app.ui.theme.VeyaType
import java.time.format.DateTimeFormatter

@Composable
fun QuickAddRoute(
    onBack: () -> Unit,
    viewModel: QuickAddViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(state.saved) {
        if (state.saved) onBack()
    }
    QuickAddScreen(
        state = state,
        onBack = onBack,
        onAppendDigit = viewModel::appendDigit,
        onBackspace = viewModel::backspace,
        onSetDirection = viewModel::setDirection,
        onSetMerchant = viewModel::setMerchant,
        onSetCategory = viewModel::setCategory,
        onSetAccount = viewModel::setAccount,
        onSetNote = viewModel::setNote,
        onSave = { viewModel.save(onBack) },
    )
}

@Composable
fun QuickAddScreen(
    state: QuickAddUiState,
    onBack: () -> Unit,
    onAppendDigit: (Char) -> Unit,
    onBackspace: () -> Unit,
    onSetDirection: (Boolean) -> Unit,
    onSetMerchant: (String) -> Unit,
    onSetCategory: (String) -> Unit,
    onSetAccount: (String) -> Unit,
    onSetNote: (String) -> Unit,
    onSave: () -> Unit,
) {
    SecureFlagEffect()
    val form = state.form
    val amountPreview = form.amountDigits.toBigDecimalOrNull()?.let {
        formatInrWithSymbol(it)
    } ?: if (form.amountDigits.isBlank()) "₹0" else "₹${form.amountDigits}"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = VeyaSpacing.screenHorizontal)
            .padding(bottom = VeyaSpacing.xl),
    ) {
        Text(
            text = stringResource(R.string.add_a_transaction),
            style = VeyaType.largeTitle,
            modifier = Modifier.padding(vertical = VeyaSpacing.md),
        )
        Text(
            text = amountPreview,
            style = VeyaType.heroAmount,
            modifier = Modifier.padding(bottom = VeyaSpacing.md),
        )
        SegmentedControl(
            options = listOf("Spent", "Received"),
            selectedIndex = if (form.isCredit) 1 else 0,
            onSelect = { onSetDirection(it == 1) },
        )
        Spacer(Modifier.height(VeyaSpacing.md))
        AmountKeypad(
            onDigit = onAppendDigit,
            onBackspace = onBackspace,
        )
        Spacer(Modifier.height(VeyaSpacing.md))
        FieldLabel("Merchant")
        TextField(
            value = form.merchant,
            onValueChange = onSetMerchant,
            placeholder = "Who did you pay?",
        )
        if (state.merchantSuggestions.isNotEmpty() && form.merchant.isNotBlank()) {
            Spacer(Modifier.height(VeyaSpacing.xs))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(VeyaSpacing.xs),
            ) {
                state.merchantSuggestions.forEach { suggestion ->
                    SuggestionChip(label = suggestion, onClick = { onSetMerchant(suggestion) })
                }
            }
        }
        Spacer(Modifier.height(VeyaSpacing.md))
        FieldLabel("Category")
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(VeyaSpacing.xs),
        ) {
            state.categories.forEach { cat ->
                val selected = form.categoryId == cat.id
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(VeyaRadius.pill))
                        .then(
                            if (selected) Modifier.border(1.dp, VeyaColors.accent, RoundedCornerShape(VeyaRadius.pill))
                            else Modifier,
                        ),
                ) {
                    CategoryChip(name = cat.name, onClick = { onSetCategory(cat.id) })
                }
            }
        }
        Spacer(Modifier.height(VeyaSpacing.md))
        FieldLabel("Account")
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(VeyaSpacing.xs),
        ) {
            state.accounts.forEach { account ->
                SuggestionChip(
                    label = account.name,
                    selected = form.accountId == account.id,
                    onClick = { onSetAccount(account.id) },
                )
            }
        }
        Spacer(Modifier.height(VeyaSpacing.md))
        FieldLabel("Date")
        Text(
            text = form.date.format(DateTimeFormatter.ISO_LOCAL_DATE),
            style = VeyaType.body.copy(color = VeyaColors.text2),
        )
        Spacer(Modifier.height(VeyaSpacing.md))
        FieldLabel("Note")
        TextField(
            value = form.note,
            onValueChange = onSetNote,
            placeholder = "Optional",
        )
        // Mic hidden without Gemini key (Phase 10).
        Spacer(Modifier.height(VeyaSpacing.lg))
        PrimaryButton(label = "Save", onClick = onSave, enabled = state.canSave)
        Spacer(Modifier.height(VeyaSpacing.sm))
        SecondaryButton(label = "Cancel", onClick = onBack)
    }
}

@Composable
private fun FieldLabel(text: String) {
    Text(
        text = text,
        style = VeyaType.caption.copy(color = VeyaColors.text2),
        modifier = Modifier.padding(bottom = VeyaSpacing.xxs),
    )
}

@Composable
private fun TextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
) {
    val shape = RoundedCornerShape(VeyaRadius.input)
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        textStyle = VeyaType.body.copy(color = VeyaColors.text),
        cursorBrush = SolidColor(VeyaColors.accent),
        singleLine = true,
        decorationBox = { inner ->
            if (value.isEmpty()) {
                Text(text = placeholder, style = VeyaType.body.copy(color = VeyaColors.text3))
            }
            inner()
        },
        modifier = Modifier
            .fillMaxWidth()
            .background(VeyaColors.surfaceRaised, shape)
            .border(1.dp, VeyaColors.stroke, shape)
            .padding(VeyaSpacing.md),
    )
}

@Composable
private fun SuggestionChip(
    label: String,
    onClick: () -> Unit,
    selected: Boolean = false,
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
            .border(1.dp, VeyaColors.stroke, shape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = VeyaSpacing.sm, vertical = VeyaSpacing.xs),
    )
}

@Composable
private fun AmountKeypad(
    onDigit: (Char) -> Unit,
    onBackspace: () -> Unit,
) {
    val keys = listOf(
        listOf('1', '2', '3'),
        listOf('4', '5', '6'),
        listOf('7', '8', '9'),
        listOf('.', '0', '⌫'),
    )
    Column(verticalArrangement = Arrangement.spacedBy(VeyaSpacing.xs)) {
        keys.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(VeyaSpacing.xs),
            ) {
                row.forEach { key ->
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1.6f)
                            .clip(RoundedCornerShape(VeyaRadius.input))
                            .background(VeyaColors.surfaceRaised)
                            .clickable(role = Role.Button) {
                                when (key) {
                                    '⌫' -> onBackspace()
                                    else -> onDigit(key)
                                }
                            },
                    ) {
                        Text(text = key.toString(), style = VeyaType.title)
                    }
                }
            }
        }
    }
}
