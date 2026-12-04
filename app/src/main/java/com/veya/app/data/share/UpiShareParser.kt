package com.veya.app.data.share

import com.veya.app.data.dates.StatementDateParser
import com.veya.app.data.importing.MerchantCleaner
import com.veya.app.data.money.MoneyFormat
import java.math.BigDecimal
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.util.Locale

data class ParsedShareReceipt(
    val amount: BigDecimal?,
    val payee: String?,
    val date: LocalDate?,
    val upiReference: String?,
    val rawText: String,
)

/**
 * Parses plain-text payment receipts shared from GPay / PhonePe / Paytm / banks.
 */
object UpiShareParser {

    private val amountPatterns = listOf(
        Regex("""(?i)(?:rs\.?|inr|₹)\s*([0-9]+(?:,[0-9]{2,3})*(?:\.[0-9]{1,2})?)"""),
        Regex("""(?i)(?:paid|sent|debited|received)\s+(?:rs\.?|inr|₹)?\s*([0-9]+(?:,[0-9]{2,3})*(?:\.[0-9]{1,2})?)"""),
        Regex("""(?i)amount[:\s]+(?:rs\.?|inr|₹)?\s*([0-9]+(?:,[0-9]{2,3})*(?:\.[0-9]{1,2})?)"""),
    )

    private val payeePatterns = listOf(
        Regex("""(?i)(?:to|paid to|sent to|payee)[:\s]+([A-Za-z0-9 .&'_-]{2,60})"""),
        Regex("""(?i)(?:from)[:\s]+([A-Za-z0-9 .&'_-]{2,60})"""),
    )

    private val upiRef = Regex("""(?i)(?:upi\s*(?:ref(?:erence)?|txn(?:\s*id)?)|utr)[:\s#]*([0-9]{12})""")
    private val bareUpi = Regex("""\b(\d{12})\b""")

    private val datePatterns = listOf(
        DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH),
        DateTimeFormatter.ofPattern("dd/MM/yyyy", Locale.ENGLISH),
        DateTimeFormatter.ofPattern("dd-MM-yyyy", Locale.ENGLISH),
        DateTimeFormatter.ISO_LOCAL_DATE,
    )
    private val dateFinders = listOf(
        Regex("""\b(\d{1,2}\s+[A-Za-z]{3}\s+\d{4})\b"""),
        Regex("""\b(\d{2}/\d{2}/\d{4})\b"""),
        Regex("""\b(\d{2}-\d{2}-\d{4})\b"""),
        Regex("""\b(\d{4}-\d{2}-\d{2})\b"""),
    )

    fun parse(text: String): ParsedShareReceipt {
        val cleaned = MerchantCleaner.clean(text)
        val amount = amountPatterns.firstNotNullOfOrNull { pattern ->
            pattern.find(text)?.groupValues?.getOrNull(1)?.let { MoneyFormat.parseAmountOnly(it) }
        }
        val payee = payeePatterns.firstNotNullOfOrNull { pattern ->
            pattern.find(text)?.groupValues?.getOrNull(1)?.trim()?.takeIf { it.isNotBlank() }
        } ?: cleaned.merchant.takeIf { it.isNotBlank() && it.length in 2..60 && it != "Transaction" }
        val upi = upiRef.find(text)?.groupValues?.getOrNull(1)
            ?: cleaned.reference
            ?: bareUpi.find(text)?.groupValues?.getOrNull(1)
        val date = dateFinders.firstNotNullOfOrNull { finder ->
            val raw = finder.find(text)?.groupValues?.getOrNull(1) ?: return@firstNotNullOfOrNull null
            parseDate(raw)
        } ?: StatementDateParser.todayInIndia()
        return ParsedShareReceipt(
            amount = amount,
            payee = payee,
            date = date,
            upiReference = upi,
            rawText = text,
        )
    }

    private fun parseDate(raw: String): LocalDate? {
        for (fmt in datePatterns) {
            try {
                return LocalDate.parse(raw.trim(), fmt)
            } catch (_: DateTimeParseException) {
                // try next
            }
        }
        return null
    }
}
