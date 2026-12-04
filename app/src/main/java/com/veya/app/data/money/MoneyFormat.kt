package com.veya.app.data.money

import java.math.BigDecimal
import java.math.RoundingMode

data class ParsedMoney(
    val amount: BigDecimal,
    /** True when the source marked Dr / debit / brackets-as-negative outflow. */
    val isDebitHint: Boolean? = null,
)

/**
 * INR formatting and statement-style parsing. BigDecimal only — never Double/Float.
 */
object MoneyFormat {

    fun formatInr(amount: BigDecimal, showDecimals: Boolean = true): String {
        val scaled = amount.abs().setScale(2, RoundingMode.HALF_UP)
        val plain = scaled.toPlainString()
        val parts = plain.split('.')
        val intPart = parts[0]
        val frac = parts.getOrElse(1) { "00" }
        val grouped = groupIndian(intPart)
        return if (showDecimals) "$grouped.$frac" else grouped
    }

    fun formatInrWithSymbol(amount: BigDecimal, showDecimals: Boolean = true): String =
        "₹${formatInr(amount, showDecimals)}"

    /**
     * Parses amounts such as `1,23,456.78 Dr`, `(1,234.00)`, `Rs 250`, `₹349 Cr`.
     * Returns null when no readable amount is present (missing stays missing).
     */
    fun parse(raw: String): ParsedMoney? {
        var text = raw.trim()
        if (text.isEmpty()) return null

        var debitHint: Boolean? = null
        val lower = text.lowercase()

        when {
            hasTrailingMarker(lower, "dr") -> {
                debitHint = true
                text = stripTrailingMarker(text, "dr")
            }
            hasTrailingMarker(lower, "cr") -> {
                debitHint = false
                text = stripTrailingMarker(text, "cr")
            }
            lower.contains("debit") -> debitHint = true
            lower.contains("credit") -> debitHint = false
        }

        text = text.trim()
        if (text.startsWith("(") && text.endsWith(")")) {
            debitHint = debitHint ?: true
            text = text.substring(1, text.length - 1).trim()
        }

        text = text
            .replace("₹", "")
            .replace("Rs.", "", ignoreCase = true)
            .replace("Rs", "", ignoreCase = true)
            .replace("INR", "", ignoreCase = true)
            .trim()

        if (text.startsWith("-")) {
            debitHint = debitHint ?: true
            text = text.drop(1).trim()
        } else if (text.startsWith("+")) {
            debitHint = debitHint ?: false
            text = text.drop(1).trim()
        }

        text = text.replace(",", "").trim()
        if (text.isEmpty() || !text.matches(Regex("""\d+(\.\d+)?"""))) return null

        val amount = text.toBigDecimalOrNull()?.abs()?.setScale(2, RoundingMode.HALF_UP) ?: return null
        return ParsedMoney(amount = amount, isDebitHint = debitHint)
    }

    fun parseAmountOnly(raw: String): BigDecimal? = parse(raw)?.amount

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

    private fun hasTrailingMarker(lower: String, marker: String): Boolean {
        if (lower.endsWith(" $marker")) return true
        if (!lower.endsWith(marker)) return false
        val before = lower.length - marker.length - 1
        return before < 0 || !lower[before].isLetter()
    }

    private fun stripTrailingMarker(text: String, marker: String): String {
        val trimmed = text.trim()
        val lower = trimmed.lowercase()
        return when {
            lower.endsWith(" $marker") -> trimmed.dropLast(marker.length + 1).trim()
            lower.endsWith(marker) -> trimmed.dropLast(marker.length).trim()
            else -> trimmed
        }
    }
}
