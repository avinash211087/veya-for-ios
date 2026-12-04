package com.veya.app.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Design tokens from the Veya brief §4.2.
 * Screens and components must use these — no raw colours or sizes.
 */
object VeyaColors {
    val bg = Color(0xFF0A0A0B)
    val surface = Color(0xFF161618)
    val surfaceRaised = Color(0xFF1F1F22)
    val stroke = Color.White.copy(alpha = 0.08f)
    val text = Color(0xFFF5F5F2)
    val text2 = Color(0xFFF5F5F2).copy(alpha = 0.60f)
    val text3 = Color(0xFFF5F5F2).copy(alpha = 0.38f)
    val accent = Color(0xFFC5F27A)
    val danger = Color(0xFFE0634B)
    val warning = Color(0xFFE8B04B)
    val primaryButton = Color(0xFFF5F5F2)
    val primaryButtonText = Color(0xFF0A0A0B)
}

object CategoryTint {
    val foodDining = Color(0xFFB7735A)
    val groceries = Color(0xFF7FA37C)
    val transport = Color(0xFF7C8FB3)
    val shopping = Color(0xFFB38AC2)
    val billsUtilities = Color(0xFFC2A25E)
    val entertainment = Color(0xFFC27A9A)
    val health = Color(0xFF6FB3A8)
    val travel = Color(0xFF5E9BC2)
    val education = Color(0xFF9C8E6B)
    val investments = Color(0xFF8FB35E)
    val income = Color(0xFFC5F27A)
    val transfers = Color(0xFF8A8A8E)
    val cashWithdrawal = Color(0xFFA0A0A4)
    val uncategorised = Color(0xFF5A5A5E)

    fun forName(name: String): Color = when (name.lowercase()) {
        "food & dining", "food and dining", "food" -> foodDining
        "groceries" -> groceries
        "transport" -> transport
        "shopping" -> shopping
        "bills & utilities", "bills and utilities", "bills" -> billsUtilities
        "entertainment" -> entertainment
        "health" -> health
        "travel" -> travel
        "education" -> education
        "investments" -> investments
        "income" -> income
        "transfers" -> transfers
        "cash withdrawal" -> cashWithdrawal
        else -> uncategorised
    }

    fun forToken(token: String): Color = when (token) {
        "foodDining" -> foodDining
        "groceries" -> groceries
        "transport" -> transport
        "shopping" -> shopping
        "billsUtilities" -> billsUtilities
        "entertainment" -> entertainment
        "health" -> health
        "travel" -> travel
        "education" -> education
        "investments" -> investments
        "income" -> income
        "transfers" -> transfers
        "cashWithdrawal" -> cashWithdrawal
        else -> uncategorised
    }
}

object VeyaSpacing {
    val xxs: Dp = 4.dp
    val xs: Dp = 8.dp
    val sm: Dp = 12.dp
    val md: Dp = 16.dp
    val lg: Dp = 20.dp
    val xl: Dp = 24.dp
    val xxl: Dp = 32.dp
    val screenHorizontal: Dp = 20.dp
    /** Extra bottom inset so list content clears the tab bar + FAB. */
    val scrollBottomClearance: Dp = 120.dp
}

object VeyaRadius {
    val card: Dp = 24.dp
    val smallCard: Dp = 16.dp
    val input: Dp = 14.dp
    val pill: Dp = 999.dp
}

/** Layout sizes — screens must not hard-code raw dp for touch / stroke. */
object VeyaSizes {
    val touchTarget: Dp = 48.dp
    val strokeHairline: Dp = 1.dp
    val strokeThick: Dp = 2.dp
    val iconSm: Dp = 20.dp
    val iconMd: Dp = 24.dp
    val iconLg: Dp = 36.dp
    val dropZoneHeight: Dp = 160.dp
    val chartHeight: Dp = 180.dp
    val doneBadge: Dp = 72.dp
    val amountBlur: Dp = 12.dp
    val progressRing: Dp = 56.dp
    val progressRingStroke: Dp = 6.dp
    val spinner: Dp = 40.dp
    /** Amounts may shrink to this fraction of style size under large text. */
    const val amountMinScale = 0.7f
}

@Immutable
object VeyaType {
    private val sans = FontFamily.SansSerif

    val heroAmount = TextStyle(
        fontFamily = sans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 64.sp,
        letterSpacing = (-1.5).sp,
        fontFeatureSettings = "tnum",
        color = VeyaColors.text,
    )

    val largeTitle = TextStyle(
        fontFamily = sans,
        fontWeight = FontWeight.Bold,
        fontSize = 34.sp,
        color = VeyaColors.text,
    )

    val title = TextStyle(
        fontFamily = sans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        color = VeyaColors.text,
    )

    val section = TextStyle(
        fontFamily = sans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 17.sp,
        color = VeyaColors.text,
    )

    val body = TextStyle(
        fontFamily = sans,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        color = VeyaColors.text,
    )

    val caption = TextStyle(
        fontFamily = sans,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        color = VeyaColors.text2,
    )

    val micro = TextStyle(
        fontFamily = sans,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        color = VeyaColors.text3,
    )

    val amount = TextStyle(
        fontFamily = sans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        fontFeatureSettings = "tnum",
        color = VeyaColors.text,
    )

    /** ₹ glyph ~60% of the amount size, baseline-aligned. */
    fun rupeeMark(of: TextStyle): TextStyle = of.copy(
        fontSize = of.fontSize * 0.6f,
        baselineShift = BaselineShift.None,
        fontWeight = FontWeight.Medium,
    )
}
