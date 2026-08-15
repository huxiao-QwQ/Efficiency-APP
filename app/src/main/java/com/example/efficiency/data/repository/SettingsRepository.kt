package com.example.efficiency.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.example.efficiency.data.model.AppTheme
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** 主题模式 */
enum class ThemeMode(val value: String) {
    SYSTEM("system"),
    LIGHT("light"),
    DARK("dark"),
    ;

    companion object {
        fun from(value: String): ThemeMode =
            entries.firstOrNull { it.value == value } ?: SYSTEM
    }
}

/**
 * 设置仓库：主题、通知开关、提醒时间的持久化与状态流。
 */
class SettingsRepository(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _themeMode = MutableStateFlow(
        ThemeMode.from(prefs.getString(KEY_THEME, ThemeMode.SYSTEM.value)!!)
    )
    val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

    private val _appTheme = MutableStateFlow(
        AppTheme.from(prefs.getString(KEY_APP_THEME, AppTheme.DEFAULT.value)!!)
    )
    val appTheme: StateFlow<AppTheme> = _appTheme.asStateFlow()

    private val _instantNotifyEnabled = MutableStateFlow(
        prefs.getBoolean(KEY_INSTANT_NOTIFY, true)
    )
    val instantNotifyEnabled: StateFlow<Boolean> = _instantNotifyEnabled.asStateFlow()

    private val _eveningReminderEnabled = MutableStateFlow(
        prefs.getBoolean(KEY_EVENING_REMINDER, false)
    )
    val eveningReminderEnabled: StateFlow<Boolean> = _eveningReminderEnabled.asStateFlow()

    private val _reminderHour = MutableStateFlow(prefs.getInt(KEY_REMINDER_HOUR, 21))
    val reminderHour: StateFlow<Int> = _reminderHour.asStateFlow()

    private val _reminderMinute = MutableStateFlow(prefs.getInt(KEY_REMINDER_MINUTE, 0))
    val reminderMinute: StateFlow<Int> = _reminderMinute.asStateFlow()

    fun setThemeMode(mode: ThemeMode) {
        _themeMode.value = mode
        prefs.edit().putString(KEY_THEME, mode.value).apply()
    }

    fun setAppTheme(theme: AppTheme) {
        _appTheme.value = theme
        prefs.edit().putString(KEY_APP_THEME, theme.value).apply()
    }

    fun setInstantNotifyEnabled(enabled: Boolean) {
        _instantNotifyEnabled.value = enabled
        prefs.edit().putBoolean(KEY_INSTANT_NOTIFY, enabled).apply()
    }

    fun setEveningReminderEnabled(enabled: Boolean) {
        _eveningReminderEnabled.value = enabled
        prefs.edit().putBoolean(KEY_EVENING_REMINDER, enabled).apply()
    }

    fun setReminderTime(hour: Int, minute: Int) {
        _reminderHour.value = hour
        _reminderMinute.value = minute
        prefs.edit()
            .putInt(KEY_REMINDER_HOUR, hour)
            .putInt(KEY_REMINDER_MINUTE, minute)
            .apply()
    }

    private companion object {
        const val PREFS_NAME = "efficiency_settings"
        const val KEY_THEME = "theme_mode"
        const val KEY_APP_THEME = "app_theme"
        const val KEY_INSTANT_NOTIFY = "instant_notify_enabled"
        const val KEY_EVENING_REMINDER = "evening_reminder_enabled"
        const val KEY_REMINDER_HOUR = "reminder_hour"
        const val KEY_REMINDER_MINUTE = "reminder_minute"
    }
}
