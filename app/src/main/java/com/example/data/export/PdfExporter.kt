package com.example.data.export

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.data.local.RecordEntity
import com.example.util.JalaliCalendar
import com.example.util.toPersianDigits
import java.io.File
import java.io.OutputStream

class PdfExporter(private val context: Context) {

    companion object {
        private const val PAGE_WIDTH = 595   // A4 width in PostScript points (72 dpi)
        private const val PAGE_HEIGHT = 842  // A4 height in PostScript points
        private const val MARGIN_X = 28f
        private const val FOOTER_Y = PAGE_HEIGHT - 24f
        private const val CONTENT_BOTTOM = PAGE_HEIGHT - 44f
    }

    fun exportToUri(uri: Uri, records: List<RecordEntity>, isEnglish: Boolean = false) {
        context.contentResolver.openOutputStream(uri)?.use { out ->
            writePdf(out, records, isEnglish)
        } ?: error("دسترسی به فایل PDF برقرار نشد.")
    }

    fun createShareIntent(records: List<RecordEntity>, isEnglish: Boolean = false): Intent {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(dir, "baygan_report_${System.currentTimeMillis()}.pdf")
        file.outputStream().use { out ->
            writePdf(out, records, isEnglish)
        }
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        return Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(
                Intent.EXTRA_SUBJECT,
                if (isEnglish) "Baygan Records Report (PDF)" else "گزارش پرونده‌های بایگان (PDF)"
            )
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

    fun writePdf(out: OutputStream, records: List<RecordEntity>, isEnglish: Boolean = false) {
        val pdf = PdfDocument()
        val font = runCatching {
            ResourcesCompat.getFont(context, R.font.vazirmatn)
        }.getOrNull() ?: Typeface.DEFAULT
        val boldFont = Typeface.create(font, Typeface.BOLD)

        val headerBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                MARGIN_X, 24f, PAGE_WIDTH - MARGIN_X, 92f,
                Color.parseColor("#1D4ED8"), Color.parseColor("#0F766E"),
                Shader.TileMode.CLAMP
            )
        }
        val headerTitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = boldFont
            color = Color.WHITE
            textSize = 15f
            textAlign = if (isEnglish) Paint.Align.LEFT else Paint.Align.RIGHT
        }
        val headerSubPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = font
            color = Color.argb(230, 255, 255, 255)
            textSize = 9.5f
            textAlign = if (isEnglish) Paint.Align.LEFT else Paint.Align.RIGHT
        }
        val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F8FAFC")
        }
        val cardBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 0.8f
            color = Color.parseColor("#CBD5E1")
        }
        val badgeBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#DBEAFE")
        }
        val badgeTextPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = boldFont
            color = Color.parseColor("#1E40AF")
            textSize = 8.5f
            textAlign = Paint.Align.CENTER
        }
        val recordTitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = boldFont
            color = Color.parseColor("#0F172A")
            textSize = 11.5f
            textAlign = if (isEnglish) Paint.Align.LEFT else Paint.Align.RIGHT
        }
        val labelPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = font
            color = Color.parseColor("#64748B")
            textSize = 8.8f
            textAlign = if (isEnglish) Paint.Align.LEFT else Paint.Align.RIGHT
        }
        val valuePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = boldFont
            color = Color.parseColor("#1E293B")
            textSize = 9.3f
            textAlign = if (isEnglish) Paint.Align.LEFT else Paint.Align.RIGHT
        }
        val notesPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = font
            color = Color.parseColor("#334155")
            textSize = 8.8f
        }
        val footerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = font
            color = Color.parseColor("#94A3B8")
            textSize = 8.5f
            textAlign = Paint.Align.CENTER
        }

        val nowText = JalaliCalendar.formatDateTimePersian(System.currentTimeMillis())
        val countStr = if (isEnglish) records.size.toString() else toPersianDigits(records.size.toString())

        var pageNumber = 1
        var page = pdf.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create())
        var canvas = page.canvas

        fun drawPageHeader(c: Canvas, isFirst: Boolean) {
            if (isFirst) {
                val hRect = RectF(MARGIN_X, 24f, PAGE_WIDTH - MARGIN_X, 88f)
                c.drawRoundRect(hRect, 12f, 12f, headerBgPaint)
                val xAnchor = if (isEnglish) MARGIN_X + 16f else PAGE_WIDTH - MARGIN_X - 16f
                c.drawText(
                    if (isEnglish) "Baygan — Official Archive Report" else "بایگان — گزارش منظم پرونده‌ها",
                    xAnchor,
                    50f,
                    headerTitlePaint
                )
                c.drawText(
                    if (isEnglish) "Total records: $countStr  •  Exported: $nowText"
                    else "تعداد کل: $countStr پرونده  •  تاریخ خروجی: $nowText",
                    xAnchor,
                    70f,
                    headerSubPaint
                )
            } else {
                val linePaint = Paint().apply {
                    color = Color.parseColor("#E2E8F0")
                    strokeWidth = 0.8f
                }
                c.drawText(
                    if (isEnglish) "Baygan Report (Continued)" else "بایگان — ادامه گزارش پرونده‌ها",
                    if (isEnglish) MARGIN_X else PAGE_WIDTH - MARGIN_X,
                    36f,
                    labelPaint
                )
                c.drawLine(MARGIN_X, 44f, PAGE_WIDTH - MARGIN_X, 44f, linePaint)
            }
        }

        fun drawFooter(c: Canvas, pageNum: Int) {
            val pageText = if (isEnglish) "Page $pageNum • Baygan" else "صفحه ${toPersianDigits(pageNum.toString())} • بایگان"
            c.drawText(pageText, PAGE_WIDTH / 2f, FOOTER_Y, footerPaint)
        }

        try {
            drawPageHeader(canvas, isFirst = true)
            var cursorY = 104f

            if (records.isEmpty()) {
                canvas.drawText(
                    if (isEnglish) "No records to display." else "پرونده‌ای برای نمایش وجود ندارد.",
                    if (isEnglish) MARGIN_X else PAGE_WIDTH - MARGIN_X,
                    140f,
                    recordTitlePaint
                )
                drawFooter(canvas, pageNumber)
                pdf.finishPage(page)
            } else {
                val cardWidth = PAGE_WIDTH - (MARGIN_X * 2)
                val innerTextWidth = (cardWidth - 28f).toInt()

                records.forEachIndexed { index, rec ->
                    val detailPairs = buildList {
                        val full = rec.fullName()
                        if (full.isNotBlank()) add((if (isEnglish) "Full Name" else "نام کامل") to full)
                        if (!rec.birthDateJalali.isNullOrBlank()) {
                            add((if (isEnglish) "Birth Date" else "تاریخ تولد") to toPersianDigits(rec.birthDateJalali))
                        }
                        if (!rec.nationalCode.isNullOrBlank()) {
                            add((if (isEnglish) "National Code" else "کد ملی") to toPersianDigits(rec.nationalCode))
                        }
                        if (!rec.mobileNumber.isNullOrBlank()) {
                            add((if (isEnglish) "Mobile" else "موبایل") to toPersianDigits(rec.mobileNumber))
                        }
                        if (rec.hasCarPlate()) {
                            add((if (isEnglish) "Car Plate" else "پلاک خودرو") to rec.formattedCarPlate())
                        }
                        if (rec.hasMotoPlate()) {
                            add((if (isEnglish) "Moto Plate" else "پلاک موتور") to rec.formattedMotoPlate())
                        }
                        if (rec.hasLocation() || !rec.locationLabel.isNullOrBlank()) {
                            val loc = buildString {
                                if (!rec.locationLabel.isNullOrBlank()) append(rec.locationLabel)
                                if (rec.hasLocation()) {
                                    if (isNotEmpty()) append(" — ")
                                    append("${"%.5f".format(rec.latitude)}, ${"%.5f".format(rec.longitude)}")
                                }
                            }
                            add((if (isEnglish) "Location" else "موقعیت") to loc)
                        }
                        add(
                            (if (isEnglish) "Operator / Time" else "اپراتور / زمان") to
                                "${rec.operatorName} (${JalaliCalendar.formatDateTimePersian(rec.incidentTimestamp ?: rec.createdAt)})"
                        )
                    }

                    val notesLayout = rec.notes?.trim()?.takeIf { it.isNotEmpty() }?.let { txt ->
                        StaticLayout.Builder
                            .obtain(txt, 0, txt.length, notesPaint, innerTextWidth)
                            .setAlignment(if (isEnglish) Layout.Alignment.ALIGN_NORMAL else Layout.Alignment.ALIGN_OPPOSITE)
                            .setLineSpacing(2f, 1.05f)
                            .setMaxLines(6)
                            .build()
                    }

                    // 2-column grid for detail pairs
                    val gridRows = (detailPairs.size + 1) / 2
                    val notesHeight = if (notesLayout != null) notesLayout.height + 20f else 0f
                    val cardHeight = 40f + (gridRows * 26f) + notesHeight + 10f

                    if (cursorY + cardHeight > CONTENT_BOTTOM) {
                        drawFooter(canvas, pageNumber)
                        pdf.finishPage(page)
                        pageNumber++
                        page = pdf.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create())
                        canvas = page.canvas
                        drawPageHeader(canvas, isFirst = false)
                        cursorY = 58f
                    }

                    val rect = RectF(MARGIN_X, cursorY, PAGE_WIDTH - MARGIN_X, cursorY + cardHeight)
                    canvas.drawRoundRect(rect, 10f, 10f, cardPaint)
                    canvas.drawRoundRect(rect, 10f, 10f, cardBorderPaint)

                    // Row header inside card: index + displayTitle + category pill
                    val rowNumText = if (isEnglish) "#${index + 1}" else "${toPersianDigits((index + 1).toString())}."
                    val titleStr = "$rowNumText ${rec.displayTitle()}"
                    val xEdge = if (isEnglish) MARGIN_X + 14f else PAGE_WIDTH - MARGIN_X - 14f
                    canvas.drawText(titleStr, xEdge, cursorY + 21f, recordTitlePaint)

                    // Category badge on opposite side
                    val catText = rec.autoCategory
                    val pillWidth = (badgeTextPaint.measureText(catText) + 18f).coerceAtLeast(56f)
                    val pillLeft = if (isEnglish) PAGE_WIDTH - MARGIN_X - 12f - pillWidth else MARGIN_X + 12f
                    val pillRect = RectF(pillLeft, cursorY + 9f, pillLeft + pillWidth, cursorY + 26f)
                    canvas.drawRoundRect(pillRect, 6f, 6f, badgeBgPaint)
                    canvas.drawText(catText, pillRect.centerX(), cursorY + 20.5f, badgeTextPaint)

                    // Subtle divider under title
                    val divPaint = Paint().apply {
                        color = Color.parseColor("#E2E8F0")
                        strokeWidth = 0.7f
                    }
                    canvas.drawLine(MARGIN_X + 12f, cursorY + 32f, PAGE_WIDTH - MARGIN_X - 12f, cursorY + 32f, divPaint)

                    // 2-column structured details
                    var fieldY = cursorY + 46f
                    val colWidth = (cardWidth - 28f) / 2f
                    detailPairs.forEachIndexed { idx, (lbl, valStr) ->
                        val col = idx % 2
                        val xCol = if (isEnglish) {
                            MARGIN_X + 14f + col * colWidth
                        } else {
                            PAGE_WIDTH - MARGIN_X - 14f - col * colWidth
                        }
                        canvas.drawText("$lbl:", xCol, fieldY, labelPaint)
                        canvas.drawText(valStr.take(42), xCol, fieldY + 11f, valuePaint)
                        if (col == 1 || idx == detailPairs.lastIndex) {
                            fieldY += 26f
                        }
                    }

                    // Notes wrapped cleanly
                    if (notesLayout != null) {
                        canvas.drawText(
                            if (isEnglish) "Notes:" else "توضیحات:",
                            xEdge,
                            fieldY + 4f,
                            labelPaint
                        )
                        canvas.save()
                        canvas.translate(MARGIN_X + 14f, fieldY + 10f)
                        notesLayout.draw(canvas)
                        canvas.restore()
                    }

                    cursorY += cardHeight + 10f
                }

                drawFooter(canvas, pageNumber)
                pdf.finishPage(page)
            }

            pdf.writeTo(out)
            out.flush()
        } finally {
            runCatching { pdf.close() }
        }
    }
}
