package com.example.efficiency.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.efficiency.R
import kotlin.random.Random

/**
 * 晚间激励提醒：每天固定时间发一条鼓励通知。
 */
class EveningReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val message = MESSAGES[Random.nextInt(MESSAGES.size)]
        NotificationHelper.show(
            context = context,
            notificationId = NOTIFICATION_ID,
            title = context.getString(R.string.notification_evening_title),
            text = message,
        )
    }

    private companion object {
        const val NOTIFICATION_ID = 3001

        val MESSAGES = listOf(
            "今天辛苦了，别忘了写今日回顾哦 📖",
            "坚持就是胜利，明天的你会感谢今天的自己 💪",
            "睡前回顾一下：今天完成了什么？哪怕一件小事也值得记录 ✨",
            "自律不是一天练成的，你已经走在路上了 🚀",
            "晚安，明天也要元气满满哦 🌙",
        )
    }
}
