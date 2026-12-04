package com.veya.app.data.importing.layout

import com.veya.app.data.dates.StatementDateParser
import com.veya.app.data.db.entity.TxDirection
import com.veya.app.data.importing.ExtractedDocument
import com.veya.app.data.importing.MerchantCleaner
import com.veya.app.data.importing.ParseResult
import com.veya.app.data.importing.ParsedRow
import com.veya.app.data.importing.RowStatus
import com.veya.app.data.money.MoneyFormat

/**
 * One transaction per line with Dr/Cr marks (brief §7.3.4).
 */
object TextTableParser : LayoutParser {
    override val name: String = "Text table"

    private val linePattern = Regex(
        """(?i)^(\d{1,2}[/.\-]\d{1,2}[/.\-]\d{2,4})\s+(.+?)\s+([0-9,]+\.\d{2})\s*(Dr|Cr)\b""",
    )

    override fun recognises(document: ExtractedDocument): Boolean =
        document.allLines.count { linePattern.containsMatchIn(it.text) } >= 1

    override fun parse(document: ExtractedDocument): ParseResult {
        val rawDates = document.allLines.mapNotNull { linePattern.find(it.text)?.groupValues?.get(1) }
        val order = StatementDateParser.inferOrder(rawDates)
        val rows = document.allLines.mapNotNull { line ->
            val m = linePattern.find(line.text) ?: return@mapNotNull null
            val date = StatementDateParser.parse(m.groupValues[1], order).date
            val narration = m.groupValues[2].trim()
            val amount = MoneyFormat.parseAmountOnly(m.groupValues[3]) ?: return@mapNotNull null
            val direction = if (m.groupValues[4].equals("Cr", true)) TxDirection.Credit else TxDirection.Debit
            val cleaned = MerchantCleaner.clean(narration)
            ParsedRow(
                date = date,
                amount = amount,
                direction = direction,
                narration = narration,
                merchant = cleaned.merchant,
                reference = cleaned.reference,
                referenceNamespace = cleaned.referenceNamespace,
                status = RowStatus.Success,
                page = line.page,
            )
        }
        return ParseResult(rows = rows, layoutName = name)
    }
}
