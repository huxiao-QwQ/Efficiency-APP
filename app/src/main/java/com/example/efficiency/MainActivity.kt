package com.example.efficiency

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.efficiency.data.repository.ThemeMode
import com.example.efficiency.ui.navigation.AppNavigation
import com.example.efficiency.ui.theme.EfficiencyTheme

/**
 * 应用唯一 Activity，负责承载 Compose 界面。
 * 后续页面均通过 Navigation Compose 在内部切换，不再新增 Activity。
 */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val themeMode by (application as EfficiencyApplication)
                .settingsRepository.themeMode
                .collectAsStateWithLifecycle()
            val appTheme by (application as EfficiencyApplication)
                .settingsRepository.appTheme
                .collectAsStateWithLifecycle()
            val darkTheme = when (themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }
            EfficiencyTheme(appTheme = appTheme, darkTheme = darkTheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    AppNavigation()
                }
            }
        }
    }
}
