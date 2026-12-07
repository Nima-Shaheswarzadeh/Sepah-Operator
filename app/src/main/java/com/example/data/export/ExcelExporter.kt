package com.example.data.export

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.data.local.RecordEntity
import com.example.util.JalaliCalendar
import com.example.util.toPersianDigits
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.OutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

enum class ExportFormat(val extension: String, val mimeType: String, val titleFa: String, val titleEn: String) {
    XLSX(
        extension = "xlsx",
        mimeType = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
        titleFa = "اکسل واقعی (XLSX)",
        titleEn = "Excel Workbook (XLSX)"
    ),
    CSV(
        extension = "csv",
        mimeType = "text/csv",
        titleFa = "فایل CSV (سازگار با اکسل)",
        titleEn = "CSV File (Excel Compatible)"
    ),
    PDF(
        extension = "pdf",
        mimeType = "application/pdf",
        titleFa = "سند تمیز و مرتب (PDF)",
        titleEn = "Clean PDF Report"
    )
}

class ExcelExporter(private val context: Context) {

    private val headers = listOf(
        "ردیف",
        "نام",
        "نام خانوادگی",
        "تاریخ تولد (شمسی)",
        "کد ملی",
        "شماره موبایل",
        "پلاک خودرو",
        "پلاک موتورسیکلت",
        "دسته‌بندی",
        "برچسب‌ها",
        "عرض جغرافیایی",
        "طول جغرافیایی",
        "عنوان موقعیت",
        "زمان ثبت (شمسی)",
        "اپراتور ثبت‌کننده",
        "توضیحات تکمیلی"
    )

    private fun recordToRow(index: Int, r: RecordEntity): List<String> = listOf(
        toPersianDigits((index + 1).toString()),
        r.firstName.orEmpty(),
        r.lastName.orEmpty(),
        r.birthDateJalali?.let { toPersianDigits(it) }.orEmpty(),
        r.nationalCode.orEmpty(),
        r.mobileNumber.orEmpty(),
        r.formattedCarPlate(),
        r.formattedMotoPlate(),
        r.autoCategory,
        r.tags.orEmpty(),
        r.latitude?.let { "%.6f".format(it) }.orEmpty(),
        r.longitude?.let { "%.6f".format(it) }.orEmpty(),
        r.locationLabel.orEmpty(),
        JalaliCalendar.formatDateTimePersian(r.incidentTimestamp ?: r.createdAt),
        r.operatorName,
        r.notes.orEmpty()
    )

    fun exportToUri(uri: Uri, records: List<RecordEntity>, format: ExportFormat, isEnglish: Boolean = false) {
        if (format == ExportFormat.PDF) {
            PdfExporter(context).exportToUri(uri, records, isEnglish)
            return
        }
        context.contentResolver.openOutputStream(uri)?.use { out ->
            when (format) {
                ExportFormat.XLSX -> writeXlsx(out, records)
                ExportFormat.CSV -> writeCsv(out, records)
                ExportFormat.PDF -> Unit
            }
        } ?: error("دسترسی به فایل مقصد برقرار نشد.")
    }

