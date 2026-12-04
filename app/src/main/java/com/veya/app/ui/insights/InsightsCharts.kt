package com.veya.app.ui.insights

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.unit.dp
import com.veya.app.ui.theme.VeyaColors
import com.veya.app.ui.theme.VeyaSizes
import com.veya.app.ui.theme.VeyaSpacing
import java.math.BigDecimal

@Composable
fun MoneyInOutChart(
    bars: List<PeriodBar>,
    modifier: Modifier = Modifier,
) {
    val max = bars.maxOfOrNull { maxOf(it.income, it.spending) }?.toFloat()?.coerceAtLeast(1f) ?: 1f
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(VeyaSizes.chartHeight),
    ) {
        val padL = VeyaSpacing.xs.toPx()
        val padR = VeyaSpacing.xs.toPx()
        val padT = VeyaSpacing.sm.toPx()
        val padB = VeyaSpacing.xl.toPx() + VeyaSpacing.xxs.toPx()
        val chartW = size.width - padL - padR
        val chartH = size.height - padT - padB
        // Grid
        val gridColor = VeyaColors.stroke
        for (i in 0..3) {
            val y = padT + chartH * i / 3f
            drawLine(gridColor, Offset(padL, y), Offset(padL + chartW, y), strokeWidth = VeyaSizes.strokeHairline.toPx())
        }
        if (bars.isEmpty()) return@Canvas
        val groupW = chartW / bars.size
        val barW = groupW * 0.28f
        bars.forEachIndexed { index, bar ->
            val cx = padL + groupW * index + groupW / 2f
            val inH = (bar.income.toFloat() / max) * chartH
            val outH = (bar.spending.toFloat() / max) * chartH
            drawRect(
                color = VeyaColors.accent,
                topLeft = Offset(cx - barW - 2.dp.toPx(), padT + chartH - inH),
                size = Size(barW, inH.coerceAtLeast(0f)),
            )
            drawRect(
                color = VeyaColors.danger,
                topLeft = Offset(cx + 2.dp.toPx(), padT + chartH - outH),
                size = Size(barW, outH.coerceAtLeast(0f)),
            )
            drawContext.canvas.nativeCanvas.apply {
                val paint = android.graphics.Paint().apply {
                    color = android.graphics.Color.argb(
                        (VeyaColors.text3.alpha * 255).toInt(),
                        (VeyaColors.text3.red * 255).toInt(),
                        (VeyaColors.text3.green * 255).toInt(),
                        (VeyaColors.text3.blue * 255).toInt(),
                    )
                    textAlign = android.graphics.Paint.Align.CENTER
                    textSize = 10.dp.toPx()
                }
                drawText(bar.label, cx, size.height - 8.dp.toPx(), paint)
            }
        }
    }
}

@Composable
fun SingleSeriesBarChart(
    values: List<BigDecimal>,
    labels: List<String>,
    color: androidx.compose.ui.graphics.Color = VeyaColors.danger,
    modifier: Modifier = Modifier,
) {
    val max = values.maxOrNull()?.toFloat()?.coerceAtLeast(1f) ?: 1f
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(140.dp),
    ) {
        val padL = 8.dp.toPx()
        val padR = 8.dp.toPx()
        val padT = 8.dp.toPx()
        val padB = 24.dp.toPx()
        val chartW = size.width - padL - padR
        val chartH = size.height - padT - padB
        if (values.isEmpty()) return@Canvas
        val slot = chartW / values.size
        val barW = slot * 0.55f
        values.forEachIndexed { index, value ->
            val h = (value.toFloat() / max) * chartH
            val x = padL + slot * index + (slot - barW) / 2f
            drawRect(
                color = color,
                topLeft = Offset(x, padT + chartH - h),
                size = Size(barW, h.coerceAtLeast(0f)),
            )
            val label = labels.getOrNull(index).orEmpty()
            if (label.isNotEmpty()) {
                drawContext.canvas.nativeCanvas.apply {
                    val paint = android.graphics.Paint().apply {
                        this.color = android.graphics.Color.argb(
                            (VeyaColors.text3.alpha * 255).toInt(),
                            (VeyaColors.text3.red * 255).toInt(),
                            (VeyaColors.text3.green * 255).toInt(),
                            (VeyaColors.text3.blue * 255).toInt(),
                        )
                        textAlign = android.graphics.Paint.Align.CENTER
                        textSize = 10.dp.toPx()
                    }
                    drawText(label, x + barW / 2f, size.height - 6.dp.toPx(), paint)
                }
            }
        }
    }
}
