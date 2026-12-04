package com.veya.app.data.importing.fixtures

import com.veya.app.data.importing.ExtractedDocument
import com.veya.app.data.importing.ExtractedPage
import com.veya.app.data.importing.LineGrouper
import org.apache.pdfbox.pdmodel.PDDocument
import org.apache.pdfbox.pdmodel.PDPage
import org.apache.pdfbox.pdmodel.PDPageContentStream
import org.apache.pdfbox.pdmodel.encryption.AccessPermission
import org.apache.pdfbox.pdmodel.encryption.StandardProtectionPolicy
import org.apache.pdfbox.pdmodel.font.PDType1Font
import java.io.ByteArrayOutputStream

/**
 * Synthetic statement fixtures made by code (brief §12) — never real bank files.
 */
object StatementFixtures {

    const val PASSWORD = "veya123"

    /** Bank-column CSV matching §12 sample month (November 2026). */
    fun bankCsvDebitCredit(): String = """
        Date,Narration,Withdrawal Amt,Deposit Amt,Balance
        01/11/2026,SALARY ACME,,45000.00,45000.00
        02/11/2026,UPI/DR/412345678901/SWIGGY/YESB/swiggy@ybl,349.00,,44651.00
        03/11/2026,UPI/DR/412345678902/BLINKIT/HDFC,612.00,,44039.00
        04/11/2026,NETFLIX.COM,649.00,,43390.00
        04/11/2026,SPOTIFY,119.00,,43271.00
        05/11/2026,UBER INDIA,168.00,,43103.00
        08/11/2026,CREDIT CARD PAYMENT,5000.00,,38103.00
        10/11/2026,AMAZON PAY,1299.00,,36804.00
        12/11/2026,electricity board,1840.00,,34964.00
    """.trimIndent()

    fun bankCsvTxnDateStyle(): String = """
        Txn Date,Description,Debit,Credit
        02/11/2026,SWIGGY,349.00,
        05/11/2026,UBER,168.00,
        01/11/2026,SALARY ACME,,45000.00
    """.trimIndent()

    fun bankCsvAmountTypeStyle(): String = """
        Transaction Date,Particulars,Amount,Type
        02/11/2026,SWIGGY,349.00,Dr
        01/11/2026,SALARY ACME,45000.00,Cr
    """.trimIndent()

    /** Amount column with no debit/credit evidence → direction null. */
    fun bankCsvNoDirection(): String = """
        Date,Narration,Amount
        02/11/2026,SWIGGY,349.00
        01/11/2026,SALARY ACME,45000.00
    """.trimIndent()

    fun bankCsvBytes(variant: String = "debitCredit"): ByteArray = when (variant) {
        "txnDate" -> bankCsvTxnDateStyle().toByteArray(Charsets.UTF_8)
        "amountType" -> bankCsvAmountTypeStyle().toByteArray(Charsets.UTF_8)
        "noDirection" -> bankCsvNoDirection().toByteArray(Charsets.UTF_8)
        else -> bankCsvDebitCredit().toByteArray(Charsets.UTF_8)
    }

    fun textTableLines(): String = """
        01/11/2026 SALARY ACME 45000.00 Cr
        02/11/2026 SWIGGY BANGALORE 349.00 Dr
        05/11/2026 UBER INDIA 168.00 Dr
    """.trimIndent()

    fun bankColumnPlainLines(): List<String> = listOf(
        "Date|Narration|Withdrawal|Deposit|Balance",
        "01/11/2026|SALARY ACME||45000.00|45000.00",
        "02/11/2026|UPI/DR/412345678901/SWIGGY/YESB/swiggy@ybl|349.00||44651.00",
        "UPI-SWIGGY ORDER", // wrapped narration
        "03/11/2026|BLINKIT|612.00||44039.00",
        "04/11/2026|NETFLIX|649.00||43390.00",
        "04/11/2026|SPOTIFY|119.00||43271.00",
        "05/11/2026|UBER|168.00||43103.00",
        "08/11/2026|CREDIT CARD PAYMENT|5000.00||38103.00",
        "10/11/2026|AMAZON|1299.00||36804.00",
        "12/11/2026|electricity|1840.00||34964.00",
        "Opening Balance",
        "Total| |10036.00|45000.00|",
    )

    fun bankColumnExtractedDocument(): ExtractedDocument =
        ExtractedDocument(
            pages = listOf(
                ExtractedPage(
                    pageNumber = 1,
                    lines = LineGrouper.fromPlainLines(bankColumnPlainLines(), page = 1),
                ),
            ),
            sourceLabel = "fixture-bank-column",
        )

