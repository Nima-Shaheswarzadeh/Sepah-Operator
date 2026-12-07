package com.example.data.sync

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.data.repository.MergeStats
import com.example.data.repository.RecordRepository
import java.io.File

class SyncBundleExporter(
    private val context: Context,
    private val repository: RecordRepository
) {
    suspend fun buildBundleJson(operatorName: String): String {
        val records = repository.getAllForSync().map { it.toSyncDto() }
        val bundle = SyncBundleFile(
            exportedBy = operatorName,
            exportedAt = System.currentTimeMillis(),
            records = records
        )
        return SyncJson.encodeBundle(bundle)
    }

    suspend fun writeBundleToUri(uri: Uri, operatorName: String) {
        val json = buildBundleJson(operatorName)
        context.contentResolver.openOutputStream(uri)?.use { out ->
            out.write(json.toByteArray(Charsets.UTF_8))
        }
    }

    suspend fun createShareIntent(operatorName: String): Intent {
        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(exportDir, "baygan_sync_${System.currentTimeMillis()}.baygan")
        file.writeText(buildBundleJson(operatorName), Charsets.UTF_8)
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        return Intent(Intent.ACTION_SEND).apply {
            type = "application/json"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "بسته همگام‌سازی بایگان ($operatorName)")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

    suspend fun importBundleFromUri(uri: Uri): Pair<String, MergeStats> {
        val text = context.contentResolver.openInputStream(uri)?.use { input ->
            input.bufferedReader(Charsets.UTF_8).readText()
        } ?: error("خواندن فایل همگام‌سازی ممکن نیست.")
        val bundle = SyncJson.decodeBundle(text)
        val stats = repository.mergeRemoteRecords(bundle.records.map { it.toEntity() })
        return bundle.exportedBy to stats
    }
}
