package com.veya.app.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.veya.app.ui.theme.LocalVeyaUi
import com.veya.app.ui.theme.VeyaColors
import com.veya.app.ui.theme.VeyaSizes
import com.veya.app.ui.theme.VeyaPreview
import com.veya.app.ui.theme.VeyaRadius
import com.veya.app.ui.theme.VeyaSpacing
import com.veya.app.ui.theme.VeyaType

@Composable
fun MetallicCard(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val shape = RoundedCornerShape(VeyaRadius.card)
    val animationsEnabled = LocalVeyaUi.current.animationsEnabled

    val streakProgress = if (animationsEnabled) {
        val transition = rememberInfiniteTransition(label = "metallicStreak")
        transition.animateFloat(
            initialValue = -0.3f,
            targetValue = 1.3f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 4200, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "streak",
        ).value
    } else {
        -1f
    }

    Box(
        modifier = modifier
            .clip(shape)
            .fillMaxWidth(),
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val brushed = Brush.linearGradient(
                colors = listOf(
                    Color(0xFF1A1A1D),
                    Color(0xFF121214),
                    Color(0xFF1E1E22),
                    Color(0xFF141416),
                ),
                start = Offset.Zero,
                end = Offset(size.width, size.height),
            )
            drawRect(brush = brushed)

            // Faint diagonal brush lines
            val step = 10.dp.toPx()
            var x = -size.height
            while (x < size.width + size.height) {
                drawLine(
                    color = Color.White.copy(alpha = 0.035f),
                    start = Offset(x, 0f),
                    end = Offset(x + size.height, size.height),
                    strokeWidth = VeyaSizes.strokeHairline.toPx(),
                )
                x += step
            }

            if (streakProgress >= 0f) {
                val streakX = size.width * streakProgress
                val streak = Brush.linearGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color.White.copy(alpha = 0.08f),
                        Color.Transparent,
                    ),
                    start = Offset(streakX - 40.dp.toPx(), 0f),
                    end = Offset(streakX + 40.dp.toPx(), size.height),
                )
                drawRect(brush = streak)
            }

            // Hairline border
            drawRoundRect(
                color = VeyaColors.stroke,
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(
                    VeyaRadius.card.toPx(),
                    VeyaRadius.card.toPx(),
                ),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = VeyaSizes.strokeHairline.toPx()),
            )
        }

        Box(
            modifier = Modifier.padding(VeyaSpacing.lg),
            content = content,
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0A0A0B)
@Composable
private fun MetallicCardPreview() {
    VeyaPreview {
        MetallicCard(modifier = Modifier.height(160.dp)) {
            Text("Safe to spend today", style = VeyaType.caption)
        }
    }
}
