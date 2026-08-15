package com.example.efficiency.data.model

import com.example.efficiency.data.local.ActivityEventEntity
import com.example.efficiency.data.local.DiaryEntryEntity
import com.example.efficiency.util.DateUtils
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** 单条行为事件（自动记录） */
data class DiaryEventUi(
    val id: Long,
    val content: String,
    val timeLabel: String,
)

/** 每日回顾（用户补充，可空） */
data class DiaryReflectionUi(
    val id: Long,
    val date: Long,
    val content: String,
    val mood: Int,
)

/** 日记页按天分组的数据 */
data class DiaryDayUi(
    val dayStart: Long,
    val dayLabel: String,
    val events: List<DiaryEventUi>,
    val reflection: DiaryReflectionUi?,
)

/** 日记页 UI 状态 */
data class DiaryUiState(
    val days: List<DiaryDayUi> = emptyList(),
    val isLoading: Boolean = true,
    val todayHasContent: Boolean = false,
    val showReflectionEditor: Boolean = false,
    val editingReflection: DiaryReflectionUi? = null,
)

/** 事件转 UI */
fun ActivityEventEntity.toUi(): DiaryEventUi {
    val time = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(timestamp))
    return DiaryEventUi(
        id = id,
        content = content,
        timeLabel = time,
    )
}

/** 回顾转 UI */
fun DiaryEntryEntity.toUi(): DiaryReflectionUi =
    DiaryReflectionUi(
        id = id,
        date = date,
        content = content,
        mood = mood,
    )

/** 分组标题：今天 / 昨天 / M月d日 EEE */
fun dayLabel(dayStart: Long): String {
    val today = DateUtils.startOfToday()
    val diff = ((dayStart - today) / DAY_MILLIS).toInt()
    return when (diff) {
        0 -> "今天"
        1 -> "昨天"
        else -> SimpleDateFormat("M月d日 EEE", Locale.getDefault()).format(Date(dayStart))
    }
}

private const val DAY_MILLIS = 24 * 60 * 60 * 1000L
