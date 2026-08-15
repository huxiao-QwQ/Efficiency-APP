package com.example.efficiency

import android.app.Application
import com.example.efficiency.data.local.AppDatabase
import com.example.efficiency.data.repository.HabitRepository
import com.example.efficiency.data.repository.OfflineTaskRepository
import com.example.efficiency.data.repository.OfflineHabitRepository
import com.example.efficiency.data.repository.TaskRepository
import com.example.efficiency.data.recorder.RoomEventRecorder
import com.example.efficiency.data.repository.DiaryRepository
import com.example.efficiency.data.repository.OfflineDiaryRepository
import com.example.efficiency.data.repository.SettingsRepository

/**
 * 应用入口。
 *
 * 在这里持有全局唯一的数据库实例，后续模块（任务、习惯、专注）
 * 的 Repository 都从这里获取，避免重复创建数据库连接。
 */
class EfficiencyApplication : Application() {

    /** 全局 Room 数据库单例（懒加载，首次访问时才创建） */
    val database: AppDatabase by lazy {
        AppDatabase.getInstance(this)
    }

    /** 任务仓库单例：所有 ViewModel 通过它访问任务数据 */
    val taskRepository: TaskRepository by lazy {
        OfflineTaskRepository(database.taskDao(), eventRecorder)
    }

    /** 习惯仓库单例 */
    val habitRepository: HabitRepository by lazy {
        OfflineHabitRepository(database.habitDao(), eventRecorder)
    }

    /** 日记事件记录器 */
    private val eventRecorder by lazy {
        RoomEventRecorder(database.diaryDao())
    }

    /** 日记仓库单例 */
    val diaryRepository: DiaryRepository by lazy {
        OfflineDiaryRepository(database.diaryDao())
    }

    /** 设置仓库单例（主题、通知） */
    val settingsRepository: SettingsRepository by lazy {
        SettingsRepository(this)
    }
}
