package com.example.efficiency.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.efficiency.data.repository.SettingsRepository

/**
 * 开机后恢复晚间提醒调度（闹钟在重启后会丢失）。
 */
class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        val settings = SettingsRepository(context)
        if (settings.eveningReminderEnabled.value) {
            AlarmScheduler.scheduleDaily(
                context = context,
                hour = settings.reminderHour.value,
                minute = settings.reminderMinute.value,
            )
        }
    }
}
