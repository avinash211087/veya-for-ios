package com.veya.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.veya.app.ui.theme.VeyaColors
import com.veya.app.ui.theme.VeyaPreview
import com.veya.app.ui.theme.VeyaSpacing

/**
 * Lowercase “veya” + lime period. UI uses system sans (brief §4.2);
 * Inter-geometry SVGs live under assets/brand for reference / marketing.
 */
@Composable
fun VeyaWordmark(
    modifier: Modifier = Modifier,
    textColor: Color = VeyaColors.text,
    style: TextStyle = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        letterSpacing = (-0.4).sp,
        color = textColor,
    ),
) {
    Row(
        verticalAlignment = Alignment.Bottom,
        modifier = modifier,
    ) {
        Text(
            text = "veya",
            style = style.copy(color = textColor),
        )
        Canvas(
            modifier = Modifier
                .padding(start = 3.dp, bottom = 4.dp)
                .size(6.dp),
        ) {
            drawCircle(color = VeyaColors.accent)
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0A0A0B)
@Composable
private fun VeyaWordmarkPreview() {
    VeyaPreview {
        VeyaWordmark(modifier = Modifier.padding(VeyaSpacing.md))
    }
}
