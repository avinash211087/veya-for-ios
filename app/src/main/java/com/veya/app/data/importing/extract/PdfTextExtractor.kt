package com.veya.app.data.importing.extract

import com.veya.app.data.importing.CharBox
import com.veya.app.data.importing.ExtractedDocument
import com.veya.app.data.importing.ExtractedPage
import com.veya.app.data.importing.ImportErrorKind
import com.veya.app.data.importing.ImportException
import com.veya.app.data.importing.ImportProgress
import com.veya.app.data.importing.ImportStage
import com.veya.app.data.importing.LineGrouper
import org.apache.pdfbox.pdmodel.PDDocument
import org.apache.pdfbox.pdmodel.encryption.InvalidPasswordException
import org.apache.pdfbox.text.PDFTextStripper
import org.apache.pdfbox.text.TextPosition
import java.io.ByteArrayInputStream
import java.io.IOException

/**
 * Text-layer PDF extraction with character boxes (brief §7.2).
 * Scanned / empty text layer is reported so an OCR path can take over.
 */
object PdfTextExtractor {

    fun extract(
        bytes: ByteArray,
        password: String? = null,
        onProgress: (ImportProgress) -> Unit = {},
        isCancelled: () -> Boolean = { false },
    ): ExtractedDocument {
        onProgress(ImportProgress(ImportStage.OpeningFile, "Opening file"))
        val doc = try {
            if (password.isNullOrEmpty()) {
                PDDocument.load(ByteArrayInputStream(bytes))
            } else {
                PDDocument.load(ByteArrayInputStream(bytes), password)
            }
        } catch (_: InvalidPasswordException) {
            throw if (password.isNullOrEmpty()) {
                ImportException(ImportErrorKind.PasswordNeeded, "password needed")
            } else {
                ImportException(ImportErrorKind.WrongPassword, "wrong password")
            }
        } catch (e: IOException) {
            val msg = e.message.orEmpty().lowercase()
            when {
                msg.contains("password") && password.isNullOrEmpty() ->
                    throw ImportException(ImportErrorKind.PasswordNeeded, "password needed", e)
                msg.contains("password") ->
                    throw ImportException(ImportErrorKind.WrongPassword, "wrong password", e)
                else -> throw ImportException(ImportErrorKind.DamagedPdf, "damaged PDF", e)
            }
        }

        doc.use { document ->
            if (document.isEncrypted && password.isNullOrEmpty()) {
                throw ImportException(ImportErrorKind.PasswordNeeded, "password needed")
            }
            val pageCount = document.numberOfPages
            if (pageCount <= 0) {
                throw ImportException(ImportErrorKind.DamagedPdf, "damaged PDF")
            }
            val pages = mutableListOf<ExtractedPage>()
            for (pageIndex in 0 until pageCount) {
                if (isCancelled()) {
                    throw ImportException(ImportErrorKind.Cancelled, "cancelled")
                }
                val pageNumber = pageIndex + 1
                onProgress(
                    ImportProgress(
                        ImportStage.ReadingPage,
                        "Reading page $pageNumber of $pageCount",
                        page = pageNumber,
                        pageCount = pageCount,
                    ),
                )
                val chars = mutableListOf<CharBox>()
                val stripper = object : PDFTextStripper() {
                    override fun writeString(text: String, textPositions: List<TextPosition>) {
                        textPositions.forEach { pos ->
                            val unicode = pos.unicode ?: return@forEach
                            if (unicode.isEmpty()) return@forEach
                            chars += CharBox(
                                text = unicode,
                                x = pos.xDirAdj,
                                y = pos.yDirAdj,
                                width = pos.widthDirAdj,
                                height = pos.heightDir,
                            )
                        }
                    }
                }
                stripper.startPage = pageNumber
                stripper.endPage = pageNumber
                stripper.sortByPosition = true
                stripper.getText(document)
                pages += ExtractedPage(
                    pageNumber = pageNumber,
                    lines = LineGrouper.group(chars, pageNumber),
                )
            }
            val documentOut = ExtractedDocument(pages = pages, sourceLabel = "pdf-text")
            if (documentOut.isEmpty || documentOut.allLines.all { it.text.isBlank() }) {
                throw ImportException(ImportErrorKind.NoReadableText, "no readable text")
            }
            return documentOut
        }
    }
}
