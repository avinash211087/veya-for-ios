package com.veya.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.veya.app.R
import com.veya.app.ui.money.formatInr
import com.veya.app.ui.theme.LocalVeyaUi
import com.veya.app.ui.theme.VeyaColors
import com.veya.app.ui.theme.VeyaPreview
import com.veya.app.ui.theme.VeyaType
import java.math.BigDecimal
import java.math.RoundingMode

enum class AmountKind { Spending, Income }

@Composable
fun AmountText(
    amount: BigDecimal,
    kind: AmountKind = AmountKind.Spending,
    style: TextStyle = VeyaType.amount,
    animate: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val ui = LocalVeyaUi.current
    val hide = ui.hideAmounts
    val color = when (kind) {
        AmountKind.Spending -> VeyaColors.text
        AmountKind.Income -> VeyaColors.accent
    }

    val target = amount.abs().setScale(2, RoundingMode.HALF_UP)
    val progress = remember { Animatable(if (animate && ui.animationsEnabled) 0f else 1f) }

    LaunchedEffect(target, animate, ui.animationsEnabled) {
        if (animate && ui.animationsEnabled) {
            progress.snapTo(0f)
            progress.animateTo(1f, animationSpec = tween(durationMillis = 450))
        } else {
            progress.snapTo(1f)
        }
    }

    val displayed = if (animate && ui.animationsEnabled) {
        target.multiply(BigDecimal.valueOf(progress.value.toDouble()))
            .setScale(2, RoundingMode.HALF_UP)
    } else {
        target
    }

    val prefix = if (kind == AmountKind.Income) "+" else ""
    val number = formatInr(displayed)
    val talkBack = if (hide) {
        androidx.compose.ui.res.stringResource(R.string.amount_hidden)
    } else {
        "$prefix₹$number"
    }

    Row(
        verticalAlignment = Alignment.Bottom,
        modifier = modifier
            .semantics(mergeDescendants = true) { contentDescription = talkBack }
            .then(if (hide) Modifier.blur(12.dp) else Modifier),
    ) {
        Text(
            text = "$prefix₹",
            style = VeyaType.rupeeMark(style).copy(color = color),
            modifier = Modifier.padding(end = 1.dp),
        )
        Text(
            text = number,
            style = style.copy(color = color, fontFeatureSettings = "tnum"),
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0A0A0B)
@Composable
private fun AmountTextSpendingPreview() {
    VeyaPreview {
        AmountText(amount = BigDecimal("123456.78"), kind = AmountKind.Spending, style = VeyaType.heroAmount)
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0A0A0B)
@Composable
private fun AmountTextIncomePreview() {
    VeyaPreview {
        AmountText(amount = BigDecimal("45000"), kind = AmountKind.Income, style = VeyaType.title)
    }
}
