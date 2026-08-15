package com.example.efficiency.data.repository

import com.example.efficiency.data.local.HabitCheckInEntity
import com.example.efficiency.data.local.HabitDao
import com.example.efficiency.data.local.HabitEntity
import com.example.efficiency.data.local.HabitSummary
import com.example.efficiency.data.local.EventType
import com.example.efficiency.data.recorder.EventRecorder
import com.example.efficiency.util.DateUtils
import kotlinx.coroutines.flow.Flow

/**
 * 习惯仓库接口。
 */
interface HabitRepository {

    /** 观察全部习惯及其打卡统计（todayStart 为"今天"0 点） */
    fun observeHabits(todayStart: Long): Flow<List<HabitSummary>>

    suspend fun addHabit(name: String, weeklyGoal: Int): Long

    suspend fun deleteHabit(habitId: Long, habitName: String)

    /** 今日打卡；已打卡则取消 */
    suspend fun toggleCheckIn(habitId: Long, habitName: String, todayStart: Long)

    /** 今日是否已打卡 */
    suspend fun isCheckedInToday(habitId: Long, todayStart: Long): Boolean
}

/**
 * 基于 Room 的 [HabitRepository] 实现。
 */
class OfflineHabitRepository(
    private val habitDao: HabitDao,
    private val eventRecorder: EventRecorder,
) : HabitRepository {

    override fun observeHabits(todayStart: Long): Flow<List<HabitSummary>> =
        habitDao.observeHabitSummaries(todayStart)

    override suspend fun addHabit(name: String, weeklyGoal: Int): Long {
        val id = habitDao.insertHabit(
            HabitEntity(
                name = name.trim(),
                weeklyGoal = weeklyGoal.coerceIn(1, 7),
            )
        )
        eventRecorder.record(EventType.HABIT_CREATED, "新建了习惯「${name.trim()}」")
        return id
    }

    override suspend fun deleteHabit(habitId: Long, habitName: String) {
        habitDao.deleteHabit(habitId)
        eventRecorder.record(EventType.HABIT_DELETED, "删除了习惯「$habitName」")
    }

    override suspend fun toggleCheckIn(habitId: Long, habitName: String, todayStart: Long) {
        val existing = habitDao.findCheckIn(habitId, todayStart)
        if (existing == null) {
            habitDao.insertCheckIn(
                HabitCheckInEntity(
                    habitId = habitId,
                    checkInDate = todayStart,
                )
            )
            eventRecorder.record(EventType.HABIT_CHECKED_IN, "打卡了习惯「$habitName」")
        } else {
            habitDao.deleteCheckInByDate(habitId, todayStart)
            eventRecorder.record(EventType.HABIT_UNCHECKED, "取消了习惯「$habitName」的打卡")
        }
    }

    override suspend fun isCheckedInToday(habitId: Long, todayStart: Long): Boolean =
        habitDao.findCheckIn(habitId, todayStart) != null
}
