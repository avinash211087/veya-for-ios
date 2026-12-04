package com.veya.app.ui.importflow

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.veya.app.data.db.entity.AccountEntity
import com.veya.app.data.db.entity.CategoryEntity
import com.veya.app.data.db.entity.TxDirection
import com.veya.app.data.importing.ImportReview
import com.veya.app.data.importing.ReviewRow
import com.veya.app.data.money.MoneyFormat
import com.veya.app.ui.components.AmountKind
import com.veya.app.ui.components.AmountText
import com.veya.app.ui.components.PrimaryButton
import com.veya.app.ui.components.SecondaryButton
import com.veya.app.ui.components.SegmentedControl
import com.veya.app.ui.components.VCard
import com.veya.app.ui.theme.VeyaColors
import com.veya.app.ui.theme.VeyaRadius
import com.veya.app.ui.theme.VeyaSpacing
import com.veya.app.ui.theme.VeyaType
import com.veya.app.ui.theme.VeyaSizes
import com.veya.app.ui.theme.veyaStaggerEnter
import java.math.BigDecimal
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun ImportReviewScreen(
    review: ImportReview,
    accounts: List<AccountEntity>,
    categories: List<CategoryEntity>,
    selectedAccountId: String?,
    bank: ImportBank,
    editingRowId: String?,
    onSelectAccount: (String?) -> Unit,
    onCreateAccount: () -> Unit,
    onOpenRow: (String) -> Unit,
    onDismissEditor: () -> Unit,
    onApplyEditor: (
        rowId: String,
        merchant: String,
        amount: BigDecimal?,
        direction: TxDirection?,
        date: LocalDate?,
        categoryId: String?,
        alwaysCategorise: Boolean,
        importAnyway: Boolean,
    ) -> Unit,
    onImport: () -> Unit,
    onBack: () -> Unit,
) {
    val readyCount = review.ready.size
    val accountChosen = !selectedAccountId.isNullOrBlank() &&
        selectedAccountId != ImportFlowViewModel.PENDING_ACCOUNT
    val othersNeedsAccount = bank == ImportBank.Others && !accountChosen
    val buttonEnabled = accountChosen && readyCount > 0
    val buttonLabel = when {
        othersNeedsAccount || !accountChosen -> "Choose an account first"
        readyCount == 0 -> "Nothing to import yet"
        else -> ImportReviewCopy.importButtonLabel(readyCount)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
    ) {
        Text(
            text = "Review",
            style = VeyaType.largeTitle,
            modifier = Modifier.veyaStaggerEnter(0),
        )
        Spacer(Modifier.height(VeyaSpacing.md))
        VCard(modifier = Modifier.fillMaxWidth().veyaStaggerEnter(1)) {
            Column {
                Text(text = review.fileName, style = VeyaType.section)
                Spacer(Modifier.height(VeyaSpacing.xs))
                val spent = ImportReviewCopy.spentExcludingTransfers(review.rows.map { it.row })
                val received = ImportReviewCopy.receivedExcludingTransfers(review.rows.map { it.row })
                Row(horizontalArrangement = Arrangement.spacedBy(VeyaSpacing.lg)) {
                    Column {
                        Text(text = "Spent", style = VeyaType.caption.copy(color = VeyaColors.text3))
                        AmountText(amount = spent, kind = AmountKind.Spending, style = VeyaType.body)
                    }
                    Column {
                        Text(text = "Received", style = VeyaType.caption.copy(color = VeyaColors.text3))
                        AmountText(amount = received, kind = AmountKind.Income, style = VeyaType.body)
                    }
                }
            }
        }
        Spacer(Modifier.height(VeyaSpacing.md))
        Text(
            text = "Save to",
            style = VeyaType.caption.copy(color = VeyaColors.text2),
            modifier = Modifier.veyaStaggerEnter(2),
        )
        Spacer(Modifier.height(VeyaSpacing.xs))
        Row(
            modifier = Modifier
                .horizontalScroll(rememberScrollState())
                .veyaStaggerEnter(2),
            horizontalArrangement = Arrangement.spacedBy(VeyaSpacing.xs),
        ) {
            accounts.forEach { account ->
                AccountChip(
                    label = account.name,
                    selected = selectedAccountId == account.id,
                    onClick = { onSelectAccount(account.id) },
                )
            }
            AccountChip(
                label = if (bank == ImportBank.Others) "New account" else "New ${bank.label} account",
                selected = false,
                onClick = onCreateAccount,
            )
        }
        Spacer(Modifier.height(VeyaSpacing.md))
        VCard(modifier = Modifier.fillMaxWidth().veyaStaggerEnter(3)) {
            Column(verticalArrangement = Arrangement.spacedBy(VeyaSpacing.xxs)) {
                ImportReviewCopy.countsLines(review).forEach { line ->
                    Text(text = line, style = VeyaType.caption.copy(color = VeyaColors.text2))
                }
            }
        }
        Spacer(Modifier.height(VeyaSpacing.lg))

        Column(modifier = Modifier.veyaStaggerEnter(4)) {
            ReviewSection(
                title = "Needs correction · ${review.needsCorrection.size}",
                subtitle = "Tap a row to fill in what's missing.",
                rows = review.needsCorrection,
                onOpen = onOpenRow,
                highlightMissing = true,
            )
            ReviewSection(
                title = "May already be saved · ${review.possibleDuplicates.size}",
                subtitle = "Tap a row to import it anyway.",
                rows = review.possibleDuplicates,
                onOpen = onOpenRow,
            )
            ReviewSection(
                title = "Ready to import · ${review.ready.size}",
                subtitle = null,
                rows = review.ready,
                onOpen = onOpenRow,
            )
            ReviewSection(
                title = "Duplicates, skipped · ${review.provenDuplicates.size}",
                subtitle = null,
                rows = review.provenDuplicates,
                onOpen = onOpenRow,
            )
            ReviewSection(
                title = "Failed, cancelled or reversed, not imported · ${review.excluded.size}",
                subtitle = null,
                rows = review.excluded,
                onOpen = onOpenRow,
            )
        }

        Spacer(Modifier.height(VeyaSpacing.lg))
        Box(modifier = Modifier.veyaStaggerEnter(5)) {
            PrimaryButton(label = buttonLabel, onClick = onImport, enabled = buttonEnabled)
        }
        Spacer(Modifier.height(VeyaSpacing.sm))
        Box(modifier = Modifier.veyaStaggerEnter(6)) {
            SecondaryButton(label = "Back", onClick = onBack)
        }
        Spacer(Modifier.height(VeyaSpacing.xl))
    }

    val editing = review.rows.firstOrNull { it.id == editingRowId }
    if (editing != null) {
        ImportRowEditorDialog(
            item = editing,
            categories = categories,
            onDismiss = onDismissEditor,
            onApply = onApplyEditor,
        )
    }
}

