package com.veya.app.data.gemini

import java.time.LocalDate

object GeminiPrompts {

    const val QUERY_PLAN_SCHEMA = """
{
  "metric": "sum|count|average|list|top",
  "filters": {
    "dateFrom": "YYYY-MM-DD or null",
    "dateTo": "YYYY-MM-DD or null",
    "categories": ["category name", "..."],
    "merchants": ["merchant substring", "..."],
    "accounts": ["account name", "..."],
    "direction": "debit|credit|any|spending|income or null"
  },
  "groupBy": "category|merchant|day|none or null",
  "limit": 1-50 or null
}
"""

    fun askVeyaPrompt(
        question: String,
        today: LocalDate,
        categoryNames: List<String>,
    ): String = buildString {
        appendLine("You convert a personal-finance question into a JSON query plan.")
        appendLine("Return ONLY valid JSON matching this schema (no markdown):")
        appendLine(QUERY_PLAN_SCHEMA.trimIndent())
        appendLine("Today's date: $today")
        appendLine("Category names: ${categoryNames.joinToString(", ")}")
        appendLine("Do not invent transactions. Do not include amounts. Only the query plan.")
        appendLine("Question: $question")
    }

    fun voicePrompt(spoken: String, today: LocalDate, categoryNames: List<String>): String =
        buildString {
            appendLine("Parse this spoken expense into strict JSON only (no markdown):")
            appendLine("""{"amount":"string number","direction":"debit|credit","merchant":"string","category":"one of the category names or null","date":"YYYY-MM-DD","note":"string or null"}""")
            appendLine("Today's date: $today")
            appendLine("Category names: ${categoryNames.joinToString(", ")}")
            appendLine("Spoken text: $spoken")
        }
}
