package com.example.efficiency.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * 习惯打卡记录表：每个习惯每天最多一条记录。
 * 通过 habit_id 关联 [HabitEntity]，删除习惯时级联删除打卡记录。
 */
@Entity(
    tableName = "habit_check_ins",
    foreignKeys = [
        ForeignKey(
            entity = HabitEntity::class,
            parentColumns = ["id"],
            childColumns = ["habit_id"],
            onDelete = ForeignKey.CASCADE,
        )
    ],
    indices = [Index("habit_id"), Index("check_in_date")],
)
data class HabitCheckInEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "habit_id")
    val habitId: Long,

    /** 打卡日（自然日 0 点时间戳） */
    @ColumnInfo(name = "check_in_date")
    val checkInDate: Long,

    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),
)
