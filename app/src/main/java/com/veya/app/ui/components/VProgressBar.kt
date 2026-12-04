package com.veya.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.veya.app.ui.theme.LocalVeyaUi
import com.veya.app.ui.theme.VeyaColors
import com.veya.app.ui.theme.VeyaMotion
import com.veya.app.ui.theme.VeyaPreview
import java.math.BigDecimal
import java.math.RoundingMode

/**
 * Rounded progress bar. Fill colour:
 * - lime under 80%
 * - amber 80–100%
 * - brick over 100%
 * Solid colours only — no gradient.
 */
@Composable
fun VProgressBar(
    spent: BigDecimal,
    budget: BigDecimal,
    modifier: Modifier = Modifier,
) {
    val ratio = if (budget.compareTo(BigDecimal.ZERO) <= 0) {
        0f
    } else {
        spent.divide(budget, 4, RoundingMode.HALF_UP).toFloat()
    }
    val fillColor = when {
        ratio > 1f -> VeyaColors.danger
        ratio >= 0.8f -> VeyaColors.warning
        else -> VeyaColors.accent
    }
    val visualFraction = ratio.coerceIn(0f, 1.15f).coerceAtMost(1f)
    val animationsEnabled = LocalVeyaUi.current.animationsEnabled
    val animated = remember { Animatable(0f) }

    LaunchedEffect(visualFraction, animationsEnabled) {
        if (animationsEnabled) {
            animated.snapTo(0f)
            animated.animateTo(visualFraction, animationSpec = VeyaMotion.springSoft())
        } else {
            animated.snapTo(visualFraction)
        }
    }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(8.dp),
    ) {
        val radius = CornerRadius(size.height / 2f, size.height / 2f)
        drawRoundRect(
            color = VeyaColors.surfaceRaised,
            cornerRadius = radius,
        )
        drawRoundRect(
            color = fillColor,
            size = Size(size.width * animated.value, size.height),
            cornerRadius = radius,
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0A0A0B)
@Composable
private fun VProgressBarPreview() {
    VeyaPreview {
        VProgressBar(spent = BigDecimal("18000"), budget = BigDecimal("30000"))
    }
}
