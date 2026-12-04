package com.veya.app.ui.importflow

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import com.veya.app.data.importing.ImportSaveResult
import com.veya.app.ui.components.AmountKind
import com.veya.app.ui.components.AmountText
import com.veya.app.ui.components.PrimaryButton
import com.veya.app.ui.components.SecondaryButton
import com.veya.app.ui.theme.LocalVeyaUi
import com.veya.app.ui.theme.VeyaColors
import com.veya.app.ui.theme.VeyaMotion
import com.veya.app.ui.theme.VeyaSizes
import com.veya.app.ui.theme.VeyaSpacing
import com.veya.app.ui.theme.VeyaType
import com.veya.app.ui.theme.veyaStaggerEnter
import java.math.BigDecimal

@Composable
fun ImportDoneScreen(
    result: ImportSaveResult,
    accountName: String,
    spentAdded: BigDecimal,
    receivedAdded: BigDecimal,
    onSeeDashboard: () -> Unit,
    onUndo: () -> Unit,
    onImportAnother: () -> Unit,
) {
    val animations = LocalVeyaUi.current.animationsEnabled
    val checkScale = remember { Animatable(if (animations) 0.4f else 1f) }
    LaunchedEffect(animations) {
        if (animations) {
            checkScale.snapTo(0.4f)
            checkScale.animateTo(1f, animationSpec = VeyaMotion.springBouncy())
        } else {
            checkScale.snapTo(1f)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .veyaStaggerEnter(0),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(VeyaSizes.doneBadge)
                .graphicsLayer {
                    scaleX = checkScale.value
                    scaleY = checkScale.value
                }
                .border(VeyaSizes.strokeThick, VeyaColors.accent, CircleShape),
        ) {
            Icon(
                imageVector = Icons.Outlined.Check,
                contentDescription = "Import complete",
                tint = VeyaColors.accent,
                modifier = Modifier.size(VeyaSizes.iconLg),
            )
        }
        Spacer(Modifier.height(VeyaSpacing.md))
        Text(text = "Import complete", style = VeyaType.title)
        Spacer(Modifier.height(VeyaSpacing.sm))
        Text(
            text = ImportReviewCopy.doneSummary(
                saved = result.savedCount,
                accountName = accountName,
                skipped = result.duplicatesSkipped,
            ),
            style = VeyaType.body.copy(color = VeyaColors.text2),
        )
        Spacer(Modifier.height(VeyaSpacing.md))
        Text(text = "Spent added", style = VeyaType.caption.copy(color = VeyaColors.text3))
        AmountText(amount = spentAdded, kind = AmountKind.Spending, style = VeyaType.section, animate = true)
        Spacer(Modifier.height(VeyaSpacing.xs))
        Text(text = "Received added", style = VeyaType.caption.copy(color = VeyaColors.text3))
        AmountText(amount = receivedAdded, kind = AmountKind.Income, style = VeyaType.section, animate = true)
        Spacer(Modifier.height(VeyaSpacing.xl))
        PrimaryButton(label = "See dashboard", onClick = onSeeDashboard)
        Spacer(Modifier.height(VeyaSpacing.sm))
        SecondaryButton(label = "Undo this import", onClick = onUndo)
        Spacer(Modifier.height(VeyaSpacing.sm))
        SecondaryButton(label = "Import another", onClick = onImportAnother)
    }
}
