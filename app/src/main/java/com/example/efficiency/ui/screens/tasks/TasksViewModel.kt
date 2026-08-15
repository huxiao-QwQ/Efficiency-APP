package com.example.efficiency.ui.screens.tasks

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.efficiency.EfficiencyApplication
import com.example.efficiency.data.local.Priority
import com.example.efficiency.data.local.TaskEntity
import com.example.efficiency.data.model.TaskUiModel
import com.example.efficiency.data.model.toUiModel
import com.example.efficiency.data.repository.TaskRepository
import com.example.efficiency.notifications.NotificationHelper
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** 任务页 UI 状态 */
data class TasksUiState(
    val tasks: List<TaskUiModel> = emptyList(),
    val isLoading: Boolean = true,
    val editingTask: TaskUiModel? = null,
    val showEditor: Boolean = false,
)

/**
 * 任务页 ViewModel：负责任务列表展示与增删改。
 */
class TasksViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: TaskRepository = getApplication<EfficiencyApplication>().taskRepository

    private val _showEditor = MutableStateFlow(false)
    private val _editingTask = MutableStateFlow<TaskUiModel?>(null)
    private val _messages = MutableSharedFlow<String>()

    /** 一次性提示（如删除撤销提示、校验失败） */
    val messages = _messages.asSharedFlow()

    val uiState: StateFlow<TasksUiState> =
        combine(
            repository.observeAllTasks(),
            _showEditor,
            _editingTask,
        ) { tasks, showEditor, editingTask ->
            TasksUiState(
                tasks = tasks.map { it.toUiModel() },
                isLoading = false,
                showEditor = showEditor,
                editingTask = editingTask,
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = TasksUiState(),
        )

    /** 新建任务：打开编辑器（无预填内容） */
    fun startCreate() {
        _editingTask.value = null
        _showEditor.value = true
    }

    /** 编辑任务：打开编辑器（预填内容） */
    fun startEdit(task: TaskUiModel) {
        _editingTask.value = task
        _showEditor.value = true
    }

    fun dismissEditor() {
        _showEditor.value = false
        _editingTask.value = null
    }

    /** 保存（新建或更新）任务 */
    fun saveTask(
        title: String,
        priority: Priority,
        dueAt: Long?,
        notes: String,
    ) {
        val trimmed = title.trim()
        if (trimmed.isEmpty()) {
            viewModelScope.launch { _messages.emit("任务标题不能为空") }
            return
        }
        viewModelScope.launch {
            val editing = _editingTask.value
            if (editing == null) {
                repository.addTask(
                    TaskEntity(
                        title = trimmed,
                        priority = priority.level,
                        dueAt = dueAt,
                        notes = notes.trim(),
                    )
                )
            } else {
                repository.updateTask(
                    TaskEntity(
                        id = editing.id,
                        title = trimmed,
                        isCompleted = editing.isCompleted,
                        priority = priority.level,
                        dueAt = dueAt,
                        notes = notes.trim(),
                        createdAt = editing.createdAt,
                    )
                )
            }
            dismissEditor()
        }
    }

    /** 切换完成状态 */
    fun toggleCompleted(task: TaskUiModel) {
        viewModelScope.launch {
            repository.setTaskCompleted(task.toEntity(), !task.isCompleted)
            if (!task.isCompleted && isInstantNotifyEnabled()) {
                val app = getApplication<EfficiencyApplication>()
                NotificationHelper.show(
                    context = getApplication(),
                    notificationId = 1000 + task.id.toInt(),
                    title = app.getString(com.example.efficiency.R.string.notification_task_done_title),
                    text = app.getString(com.example.efficiency.R.string.notification_task_done_text, task.title),
                )
            }
        }
    }

    /** 删除任务 */
    fun deleteTask(task: TaskUiModel) {
        viewModelScope.launch {
            repository.deleteTask(task.toEntity())
        }
    }
}

private fun TasksViewModel.isInstantNotifyEnabled(): Boolean =
    getApplication<EfficiencyApplication>().settingsRepository.instantNotifyEnabled.value

/** UI 模型转实体，供仓库层写入 */
private fun TaskUiModel.toEntity(): TaskEntity =
    TaskEntity(
        id = id,
        title = title,
        isCompleted = isCompleted,
        priority = priority.level,
        dueAt = dueAt,
        notes = notes,
        createdAt = createdAt,
    )
