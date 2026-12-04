package com.veya.app.ui.activity

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.unit.dp
import com.veya.app.data.money.MoneyFormat
import com.veya.app.ui.components.PrimaryButton
import com.veya.app.ui.components.SecondaryButton
import com.veya.app.ui.theme.VeyaColors
import com.veya.app.ui.theme.VeyaRadius
import com.veya.app.ui.theme.VeyaSpacing
import com.veya.app.ui.theme.VeyaType
import com.veya.app.ui.theme.VeyaSizes
import com.veya.app.ui.theme.veyaStaggerEnter
import java.math.BigDecimal
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActivityFilterSheet(
    filters: ActivityFilters,
    onDismiss: () -> Unit,
    onApply: (dateFrom: LocalDate?, dateTo: LocalDate?, amountMin: BigDecimal?, amountMax: BigDecimal?) -> Unit,
    onClear: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var dateFromText by remember(filters) {
        mutableStateOf(filters.dateFrom?.format(DateTimeFormatter.ISO_LOCAL_DATE).orEmpty())
    }
    var dateToText by remember(filters) {
        mutableStateOf(filters.dateTo?.format(DateTimeFormatter.ISO_LOCAL_DATE).orEmpty())
    }
    var amountMinText by remember(filters) {
        mutableStateOf(filters.amountMin?.stripTrailingZeros()?.toPlainString().orEmpty())
    }
    var amountMaxText by remember(filters) {
        mutableStateOf(filters.amountMax?.stripTrailingZeros()?.toPlainString().orEmpty())
    }
    var error by remember { mutableStateOf<String?>(null) }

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
                text = "More filters",
                style = VeyaType.title,
                modifier = Modifier.veyaStaggerEnter(0),
            )
            Spacer(Modifier.height(VeyaSpacing.md))
            Column(modifier = Modifier.veyaStaggerEnter(1)) {
            FilterField(
                label = "From date (YYYY-MM-DD)",
                value = dateFromText,
                onValueChange = { dateFromText = it; error = null },
            )
            Spacer(Modifier.height(VeyaSpacing.sm))
            FilterField(
                label = "To date (YYYY-MM-DD)",
                value = dateToText,
                onValueChange = { dateToText = it; error = null },
            )
            Spacer(Modifier.height(VeyaSpacing.sm))
            FilterField(
                label = "Min amount",
                value = amountMinText,
                onValueChange = { amountMinText = it; error = null },
            )
            Spacer(Modifier.height(VeyaSpacing.sm))
            FilterField(
                label = "Max amount",
                value = amountMaxText,
                onValueChange = { amountMaxText = it; error = null },
            )
            if (error != null) {
                Text(
                    text = error.orEmpty(),
                    style = VeyaType.caption.copy(color = VeyaColors.danger),
                    modifier = Modifier.padding(top = VeyaSpacing.xs),
                )
            }
            Spacer(Modifier.height(VeyaSpacing.lg))
            PrimaryButton(
                label = "Apply filters",
                onClick = {
                    val from = parseDateOrNull(dateFromText)
                    val to = parseDateOrNull(dateToText)
                    if (dateFromText.isNotBlank() && from == null) {
                        error = "From date must be YYYY-MM-DD"
                        return@PrimaryButton
                    }
                    if (dateToText.isNotBlank() && to == null) {
                        error = "To date must be YYYY-MM-DD"
                        return@PrimaryButton
                    }
                    val min = amountMinText.trim().takeIf { it.isNotEmpty() }
                        ?.let { MoneyFormat.parseAmountOnly(it) }
                    val max = amountMaxText.trim().takeIf { it.isNotEmpty() }
                        ?.let { MoneyFormat.parseAmountOnly(it) }
                    if (amountMinText.isNotBlank() && min == null) {
                        error = "Min amount is not a number"
                        return@PrimaryButton
                    }
                    if (amountMaxText.isNotBlank() && max == null) {
                        error = "Max amount is not a number"
                        return@PrimaryButton
                    }
                    onApply(from, to, min, max)
                },
            )
            Spacer(Modifier.height(VeyaSpacing.sm))
            SecondaryButton(label = "Clear", onClick = onClear)
            }
        }
    }
}

@Composable
private fun FilterField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
) {
    val shape = RoundedCornerShape(VeyaRadius.input)
    Text(text = label, style = VeyaType.caption.copy(color = VeyaColors.text2))
    Spacer(Modifier.height(VeyaSpacing.xxs))
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        textStyle = VeyaType.body.copy(color = VeyaColors.text),
        cursorBrush = SolidColor(VeyaColors.accent),
        singleLine = true,
        modifier = Modifier
            .fillMaxWidth()
            .background(VeyaColors.surfaceRaised, shape)
            .border(VeyaSizes.strokeHairline, VeyaColors.stroke, shape)
            .padding(VeyaSpacing.md),
    )
}

private fun parseDateOrNull(raw: String): LocalDate? {
    if (raw.isBlank()) return null
    return try {
        LocalDate.parse(raw.trim(), DateTimeFormatter.ISO_LOCAL_DATE)
    } catch (_: DateTimeParseException) {
        null
    }
}
