package com.example.efficiency.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * 行为事件表：记录用户在任务/习惯模块中的关键操作，
 * 作为日记的"自动记录"数据源。
 */
@Entity(
    tableName = "activity_events",
    indices = [Index("day_start")],
)
data class ActivityEventEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    /** 事件所属自然日 0 点，用于按天分组 */
    @ColumnInfo(name = "day_start")
    val dayStart: Long,

    /** 事件发生时间 */
    @ColumnInfo(name = "timestamp")
    val timestamp: Long,

    /** 事件类型，见 [EventType] */
    @ColumnInfo(name = "type")
    val type: String,

    /** 展示文本，如"完成了任务「写周报」" */
    @ColumnInfo(name = "content")
    val content: String,
)

/** 事件类型 */
enum class EventType(val value: String) {
    TASK_CREATED("task_created"),
    TASK_COMPLETED("task_completed"),
    TASK_REOPENED("task_reopened"),
    TASK_DELETED("task_deleted"),
    HABIT_CREATED("habit_created"),
    HABIT_CHECKED_IN("habit_checked_in"),
    HABIT_UNCHECKED("habit_unchecked"),
    HABIT_DELETED("habit_deleted"),
    ;

    companion object {
        fun from(value: String): EventType? =
            entries.firstOrNull { it.value == value }
    }
}
