package com.veya.app.ui.activity

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import com.veya.app.ui.components.AmountKind
import com.veya.app.ui.components.AmountText
import com.veya.app.ui.components.MerchantMonogram
import com.veya.app.ui.theme.VeyaColors
import com.veya.app.ui.theme.VeyaSpacing
import com.veya.app.ui.theme.VeyaType
import com.veya.app.ui.theme.veyaPressScale
import java.time.format.DateTimeFormatter

private val timeFormatter = DateTimeFormatter.ofPattern("h:mm a")

@Composable
fun TxRow(
    row: TxListRow,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    Row(
        modifier = modifier
            .fillMaxWidth()
            .veyaPressScale(pressed = pressed)
            .clickable(
                interactionSource = interaction,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(vertical = VeyaSpacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        MerchantMonogram(
            merchant = row.merchant,
            categoryName = row.categoryName,
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = VeyaSpacing.sm),
        ) {
            Text(text = row.merchant, style = VeyaType.body)
            val meta = buildList {
                row.categoryName?.let { add(it) }
                row.time?.let { add(it.format(timeFormatter)) }
            }.joinToString(" · ")
            if (meta.isNotBlank()) {
                Text(text = meta, style = VeyaType.caption.copy(color = VeyaColors.text2))
            }
        }
        Row(verticalAlignment = Alignment.Bottom) {
            if (!row.isCredit) {
                Text(text = "−", style = VeyaType.amount)
            }
            AmountText(
                amount = row.amount,
                kind = if (row.isCredit) AmountKind.Income else AmountKind.Spending,
                style = VeyaType.amount,
            )
        }
    }
}

@Composable
fun TxDayHeader(
    group: TxDayGroup,
    modifier: Modifier = Modifier,
) {
    Text(
        text = "${group.headerLabel} · ${group.netLabel}",
        style = VeyaType.caption.copy(
            color = if (group.netIsCredit) VeyaColors.accent else VeyaColors.text2,
        ),
        modifier = modifier
            .fillMaxWidth()
            .padding(top = VeyaSpacing.md, bottom = VeyaSpacing.xs),
    )
}
