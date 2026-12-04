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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.veya.app.ui.theme.VeyaColors
import com.veya.app.ui.theme.VeyaPreview
import com.veya.app.ui.theme.VeyaSpacing
import com.veya.app.ui.theme.VeyaType
import com.veya.app.ui.theme.VeyaSizes

/**
 * Frosted bottom bar.
 * On API 31+: translucent surface (backdrop blur deferred — see DECISIONS.md).
 * Below API 31: solid [VeyaColors.surface] fallback.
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
            .background(
                if (blurEra) VeyaColors.surface.copy(alpha = 0.88f) else VeyaColors.surface,
            )
            .border(width = VeyaSizes.strokeHairline, color = VeyaColors.stroke)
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
