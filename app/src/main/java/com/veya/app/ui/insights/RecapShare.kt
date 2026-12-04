package com.veya.app.ui.insights

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import androidx.core.content.FileProvider
import com.veya.app.data.money.MoneyFormat
import java.io.File
import java.io.FileOutputStream

/**
 * Builds a shareable recap image with totals and categories only — no account details.
 */
object RecapShare {

    fun sharePicture(context: Context, state: RecapUiState, hideAmounts: Boolean = false) {
        val bitmap = render(state, hideAmounts = hideAmounts)
        val dir = File(context.cacheDir, "share").apply { mkdirs() }
        val file = File(dir, "veya-recap.png")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        bitmap.recycle()
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file,
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, "veya · ${state.page1?.monthLabel ?: "Month"} recap")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Share recap"))
    }

    private fun render(state: RecapUiState, hideAmounts: Boolean): Bitmap {
        val width = 1080
        val height = 1350
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(0xFF0B0D0C.toInt())

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFF2F4F3.toInt()
            textSize = 64f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFC5CBC8.toInt()
            textSize = 42f
        }
        val accentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFB8F26D.toInt()
            textSize = 72f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF7A847F.toInt()
            textSize = 32f
        }

        var y = 120f
        canvas.drawText("veya", 72f, y, titlePaint)
        y += 100f
        val month = state.page1?.monthLabel ?: "Month"
        canvas.drawText("$month in one number", 72f, y, bodyPaint)
        y += 90f
        fun money(amount: java.math.BigDecimal): String =
            if (hideAmounts) "••••" else MoneyFormat.formatInrWithSymbol(amount)

        val spent = state.page1?.totalSpent
        if (spent != null) {
            canvas.drawText(money(spent), 72f, y, accentPaint)
        }
        y += 110f
        canvas.drawText("Where it went", 72f, y, bodyPaint)
        y += 70f
        state.page2?.categories?.forEach { bar ->
            canvas.drawText(
                "${bar.name}  ${money(bar.amount)}",
                72f,
                y,
                bodyPaint,
            )
            y += 58f
        }
        y += 40f
        state.page3?.let { p3 ->
            canvas.drawText("Biggest day · ${p3.biggestDayLabel}", 72f, y, bodyPaint)
            y += 58f
            canvas.drawText("Most visited · ${p3.topMerchant}", 72f, y, bodyPaint)
            y += 58f
            p3.savedVsBudget?.let { saved ->
                val label = if (saved.signum() >= 0) {
                    "${money(saved)} under budget"
                } else {
                    "${money(saved.abs())} over budget"
                }
                canvas.drawText(label, 72f, y, bodyPaint)
            }
        }
        canvas.drawText(
            "Private finance, on this phone.",
            72f,
            height - 80f,
            footerPaint,
        )
        return bitmap
    }
}
