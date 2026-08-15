package com.example.efficiency.data.model

import com.example.efficiency.data.local.Priority
import com.example.efficiency.util.DateUtils

/**
 * 任务列表页使用的 UI 模型。
 * 由 [TaskEntity] 转换而来，避免 UI 直接依赖 Room 实体。
 */
data class TaskUiModel(
    val id: Long,
    val title: String,
    val isCompleted: Boolean,
    val priority: Priority,
    val dueAt: Long?,
    val dueLabel: String?,
    val notes: String,
    val createdAt: Long,
)

/** 实体转 UI 模型：附带日期展示标签 */
fun com.example.efficiency.data.local.TaskEntity.toUiModel(): TaskUiModel =
    TaskUiModel(
        id = id,
        title = title,
        isCompleted = isCompleted,
        priority = Priority.fromLevel(priority),
        dueAt = dueAt,
        dueLabel = dueAt?.let(DateUtils::friendlyDate),
        notes = notes,
        createdAt = createdAt,
    )
