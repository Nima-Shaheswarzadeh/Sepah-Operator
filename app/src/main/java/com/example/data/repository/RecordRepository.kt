package com.example.data.repository

import com.example.data.local.RecordDao
import com.example.data.local.RecordEntity
import kotlinx.coroutines.flow.Flow

data class MergeStats(
    val inserted: Int,
    val updated: Int,
    val skipped: Int
)

object HeuristicCategorizer {
    val ALL_CATEGORIES = listOf(
        "هویتی و تماس",
        "خودرویی و ترافیکی",
        "موتورسیکلت",
        "رخداد میدانی و مکانی",
        "یادداشت و پیگیری",
        "عمومی"
    )

    fun categorize(record: RecordEntity): String {
        val notesLower = record.notes.orEmpty()
        val hasCar = record.hasCarPlate()
        val hasMoto = record.hasMotoPlate()
        val hasLoc = record.hasLocation()
        val hasIdentity = !record.firstName.isNullOrBlank() ||
            !record.lastName.isNullOrBlank() ||
            !record.nationalCode.isNullOrBlank() ||
            !record.mobileNumber.isNullOrBlank()

        return when {
            hasMoto && !hasCar -> "موتورسیکلت"
            hasCar -> "خودرویی و ترافیکی"
            hasLoc && (notesLower.contains("اتفاق") || notesLower.contains("حادثه") ||
                notesLower.contains("گزارش") || notesLower.contains("موقعیت") || !hasIdentity) ->
                "رخداد میدانی و مکانی"
            hasIdentity -> "هویتی و تماس"
            notesLower.isNotBlank() -> "یادداشت و پیگیری"
            hasLoc -> "رخداد میدانی و مکانی"
            else -> "عمومی"
        }
    }
}

class RecordRepository(private val dao: RecordDao) {
    val allActiveRecords: Flow<List<RecordEntity>> = dao.observeAllActive()

    fun observeRecord(id: Long): Flow<RecordEntity?> = dao.observeById(id)

    suspend fun getRecord(id: Long): RecordEntity? = dao.getById(id)

    suspend fun getAllActiveSnapshot(): List<RecordEntity> = dao.getAllActiveSnapshot()

    suspend fun getAllForSync(): List<RecordEntity> = dao.getAllIncludingDeleted()

    suspend fun saveRecord(record: RecordEntity, autoCategorize: Boolean): Long {
        val now = System.currentTimeMillis()
        val resolvedCategory = if (autoCategorize && (record.autoCategory.isBlank() || record.autoCategory == "عمومی")) {
            HeuristicCategorizer.categorize(record)
        } else {
            record.autoCategory.ifBlank { "عمومی" }
        }
        val toSave = record.copy(
            autoCategory = resolvedCategory,
            updatedAt = now,
            createdAt = if (record.id == 0L) now else record.createdAt
        )
        return dao.insert(toSave)
    }

    suspend fun updateCategoryAndTags(id: Long, category: String, tags: String?) {
        dao.updateCategoryAndTags(id, category, tags, System.currentTimeMillis())
    }

    suspend fun deleteRecord(id: Long) {
        dao.softDeleteById(id, System.currentTimeMillis())
    }

    /**
     * Last-Write-Wins (LWW) conflict-free merge using syncUuid + updatedAt.
     */
    suspend fun mergeRemoteRecords(remoteRecords: List<RecordEntity>): MergeStats {
        var inserted = 0
        var updated = 0
        var skipped = 0
        for (remote in remoteRecords) {
            val local = dao.getBySyncUuid(remote.syncUuid)
            if (local == null) {
                dao.insert(remote.copy(id = 0L))
                inserted++
            } else if (remote.updatedAt > local.updatedAt) {
                dao.insert(remote.copy(id = local.id))
                updated++
            } else {
                skipped++
            }
        }
        return MergeStats(inserted = inserted, updated = updated, skipped = skipped)
    }
}
