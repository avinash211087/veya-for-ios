package com.veya.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.veya.app.ui.theme.VeyaColors
import com.veya.app.ui.theme.VeyaPreview
import com.veya.app.ui.theme.VeyaRadius
import com.veya.app.ui.theme.VeyaSpacing
import com.veya.app.ui.theme.VeyaType
import com.veya.app.ui.theme.VeyaSizes

@Composable
fun VCard(
    modifier: Modifier = Modifier,
    raised: Boolean = false,
    content: @Composable BoxScope.() -> Unit,
) {
    val shape = RoundedCornerShape(VeyaRadius.card)
    Box(
        modifier = modifier
            .clip(shape)
            .background(if (raised) VeyaColors.surfaceRaised else VeyaColors.surface)
            .border(width = VeyaSizes.strokeHairline, color = VeyaColors.stroke, shape = shape)
            .padding(VeyaSpacing.md),
        content = content,
    )
}

@Preview(showBackground = true, backgroundColor = 0xFF0A0A0B)
@Composable
private fun VCardPreview() {
    VeyaPreview {
        VCard(modifier = Modifier.fillMaxWidth()) {
            Text("Card surface", style = VeyaType.body)
        }
    }
}
