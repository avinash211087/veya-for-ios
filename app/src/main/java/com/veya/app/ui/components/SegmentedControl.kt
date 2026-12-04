package com.veya.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.veya.app.ui.theme.LocalVeyaUi
import com.veya.app.ui.theme.VeyaColors
import com.veya.app.ui.theme.VeyaMotion
import com.veya.app.ui.theme.VeyaPreview
import com.veya.app.ui.theme.VeyaRadius
import com.veya.app.ui.theme.VeyaSpacing
import com.veya.app.ui.theme.VeyaType

@Composable
fun SegmentedControl(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(VeyaRadius.pill)
    val animations = LocalVeyaUi.current.animationsEnabled
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(VeyaColors.glassRaised)
            .padding(VeyaSpacing.xxs)
            .height(48.dp),
    ) {
        val segmentWidth = maxWidth / options.size.coerceAtLeast(1)
        val targetOffset = segmentWidth * selectedIndex.coerceIn(0, options.lastIndex.coerceAtLeast(0))
        val offsetX by animateDpAsState(
            targetValue = targetOffset,
            animationSpec = if (animations) VeyaMotion.springSnappy() else VeyaMotion.easeOut(0),
            label = "segmentOffset",
        )
        Box(
            modifier = Modifier
                .offset(x = offsetX)
                .width(segmentWidth)
                .fillMaxHeight()
                .clip(shape)
                .background(VeyaColors.glass),
        )
        Row(modifier = Modifier.fillMaxWidth().fillMaxHeight()) {
            options.forEachIndexed { index, label ->
                val selected = index == selectedIndex
                val color by animateColorAsState(
                    targetValue = if (selected) VeyaColors.text else VeyaColors.text2,
                    animationSpec = if (animations) VeyaMotion.easeOut(220) else VeyaMotion.easeOut(0),
                    label = "segmentLabel",
                )
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable(role = Role.Tab) { onSelect(index) },
                ) {
                    Text(
                        text = label,
                        style = VeyaType.caption.copy(color = color),
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0A0A0B)
@Composable
private fun SegmentedControlPreview() {
    VeyaPreview {
        SegmentedControl(
            options = listOf("Month", "Quarter", "Year", "FY"),
            selectedIndex = 0,
            onSelect = {},
        )
    }
}
