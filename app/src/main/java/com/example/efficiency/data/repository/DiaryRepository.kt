package com.example.efficiency.data.repository

import com.example.efficiency.data.local.DiaryDao
import com.example.efficiency.data.local.DiaryEntryEntity
import com.example.efficiency.util.DateUtils
import kotlinx.coroutines.flow.Flow

/**
 * 日记仓库接口：行为事件（自动记录）+ 每日回顾（用户补充）。
 */
interface DiaryRepository {

    /** 观察最近 [keepDays] 天的行为事件，按时间倒序 */
    fun observeEvents(keepDays: Int = 30): Flow<List<com.example.efficiency.data.local.ActivityEventEntity>>

    /** 观察全部每日回顾，按日期倒序 */
    fun observeEntries(): Flow<List<DiaryEntryEntity>>

    /** 保存某天的回顾（已存在则更新） */
    suspend fun saveEntry(date: Long, content: String, mood: Int)

    /** 删除某天的回顾 */
    suspend fun deleteEntry(entryId: Long)

    /** 清理过期事件 */
    suspend fun cleanupOldEvents(keepDays: Int = 30)
}

/**
 * 基于 Room 的 [DiaryRepository] 实现。
 */
class OfflineDiaryRepository(
    private val diaryDao: DiaryDao,
) : DiaryRepository {

    override fun observeEvents(keepDays: Int): Flow<List<com.example.efficiency.data.local.ActivityEventEntity>> {
        val fromDay = DateUtils.startOfToday() - keepDays * DAY_MILLIS
        return diaryDao.observeEvents(fromDay)
    }

    override fun observeEntries(): Flow<List<DiaryEntryEntity>> =
        diaryDao.observeEntries()

    override suspend fun saveEntry(date: Long, content: String, mood: Int) {
        val trimmed = content.trim()
        if (trimmed.isEmpty()) return
        val existing = diaryDao.findEntry(date)
        if (existing == null) {
            diaryDao.insertEntry(
                DiaryEntryEntity(
                    date = date,
                    content = trimmed,
                    mood = mood,
                )
            )
        } else {
            diaryDao.updateEntry(
                existing.copy(
                    content = trimmed,
                    mood = mood,
                    updatedAt = System.currentTimeMillis(),
                )
            )
        }
    }

    override suspend fun deleteEntry(entryId: Long) = diaryDao.deleteEntry(entryId)

    override suspend fun cleanupOldEvents(keepDays: Int) {
        val cutoff = DateUtils.startOfToday() - keepDays * DAY_MILLIS
        diaryDao.deleteEventsBefore(cutoff)
    }

    private companion object {
        const val DAY_MILLIS = 24 * 60 * 60 * 1000L
    }
}
