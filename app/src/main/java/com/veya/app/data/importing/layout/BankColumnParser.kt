package com.veya.app.data.importing.layout

import com.veya.app.data.dates.DateOrder
import com.veya.app.data.dates.StatementDateParser
import com.veya.app.data.db.entity.TxDirection
import com.veya.app.data.importing.ExtractedDocument
import com.veya.app.data.importing.MerchantCleaner
import com.veya.app.data.importing.ParseResult
import com.veya.app.data.importing.ParsedRow
import com.veya.app.data.importing.RowStatus
import com.veya.app.data.importing.TextLine
import com.veya.app.data.money.MoneyFormat
import java.math.BigDecimal

/**
 * Bank column table (HDFC/SBI/ICICI/Axis/Kotak-style) — brief §7.3.3.
 */
object BankColumnParser : LayoutParser {
    override val name: String = "Bank column table"

    private val headerTokens = listOf("date", "narration", "description", "particulars", "withdrawal", "debit", "deposit", "credit", "balance")

    override fun recognises(document: ExtractedDocument): Boolean =
        document.allLines.any { line -> isHeader(line) }

    override fun parse(document: ExtractedDocument): ParseResult {
        val lines = document.allLines
        val headerIndex = lines.indexOfFirst { isHeader(it) }
        if (headerIndex < 0) return ParseResult(emptyList(), name)

        val header = lines[headerIndex]
        val columns = resolveColumns(header)
        val dateOrder = StatementDateParser.inferOrder(
            lines.mapNotNull { line ->
                columns.date?.let { idx -> line.cells.getOrNull(idx)?.text }
            },
        )

        val rows = mutableListOf<ParsedRow>()
        var pendingNarration: StringBuilder? = null
        var pendingRow: ParsedRow? = null

        fun flushPending() {
            val row = pendingRow ?: return
            val narr = pendingNarration?.toString()?.trim().orEmpty().ifBlank { row.narration }
            val cleaned = MerchantCleaner.clean(narr)
            rows += row.copy(
                narration = narr,
                merchant = cleaned.merchant,
                reference = row.reference ?: cleaned.reference,
                referenceNamespace = row.referenceNamespace ?: cleaned.referenceNamespace,
            )
            pendingRow = null
            pendingNarration = null
        }

        for (line in lines.drop(headerIndex + 1)) {
            if (isHeader(line) || isNoise(line)) continue
            val dateCell = columns.date?.let { line.cells.getOrNull(it)?.text }.orEmpty()
            val dateResult = StatementDateParser.parse(dateCell, dateOrder)
            val looksLikeDate = dateResult.date != null || dateCell.matches(Regex("""\d{1,2}[/.\-]\d{1,2}[/.\-]\d{2,4}"""))

            if (!looksLikeDate) {
                // Wrapped narration continuation
                if (pendingRow != null) {
                    val extra = line.text.trim()
                    if (extra.isNotEmpty()) {
                        pendingNarration = (pendingNarration ?: StringBuilder(pendingRow!!.narration)).append(' ').append(extra)
                    }
                }
                continue
            }

            flushPending()
            val narration = columns.narration?.let { line.cells.getOrNull(it)?.text }.orEmpty()
            val withdrawal = columns.withdrawal?.let { line.cells.getOrNull(it)?.text }?.let { MoneyFormat.parseAmountOnly(it) }
            val deposit = columns.deposit?.let { line.cells.getOrNull(it)?.text }?.let { MoneyFormat.parseAmountOnly(it) }
            val balance = columns.balance?.let { line.cells.getOrNull(it)?.text }?.let { MoneyFormat.parseAmountOnly(it) }
            val reference = columns.ref?.let { line.cells.getOrNull(it)?.text }?.trim()?.ifBlank { null }

            var amount: BigDecimal? = null
            var direction: TxDirection? = null
            when {
                withdrawal != null && withdrawal.signum() > 0 -> {
                    amount = withdrawal
                    direction = TxDirection.Debit
                }
                deposit != null && deposit.signum() > 0 -> {
                    amount = deposit
                    direction = TxDirection.Credit
                }
            }

            val cleaned = MerchantCleaner.clean(narration)
            pendingRow = ParsedRow(
                date = dateResult.date,
                amount = amount,
                direction = direction,
                narration = narration,
                merchant = cleaned.merchant,
                balance = balance,
                reference = reference ?: cleaned.reference,
                referenceNamespace = cleaned.referenceNamespace,
                status = RowStatus.Success,
                page = line.page,
                lowConfidence = dateResult.needsCorrection,
            )
            pendingNarration = StringBuilder(narration)
        }
        flushPending()

        val withBalanceWarnings = applyBalanceCheck(rows)
        return ParseResult(rows = withBalanceWarnings, layoutName = name)
    }

    private fun applyBalanceCheck(rows: List<ParsedRow>): List<ParsedRow> {
        if (rows.size < 2) return rows
        val out = rows.toMutableList()
        for (i in 1 until out.size) {
            val prev = out[i - 1]
            val cur = out[i]
            val prevBal = prev.balance ?: continue
            val curBal = cur.balance ?: continue
            val amt = cur.amount ?: continue
            val dir = cur.direction ?: continue
            val expected = when (dir) {
                TxDirection.Debit -> prevBal.subtract(amt)
                TxDirection.Credit -> prevBal.add(amt)
            }
            if (expected.compareTo(curBal) != 0) {
                out[i] = cur.copy(warning = "Balance check mismatch", lowConfidence = true)
            }
        }
        return out
    }

    private data class Columns(
        val date: Int?,
        val narration: Int?,
        val withdrawal: Int?,
        val deposit: Int?,
        val balance: Int?,
        val ref: Int?,
    )

    private fun resolveColumns(header: TextLine): Columns {
        fun find(vararg names: String): Int? =
            header.cells.indexOfFirst { cell ->
                val t = cell.text.lowercase()
                names.any { t.contains(it) }
            }.takeIf { it >= 0 }

        return Columns(
            date = find("date"),
            narration = find("narration", "description", "particulars"),
            withdrawal = find("withdrawal", "debit"),
            deposit = find("deposit", "credit"),
            balance = find("balance"),
            ref = find("ref", "chq", "cheque"),
        )
    }

    private fun isHeader(line: TextLine): Boolean {
        val joined = line.text.lowercase()
        val hits = headerTokens.count { joined.contains(it) }
        return hits >= 3 && joined.contains("date")
    }

    private fun isNoise(line: TextLine): Boolean {
        val t = line.text.lowercase()
        return t.contains("opening balance") ||
            t.contains("closing balance") ||
            t.startsWith("total") ||
            t.contains("page ") ||
            t.contains("statement of account")
    }
}
