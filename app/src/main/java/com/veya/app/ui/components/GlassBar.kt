package com.veya.app.ui.components

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.veya.app.ui.theme.VeyaColors
import com.veya.app.ui.theme.VeyaPreview
import com.veya.app.ui.theme.VeyaSpacing
import com.veya.app.ui.theme.VeyaType
import com.veya.app.ui.theme.VeyaSizes

/**
 * Frosted bottom bar.
 * API 31+: translucent glass fill with specular top edge (backdrop blur is not
 * exposed for Compose chrome; translucent layering is the supported path).
 * Below API 31: solid surface fallback.
 */
@Composable
fun GlassBar(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val blurEra = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    Box(
        modifier = modifier
            .fillMaxWidth()
            .drawBehind {
                if (blurEra) {
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.35f),
                            ),
                        ),
                    )
                }
            }
            .background(
                if (blurEra) VeyaColors.glassBar else VeyaColors.surface,
            )
            .border(width = VeyaSizes.strokeHairline, color = VeyaColors.glassStroke)
            .drawBehind {
                // Top hairline highlight
                drawLine(
                    color = VeyaColors.glassHighlight,
                    start = Offset(0f, 0f),
                    end = Offset(size.width, 0f),
                    strokeWidth = VeyaSizes.strokeHairline.toPx() * 2f,
                )
            }
            .padding(horizontal = VeyaSpacing.lg, vertical = VeyaSpacing.sm),
        content = content,
    )
}

@Preview(showBackground = true, backgroundColor = 0xFF0A0A0B)
@Composable
private fun GlassBarPreview() {
    VeyaPreview {
        GlassBar(modifier = Modifier.height(64.dp)) {
            Text(
                text = "Home · Activity · Insights · Plan",
                style = VeyaType.caption,
                modifier = Modifier.align(Alignment.Center),
                color = VeyaColors.text,
            )
        }
    }
}
