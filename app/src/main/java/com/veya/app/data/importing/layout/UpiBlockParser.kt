package com.veya.app.data.importing.layout

import com.veya.app.data.dates.StatementDateParser
import com.veya.app.data.db.entity.TxDirection
import com.veya.app.data.importing.ExtractedDocument
import com.veya.app.data.importing.MerchantCleaner
import com.veya.app.data.importing.ParseResult
import com.veya.app.data.importing.ParsedRow
import com.veya.app.data.importing.RowStatus
import com.veya.app.data.money.MoneyFormat
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * PhonePe / GPay style UPI blocks (brief §7.3.2).
 */
object UpiBlockParser : LayoutParser {
    override val name: String = "UPI block"

    private val statusWords = Regex("""(?i)\b(success|failed|pending|reversed)\b""")
    private val debitCredit = Regex("""(?i)\b(debited|credited)\b""")
    private val signed = Regex("""([+\−\-])\s*₹?\s*([0-9][0-9,]*(?:\.\d+)?)""")
    private val rupeeAmount = Regex("""(?i)(?:debited|credited)?\s*₹\s*([0-9][0-9,]*(?:\.\d+)?)""")
    private val dateLine = Regex(
        """(?i)(\d{1,2}\s+[A-Za-z]{3}\s+\d{4}|\d{1,2}[/.\-]\d{1,2}[/.\-]\d{2,4})(?:\s+(\d{1,2}:\d{2}(?:\s*[AP]M)?))?""",
    )

    override fun recognises(document: ExtractedDocument): Boolean {
        val text = document.allLines.joinToString("\n") { it.text }
        return statusWords.containsMatchIn(text) &&
            (debitCredit.containsMatchIn(text) || signed.containsMatchIn(text)) &&
            !text.contains("Paid to", ignoreCase = true) // prefer Paytm parser first
    }

    override fun parse(document: ExtractedDocument): ParseResult {
        val lines = document.allLines
        val rows = mutableListOf<ParsedRow>()
        var i = 0
        while (i < lines.size) {
            val text = lines[i].text.trim()
            val dateMatch = dateLine.find(text)
            if (dateMatch == null) {
                i++
                continue
            }
            val date = StatementDateParser.parse(dateMatch.groupValues[1]).date
            val timeRaw = dateMatch.groupValues.getOrNull(2).orEmpty()
            val time = timeRaw.takeIf { it.isNotBlank() }?.let {
                runCatching {
                    if (it.contains("M", ignoreCase = true)) {
                        LocalTime.parse(it.uppercase(Locale.ENGLISH).trim(), DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH))
                    } else {
                        LocalTime.parse(it.trim(), DateTimeFormatter.ofPattern("H:mm"))
                    }
                }.getOrNull()
            }

            var payee = ""
            var status = RowStatus.Unknown
            var amount = null as java.math.BigDecimal?
            var direction = null as TxDirection?
            var j = i + 1
            while (j < lines.size && j <= i + 5) {
                val l = lines[j].text.trim()
                if (dateLine.containsMatchIn(l)) break
                statusWords.find(l)?.let { m ->
                    status = when (m.groupValues[1].lowercase()) {
                        "success" -> RowStatus.Success
                        "failed" -> RowStatus.Failed
                        "pending" -> RowStatus.Pending
                        "reversed" -> RowStatus.Reversed
                        else -> RowStatus.Unknown
                    }
                }
                when {
                    l.contains("debited", true) -> direction = TxDirection.Debit
                    l.contains("credited", true) -> direction = TxDirection.Credit
                }
                signed.find(l)?.let { m ->
                    amount = MoneyFormat.parseAmountOnly(m.groupValues[2])
                    direction = direction ?: if (m.groupValues[1] == "+") TxDirection.Credit else TxDirection.Debit
                }
                if (amount == null && direction != null) {
                    rupeeAmount.find(l)?.let { m ->
                        amount = MoneyFormat.parseAmountOnly(m.groupValues[1])
                    }
                }
                if (amount == null && direction != null) {
                    MoneyFormat.parseAmountOnly(l)?.let { amount = it }
                }
                if (payee.isEmpty() && l.any { it.isLetter() } &&
                    !statusWords.containsMatchIn(l) &&
                    !debitCredit.containsMatchIn(l) &&
                    MoneyFormat.parse(l) == null
                ) {
                    payee = l
                }
                j++
            }

            // Unsigned without Debited/Credited → ignore amount
            if (amount != null && direction == null) {
                amount = null
            }

            if (amount != null && direction != null) {
                val cleaned = MerchantCleaner.clean(payee.ifBlank { text })
                rows += ParsedRow(
                    date = date,
                    time = time,
                    amount = amount,
                    direction = direction,
                    narration = payee.ifBlank { text },
                    merchant = cleaned.merchant,
                    reference = cleaned.reference,
                    referenceNamespace = cleaned.referenceNamespace,
                    status = status,
                    page = lines[i].page,
                )
            }
            i = maxOf(j, i + 1)
        }
        return ParseResult(rows = rows, layoutName = name)
    }
}
