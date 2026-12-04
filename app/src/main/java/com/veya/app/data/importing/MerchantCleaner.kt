package com.veya.app.data.importing

object MerchantCleaner {

    private val upiRef = Regex("""\b(\d{12})\b""")
    private val longDigits = Regex("""\d{6,}""")
    private val maskedCard = Regex("""X{2,}\d{4}|\*{2,}\d{4}""", RegexOption.IGNORE_CASE)
    private val vpa = Regex("""[a-z0-9._-]+@[a-z]+""", RegexOption.IGNORE_CASE)
    private val prefixes = Regex(
        """^(UPI[/_\-]?|NEFT[/_\-]?|IMPS[/_\-]?|POS[/_\-]?|ACH[/_\-]?|DR[/_\-]?|CR[/_\-]?)""",
        RegexOption.IGNORE_CASE,
    )

    data class CleanResult(
        val merchant: String,
        val reference: String? = null,
        val referenceNamespace: String? = null,
    )

    fun clean(narration: String): CleanResult {
        var text = narration.trim()
        if (text.isEmpty()) return CleanResult(merchant = "Transaction")

        val upi = upiRef.find(text)?.groupValues?.getOrNull(1)
        if (text.uppercase().startsWith("ATM")) {
            return CleanResult(
                merchant = "ATM Withdrawal",
                reference = upi,
                referenceNamespace = upi?.let { "upi" },
            )
        }

        // Prefer token after UPI path segments that looks like a merchant name
        val slashParts = text.split('/', '-', '_').map { it.trim() }.filter { it.isNotEmpty() }
        val candidate = slashParts.firstOrNull { part ->
            part.any { it.isLetter() } &&
                !part.equals("UPI", true) &&
                !part.equals("DR", true) &&
                !part.equals("CR", true) &&
                !part.equals("NEFT", true) &&
                !part.equals("IMPS", true) &&
                !part.equals("POS", true) &&
                !part.equals("ACH", true) &&
                !part.matches(Regex("""\d+""")) &&
                !part.contains('@')
        } ?: text

        text = candidate
            .replace(prefixes, "")
            .replace(maskedCard, " ")
            .replace(vpa, " ")
            .replace(longDigits, " ")
            .replace(Regex("""\s+"""), " ")
            .trim()

        if (text.isEmpty()) text = "Transaction"
        return CleanResult(
            merchant = titleCase(text),
            reference = upi,
            referenceNamespace = upi?.let { "upi" },
        )
    }

    private fun titleCase(raw: String): String =
        raw.lowercase().split(' ').filter { it.isNotEmpty() }.joinToString(" ") { word ->
            word.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
        }
}