    fun createShareIntent(records: List<RecordEntity>, format: ExportFormat, isEnglish: Boolean = false): Intent {
        if (format == ExportFormat.PDF) {
            return PdfExporter(context).createShareIntent(records, isEnglish)
        }
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val fileName = "baygan_records_${System.currentTimeMillis()}.${format.extension}"
        val file = File(dir, fileName)
        file.outputStream().use { out ->
            when (format) {
                ExportFormat.XLSX -> writeXlsx(out, records)
                ExportFormat.CSV -> writeCsv(out, records)
                ExportFormat.PDF -> Unit
            }
        }
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        return Intent(Intent.ACTION_SEND).apply {
            type = format.mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "خروجی پرونده‌های بایگان (${format.extension.uppercase()})")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

    private fun writeCsv(out: OutputStream, records: List<RecordEntity>) {
        // UTF-8 BOM ensures Microsoft Excel renders Persian RTL text cleanly
        out.write(byteArrayOf(0xEF.toByte(), 0xBB.toByte(), 0xBF.toByte()))
        val sb = StringBuilder()
        sb.append(headers.joinToString(",") { escapeCsv(it) }).append("\r\n")
        records.forEachIndexed { idx, rec ->
            sb.append(recordToRow(idx, rec).joinToString(",") { escapeCsv(it) }).append("\r\n")
        }
        out.write(sb.toString().toByteArray(Charsets.UTF_8))
        out.flush()
    }

    private fun escapeCsv(value: String): String {
        val cleaned = value.replace("\r\n", " ").replace('\n', ' ')
        return if (cleaned.contains(',') || cleaned.contains('"') || cleaned.contains(';')) {
            "\"${cleaned.replace("\"", "\"\"")}\""
        } else {
            cleaned
        }
    }

    private fun writeXlsx(out: OutputStream, records: List<RecordEntity>) {
        val rows = listOf(headers) + records.mapIndexed { idx, rec -> recordToRow(idx, rec) }
        val colWidths = IntArray(headers.size) { col ->
            val maxLen = rows.maxOfOrNull { row -> row.getOrNull(col)?.length ?: 0 } ?: 10
            (maxLen + 5).coerceIn(10, 48)
        }

        val buffer = ByteArrayOutputStream()
        ZipOutputStream(buffer).use { zip ->
            fun putEntry(path: String, content: String) {
                zip.putNextEntry(ZipEntry(path))
                zip.write(content.toByteArray(Charsets.UTF_8))
                zip.closeEntry()
            }

            putEntry(
                "[Content_Types].xml",
                """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
  <Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
  <Default Extension="xml" ContentType="application/xml"/>
  <Override PartName="/xl/workbook.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml"/>
  <Override PartName="/xl/worksheets/sheet1.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>
  <Override PartName="/xl/styles.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml"/>
</Types>"""
            )

            putEntry(
                "_rels/.rels",
                """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="xl/workbook.xml"/>
</Relationships>"""
            )

            putEntry(
                "xl/_rels/workbook.xml.rels",
                """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet1.xml"/>
  <Relationship Id="rId2" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles" Target="styles.xml"/>
</Relationships>"""
            )

            putEntry(
                "xl/workbook.xml",
                """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<workbook xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships">
  <sheets>
    <sheet name="پرونده‌های بایگان" sheetId="1" r:id="rId1"/>
  </sheets>
</workbook>"""
            )

            putEntry(
                "xl/styles.xml",
                """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<styleSheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
  <fonts count="2">
    <font><sz val="11"/><name val="Tahoma"/></font>
    <font><b/><sz val="11"/><color rgb="FFFFFFFF"/><name val="Tahoma"/></font>
  </fonts>
  <fills count="3">
    <fill><patternFill patternType="none"/></fill>
    <fill><patternFill patternType="gray125"/></fill>
    <fill><patternFill patternType="solid"><fgColor rgb="FF1A56DB"/></patternFill></fill>
  </fills>
  <borders count="2">
    <border><left/><right/><top/><bottom/><diagonal/></border>
    <border>
      <left style="thin"><color rgb="FFD0D7DE"/></left>
      <right style="thin"><color rgb="FFD0D7DE"/></right>
      <top style="thin"><color rgb="FFD0D7DE"/></top>
      <bottom style="thin"><color rgb="FFD0D7DE"/></bottom>
    </border>
  </borders>
  <cellStyleXfs count="1">
    <xf numFmtId="0" fontId="0" fillId="0" borderId="0"/>
  </cellStyleXfs>
  <cellXfs count="2">
    <xf numFmtId="0" fontId="0" fillId="0" borderId="1" applyBorder="1" applyAlignment="1">
      <alignment horizontal="right" vertical="center" wrapText="1"/>
    </xf>
    <xf numFmtId="0" fontId="1" fillId="2" borderId="1" applyFont="1" applyFill="1" applyBorder="1" applyAlignment="1">
      <alignment horizontal="center" vertical="center" wrapText="1"/>
    </xf>
  </cellXfs>
</styleSheet>"""
            )

            val sheetXml = buildString {
                append("""<?xml version="1.0" encoding="UTF-8" standalone="yes"?>""")
                append("""<worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">""")
                append("""<sheetViews><sheetView workbookViewId="0" rightToLeft="true"/></sheetViews>""")
                append("""<cols>""")
                colWidths.forEachIndexed { idx, w ->
                    val colNum = idx + 1
                    append("""<col min="$colNum" max="$colNum" width="$w" customWidth="1"/>""")
                }
                append("""</cols><sheetData>""")
                rows.forEachIndexed { rIdx, row ->
                    val rowNum = rIdx + 1
                    val styleIdx = if (rIdx == 0) 1 else 0
                    val ht = if (rIdx == 0) """ ht="26" customHeight="1"""" else ""
                    append("""<row r="$rowNum"$ht>""")
                    row.forEachIndexed { cIdx, cellValue ->
                        val colRef = columnLetter(cIdx) + rowNum
                        val safeVal = escapeXml(cellValue)
                        append("""<c r="$colRef" t="inlineStr" s="$styleIdx"><is><t xml:space="preserve">$safeVal</t></is></c>""")
                    }
                    append("""</row>""")
                }
                append("""</sheetData></worksheet>""")
            }
            putEntry("xl/worksheets/sheet1.xml", sheetXml)
        }
        out.write(buffer.toByteArray())
        out.flush()
    }

    private fun columnLetter(index: Int): String {
        var n = index
        val sb = StringBuilder()
        while (n >= 0) {
            sb.insert(0, ('A'.code + (n % 26)).toChar())
            n = (n / 26) - 1
        }
        return sb.toString()
    }

    private fun escapeXml(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            when (ch) {
                '&' -> sb.append("&amp;")
                '<' -> sb.append("&lt;")
                '>' -> sb.append("&gt;")
                '"' -> sb.append("&quot;")
                '\'' -> sb.append("&apos;")
                else -> {
                    val code = ch.code
                    if (code == 0x9 || code == 0xA || code == 0xD || code >= 0x20) {
                        sb.append(ch)
                    }
                }
            }
        }
        return sb.toString()
    }
}
