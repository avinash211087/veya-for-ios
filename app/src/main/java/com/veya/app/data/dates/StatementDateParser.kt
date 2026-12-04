package com.veya.app.data.dates

import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.util.Locale

enum class DateOrder {
    DayFirst,
    MonthFirst,
    Ambiguous,
}

data class DateParseResult(
    val date: LocalDate?,
    val order: DateOrder,
    val needsCorrection: Boolean,
)

/**
 * Statement dates are calendar days in India — never zone-shifted instants.
 * Ambiguous numeric dates (both parts ≤ 12): day-first by default; month-first only
 * with evidence from other rows; mixed evidence → needs correction.
 */
object StatementDateParser {

    val indiaZone: ZoneId = ZoneId.of("Asia/Kolkata")

    private val dayFirstNumeric = DateTimeFormatter.ofPattern("d/M/uuuu", Locale.ROOT)
    private val monthFirstNumeric = DateTimeFormatter.ofPattern("M/d/uuuu", Locale.ROOT)
    private val dayFirstDash = DateTimeFormatter.ofPattern("d-M-uuuu", Locale.ROOT)
    private val iso = DateTimeFormatter.ISO_LOCAL_DATE

    fun todayInIndia(): LocalDate = LocalDate.now(indiaZone)

    /**
     * Parse a single date string. For ambiguous `dd/mm` vs `mm/dd`, uses [evidenceOrder]
     * when provided; otherwise defaults to day-first (India).
     */
    fun parse(
        raw: String,
        evidenceOrder: DateOrder? = null,
    ): DateParseResult {
        val text = raw.trim()
        if (text.isEmpty()) {
            return DateParseResult(null, DateOrder.Ambiguous, needsCorrection = true)
        }

        parseIso(text)?.let {
            return DateParseResult(it, DateOrder.DayFirst, needsCorrection = false)
        }

        val parts = text.split('/', '-', '.')
        if (parts.size == 3) {
            val a = parts[0].toIntOrNull()
            val b = parts[1].toIntOrNull()
            val year = normalizeYear(parts[2])
            if (a != null && b != null && year != null) {
                return parseNumeric(a, b, year, evidenceOrder)
            }
        }

        // Named-month forms are unambiguous
        listOf("d MMM uuuu", "d MMMM uuuu", "MMM d, uuuu", "MMMM d, uuuu").forEach { pattern ->
            try {
                val date = LocalDate.parse(text, DateTimeFormatter.ofPattern(pattern, Locale.ENGLISH))
                return DateParseResult(date, DateOrder.DayFirst, needsCorrection = false)
            } catch (_: DateTimeParseException) {
                // try next
            }
        }

        return DateParseResult(null, DateOrder.Ambiguous, needsCorrection = true)
    }

    /**
     * Infer order from a set of statement date strings. Any day/month part > 12
     * decides the order; conflicting evidence → [DateOrder.Ambiguous].
     */
    fun inferOrder(rawDates: Collection<String>): DateOrder {
        var dayFirstHits = 0
        var monthFirstHits = 0
        rawDates.forEach { raw ->
            val parts = raw.trim().split('/', '-', '.')
            if (parts.size != 3) return@forEach
            val a = parts[0].toIntOrNull() ?: return@forEach
            val b = parts[1].toIntOrNull() ?: return@forEach
            when {
                a > 12 && b in 1..12 -> dayFirstHits++
                b > 12 && a in 1..12 -> monthFirstHits++
            }
        }
        return when {
            dayFirstHits > 0 && monthFirstHits > 0 -> DateOrder.Ambiguous
            dayFirstHits > 0 -> DateOrder.DayFirst
            monthFirstHits > 0 -> DateOrder.MonthFirst
            else -> DateOrder.DayFirst // India default when still unclear
        }
    }

    /**
     * Calendar day as stored — formatting must not depend on the device zone.
     */
    fun formatCalendarDay(date: LocalDate, pattern: String = "d MMM yyyy"): String =
        date.format(DateTimeFormatter.ofPattern(pattern, Locale.ENGLISH))

    private fun parseNumeric(
        a: Int,
        b: Int,
        year: Int,
        evidenceOrder: DateOrder?,
    ): DateParseResult {
        val aIsDay = a in 1..31
        val bIsDay = b in 1..31
        val aIsMonth = a in 1..12
        val bIsMonth = b in 1..12

        when {
            a > 12 && bIsMonth -> {
                val date = safeDate(year, b, a)
                return DateParseResult(date, DateOrder.DayFirst, needsCorrection = date == null)
            }
            b > 12 && aIsMonth -> {
                val date = safeDate(year, a, b)
                return DateParseResult(date, DateOrder.MonthFirst, needsCorrection = date == null)
            }
            aIsDay && bIsMonth && aIsMonth && bIsDay -> {
                // Ambiguous: both interpretations possible
                when (evidenceOrder) {
                    DateOrder.MonthFirst -> {
                        val date = safeDate(year, a, b)
                        return DateParseResult(date, DateOrder.MonthFirst, needsCorrection = date == null)
                    }
                    DateOrder.Ambiguous -> {
                        return DateParseResult(null, DateOrder.Ambiguous, needsCorrection = true)
                    }
                    DateOrder.DayFirst, null -> {
                        val date = safeDate(year, b, a)
                        return DateParseResult(date, DateOrder.DayFirst, needsCorrection = date == null)
                    }
                }
            }
            aIsDay && bIsMonth -> {
                val date = safeDate(year, b, a)
                return DateParseResult(date, DateOrder.DayFirst, needsCorrection = date == null)
            }
            aIsMonth && bIsDay -> {
                val date = safeDate(year, a, b)
                return DateParseResult(date, DateOrder.MonthFirst, needsCorrection = date == null)
            }
            else -> return DateParseResult(null, DateOrder.Ambiguous, needsCorrection = true)
        }
    }

    private fun parseIso(text: String): LocalDate? =
        try {
            LocalDate.parse(text, iso)
        } catch (_: DateTimeParseException) {
            try {
                LocalDate.parse(text, dayFirstDash)
            } catch (_: DateTimeParseException) {
                null
            }
        }

    private fun normalizeYear(raw: String): Int? {
        val y = raw.toIntOrNull() ?: return null
        return when {
            y in 0..99 -> 2000 + y
            y in 1900..2100 -> y
            else -> null
        }
    }

    private fun safeDate(year: Int, month: Int, day: Int): LocalDate? =
        try {
            LocalDate.of(year, month, day)
        } catch (_: Exception) {
            null
        }
}
