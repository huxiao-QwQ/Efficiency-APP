package com.example.efficiency.ui.screens.stats

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.efficiency.EfficiencyApplication
import com.example.efficiency.data.local.EventType
import com.example.efficiency.data.repository.DiaryRepository
import com.example.efficiency.util.DateUtils
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** 某一天的统计 */
data class DayStatUi(
    val label: String,
    val completedTasks: Int,
    val checkIns: Int,
)

/** 激励语（颜文字 + 文案 + 等级 0..4） */
data class EncouragementUi(
    val emoji: String = "🐢",
    val message: String = "万事开头难，先完成一个小任务吧！",
    val level: Int = 0,
)

/** 统计页 UI 状态 */
data class StatsUiState(
    val days: List<DayStatUi> = emptyList(),
    val weekCompletedTasks: Int = 0,
    val weekCheckIns: Int = 0,
    val weekDiaries: Int = 0,
    val activeDays: Int = 0,
    val encouragement: EncouragementUi = EncouragementUi(),
    val isLoading: Boolean = true,
)

/**
 * 统计页 ViewModel：基于日记事件与回顾数据聚合近 7 天表现，
 * 并根据表现生成激励语。
 */
class StatsViewModel(application: Application) : AndroidViewModel(application) {

    private val diaryRepository: DiaryRepository =
        getApplication<EfficiencyApplication>().diaryRepository

    private val dayStarts: List<Long> = buildList {
        val today = DateUtils.startOfToday()
        for (i in 6 downTo 0) {
            add(today - i * DAY_MILLIS)
        }
    }

    val uiState: StateFlow<StatsUiState> =
        combine(
            diaryRepository.observeEvents(keepDays = 30),
            diaryRepository.observeEntries(),
        ) { events, entries ->
            val entriesByDate = entries.associateBy { it.date }

            val days = dayStarts.map { dayStart ->
                DayStatUi(
                    label = weekdayLabel(dayStart),
                    completedTasks = events.count {
                        it.dayStart == dayStart && it.type == EventType.TASK_COMPLETED.value
                    },
                    checkIns = events.count {
                        it.dayStart == dayStart && it.type == EventType.HABIT_CHECKED_IN.value
                    },
                )
            }

            val weekCompleted = days.sumOf { it.completedTasks }
            val weekCheckIns = days.sumOf { it.checkIns }
            val weekDiaries = dayStarts.count { entriesByDate.containsKey(it) }
            val activeDays = days.count { it.completedTasks > 0 || it.checkIns > 0 }

            StatsUiState(
                days = days,
                weekCompletedTasks = weekCompleted,
                weekCheckIns = weekCheckIns,
                weekDiaries = weekDiaries,
                activeDays = activeDays,
                encouragement = buildEncouragement(
                    score = weekCompleted * 2 + weekCheckIns + weekDiaries * 2,
                    activeDays = activeDays,
                ),
                isLoading = false,
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = StatsUiState(),
        )

    /** 按表现分级生成激励语 */
    private fun buildEncouragement(score: Int, activeDays: Int): EncouragementUi = when {
        score == 0 -> EncouragementUi(
            emoji = "🐢",
            message = "万事开头难，先完成一个小任务吧！",
            level = 0,
        )

        score < 5 -> EncouragementUi(
            emoji = "🌱",
            message = "不错哦，坚持就是胜利，明天再多做一点！",
            level = 1,
        )

        score < 12 -> EncouragementUi(
            emoji = "💪",
            message = "很棒！你已经超过大多数人，继续保持！",
            level = 2,
        )

        activeDays >= 5 -> EncouragementUi(
            emoji = "🔥",
            message = "连续活跃 $activeDays 天，自律达人就是你！",
            level = 3,
        )

        else -> EncouragementUi(
            emoji = "🌟",
            message = "太惊人了！你正在成为更好的自己！",
            level = 4,
        )
    }

    private fun weekdayLabel(dayStart: Long): String =
        SimpleDateFormat("E", Locale.CHINA).format(Date(dayStart))

    private companion object {
        const val DAY_MILLIS = 24 * 60 * 60 * 1000L
    }
}
