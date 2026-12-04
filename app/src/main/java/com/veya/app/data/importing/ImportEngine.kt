package com.veya.app.data.importing

import com.veya.app.data.db.entity.ImportBatchEntity
import com.veya.app.data.db.entity.ImportBatchStatus
import com.veya.app.data.db.entity.TransactionEntity
import com.veya.app.data.db.entity.TxSource
import com.veya.app.data.importing.extract.CsvBytesReader
import com.veya.app.data.importing.extract.PdfTextExtractor
import com.veya.app.data.importing.layout.BankColumnParser
import com.veya.app.data.importing.layout.CsvStatementParser
import com.veya.app.data.importing.layout.LayoutParser
import com.veya.app.data.importing.layout.PaytmUpiParser
import com.veya.app.data.importing.layout.TextTableParser
import com.veya.app.data.importing.layout.UpiBlockParser
import java.time.Instant
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

data class ImportRequest(
    val bytes: ByteArray,
    val fileName: String,
    val accountId: String,
    val bank: String = "Others",
    val password: String? = null,
    val isCancelled: () -> Boolean = { false },
)

/**
 * Statement import pipeline (brief §7): detect → extract → layout → validate →
 * duplicates → categorise → review → atomic save / undo.
 */
@Singleton
class ImportEngine @Inject constructor(
    private val store: ImportStore,
) {
    private val pdfParsers: List<LayoutParser> = listOf(
        PaytmUpiParser,
        UpiBlockParser,
        BankColumnParser,
        TextTableParser,
    )

    suspend fun buildReview(
        request: ImportRequest,
        onProgress: (ImportProgress) -> Unit = {},
    ): ImportReview {
        FileTypeDetector.ensureSizeOk(request.bytes)
        if (request.isCancelled()) throw ImportException(ImportErrorKind.Cancelled, "cancelled")

        val type = FileTypeDetector.detect(request.bytes)
        val parseResult = when (type) {
            DetectedFileType.Csv -> parseCsv(request.bytes, onProgress)
            DetectedFileType.Pdf -> parsePdf(request, onProgress)
            DetectedFileType.Unknown -> {
                // Try CSV decode as fallback for .csv without sniff commas in first bytes
                runCatching { parseCsv(request.bytes, onProgress) }.getOrElse {
                    throw ImportException(
                        ImportErrorKind.LayoutNotSupported,
                        "layout not supported for ${request.bank} — try CSV",
                    )
                }
            }
        }

        onProgress(ImportProgress(ImportStage.CheckingDuplicates, "Checking duplicates"))
        val rules = store.merchantRules()
        val categorised = parseResult.rows.map { Categoriser.categorise(it, rules) }
        val inAccount = store.transactionsForAccount(request.accountId)
        val other = store.transactionsOtherAccounts(request.accountId)
        val kinds = DuplicateClassifier.classify(categorised, request.accountId, inAccount, other)
        val reviewRows = categorised.zip(kinds).map { (row, kind) ->
            ReviewRow(id = UUID.randomUUID().toString(), row = row, duplicate = kind)
        }
        return ImportReview(
            fileName = request.fileName,
            bank = request.bank,
            layoutName = parseResult.layoutName,
            rows = reviewRows,
            warnings = parseResult.warnings,
        )
    }

    suspend fun save(
        review: ImportReview,
        accountId: String,
        onProgress: (ImportProgress) -> Unit = {},
    ): ImportSaveResult {
        onProgress(ImportProgress(ImportStage.Saving, "Saving"))
        val ready = review.ready
        val skipped = review.provenDuplicates.size
        val batchId = UUID.randomUUID().toString()
        val now = Instant.now()
        val statementKey = "batch|$batchId|${review.fileName}"
        val txs = ready.map { item ->
            val row = item.row
            TransactionEntity(
                id = UUID.randomUUID().toString(),
                accountId = accountId,
                date = checkNotNull(row.date),
                time = row.time,
                amount = checkNotNull(row.amount),
                direction = checkNotNull(row.direction),
                rawNarration = row.narration,
                cleanMerchant = row.merchant,
                categoryId = row.categoryId,
                source = TxSource.Statement,
                note = null,
                isTransfer = row.isTransfer,
                isExcludedFromStats = false,
                importBatchId = batchId,
                statementKey = statementKey,
                reference = row.reference,
                referenceNamespace = row.referenceNamespace,
                dedupeHash = DuplicateClassifier.dedupeHash(
                    accountId, row.date, row.amount, row.direction, row.narration, row.reference,
                ),
                createdAt = now,
                updatedAt = now,
                isSample = false,
            )
        }
        val dates = txs.map { it.date }
        val batch = ImportBatchEntity(
            id = batchId,
            fileName = review.fileName,
            bank = review.bank,
            accountId = accountId,
            periodStart = dates.minOrNull(),
            periodEnd = dates.maxOrNull(),
            importedAt = now,
            transactionCount = txs.size,
            duplicatesSkipped = skipped,
            status = ImportBatchStatus.Complete,
        )
        store.saveBatch(batch, txs)
        return ImportSaveResult(batchId = batchId, savedCount = txs.size, duplicatesSkipped = skipped)
    }

    suspend fun undo(batchId: String) {
        store.undoBatch(batchId)
    }

    /** Re-run duplicate classification when the user picks a different Save-to account. */
    suspend fun reclassify(review: ImportReview, accountId: String): ImportReview {
        val parsed = review.rows.map { it.row }
        val inAccount = store.transactionsForAccount(accountId)
        val other = store.transactionsOtherAccounts(accountId)
        val kinds = DuplicateClassifier.classify(parsed, accountId, inAccount, other)
        return review.copy(
            rows = review.rows.zip(kinds) { item, kind -> item.copy(duplicate = kind) },
        )
    }

    private fun parseCsv(bytes: ByteArray, onProgress: (ImportProgress) -> Unit): ParseResult {
        onProgress(ImportProgress(ImportStage.OpeningFile, "Opening file"))
        val text = CsvBytesReader.decode(bytes)
        val header = text.lineSequence().firstOrNull().orEmpty()
        if (!CsvStatementParser.recognises(header)) {
            throw ImportException(ImportErrorKind.LayoutNotSupported, "layout not supported — try CSV")
        }
        onProgress(ImportProgress(ImportStage.DetectingLayout, "Detecting layout"))
        return CsvStatementParser.parse(text)
    }

    private fun parsePdf(request: ImportRequest, onProgress: (ImportProgress) -> Unit): ParseResult {
        val document = PdfTextExtractor.extract(
            bytes = request.bytes,
            password = request.password,
            onProgress = onProgress,
            isCancelled = request.isCancelled,
        )
        onProgress(ImportProgress(ImportStage.DetectingLayout, "Detecting layout"))
        val parser = pdfParsers.firstOrNull { it.recognises(document) }
            ?: throw ImportException(
                ImportErrorKind.LayoutNotSupported,
                "layout not supported for ${request.bank} — try CSV",
            )
        return parser.parse(document)
    }

    companion object {
        /** Test helper: parse an already-extracted document with the PDF layout chain. */
        fun parseExtracted(document: ExtractedDocument): ParseResult {
            val parser = listOf(PaytmUpiParser, UpiBlockParser, BankColumnParser, TextTableParser)
                .firstOrNull { it.recognises(document) }
                ?: throw ImportException(ImportErrorKind.LayoutNotSupported, "layout not supported — try CSV")
            return parser.parse(document)
        }
    }
}
