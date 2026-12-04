package com.veya.app.data.importing.layout

import com.veya.app.data.dates.DateOrder
import com.veya.app.data.dates.StatementDateParser
import com.veya.app.data.db.entity.TxDirection
import com.veya.app.data.importing.MerchantCleaner
import com.veya.app.data.importing.ParseResult
import com.veya.app.data.importing.ParsedRow
import com.veya.app.data.importing.RowStatus
import com.veya.app.data.money.MoneyFormat
import java.math.BigDecimal

/**
 * CSV layouts with header aliases (brief §7.3.5).
 */
object CsvStatementParser : CsvLayoutParser {
    override val name: String = "CSV"

    private val dateAliases = setOf("date", "txn date", "transaction date", "value date")
    private val narrationAliases = setOf("narration", "description", "particulars", "remarks", "details")
    private val debitAliases = setOf("debit", "withdrawal", "withdrawal amt", "dr")
    private val creditAliases = setOf("credit", "deposit", "deposit amt", "cr")
    private val amountAliases = setOf("amount")
    private val typeAliases = setOf("type", "dr/cr", "txn type", "transaction type")
    private val balanceAliases = setOf("balance", "closing balance")
    private val refAliases = setOf("ref", "reference", "chq no", "cheque no", "upi ref", "ref no")

    override fun recognises(headerLine: String): Boolean {
        val headers = splitCsvLine(headerLine).map { it.trim().lowercase() }
        return headers.any { it in dateAliases } && headers.any { it in narrationAliases || it in amountAliases }
    }

    override fun parse(csvText: String): ParseResult {
        val lines = csvText.lineSequence().map { it.trimEnd() }.filter { it.isNotBlank() }.toList()
        if (lines.isEmpty()) return ParseResult(emptyList(), name)
        val headers = splitCsvLine(lines.first()).map { it.trim() }
        val index = headers.mapIndexed { i, h -> h.lowercase() to i }.toMap()

        fun col(aliases: Set<String>): Int? =
            aliases.firstNotNullOfOrNull { alias -> index[alias] }

        val dateIdx = col(dateAliases)
        val narrIdx = col(narrationAliases)
        val debitIdx = col(debitAliases)
        val creditIdx = col(creditAliases)
        val amountIdx = col(amountAliases)
        val typeIdx = col(typeAliases)
        val balanceIdx = col(balanceAliases)
        val refIdx = col(refAliases)

        val rawDates = lines.drop(1).mapNotNull { line ->
            dateIdx?.let { splitCsvLine(line).getOrNull(it) }
        }
        val order = StatementDateParser.inferOrder(rawDates)

        val rows = lines.drop(1).mapNotNull { line ->
            val cols = splitCsvLine(line)
            if (cols.all { it.isBlank() }) return@mapNotNull null
            parseRow(cols, dateIdx, narrIdx, debitIdx, creditIdx, amountIdx, typeIdx, balanceIdx, refIdx, order)
        }
        return ParseResult(rows = rows, layoutName = name)
    }

    private fun parseRow(
        cols: List<String>,
        dateIdx: Int?,
        narrIdx: Int?,
        debitIdx: Int?,
        creditIdx: Int?,
        amountIdx: Int?,
        typeIdx: Int?,
        balanceIdx: Int?,
        refIdx: Int?,
        order: DateOrder,
    ): ParsedRow {
        val dateRaw = dateIdx?.let { cols.getOrNull(it) }.orEmpty()
        val date = StatementDateParser.parse(dateRaw, order).date
        val narration = narrIdx?.let { cols.getOrNull(it) }.orEmpty().trim()
        val cleaned = MerchantCleaner.clean(narration)

        var amount: BigDecimal? = null
        var direction: TxDirection? = null

        val debit = debitIdx?.let { cols.getOrNull(it) }?.let { MoneyFormat.parse(it) }
        val credit = creditIdx?.let { cols.getOrNull(it) }?.let { MoneyFormat.parse(it) }
        when {
            debit != null && debit.amount.signum() > 0 -> {
                amount = debit.amount
                direction = TxDirection.Debit
            }
            credit != null && credit.amount.signum() > 0 -> {
                amount = credit.amount
                direction = TxDirection.Credit
            }
            else -> {
                val single = amountIdx?.let { cols.getOrNull(it) }?.let { MoneyFormat.parse(it) }
                amount = single?.amount
                val type = typeIdx?.let { cols.getOrNull(it) }.orEmpty().lowercase()
                direction = when {
                    type.contains("dr") || type.contains("debit") || type.contains("withdraw") -> TxDirection.Debit
                    type.contains("cr") || type.contains("credit") || type.contains("deposit") -> TxDirection.Credit
                    single?.isDebitHint == true -> TxDirection.Debit
                    single?.isDebitHint == false -> TxDirection.Credit
                    else -> null // no debit/credit evidence
                }
            }
        }

        val balance = balanceIdx?.let { cols.getOrNull(it) }?.let { MoneyFormat.parseAmountOnly(it) }
        val reference = refIdx?.let { cols.getOrNull(it) }?.trim()?.ifBlank { null } ?: cleaned.reference

        return ParsedRow(
            date = date,
            amount = amount,
            direction = direction,
            narration = narration,
            merchant = cleaned.merchant,
            balance = balance,
            reference = reference,
            referenceNamespace = cleaned.referenceNamespace ?: reference?.let { "upi".takeIf { reference.length == 12 } },
            status = RowStatus.Success,
            page = 1,
        )
    }

    fun splitCsvLine(line: String): List<String> {
        val result = mutableListOf<String>()
        val buf = StringBuilder()
        var inQuotes = false
        var i = 0
        while (i < line.length) {
            val c = line[i]
            when {
                c == '"' -> {
                    if (inQuotes && i + 1 < line.length && line[i + 1] == '"') {
                        buf.append('"')
                        i++
                    } else {
                        inQuotes = !inQuotes
                    }
                }
                c == ',' && !inQuotes -> {
                    result += buf.toString()
                    buf.clear()
                }
                else -> buf.append(c)
            }
            i++
        }
        result += buf.toString()
        return result
    }
}
