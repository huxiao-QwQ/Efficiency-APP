package com.example.efficiency.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * 日期工具：任务按"自然日"分组统计时使用。
 */
object DateUtils {

    /** 当天 0 点的时间戳 */
    fun startOfToday(): Long = startOfDay(System.currentTimeMillis())

    /** 明天 0 点的时间戳（今日统计的右边界） */
    fun endOfToday(): Long = startOfToday() + MILLIS_PER_DAY

    /** 任意时间戳所在自然日的 0 点 */
    fun startOfDay(timestamp: Long): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = timestamp
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    /**
     * 把截止时间转为界面友好的标签：
     * 今天 / 明天 / 昨天 / M月d日
     */
    fun friendlyDate(timestamp: Long): String {
        val todayStart = startOfToday()
        val dayDiff = ((startOfDay(timestamp) - todayStart) / MILLIS_PER_DAY).toInt()
        return when (dayDiff) {
            0 -> "今天"
            1 -> "明天"
            -1 -> "昨天"
            else -> SimpleDateFormat("M月d日", Locale.getDefault()).format(Date(timestamp))
        }
    }

    private const val MILLIS_PER_DAY = 24 * 60 * 60 * 1000L
}
