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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import com.veya.app.R
import com.veya.app.ui.money.formatInr
import com.veya.app.ui.theme.LocalVeyaUi
import com.veya.app.ui.theme.VeyaColors
import com.veya.app.ui.theme.VeyaPreview
import com.veya.app.ui.theme.VeyaSizes
import com.veya.app.ui.theme.VeyaType
import java.math.BigDecimal
import java.math.RoundingMode

enum class AmountKind { Spending, Income }

/**
 * System font scale still applies (Compose multiplies sp), but amounts may be
 * capped so effective scale never exceeds `1 / amountMinScale` (~143%). That lets
 * large text grow while keeping hero amounts from clipping (shrink down toward 70%).
 */
@Composable
fun amountStyleForFontScale(style: TextStyle): TextStyle {
    val fontScale = LocalDensity.current.fontScale
    if (fontScale <= 1f) return style
    val maxEffective = 1f / VeyaSizes.amountMinScale
    val effective = fontScale.coerceAtMost(maxEffective)
    val adjust = effective / fontScale
    return style.copy(
        fontSize = scaleSp(style.fontSize, adjust),
        letterSpacing = scaleSp(style.letterSpacing, adjust),
    )
}

private fun scaleSp(unit: TextUnit, factor: Float): TextUnit {
    if (unit == TextUnit.Unspecified) return unit
    return (unit.value * factor).sp
}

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
    val scaledStyle = amountStyleForFontScale(style)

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
            .then(if (hide) Modifier.blur(VeyaSizes.amountBlur) else Modifier),
    ) {
        Text(
            text = "$prefix₹",
            style = VeyaType.rupeeMark(scaledStyle).copy(color = color),
            maxLines = 1,
            overflow = TextOverflow.Clip,
            modifier = Modifier.padding(end = VeyaSizes.strokeHairline),
        )
        Text(
            text = number,
            style = scaledStyle.copy(color = color, fontFeatureSettings = "tnum"),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            softWrap = false,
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
