package com.example.efficiency.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/**
 * 日记 DAO：行为事件 + 每日回顾。
 */
@Dao
interface DiaryDao {

    // ---- 自动行为事件 ----

    @Insert
    suspend fun insertEvent(event: ActivityEventEntity)

    @Query("SELECT * FROM activity_events WHERE day_start >= :fromDay ORDER BY timestamp DESC")
    fun observeEvents(fromDay: Long): Flow<List<ActivityEventEntity>>

    /** 清理指定日期之前的事件（保留最近 N 天） */
    @Query("DELETE FROM activity_events WHERE day_start < :cutoffDay")
    suspend fun deleteEventsBefore(cutoffDay: Long)

    // ---- 每日回顾 ----

    @Query("SELECT * FROM diary_entries ORDER BY date DESC")
    fun observeEntries(): Flow<List<DiaryEntryEntity>>

    @Query("SELECT * FROM diary_entries WHERE date = :date LIMIT 1")
    suspend fun findEntry(date: Long): DiaryEntryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEntry(entry: DiaryEntryEntity): Long

    @Update
    suspend fun updateEntry(entry: DiaryEntryEntity)

    @Query("DELETE FROM diary_entries WHERE id = :entryId")
    suspend fun deleteEntry(entryId: Long)
}
