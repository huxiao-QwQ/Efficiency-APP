package com.example.efficiency.data.recorder

import com.example.efficiency.data.local.ActivityEventEntity
import com.example.efficiency.data.local.DiaryDao
import com.example.efficiency.data.local.EventType
import com.example.efficiency.util.DateUtils

/**
 * 日记事件记录器：把任务/习惯操作自动写入事件表。
 * Repository 在完成数据库操作后调用，作为"自动日记"的数据源。
 */
interface EventRecorder {

    suspend fun record(type: EventType, content: String)
}

/**
 * 基于 Room 的 [EventRecorder] 实现。
 */
class RoomEventRecorder(
    private val diaryDao: DiaryDao,
) : EventRecorder {

    override suspend fun record(type: EventType, content: String) {
        val now = System.currentTimeMillis()
        diaryDao.insertEvent(
            ActivityEventEntity(
                dayStart = DateUtils.startOfDay(now),
                timestamp = now,
                type = type.value,
                content = content,
            )
        )
    }
}
