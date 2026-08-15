package com.example.efficiency.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * Room 数据库定义。
 *
 * 第一阶段只包含任务表（[TaskEntity]），
 * 后续习惯、专注记录等实体通过 [Database.entities] 增量加入。
 */
@Database(
    entities = [
        TaskEntity::class,
        HabitEntity::class,
        HabitCheckInEntity::class,
        ActivityEventEntity::class,
        DiaryEntryEntity::class,
    ],
    version = 4,
    exportSchema = true,
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun taskDao(): TaskDao

    abstract fun habitDao(): HabitDao

    abstract fun diaryDao(): DiaryDao

    companion object {
        private const val DATABASE_NAME = "efficiency.db"

        @Volatile
        private var instance: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    DATABASE_NAME,
                )
                    // 开发阶段允许结构变更时直接重建，正式发布前替换为真实 Migration
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { instance = it }
            }
    }
}
