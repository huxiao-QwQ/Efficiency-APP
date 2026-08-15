package com.example.efficiency.ui.screens.habits

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.efficiency.EfficiencyApplication
import com.example.efficiency.data.model.HabitUiModel
import com.example.efficiency.data.model.toUiModel
import com.example.efficiency.data.repository.HabitRepository
import com.example.efficiency.notifications.NotificationHelper
import com.example.efficiency.util.DateUtils
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** 习惯页 UI 状态 */
data class HabitsUiState(
    val habits: List<HabitUiModel> = emptyList(),
    val isLoading: Boolean = true,
    val showEditor: Boolean = false,
)

/**
 * 习惯页 ViewModel。
 */
class HabitsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: HabitRepository = getApplication<EfficiencyApplication>().habitRepository
    private val todayStart = DateUtils.startOfToday()

    private val _showEditor = MutableStateFlow(false)
    private val _messages = MutableSharedFlow<String>()

    /** 一次性提示 */
    val messages = _messages.asSharedFlow()

    val uiState: StateFlow<HabitsUiState> =
        combine(
            repository.observeHabits(todayStart),
            _showEditor,
        ) { habits, showEditor ->
            HabitsUiState(
                habits = habits.map { it.toUiModel() },
                isLoading = false,
                showEditor = showEditor,
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = HabitsUiState(),
        )

    fun openEditor() {
        _showEditor.value = true
    }

    fun dismissEditor() {
        _showEditor.value = false
    }

    /** 新建习惯 */
    fun addHabit(name: String, weeklyGoal: Int) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) {
            viewModelScope.launch { _messages.emit("习惯名称不能为空") }
            return
        }
        viewModelScope.launch {
            repository.addHabit(trimmed, weeklyGoal)
            dismissEditor()
        }
    }

    /** 删除习惯（打卡记录级联删除） */
    fun deleteHabit(habit: HabitUiModel) {
        viewModelScope.launch {
            repository.deleteHabit(habit.id, habit.name)
        }
    }

    /** 今日打卡 / 取消打卡 */
    fun toggleCheckIn(habit: HabitUiModel) {
        viewModelScope.launch {
            repository.toggleCheckIn(habit.id, habit.name, todayStart)
            if (!habit.checkedInToday && isInstantNotifyEnabled()) {
                val app = getApplication<EfficiencyApplication>()
                NotificationHelper.show(
                    context = getApplication(),
                    notificationId = 2000 + habit.id.toInt(),
                    title = app.getString(com.example.efficiency.R.string.notification_habit_done_title),
                    text = app.getString(com.example.efficiency.R.string.notification_habit_done_text, habit.name),
                )
            }
        }
    }
}

private fun HabitsViewModel.isInstantNotifyEnabled(): Boolean =
    getApplication<EfficiencyApplication>().settingsRepository.instantNotifyEnabled.value