@Composable
private fun ReviewSection(
    title: String,
    subtitle: String?,
    rows: List<ReviewRow>,
    onOpen: (String) -> Unit,
    highlightMissing: Boolean = false,
) {
    if (rows.isEmpty()) return
    Text(text = title, style = VeyaType.section)
    if (subtitle != null) {
        Text(
            text = subtitle,
            style = VeyaType.caption.copy(color = VeyaColors.text3),
            modifier = Modifier.padding(top = VeyaSpacing.xxs, bottom = VeyaSpacing.xs),
        )
    } else {
        Spacer(Modifier.height(VeyaSpacing.xs))
    }
    rows.forEach { item ->
        ReviewRowCard(item = item, highlightMissing = highlightMissing, onClick = { onOpen(item.id) })
        Spacer(Modifier.height(VeyaSpacing.xs))
    }
    Spacer(Modifier.height(VeyaSpacing.md))
}

@Composable
private fun ReviewRowCard(
    item: ReviewRow,
    highlightMissing: Boolean,
    onClick: () -> Unit,
) {
    val row = item.row
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(VeyaColors.surfaceRaised, RoundedCornerShape(VeyaRadius.smallCard))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(VeyaSpacing.sm),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = row.merchant.ifBlank { "Transaction" }, style = VeyaType.body)
            val bits = buildList {
                if (highlightMissing && row.date == null) add("Date?")
                else row.date?.let { add(it.format(DateTimeFormatter.ISO_LOCAL_DATE)) }
                if (highlightMissing && row.direction == null) add("In or out?")
            }
            if (bits.isNotEmpty()) {
                Text(
                    text = bits.joinToString(" · "),
                    style = VeyaType.caption.copy(
                        color = if (highlightMissing) VeyaColors.danger else VeyaColors.text3,
                    ),
                )
            }
        }
        if (row.amount == null) {
            Text(text = "₹—", style = VeyaType.amount.copy(color = VeyaColors.danger))
        } else {
            AmountText(
                amount = row.amount,
                kind = if (row.direction == TxDirection.Credit) AmountKind.Income else AmountKind.Spending,
                style = VeyaType.amount,
            )
        }
    }
}

