package com.example.efficiency.ui.screens.diary

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.efficiency.EfficiencyApplication
import com.example.efficiency.data.model.DiaryDayUi
import com.example.efficiency.data.model.DiaryReflectionUi
import com.example.efficiency.data.model.DiaryUiState
import com.example.efficiency.data.model.dayLabel
import com.example.efficiency.data.model.toUi
import com.example.efficiency.data.repository.DiaryRepository
import com.example.efficiency.util.DateUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * 日记页 ViewModel：按日期分组展示自动事件，支持每日回顾补充。
 */
class DiaryViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: DiaryRepository =
        getApplication<EfficiencyApplication>().diaryRepository

    private val _showReflectionEditor = MutableStateFlow(false)
    private val _editingReflection = MutableStateFlow<DiaryReflectionUi?>(null)

    val uiState: StateFlow<DiaryUiState> =
        combine(
            repository.observeEvents(keepDays = 30),
            repository.observeEntries(),
            _showReflectionEditor,
            _editingReflection,
        ) { events, entries, showEditor, editing ->
            // 事件按天分组（含"今天"补空组，保证今天有内容可看）
            val eventGroups = events.groupBy { it.dayStart }
            val todayStart = DateUtils.startOfToday()
            val dayStarts = (eventGroups.keys + todayStart).sortedDescending()

            val entriesByDate = entries.associateBy { it.date }
            val days = dayStarts.map { dayStart ->
                DiaryDayUi(
                    dayStart = dayStart,
                    dayLabel = dayLabel(dayStart),
                    events = eventGroups[dayStart].orEmpty().map { it.toUi() },
                    reflection = entriesByDate[dayStart]?.toUi(),
                )
            }

            DiaryUiState(
                days = days,
                isLoading = false,
                todayHasContent = entriesByDate.containsKey(todayStart),
                showReflectionEditor = showEditor,
                editingReflection = editing,
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = DiaryUiState(),
        )

    init {
        viewModelScope.launch {
            repository.cleanupOldEvents(keepDays = 30)
        }
    }

    /** 写/改今天的回顾 */
    fun openTodayReflection() {
        _editingReflection.value = uiState.value.days.firstOrNull { it.dayStart == DateUtils.startOfToday() }?.reflection
        _showReflectionEditor.value = true
    }

    /** 编辑任意一天的回顾（点击已有回顾卡片） */
    fun editReflection(reflection: DiaryReflectionUi) {
        _editingReflection.value = reflection
        _showReflectionEditor.value = true
    }

    fun dismissReflectionEditor() {
        _showReflectionEditor.value = false
        _editingReflection.value = null
    }

    /** 保存回顾（date 为空时使用今天） */
    fun saveReflection(content: String, mood: Int, date: Long?) {
        val targetDate = date ?: DateUtils.startOfToday()
        viewModelScope.launch {
            repository.saveEntry(targetDate, content, mood)
            dismissReflectionEditor()
        }
    }

    /** 删除回顾 */
    fun deleteReflection(reflection: DiaryReflectionUi) {
        viewModelScope.launch {
            repository.deleteEntry(reflection.id)
        }
    }
}
