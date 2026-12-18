package com.example.core

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.example.BuildConfig
import com.example.model.PersonalManifesto
import com.example.model.VisionDream
import java.io.File
import java.io.FileOutputStream

object ExportUtils {
    private const val A4_WIDTH = 595
    private const val A4_HEIGHT = 842

    private fun exportDir(context: Context): File {
        val dir = File(context.cacheDir, "exports")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    private fun shareFile(context: Context, file: File, mimeType: String, title: String) {
        val uri = FileProvider.getUriForFile(
            context,
            "${BuildConfig.APPLICATION_ID}.fileprovider",
            file
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, title)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(intent, title).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }

    fun exportVisionBoardPng(
        context: Context,
        dreams: List<VisionDream>,
        userName: String,
        year: Int = FormatUtils.currentYear()
    ): Result<Unit> =
        runCatching {
            val width = 1080
            val height = 1600
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)

            // Deep Navy gradient-like solid backdrop
            canvas.drawColor(Color.parseColor("#0E162B"))

            val goldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#D4AF37")
                textSize = 44f
                typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            }
            val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#E2E8F0")
                textSize = 24f
            }
            val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#1E294D")
                style = Paint.Style.FILL
            }
            val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#D4AF37")
                style = Paint.Style.STROKE
                strokeWidth = 3f
            }
            val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = 28f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#CBD5E1")
                textSize = 20f
            }

            canvas.drawText("VISION BOARD $year", 60f, 95f, goldPaint)
            canvas.drawText("$userName  •  DREAM IT. VISUALIZE IT. PLAN IT. ACHIEVE IT.", 60f, 138f, subPaint)

            val displayList = dreams.sortedByDescending { it.centerFocus }.take(6)
            var y = 190f
            displayList.forEachIndexed { index, dream ->
                val rect = RectF(56f, y, width - 56f, y + 205f)
                canvas.drawRoundRect(rect, 24f, 24f, cardPaint)
                if (dream.centerFocus || index == 0) {
                    canvas.drawRoundRect(rect, 24f, 24f, borderPaint)
                }
                val prefix = if (dream.centerFocus) "★ CENTER DREAM: " else ""
                canvas.drawText("$prefix${dream.title}", 88f, y + 54f, titlePaint)
                canvas.drawText(
                    "${dream.category}  |  Target: ${dream.targetDate.ifBlank { "31-12-$year" }}  |  ${dream.progressPercent}%",
                    88f, y + 96f, subPaint
                )
                val aff = dream.affirmation.ifBlank { dream.whyImportant }.take(72)
                canvas.drawText(aff, 88f, y + 140f, bodyPaint)
                canvas.drawText(
                    "Est: ${FormatUtils.formatInr(dream.estimatedAmountInr)}  •  Priority: ${dream.priority}",
                    88f, y + 178f, goldPaint.apply { textSize = 20f }
                )
                goldPaint.textSize = 44f
                y += 225f
            }

            val file = File(exportDir(context), "VisionBoard$year.png")
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 95, out)
            }
            bitmap.recycle()
            shareFile(context, file, "image/png", "Share Vision Board $year PNG")
        }

    fun exportManifestoPdf(context: Context, manifesto: PersonalManifesto, userName: String): Result<Unit> =
        runCatching {
            val doc = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(A4_WIDTH, A4_HEIGHT, 1).create()
            val page = doc.startPage(pageInfo)
            val canvas = page.canvas
            canvas.drawColor(Color.WHITE)

            val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#0E162B")
                textSize = 22f
                typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            }
            val accentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#6D28D9")
                textSize = 12f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#1E293B")
                textSize = 11f
            }

            canvas.drawText("PERSONAL MANIFESTO ${manifesto.year}", 42f, 58f, headerPaint)
            canvas.drawText("$userName  |  VISION BOARD ${manifesto.year}", 42f, 78f, accentPaint)

            var y = 115f
            val lines = wrapText(manifesto.manifestoText.ifBlank { "${manifesto.year} is my year of disciplined action." }, 72)
            lines.take(42).forEach { line ->
                canvas.drawText(line, 42f, y, bodyPaint)
                y += 16f
            }

            doc.finishPage(page)
            val file = File(exportDir(context), "Personal_Manifesto_${manifesto.year}.pdf")
            FileOutputStream(file).use { doc.writeTo(it) }
            doc.close()
            shareFile(context, file, "application/pdf", "Share Personal Manifesto ${manifesto.year} PDF")
        }

    fun exportAffirmationWallpaperPng(
        context: Context,
        text: String,
        category: String,
        year: Int = FormatUtils.currentYear()
    ): Result<Unit> =
        runCatching {
            val width = 1080
            val height = 1920
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            canvas.drawColor(Color.parseColor("#0E162B"))

            val accentRect = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#6D28D9")
                alpha = 90
            }
            canvas.drawCircle(540f, 760f, 380f, accentRect)

            val catPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#D4AF37")
                textSize = 34f
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            val quotePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = 52f
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            }
            val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#CBD5E1")
                textSize = 28f
                textAlign = Paint.Align.CENTER
            }

            canvas.drawText(category.uppercase(), width / 2f, 520f, catPaint)
            val wrapped = wrapText(text, 24)
            var y = 760f - (wrapped.size * 34f)
            wrapped.forEach { line ->
                canvas.drawText(line, width / 2f, y, quotePaint)
                y += 72f
            }
            canvas.drawText("VISION BOARD $year  •  DESIGN YOUR DREAM LIFE", width / 2f, 1680f, footerPaint)

            val file = File(exportDir(context), "Affirmation_Wallpaper_$year.png")
            FileOutputStream(file).use { bitmap.compress(Bitmap.CompressFormat.PNG, 95, it) }
            bitmap.recycle()
            shareFile(context, file, "image/png", "Share Affirmation Wallpaper")
        }

    fun exportPrintableA4Template(
        context: Context,
        templateTitle: String,
        sections: List<Pair<String, List<String>>>,
        year: Int = FormatUtils.currentYear()
    ): Result<Unit> = runCatching {
        val doc = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(A4_WIDTH, A4_HEIGHT, 1).create()
        val page = doc.startPage(pageInfo)
        val canvas = page.canvas
        canvas.drawColor(Color.WHITE)

        val bandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0E162B")
        }
        canvas.drawRect(0f, 0f, A4_WIDTH.toFloat(), 84f, bandPaint)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F3D06B")
            textSize = 20f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 11f
        }
        canvas.drawText(templateTitle, 36f, 40f, titlePaint)
        canvas.drawText("VISION BOARD $year  •  A4 PRINTABLE WORKSHEET  •  DREAM IT. PLAN IT. ACHIEVE IT.", 36f, 62f, subPaint)

        val secPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#6D28D9")
            textSize = 13f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val lineTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1E293B")
            textSize = 10.5f
        }
        val boxStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#CBD5E1")
            style = Paint.Style.STROKE
            strokeWidth = 1f
        }

        var y = 112f
        sections.forEach { (sectionTitle, items) ->
            if (y > A4_HEIGHT - 90f) return@forEach
            canvas.drawText(sectionTitle, 36f, y, secPaint)
            y += 10f
            val boxTop = y
            val boxHeight = (items.size * 20f + 16f).coerceAtLeast(48f)
            canvas.drawRoundRect(RectF(36f, boxTop, A4_WIDTH - 36f, boxTop + boxHeight), 8f, 8f, boxStroke)
            var itemY = boxTop + 20f
            items.forEach { item ->
                canvas.drawText(item.take(78), 48f, itemY, lineTextPaint)
                itemY += 20f
            }
            y = boxTop + boxHeight + 18f
        }

        doc.finishPage(page)
        val safeName = templateTitle.replace(Regex("[^A-Za-z0-9]+"), "_")
        val file = File(exportDir(context), "${safeName}_A4.pdf")
        FileOutputStream(file).use { doc.writeTo(it) }
        doc.close()
        shareFile(context, file, "application/pdf", "Export $templateTitle PDF")
    }

    private fun wrapText(text: String, maxCharsPerLine: Int): List<String> {
        val result = mutableListOf<String>()
        text.split("\n").forEach { paragraph ->
            if (paragraph.isBlank()) {
                result.add("")
                return@forEach
            }
            var current = StringBuilder()
            paragraph.split(" ").forEach { word ->
                if (current.length + word.length + 1 > maxCharsPerLine) {
                    result.add(current.toString().trim())
                    current = StringBuilder(word)
                } else {
                    if (current.isNotEmpty()) current.append(" ")
                    current.append(word)
                }
            }
            if (current.isNotEmpty()) result.add(current.toString().trim())
        }
        return result
    }
}
