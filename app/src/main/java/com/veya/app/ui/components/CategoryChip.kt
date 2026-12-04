package com.veya.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.veya.app.ui.theme.CategoryTint
import com.veya.app.ui.theme.VeyaColors
import com.veya.app.ui.theme.VeyaPreview
import com.veya.app.ui.theme.VeyaRadius
import com.veya.app.ui.theme.VeyaSpacing
import com.veya.app.ui.theme.VeyaType
import com.veya.app.ui.theme.VeyaSizes

@Composable
fun CategoryChip(
    name: String?,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val empty = name.isNullOrBlank()
    val shape = RoundedCornerShape(VeyaRadius.pill)
    val label = if (empty) "Choose category" else checkNotNull(name)
    val tint = if (empty) VeyaColors.text3 else CategoryTint.forName(label)

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(VeyaSpacing.xs),
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .clip(shape)
            .then(
                if (empty) {
                    Modifier.drawBehind {
                        drawRoundRect(
                            color = VeyaColors.text3,
                            cornerRadius = CornerRadius(size.height / 2f, size.height / 2f),
                            style = Stroke(
                                width = VeyaSizes.strokeHairline.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f),
                            ),
                        )
                    }
                } else {
                    Modifier.border(VeyaSizes.strokeHairline, VeyaColors.stroke, shape)
                },
            )
            .then(
                if (onClick != null) {
                    Modifier.clickable(role = Role.Button, onClick = onClick)
                } else {
                    Modifier
                },
            )
            .padding(horizontal = VeyaSpacing.sm, vertical = VeyaSpacing.xs),
    ) {
        if (!empty) {
            Canvas(modifier = Modifier.size(8.dp)) {
                drawCircle(color = tint)
            }
        }
        Text(
            text = label,
            style = VeyaType.caption.copy(
                color = if (empty) VeyaColors.text3 else VeyaColors.text,
            ),
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0A0A0B)
@Composable
private fun CategoryChipFilledPreview() {
    VeyaPreview { CategoryChip(name = "Food & Dining") }
}

@Preview(showBackground = true, backgroundColor = 0xFF0A0A0B)
@Composable
private fun CategoryChipEmptyPreview() {
    VeyaPreview { CategoryChip(name = null) }
}
