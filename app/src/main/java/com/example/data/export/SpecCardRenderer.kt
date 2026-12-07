package com.example.data.export

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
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

class SpecCardRenderer(private val context: Context) {

    fun createShareCardIntent(record: RecordEntity): Intent {
        val bitmap = renderSpecCardBitmap(record)
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(dir, "baygan_card_${record.id}_${System.currentTimeMillis()}.png")
        file.outputStream().use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        return Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "کارت مشخصات: ${record.displayTitle()}")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

    private fun renderSpecCardBitmap(record: RecordEntity): Bitmap {
        val width = 1080
        val height = 1480
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val font: Typeface = runCatching {
            ResourcesCompat.getFont(context, R.font.vazirmatn)
        }.getOrNull() ?: Typeface.DEFAULT

        // Background gradient
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, width.toFloat(), height.toFloat(),
                intArrayOf(Color.parseColor("#EEF4FF"), Color.parseColor("#F8FAFC"), Color.parseColor("#E6F4F1")),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        // Outer glass card
        val cardRect = RectF(56f, 56f, width - 56f, height - 56f)
        val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            setShadowLayer(24f, 0f, 12f, Color.argb(35, 16, 40, 80))
        }
        canvas.drawRoundRect(cardRect, 48f, 48f, cardPaint)

        // Header banner
        val headerRect = RectF(56f, 56f, width - 56f, 290f)
        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                56f, 56f, width - 56f, 290f,
                Color.parseColor("#1A56DB"), Color.parseColor("#0D9488"),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(headerRect, 48f, 48f, headerPaint)
        canvas.drawRect(56f, 230f, width - 56f, 290f, headerPaint)

        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(font, Typeface.BOLD)
            color = Color.WHITE
            textSize = 44f
            textAlign = Paint.Align.RIGHT
        }
        val subtitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = font
            color = Color.argb(225, 255, 255, 255)
            textSize = 28f
            textAlign = Paint.Align.RIGHT
        }

        canvas.drawText(record.displayTitle(), width - 104f, 155f, titlePaint)
        canvas.drawText(
            "بایگان • دسته: ${record.autoCategory} • ${record.operatorName}",
            width - 104f,
            220f,
            subtitlePaint
        )

        val labelPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = font
            color = Color.parseColor("#64748B")
            textSize = 25f
            textAlign = Paint.Align.RIGHT
        }
        val valuePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(font, Typeface.BOLD)
            color = Color.parseColor("#0F172A")
            textSize = 31f
            textAlign = Paint.Align.RIGHT
        }

        var y = 360f
        val rows = buildList {
            if (record.fullName().isNotBlank()) add("نام و نام خانوادگی" to record.fullName())
            if (!record.birthDateJalali.isNullOrBlank()) add("تاریخ تولد (شمسی)" to toPersianDigits(record.birthDateJalali))
            if (!record.nationalCode.isNullOrBlank()) add("کد ملی" to toPersianDigits(record.nationalCode))
            if (!record.mobileNumber.isNullOrBlank()) add("شماره موبایل" to toPersianDigits(record.mobileNumber))
            if (record.hasCarPlate()) add("پلاک خودرو" to record.formattedCarPlate())
            if (record.hasMotoPlate()) add("پلاک موتورسیکلت" to record.formattedMotoPlate())
            if (record.hasLocation()) {
                val locText = buildString {
                    if (!record.locationLabel.isNullOrBlank()) append("${record.locationLabel} — ")
                    append("${"%.5f".format(record.latitude)}, ${"%.5f".format(record.longitude)}")
                }
                add("موقعیت جغرافیایی" to locText)
            }
            add(
                "زمان ثبت" to JalaliCalendar.formatDateTimePersian(record.incidentTimestamp ?: record.createdAt)
            )
        }

        val dividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#E2E8F0")
            strokeWidth = 2f
        }

        for ((label, value) in rows) {
            if (y > 1120f) break
            canvas.drawText(label, width - 104f, y, labelPaint)
            canvas.drawText(value, width - 104f, y + 42f, valuePaint)
            canvas.drawLine(104f, y + 66f, width - 104f, y + 66f, dividerPaint)
            y += 96f
        }

        // Notes section if present
        if (!record.notes.isNullOrBlank() && y < 1260f) {
            canvas.drawText("توضیحات تکمیلی", width - 104f, y + 8f, labelPaint)
            val notesPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                typeface = font
                color = Color.parseColor("#1E293B")
                textSize = 27f
            }
            val layout = StaticLayout.Builder
                .obtain(record.notes.trim(), 0, record.notes.trim().length, notesPaint, width - 208)
                .setAlignment(Layout.Alignment.ALIGN_OPPOSITE)
                .setMaxLines(4)
                .build()
            canvas.save()
            canvas.translate(104f, y + 26f)
            layout.draw(canvas)
            canvas.restore()
        }

        // Footer
        val footerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = font
            color = Color.parseColor("#94A3B8")
            textSize = 22f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(
            "شناسه همگام‌سازی: ${record.syncUuid.take(12)} • بایگان",
            width / 2f,
            height - 96f,
            footerPaint
        )

        return bitmap
    }
}
