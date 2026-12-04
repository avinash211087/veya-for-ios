package com.veya.app.data.gemini

import java.time.LocalDate
import java.time.format.DateTimeParseException

object QueryPlanValidator {

    private val metrics = setOf("sum", "count", "average", "list", "top")
    private val groupBys = setOf("category", "merchant", "day", "none")
    private val directions = setOf("debit", "credit", "any", "spending", "income")

    fun validate(plan: QueryPlan): String? {
        val metric = plan.metric.lowercase().trim()
        if (metric !in metrics) {
            return "I couldn't work that out — try asking about a category, merchant or date range."
        }
        plan.groupBy?.lowercase()?.trim()?.let { g ->
            if (g.isNotEmpty() && g !in groupBys) {
                return "I couldn't work that out — try asking about a category, merchant or date range."
            }
        }
        plan.filters.direction?.lowercase()?.trim()?.let { d ->
            if (d.isNotEmpty() && d !in directions) {
                return "I couldn't work that out — try asking about a category, merchant or date range."
            }
        }
        if (!validOptionalDate(plan.filters.dateFrom) || !validOptionalDate(plan.filters.dateTo)) {
            return "I couldn't work that out — try asking about a category, merchant or date range."
        }
        plan.limit?.let { if (it < 1 || it > 50) return "I couldn't work that out — try asking about a category, merchant or date range." }
        return null
    }

    private fun validOptionalDate(value: String?): Boolean {
        if (value.isNullOrBlank()) return true
        return try {
            LocalDate.parse(value.trim())
            true
        } catch (_: DateTimeParseException) {
            false
        }
    }
}
