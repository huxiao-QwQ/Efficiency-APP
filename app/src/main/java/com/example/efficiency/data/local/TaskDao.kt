package com.example.efficiency.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/**
 * 任务表 DAO。
 *
 * 第一阶段提供最小 CRUD 与"今日任务"查询，
 * 任务模块的 Repository/ViewModel 将基于这些方法扩展。
 */
@Dao
interface TaskDao {

    @Query("SELECT * FROM tasks ORDER BY is_completed ASC, due_at ASC, created_at DESC")
    fun observeAll(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE due_at BETWEEN :startOfDay AND :endOfDay ORDER BY created_at DESC")
    fun observeTasksDueBetween(startOfDay: Long, endOfDay: Long): Flow<List<TaskEntity>>

    @Query(
        """
        SELECT
            COUNT(*) AS total,
            SUM(CASE WHEN is_completed = 1 THEN 1 ELSE 0 END) AS completed
        FROM tasks
        WHERE due_at BETWEEN :startOfDay AND :endOfDay
        """
    )
    fun observeTodayStats(startOfDay: Long, endOfDay: Long): Flow<TodayStats>

    @Insert
    suspend fun insert(task: TaskEntity): Long

    @Update
    suspend fun update(task: TaskEntity)

    @Delete
    suspend fun delete(task: TaskEntity)

    @Query("DELETE FROM tasks WHERE id = :taskId")
    suspend fun deleteById(taskId: Long)
}

/** 今日任务统计（总数与已完成数） */
data class TodayStats(
    val total: Int,
    val completed: Int,
)