    /** Same content as the bank text PDF, presented as OCR-style extracted lines (scanned path). */
    fun scannedBankExtractedDocument(): ExtractedDocument =
        bankColumnExtractedDocument().copy(sourceLabel = "fixture-scanned-ocr")

    fun paytmPlainLines(): List<String> = listOf(
        "Paytm Payments Bank UPI Statement",
        "Paid to Swiggy",
        "02 Nov 2026, 10:30 AM",
        "UPI Ref No 412345678901",
        "− ₹349.00",
        "Paid to Uber",
        "05 Nov 2026, 9:15 AM",
        "UPI Ref No 412345678903",
        "− ₹168.00",
        "Received from Salary Acme",
        "01 Nov 2026, 8:00 AM",
        "UPI Ref No 412345678900",
        "+ ₹45000.00",
        "Paid to Unknown",
        "06 Nov 2026",
        "UPI Ref No 412345678999",
        "₹99.00", // unsigned — ignored
    )

    fun paytmExtractedDocument(): ExtractedDocument =
        ExtractedDocument(
            pages = listOf(
                ExtractedPage(1, LineGrouper.fromPlainLines(paytmPlainLines().map { it }, page = 1)),
            ),
            sourceLabel = "fixture-paytm",
        )

    fun upiBlockPlainLines(): List<String> = listOf(
        "02 Nov 2026 10:30 AM",
        "Swiggy",
        "Success",
        "Debited ₹349.00",
        "05 Nov 2026 09:15",
        "Uber",
        "Failed",
        "Debited ₹168.00",
        "06 Nov 2026",
        "Zomato",
        "Success",
        "₹250.00", // unsigned without Debited — ignore
    )

    fun upiBlockExtractedDocument(): ExtractedDocument =
        ExtractedDocument(
            pages = listOf(ExtractedPage(1, LineGrouper.fromPlainLines(upiBlockPlainLines()))),
            sourceLabel = "fixture-upi-block",
        )

    fun bankColumnPdfBytes(): ByteArray = buildColumnPdf(bankColumnPlainLines(), password = null)

    fun paytmPdfBytes(): ByteArray = buildSimplePdf(paytmPlainLines())

    /** Password-protected text-table PDF (same transactions, unlocks with [PASSWORD]). */
    fun passwordProtectedBankPdfBytes(): ByteArray =
        buildSimplePdf(textTableLines().lines(), password = PASSWORD)

    fun textTablePdfBytes(): ByteArray = buildSimplePdf(textTableLines().lines())

    private fun buildSimplePdf(lines: List<String>, password: String? = null): ByteArray {
        PDDocument().use { doc ->
            val page = PDPage()
            doc.addPage(page)
            PDPageContentStream(doc, page).use { cs ->
                var y = 750f
                lines.forEach { line ->
                    cs.beginText()
                    cs.setFont(PDType1Font.HELVETICA, 10f)
                    cs.newLineAtOffset(40f, y)
                    cs.showText(sanitize(line))
                    cs.endText()
                    y -= 14f
                }
            }
            applyPassword(doc, password)
            val out = ByteArrayOutputStream()
            doc.save(out)
            return out.toByteArray()
        }
    }

    /** Writes pipe-separated rows as spaced columns so PDFTextStripper yields cells. */
    private fun buildColumnPdf(lines: List<String>, password: String?): ByteArray {
        val xs = floatArrayOf(40f, 110f, 320f, 400f, 480f)
        PDDocument().use { doc ->
            val page = PDPage()
            doc.addPage(page)
            PDPageContentStream(doc, page).use { cs ->
                var y = 750f
                lines.forEach { raw ->
                    val parts = raw.split('|').map { it.trim() }
                    parts.forEachIndexed { index, part ->
                        if (part.isEmpty()) return@forEachIndexed
                        val x = xs.getOrElse(index) { xs.last() + index * 40f }
                        cs.beginText()
                        cs.setFont(PDType1Font.HELVETICA, 9f)
                        cs.newLineAtOffset(x, y)
                        cs.showText(sanitize(part).take(36))
                        cs.endText()
                    }
                    y -= 16f
                }
            }
            applyPassword(doc, password)
            val out = ByteArrayOutputStream()
            doc.save(out)
            return out.toByteArray()
        }
    }

    private fun applyPassword(doc: PDDocument, password: String?) {
        if (password == null) return
        val ap = AccessPermission()
        val spp = StandardProtectionPolicy(password, password, ap)
        spp.encryptionKeyLength = 128
        doc.protect(spp)
    }

    private fun sanitize(text: String): String =
        text.replace('\t', ' ').replace(Regex("[^\\x20-\\x7E]"), "-")
}
