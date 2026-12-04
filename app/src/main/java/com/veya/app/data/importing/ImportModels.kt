package com.veya.app.data.importing

import com.veya.app.data.db.entity.TxDirection
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalTime

enum class DetectedFileType {
    Pdf, Csv, Unknown,
}

enum class ImportErrorKind {
    CouldNotOpen,
    FileEmpty,
    FileTooLarge,
    PasswordNeeded,
    WrongPassword,
    DamagedPdf,
    NoReadableText,
    LayoutNotSupported,
    Cancelled,
    CouldNotSave,
}

class ImportException(
    val kind: ImportErrorKind,
    message: String,
    cause: Throwable? = null,
) : Exception(message, cause)

enum class RowStatus {
    Success, Failed, Pending, Reversed, Unknown,
}

enum class DuplicateKind {
    None,
    ProvenSkip,
    PossibleHold,
}

data class CharBox(
    val text: String,
    val x: Float,
    val y: Float,
    val width: Float,
    val height: Float,
)

data class TextCell(
    val text: String,
    val x: Float,
    val y: Float,
    val width: Float,
    val height: Float,
)

data class TextLine(
    val cells: List<TextCell>,
    val page: Int,
    val y: Float,
) {
    val text: String get() = cells.joinToString(" ") { it.text }
}

data class ExtractedPage(
    val pageNumber: Int,
    val lines: List<TextLine>,
)

data class ExtractedDocument(
    val pages: List<ExtractedPage>,
    val sourceLabel: String,
) {
    val allLines: List<TextLine> get() = pages.flatMap { it.lines }
    val isEmpty: Boolean get() = pages.all { it.lines.isEmpty() }
}

/**
 * One parsed statement row before save (brief §7.4).
 */
data class ParsedRow(
    val date: LocalDate? = null,
    val time: LocalTime? = null,
    val amount: BigDecimal? = null,
    val direction: TxDirection? = null,
    val narration: String = "",
    val merchant: String = "",
    val categoryId: String? = null,
    val balance: BigDecimal? = null,
    val reference: String? = null,
    val referenceNamespace: String? = null,
    val status: RowStatus = RowStatus.Success,
    val page: Int = 1,
    val lowConfidence: Boolean = false,
    val importAnyway: Boolean = false,
    val warning: String? = null,
    val isTransfer: Boolean = false,
) {
    val needsCorrection: Boolean
        get() = date == null || amount == null || direction == null

    val excluded: Boolean
        get() = status == RowStatus.Failed ||
            status == RowStatus.Pending ||
            status == RowStatus.Reversed
}

data class ParseResult(
    val rows: List<ParsedRow>,
    val layoutName: String,
    val warnings: List<String> = emptyList(),
)

enum class ImportStage {
    OpeningFile,
    ReadingPage,
    RecognizingText,
    DetectingLayout,
    CheckingDuplicates,
    Saving,
}

data class ImportProgress(
    val stage: ImportStage,
    val message: String,
    val page: Int? = null,
    val pageCount: Int? = null,
)

data class ReviewRow(
    val id: String,
    val row: ParsedRow,
    val duplicate: DuplicateKind = DuplicateKind.None,
)

data class ImportReview(
    val fileName: String,
    val bank: String,
    val layoutName: String,
    val rows: List<ReviewRow>,
    val warnings: List<String> = emptyList(),
) {
    val needsCorrection: List<ReviewRow> get() = rows.filter { it.row.needsCorrection && !it.row.excluded }
    val possibleDuplicates: List<ReviewRow> get() = rows.filter { it.duplicate == DuplicateKind.PossibleHold }
    val ready: List<ReviewRow> get() =
        rows.filter {
            !it.row.needsCorrection &&
                !it.row.excluded &&
                (it.duplicate == DuplicateKind.None || it.row.importAnyway)
        }
    val provenDuplicates: List<ReviewRow> get() = rows.filter { it.duplicate == DuplicateKind.ProvenSkip && !it.row.importAnyway }
    val excluded: List<ReviewRow> get() = rows.filter { it.row.excluded }
}

data class ImportSaveResult(
    val batchId: String,
    val savedCount: Int,
    val duplicatesSkipped: Int,
)
