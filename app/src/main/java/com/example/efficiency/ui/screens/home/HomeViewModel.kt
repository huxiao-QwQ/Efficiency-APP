package com.example.efficiency.ui.screens.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.efficiency.EfficiencyApplication
import com.example.efficiency.data.repository.HabitRepository
import com.example.efficiency.data.repository.DiaryRepository
import com.example.efficiency.data.repository.TaskRepository
import com.example.efficiency.util.DateUtils
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/** 首页今日概览状态 */
data class HomeUiState(
    val tasksTotal: Int = 0,
    val tasksCompleted: Int = 0,
    val habitsCheckedToday: Int = 0,
    val diaryWrittenToday: Boolean = false,
    val isLoading: Boolean = true,
)

/**
 * 首页 ViewModel：聚合今日任务统计。
 */
class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val app = getApplication<EfficiencyApplication>()
    private val taskRepository: TaskRepository = app.taskRepository
    private val habitRepository: HabitRepository = app.habitRepository
    private val diaryRepository: DiaryRepository = app.diaryRepository

    private val todayStart = DateUtils.startOfToday()

    val uiState: StateFlow<HomeUiState> =
        combine(
            taskRepository.observeTaskStats(startOfDay = todayStart, endOfDay = todayStart + DAY_MILLIS),
            habitRepository.observeHabits(todayStart),
            diaryRepository.observeEntries(),
        ) { stats, habits, entries ->
            HomeUiState(
                tasksTotal = stats.total,
                tasksCompleted = stats.completed,
                habitsCheckedToday = habits.count { it.checkedInToday > 0 },
                diaryWrittenToday = entries.any { it.date == todayStart },
                isLoading = false,
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = HomeUiState(),
        )

    private companion object {
        const val DAY_MILLIS = 24 * 60 * 60 * 1000L
    }
}
