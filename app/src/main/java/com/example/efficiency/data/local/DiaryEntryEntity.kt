package com.example.efficiency.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * 日记补充表：每天最多一条"今日回顾"。
 * 自动记录之外，用户可在此补充感想。
 */
@Entity(
    tableName = "diary_entries",
    indices = [Index(value = ["date"], unique = true)],
)
data class DiaryEntryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    /** 自然日 0 点，唯一 */
    @ColumnInfo(name = "date")
    val date: Long,

    @ColumnInfo(name = "content")
    val content: String,

    /** 心情：0 一般、1 好、2 差 */
    @ColumnInfo(name = "mood")
    val mood: Int = 0,

    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = System.currentTimeMillis(),
)
