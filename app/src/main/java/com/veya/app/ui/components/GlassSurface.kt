package com.veya.app.ui.components

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import com.veya.app.ui.theme.VeyaColors
import com.veya.app.ui.theme.VeyaRadius
import com.veya.app.ui.theme.VeyaSizes

/**
 * Soft frosted glass panel — translucent fill, refined stroke, top highlight.
 * True OS backdrop blur is not available for arbitrary Compose layers; we use
 * translucent glass + specular veils (API-agnostic). [GlassBar] adds a stronger
 * frost treatment for chrome. Sheets use [WindowBlurEffect] where the platform allows.
 */
@Composable
fun GlassSurface(
    modifier: Modifier = Modifier,
    raised: Boolean = false,
    radius: Dp = VeyaRadius.card,
    content: @Composable BoxScope.() -> Unit,
) {
    val shape = RoundedCornerShape(radius)
    val fill = if (raised) VeyaColors.glassRaised else VeyaColors.glass
    val stroke = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        VeyaColors.glassStroke
    } else {
        VeyaColors.stroke
    }
    Box(
        modifier = modifier
            .clip(shape)
            .background(fill)
            .border(width = VeyaSizes.strokeHairline, color = stroke, shape = shape)
            .drawWithContent {
                drawContent()
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            VeyaColors.glassHighlight,
                            Color.Transparent,
                        ),
                        startY = 0f,
                        endY = size.height * 0.42f,
                    ),
                )
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.16f),
                        ),
                        startY = size.height * 0.72f,
                        endY = size.height,
                    ),
                )
            },
        content = content,
    )
}

@Composable
fun GlassPanel(
    modifier: Modifier = Modifier,
    raised: Boolean = false,
    content: @Composable BoxScope.() -> Unit,
) {
    GlassSurface(
        modifier = modifier.fillMaxWidth(),
        raised = raised,
        content = content,
    )
}
