package com.example.efficiency.data.repository

import com.example.efficiency.data.local.TaskDao
import com.example.efficiency.data.local.TaskEntity
import com.example.efficiency.data.local.TodayStats
import com.example.efficiency.data.local.EventType
import com.example.efficiency.data.recorder.EventRecorder
import kotlinx.coroutines.flow.Flow

/**
 * 任务仓库接口。
 *
 * 接口化是为了后续可以无缝替换为 Remote 数据源（同步/备份），
 * ViewModel 只依赖此接口，不直接接触 Room。
 */
interface TaskRepository {

    fun observeAllTasks(): Flow<List<TaskEntity>>

    fun observeTasksDueBetween(startOfDay: Long, endOfDay: Long): Flow<List<TaskEntity>>

    /** 观察某时间段内任务的总数与完成数 */
    fun observeTaskStats(startOfDay: Long, endOfDay: Long): Flow<TodayStats>

    suspend fun addTask(task: TaskEntity): Long

    suspend fun updateTask(task: TaskEntity)

    /** 设置完成状态并记录日记事件 */
    suspend fun setTaskCompleted(task: TaskEntity, completed: Boolean)

    suspend fun deleteTask(task: TaskEntity)
}

/**
 * 基于 Room 的 [TaskRepository] 默认实现。
 */
class OfflineTaskRepository(
    private val taskDao: TaskDao,
    private val eventRecorder: EventRecorder,
) : TaskRepository {

    override fun observeAllTasks(): Flow<List<TaskEntity>> = taskDao.observeAll()

    override fun observeTasksDueBetween(startOfDay: Long, endOfDay: Long): Flow<List<TaskEntity>> =
        taskDao.observeTasksDueBetween(startOfDay, endOfDay)

    override fun observeTaskStats(startOfDay: Long, endOfDay: Long): Flow<TodayStats> =
        taskDao.observeTodayStats(startOfDay, endOfDay)

    override suspend fun addTask(task: TaskEntity): Long {
        val id = taskDao.insert(task)
        eventRecorder.record(EventType.TASK_CREATED, "新建了任务「${task.title}」")
        return id
    }

    override suspend fun updateTask(task: TaskEntity) {
        taskDao.update(task)
    }

    override suspend fun setTaskCompleted(task: TaskEntity, completed: Boolean) {
        taskDao.update(task.copy(isCompleted = completed))
        eventRecorder.record(
            if (completed) EventType.TASK_COMPLETED else EventType.TASK_REOPENED,
            if (completed) "完成了任务「${task.title}」" else "重新打开了任务「${task.title}」",
        )
    }

    override suspend fun deleteTask(task: TaskEntity) {
        taskDao.delete(task)
        eventRecorder.record(EventType.TASK_DELETED, "删除了任务「${task.title}」")
    }
}
