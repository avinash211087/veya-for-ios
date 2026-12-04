package com.veya.app.data.importing.layout

import com.veya.app.data.dates.StatementDateParser
import com.veya.app.data.db.entity.TxDirection
import com.veya.app.data.importing.ExtractedDocument
import com.veya.app.data.importing.MerchantCleaner
import com.veya.app.data.importing.ParseResult
import com.veya.app.data.importing.ParsedRow
import com.veya.app.data.importing.RowStatus
import com.veya.app.data.money.MoneyFormat
import java.math.BigDecimal
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Paytm-style UPI statement blocks (brief §7.3.1).
 * Unsigned amounts are ignored, not guessed.
 */
object PaytmUpiParser : LayoutParser {
    override val name: String = "Paytm UPI"

    private val paidTo = Regex("""(?i)paid to\s+(.+)""")
    private val receivedFrom = Regex("""(?i)received from\s+(.+)""")
    private val upiRef = Regex("""(?i)upi ref(?:erence)?(?: no)?\.?\s*(\d{12})""")
    private val signedAmount = Regex("""([+\−\-])\s*₹?\s*([0-9][0-9,]*(?:\.\d+)?)""")
    private val dateTime = Regex(
        """(?i)(\d{1,2}\s+[A-Za-z]{3}\s+\d{4})(?:\s*,\s*(\d{1,2}:\d{2}\s*[AP]M))?""",
    )

    override fun recognises(document: ExtractedDocument): Boolean {
        val text = document.allLines.joinToString("\n") { it.text }
        return text.contains("Paid to", ignoreCase = true) ||
            text.contains("Received from", ignoreCase = true) ||
            text.contains("UPI Ref", ignoreCase = true)
    }

    override fun parse(document: ExtractedDocument): ParseResult {
        val lines = document.allLines.map { it.text.trim() }.filter { it.isNotEmpty() }
        val rows = mutableListOf<ParsedRow>()
        var i = 0
        var printedDebit = BigDecimal.ZERO
        var printedCredit = BigDecimal.ZERO
        while (i < lines.size) {
            val line = lines[i]
            val paid = paidTo.find(line)
            val received = receivedFrom.find(line)
            if (paid == null && received == null) {
                // Totals lines for mismatch warning
                if (line.contains("total", ignoreCase = true)) {
                    MoneyFormat.parseAmountOnly(line)?.let { /* informational */ }
                }
                i++
                continue
            }
            val merchantRaw = (paid ?: received)!!.groupValues[1].trim()
            var date = null as java.time.LocalDate?
            var time = null as LocalTime?
            var reference: String? = null
            var amount: BigDecimal? = null
            var direction: TxDirection? = null
            var page = document.allLines.getOrNull(i)?.page ?: 1

            var j = i + 1
            while (j < lines.size && j <= i + 6) {
                val l = lines[j]
                if (paidTo.containsMatchIn(l) || receivedFrom.containsMatchIn(l)) break
                dateTime.find(l)?.let { m ->
                    date = StatementDateParser.parse(m.groupValues[1]).date
                    val timeRaw = m.groupValues.getOrNull(2).orEmpty()
                    if (timeRaw.isNotBlank()) {
                        time = runCatching {
                            LocalTime.parse(timeRaw.uppercase(Locale.ENGLISH).trim(), DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH))
                        }.getOrNull()
                    }
                }
                upiRef.find(l)?.let { reference = it.groupValues[1] }
                signedAmount.find(l)?.let { m ->
                    val sign = m.groupValues[1]
                    amount = MoneyFormat.parseAmountOnly(m.groupValues[2])
                    direction = if (sign == "+") TxDirection.Credit else TxDirection.Debit
                }
                // Unsigned amount alone — ignore per brief
                j++
            }

            if (amount != null && direction != null) {
                val cleaned = MerchantCleaner.clean(merchantRaw)
                if (direction == TxDirection.Debit) printedDebit = printedDebit.add(amount)
                else printedCredit = printedCredit.add(amount)
                rows += ParsedRow(
                    date = date,
                    time = time,
                    amount = amount,
                    direction = direction,
                    narration = merchantRaw,
                    merchant = cleaned.merchant,
                    reference = reference ?: cleaned.reference,
                    referenceNamespace = "upi",
                    status = RowStatus.Success,
                    page = page,
                )
            }
            i = maxOf(j, i + 1)
        }

        val warnings = mutableListOf<String>()
        // If a totals line exists and mismatches, keep rows but warn
        val joined = lines.joinToString("\n")
        val totalDebit = Regex("""(?i)total\s+(?:paid|debit|spent)[^\d]*([0-9,]+\.\d{2})""").find(joined)
            ?.groupValues?.get(1)?.let { MoneyFormat.parseAmountOnly(it) }
        if (totalDebit != null && totalDebit.compareTo(printedDebit) != 0) {
            warnings += "Printed totals mismatch — rows kept for review"
            return ParseResult(
                rows = rows.map { it.copy(lowConfidence = true, warning = warnings.first()) },
                layoutName = name,
                warnings = warnings,
            )
        }
        return ParseResult(rows = rows, layoutName = name, warnings = warnings)
    }
}
