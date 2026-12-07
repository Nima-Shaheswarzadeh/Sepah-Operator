package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface RecordDao {
    @Query("SELECT * FROM records WHERE isDeleted = 0 ORDER BY updatedAt DESC")
    fun observeAllActive(): Flow<List<RecordEntity>>

    @Query("SELECT * FROM records WHERE id = :id LIMIT 1")
    fun observeById(id: Long): Flow<RecordEntity?>

    @Query("SELECT * FROM records WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): RecordEntity?

    @Query("SELECT * FROM records WHERE syncUuid = :uuid LIMIT 1")
    suspend fun getBySyncUuid(uuid: String): RecordEntity?

    @Query("SELECT * FROM records")
    suspend fun getAllIncludingDeleted(): List<RecordEntity>

    @Query("SELECT * FROM records WHERE isDeleted = 0 ORDER BY updatedAt DESC")
    suspend fun getAllActiveSnapshot(): List<RecordEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: RecordEntity): Long

    @Update
    suspend fun update(record: RecordEntity)

    @Query("UPDATE records SET isDeleted = 1, updatedAt = :timestamp WHERE id = :id")
    suspend fun softDeleteById(id: Long, timestamp: Long = System.currentTimeMillis())

    @Query("DELETE FROM records WHERE id = :id")
    suspend fun hardDeleteById(id: Long)

    @Query("UPDATE records SET autoCategory = :category, tags = :tags, updatedAt = :timestamp WHERE id = :id")
    suspend fun updateCategoryAndTags(id: Long, category: String, tags: String?, timestamp: Long = System.currentTimeMillis())
}
