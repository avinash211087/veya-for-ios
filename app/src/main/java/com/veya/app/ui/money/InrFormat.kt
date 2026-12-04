package com.veya.app.ui.money

import java.math.BigDecimal
import java.math.RoundingMode

/**
 * Formats a non-negative amount in Indian grouping: ₹1,23,456.78
 * Uses [BigDecimal] only — never Double/Float.
 */
fun formatInr(
    amount: BigDecimal,
    showDecimals: Boolean = true,
): String {
    val scaled = amount.abs().setScale(2, RoundingMode.HALF_UP)
    val plain = scaled.toPlainString()
    val parts = plain.split('.')
    val intPart = parts[0]
    val frac = parts.getOrElse(1) { "00" }

    val grouped = groupIndian(intPart)
    return if (showDecimals) "$grouped.$frac" else grouped
}

fun formatInrWithSymbol(
    amount: BigDecimal,
    showDecimals: Boolean = true,
): String = "₹${formatInr(amount, showDecimals)}"

private fun groupIndian(intDigits: String): String {
    if (intDigits.length <= 3) return intDigits
    val lastThree = intDigits.takeLast(3)
    val head = intDigits.dropLast(3)
    val sb = StringBuilder()
    var i = head.length
    while (i > 0) {
        val start = (i - 2).coerceAtLeast(0)
        if (sb.isNotEmpty()) sb.insert(0, ',')
        sb.insert(0, head.substring(start, i))
        i = start
    }
    return "$sb,$lastThree"
}

/** Parses a user-typed INR string into BigDecimal; null if unreadable. */
fun parseInr(raw: String): BigDecimal? {
    val cleaned = raw
        .replace("₹", "")
        .replace("Rs", "", ignoreCase = true)
        .replace("INR", "", ignoreCase = true)
        .replace(",", "")
        .trim()
    if (cleaned.isEmpty()) return null
    return cleaned.toBigDecimalOrNull()
}
