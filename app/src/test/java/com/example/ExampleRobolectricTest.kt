package com.example

import android.content.Context
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import com.example.data.export.ExcelExporter
import com.example.data.export.ExportFormat
import com.example.data.local.RecordEntity
import com.example.data.sync.SyncBundleFile
import com.example.data.sync.SyncJson
import com.example.data.sync.toSyncDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.util.zip.ZipInputStream

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("بایگان", appName)
    }

    @Test
    fun `excel exporter produces valid xlsx and utf8 csv`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val exporter = ExcelExporter(context)
        val records = listOf(
            RecordEntity(
                firstName = "علی",
                lastName = "رضایی",
                birthDateJalali = "1375/04/18",
                nationalCode = "0499370899",
                mobileNumber = "09121234567",
                carPlatePart1 = "12",
                carPlateLetter = "ب",
                carPlatePart2 = "345",
                carPlateCityCode = "11",
                notes = "گزارش تست"
            )
        )

        val xlsxFile = File(context.cacheDir, "test_out.xlsx")
        exporter.exportToUri(Uri.fromFile(xlsxFile), records, ExportFormat.XLSX)
        assertTrue(xlsxFile.exists() && xlsxFile.length() > 100)

        val entries = mutableListOf<String>()
        ZipInputStream(xlsxFile.inputStream()).use { zis ->
            var entry = zis.nextEntry
            while (entry != null) {
                entries.add(entry.name)
                entry = zis.nextEntry
            }
        }
        assertTrue("xl/worksheets/sheet1.xml" in entries)
        assertTrue("xl/workbook.xml" in entries)

        val csvFile = File(context.cacheDir, "test_out.csv")
        exporter.exportToUri(Uri.fromFile(csvFile), records, ExportFormat.CSV)
        val csvText = csvFile.readText(Charsets.UTF_8)
        assertTrue(csvText.contains("علی"))
        assertTrue(csvText.contains("رضایی"))
    }

    @Test
    fun `sync bundle json roundtrip preserves fields`() {
        val rec = RecordEntity(
            firstName = "سارا",
            motoPlateTop = "123",
            motoPlateBottom = "45678",
            latitude = 35.6892,
            longitude = 51.3890
        )
        val bundle = SyncBundleFile(
            exportedBy = "اپراتور ۱",
            exportedAt = 123456789L,
            records = listOf(rec.toSyncDto())
        )
        val encoded = SyncJson.encodeBundle(bundle)
        val decoded = SyncJson.decodeBundle(encoded)
        assertEquals("اپراتور ۱", decoded.exportedBy)
        assertEquals(1, decoded.records.size)
        assertEquals("سارا", decoded.records.first().firstName)
        assertEquals("123", decoded.records.first().motoPlateTop)
    }

    @Test
    fun `pdf format and ui density presets are properly configured`() {
        assertEquals("pdf", ExportFormat.PDF.extension)
        assertEquals("application/pdf", ExportFormat.PDF.mimeType)
        assertTrue(ExportFormat.entries.contains(ExportFormat.PDF))
        assertEquals(0.72f, com.example.data.local.UiDensity.COMPACT.scale, 0.01f)
        assertEquals(1.0f, com.example.data.local.UiDensity.NORMAL.scale, 0.01f)
        assertEquals(1.32f, com.example.data.local.UiDensity.SPACIOUS.scale, 0.01f)
    }
}
