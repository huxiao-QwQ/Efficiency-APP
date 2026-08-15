package com.example.efficiency.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.efficiency.R

/**
 * 应用五个主 Tab 页的定义（路由、标签、图标）。
 *
 * 新增 Tab 只需在此追加枚举项，并在 [AppNavigation] 中注册对应页面。
 */
enum class Screen(
    val route: String,
    val labelRes: Int,
    val icon: ImageVector,
) {
    Home(
        route = "home",
        labelRes = R.string.tab_home,
        icon = Icons.Filled.Home,
    ),
    Tasks(
        route = "tasks",
        labelRes = R.string.tab_tasks,
        icon = Icons.Filled.Checklist,
    ),
    Habits(
        route = "habits",
        labelRes = R.string.tab_habits,
        icon = Icons.Filled.FitnessCenter,
    ),
    Diary(
        route = "diary",
        labelRes = R.string.tab_diary,
        icon = Icons.AutoMirrored.Filled.MenuBook,
    ),
    Settings(
        route = "settings",
        labelRes = R.string.tab_settings,
        icon = Icons.Filled.Settings,
    ),
}
