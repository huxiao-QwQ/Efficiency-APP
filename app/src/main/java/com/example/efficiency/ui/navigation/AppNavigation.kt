package com.example.efficiency.ui.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.efficiency.ui.screens.diary.DiaryScreen
import com.example.efficiency.ui.screens.habits.HabitsScreen
import com.example.efficiency.ui.screens.home.HomeScreen
import com.example.efficiency.ui.screens.settings.SettingsScreen
import com.example.efficiency.ui.screens.stats.StatsScreen
import com.example.efficiency.ui.screens.tasks.TasksScreen

/** 统计页路由（非底部导航页） */
private const val STATS_ROUTE = "stats"

/**
 * 应用主导航：底部导航栏 + 五个 Tab 页。
 *
 * 结构说明：
 * - [Scaffold] 的 bottomBar 放置 [NavigationBar]，五个 Tab 常驻；
 * - [NavHost] 承载各 Tab 页面，切换时使用淡入淡出动画；
 * - 当前 Tab 高亮通过 NavBackStackEntry 与 [Screen] 路由匹配实现。
 */
@Composable
fun AppNavigation(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            NavigationBar {
                Screen.entries.forEach { screen ->
                    val selected = currentDestination?.route == screen.route
                    val label = stringResource(screen.labelRes)
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            navController.navigate(screen.route) {
                                // 只保留起始页，避免 Tab 反复点击时堆叠返回栈
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = screen.icon,
                                contentDescription = label,
                            )
                        },
                        label = { Text(label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.onSecondaryContainer,
                            indicatorColor = MaterialTheme.colorScheme.secondaryContainer,
                        ),
                    )
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(innerPadding),
            enterTransition = { fadeIn() },
            exitTransition = { fadeOut() },
        ) {
            composable(Screen.Home.route) {
                HomeScreen(
                    onOpenStats = { navController.navigate(STATS_ROUTE) },
                    onNavigateTo = { route ->
                        navController.navigate(route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                )
            }
            composable(Screen.Tasks.route) {
                TasksScreen()
            }
            composable(Screen.Habits.route) {
                HabitsScreen()
            }
            composable(Screen.Diary.route) {
                DiaryScreen()
            }
            composable(Screen.Settings.route) {
                SettingsScreen()
            }
            composable(STATS_ROUTE) {
                StatsScreen(onBack = { navController.popBackStack() })
            }
        }
    }
}
