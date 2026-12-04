package com.veya.app.ui.importflow

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import com.veya.app.ui.theme.VeyaSizes
import com.veya.app.ui.components.PrimaryButton
import com.veya.app.ui.components.SecondaryButton
import com.veya.app.ui.theme.VeyaColors
import com.veya.app.ui.theme.VeyaRadius
import com.veya.app.ui.theme.VeyaSpacing
import com.veya.app.ui.theme.VeyaType
import com.veya.app.ui.theme.veyaStaggerEnter

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ImportPickScreen(
    bank: ImportBank,
    error: String?,
    onSelectBank: (ImportBank) -> Unit,
    onBrowse: () -> Unit,
    onBack: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Import a statement",
            style = VeyaType.largeTitle,
            modifier = Modifier.veyaStaggerEnter(0),
        )
        Spacer(Modifier.height(VeyaSpacing.md))
        Text(
            text = "Bank",
            style = VeyaType.caption.copy(color = VeyaColors.text2),
            modifier = Modifier.veyaStaggerEnter(1),
        )
        Spacer(Modifier.height(VeyaSpacing.xs))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(VeyaSpacing.xs),
            verticalArrangement = Arrangement.spacedBy(VeyaSpacing.xs),
            modifier = Modifier.veyaStaggerEnter(1),
        ) {
            ImportBank.entries.forEach { option ->
                BankChip(
                    label = option.label,
                    selected = option == bank,
                    onClick = { onSelectBank(option) },
                )
            }
        }
        Spacer(Modifier.height(VeyaSpacing.lg))
        val shape = RoundedCornerShape(VeyaRadius.card)
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxWidth()
                .height(VeyaSizes.dropZoneHeight)
                .veyaStaggerEnter(2)
                .drawBehind {
                    drawRoundRect(
                        color = VeyaColors.text3,
                        cornerRadius = CornerRadius(VeyaRadius.card.toPx()),
                        style = Stroke(
                            width = VeyaSizes.strokeThick.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 12f), 0f),
                        ),
                    )
                }
                .clickable(role = Role.Button, onClick = onBrowse)
                .padding(VeyaSpacing.lg),
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = "Choose a PDF or CSV", style = VeyaType.section)
                Text(
                    text = "PDF and CSV only",
                    style = VeyaType.caption.copy(color = VeyaColors.text3),
                    modifier = Modifier.padding(top = VeyaSpacing.xs),
                )
            }
        }
        Spacer(Modifier.height(VeyaSpacing.md))
        Box(modifier = Modifier.veyaStaggerEnter(3)) {
            PrimaryButton(label = "Browse files", onClick = onBrowse)
        }
        Spacer(Modifier.height(VeyaSpacing.md))
        Text(
            text = "Read and categorised on this phone. Nothing from your statement is sent anywhere.",
            style = VeyaType.caption.copy(color = VeyaColors.text3),
            modifier = Modifier.veyaStaggerEnter(4),
        )
        if (error != null) {
            Spacer(Modifier.height(VeyaSpacing.sm))
            Text(
                text = error,
                style = VeyaType.caption.copy(color = VeyaColors.danger),
                modifier = Modifier.veyaStaggerEnter(4),
            )
        }
        Spacer(Modifier.height(VeyaSpacing.lg))
        Box(modifier = Modifier.veyaStaggerEnter(5)) {
            SecondaryButton(label = "Back", onClick = onBack)
        }
    }
}

@Composable
private fun BankChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(VeyaRadius.pill)
    Text(
        text = label,
        style = VeyaType.caption.copy(
            color = if (selected) VeyaColors.primaryButtonText else VeyaColors.text2,
        ),
        modifier = Modifier
            .background(if (selected) VeyaColors.primaryButton else VeyaColors.surfaceRaised, shape)
            .defaultMinSize(minHeight = VeyaSizes.touchTarget)
            .border(VeyaSizes.strokeHairline, VeyaColors.stroke, shape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = VeyaSpacing.sm, vertical = VeyaSpacing.xs),
    )
}
