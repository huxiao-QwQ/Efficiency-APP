package com.example.efficiency.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/**
 * 习惯与打卡记录 DAO。
 */
@Dao
interface HabitDao {

    @Query("SELECT * FROM habits ORDER BY created_at ASC")
    fun observeHabits(): Flow<List<HabitEntity>>

    @Query(
        """
        SELECT
            h.id AS habitId,
            h.name AS name,
            h.weekly_goal AS weeklyGoal,
            COUNT(c.id) AS totalCheckIns,
            MAX(c.check_in_date) AS lastCheckInDate,
            SUM(CASE WHEN c.check_in_date = :todayStart THEN 1 ELSE 0 END) AS checkedInToday
        FROM habits h
        LEFT JOIN habit_check_ins c ON c.habit_id = h.id
        GROUP BY h.id
        ORDER BY h.created_at ASC
        """
    )
    fun observeHabitSummaries(todayStart: Long): Flow<List<HabitSummary>>

    @Insert
    suspend fun insertHabit(habit: HabitEntity): Long

    @Query("DELETE FROM habits WHERE id = :habitId")
    suspend fun deleteHabit(habitId: Long)

    @Query("SELECT * FROM habit_check_ins WHERE habit_id = :habitId AND check_in_date = :date LIMIT 1")
    suspend fun findCheckIn(habitId: Long, date: Long): HabitCheckInEntity?

    @Insert
    suspend fun insertCheckIn(checkIn: HabitCheckInEntity): Long

    @Query("DELETE FROM habit_check_ins WHERE id = :checkInId")
    suspend fun deleteCheckIn(checkInId: Long)

    /** 删除指定习惯在指定日期的打卡记录（用于取消打卡） */
    @Query("DELETE FROM habit_check_ins WHERE habit_id = :habitId AND check_in_date = :date")
    suspend fun deleteCheckInByDate(habitId: Long, date: Long)
}

/** 习惯聚合统计（列表页使用） */
data class HabitSummary(
    val habitId: Long,
    val name: String,
    val weeklyGoal: Int,
    val totalCheckIns: Int,
    val lastCheckInDate: Long?,
    val checkedInToday: Int,
)
