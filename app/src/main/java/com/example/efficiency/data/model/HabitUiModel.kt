package com.example.efficiency.data.model

import com.example.efficiency.data.local.HabitSummary
import com.example.efficiency.util.DateUtils

/**
 * 习惯列表页使用的 UI 模型。
 */
data class HabitUiModel(
    val id: Long,
    val name: String,
    val weeklyGoal: Int,
    val totalCheckIns: Int,
    val lastCheckInLabel: String?,
    val checkedInToday: Boolean,
)

/** 数据库聚合结果转 UI 模型 */
fun HabitSummary.toUiModel(): HabitUiModel =
    HabitUiModel(
        id = habitId,
        name = name,
        weeklyGoal = weeklyGoal,
        totalCheckIns = totalCheckIns,
        lastCheckInLabel = lastCheckInDate?.let(DateUtils::friendlyDate),
        checkedInToday = checkedInToday > 0,
    )