@Composable
private fun AccountChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(VeyaRadius.pill)
    Text(
        text = label,
        style = VeyaType.caption.copy(
            color = if (selected) VeyaColors.primaryButtonText else VeyaColors.text2,
        ),
        modifier = Modifier
            .background(if (selected) VeyaColors.primaryButton else VeyaColors.surfaceRaised, shape)
            .border(VeyaSizes.strokeHairline, VeyaColors.stroke, shape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = VeyaSpacing.sm, vertical = VeyaSpacing.xs),
    )
}

@Composable
private fun ImportRowEditorDialog(
    item: ReviewRow,
    categories: List<CategoryEntity>,
    onDismiss: () -> Unit,
    onApply: (
        rowId: String,
        merchant: String,
        amount: BigDecimal?,
        direction: TxDirection?,
        date: LocalDate?,
        categoryId: String?,
        alwaysCategorise: Boolean,
        importAnyway: Boolean,
    ) -> Unit,
) {
    val row = item.row
    var merchant by remember(item.id) { mutableStateOf(row.merchant) }
    var amountText by remember(item.id) {
        mutableStateOf(row.amount?.stripTrailingZeros()?.toPlainString().orEmpty())
    }
    var directionIndex by remember(item.id) {
        mutableStateOf(
            when (row.direction) {
                TxDirection.Credit -> 1
                TxDirection.Debit -> 0
                null -> 0
            },
        )
    }
    var dateText by remember(item.id) {
        mutableStateOf(row.date?.format(DateTimeFormatter.ISO_LOCAL_DATE).orEmpty())
    }
    var categoryId by remember(item.id) { mutableStateOf(row.categoryId) }
    var always by remember { mutableStateOf(false) }
    var importAnyway by remember(item.id) { mutableStateOf(row.importAnyway) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = VeyaColors.surface,
        title = {
            Text(
                text = "Edit transaction",
                modifier = Modifier.veyaStaggerEnter(0, key = item.id),
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(VeyaSpacing.sm),
                modifier = Modifier.veyaStaggerEnter(1, key = item.id),
            ) {
                EditorField(label = "Merchant", value = merchant, onValueChange = { merchant = it })
                EditorField(label = "Amount", value = amountText, onValueChange = { amountText = it })
                SegmentedControl(
                    options = listOf("Spent", "Received"),
                    selectedIndex = directionIndex,
                    onSelect = { directionIndex = it },
                )
                EditorField(label = "Date (YYYY-MM-DD)", value = dateText, onValueChange = { dateText = it })
                Text(text = "Category", style = VeyaType.caption.copy(color = VeyaColors.text2))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(VeyaSpacing.xs),
                ) {
                    categories.take(12).forEach { cat ->
                        AccountChip(
                            label = cat.name,
                            selected = categoryId == cat.id,
                            onClick = { categoryId = cat.id },
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Always categorise",
                        style = VeyaType.body,
                        modifier = Modifier.weight(1f),
                    )
                    Switch(
                        checked = always,
                        onCheckedChange = { always = it },
                        colors = SwitchDefaults.colors(
                            checkedTrackColor = VeyaColors.accent.copy(alpha = 0.5f),
                            checkedThumbColor = VeyaColors.accent,
                        ),
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Import even if it looks saved already",
                        style = VeyaType.body,
                        modifier = Modifier.weight(1f),
                    )
                    Switch(
                        checked = importAnyway,
                        onCheckedChange = { importAnyway = it },
                        colors = SwitchDefaults.colors(
                            checkedTrackColor = VeyaColors.accent.copy(alpha = 0.5f),
                            checkedThumbColor = VeyaColors.accent,
                        ),
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val amount = amountText.trim().takeIf { it.isNotEmpty() }
                        ?.let { MoneyFormat.parseAmountOnly(it) }
                    val date = dateText.trim().takeIf { it.isNotEmpty() }?.let {
                        runCatching { LocalDate.parse(it) }.getOrNull()
                    }
                    val direction = if (directionIndex == 1) TxDirection.Credit else TxDirection.Debit
                    onApply(item.id, merchant, amount, direction, date, categoryId, always, importAnyway)
                },
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}

@Composable
private fun EditorField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
) {
    val shape = RoundedCornerShape(VeyaRadius.input)
    Text(text = label, style = VeyaType.caption.copy(color = VeyaColors.text2))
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
            .padding(VeyaSpacing.sm),
    )
}
