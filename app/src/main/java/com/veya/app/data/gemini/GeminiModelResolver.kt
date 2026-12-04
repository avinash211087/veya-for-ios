package com.veya.app.data.gemini

/**
 * Picks the best Gemini model for Veya (fast JSON / structured answers).
 * Preference order favours current Flash models; falls back to any
 * generateContent-capable model, then the hard default.
 */
object GeminiModelResolver {
    const val DEFAULT_MODEL = "gemini-2.0-flash"

    private val preferred = listOf(
        "gemini-2.5-flash",
        "gemini-2.0-flash",
        "gemini-2.0-flash-lite",
        "gemini-1.5-flash",
        "gemini-1.5-flash-latest",
        "gemini-1.5-pro",
        "gemini-pro",
    )

    fun normalizeName(raw: String): String =
        raw.removePrefix("models/").trim()

    fun pickBest(available: List<String>): String {
        if (available.isEmpty()) return DEFAULT_MODEL
        val normalized = available.map(::normalizeName).filter { it.isNotBlank() }
        for (want in preferred) {
            normalized.firstOrNull { it.equals(want, ignoreCase = true) }?.let { return it }
        }
        // Prefer anything with "flash" in the id
        normalized.firstOrNull { it.contains("flash", ignoreCase = true) }?.let { return it }
        return normalized.first()
    }
}
