package com.example.efficiency.ui.screens.settings

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.efficiency.EfficiencyApplication
import com.example.efficiency.data.model.AppTheme
import com.example.efficiency.data.repository.SettingsRepository
import com.example.efficiency.data.repository.ThemeMode
import com.example.efficiency.notifications.AlarmScheduler
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

/** 设置页 UI 状态 */
data class SettingsUiState(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val appTheme: AppTheme = AppTheme.DEFAULT,
    val instantNotifyEnabled: Boolean = true,
    val eveningReminderEnabled: Boolean = false,
    val reminderHour: Int = 21,
    val reminderMinute: Int = 0,
)

/**
 * 设置页 ViewModel。
 */
class SettingsViewModel(application: Application) : AndroidViewModel(application) {

    private val settings: SettingsRepository =
        getApplication<EfficiencyApplication>().settingsRepository

    /** 主题相关偏好（配色 + 深浅模式）先合并，避免超过 combine 的流数量上限 */
    private val themePrefs = combine(
        settings.appTheme,
        settings.themeMode,
    ) { appTheme, mode -> appTheme to mode }

    val uiState: StateFlow<SettingsUiState> =
        combine(
            themePrefs,
            settings.instantNotifyEnabled,
            settings.eveningReminderEnabled,
            settings.reminderHour,
            settings.reminderMinute,
        ) { (appTheme, mode), instant, evening, hour, minute ->
            SettingsUiState(
                themeMode = mode,
                appTheme = appTheme,
                instantNotifyEnabled = instant,
                eveningReminderEnabled = evening,
                reminderHour = hour,
                reminderMinute = minute,
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = SettingsUiState(),
        )

    fun setThemeMode(mode: ThemeMode) {
        settings.setThemeMode(mode)
    }

    fun setAppTheme(theme: AppTheme) {
        settings.setAppTheme(theme)
    }

    fun setInstantNotifyEnabled(enabled: Boolean) {
        settings.setInstantNotifyEnabled(enabled)
    }

    /** 开启/关闭晚间提醒，并同步调度系统闹钟 */
    fun setEveningReminderEnabled(enabled: Boolean) {
        settings.setEveningReminderEnabled(enabled)
        val context = getApplication<Application>()
        if (enabled) {
            AlarmScheduler.scheduleDaily(
                context = context,
                hour = settings.reminderHour.value,
                minute = settings.reminderMinute.value,
            )
        } else {
            AlarmScheduler.cancel(context)
        }
    }

    /** 修改提醒时间并重新调度 */
    fun setReminderTime(hour: Int, minute: Int) {
        settings.setReminderTime(hour, minute)
        if (settings.eveningReminderEnabled.value) {
            AlarmScheduler.scheduleDaily(
                context = getApplication(),
                hour = hour,
                minute = minute,
            )
        }
    }
}
