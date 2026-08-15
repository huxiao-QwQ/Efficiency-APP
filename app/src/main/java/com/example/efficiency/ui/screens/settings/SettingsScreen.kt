package com.example.efficiency.ui.screens.settings

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.efficiency.R
import com.example.efficiency.data.model.AppTheme
import com.example.efficiency.data.repository.ThemeMode
import com.example.efficiency.ui.theme.HarmonyBluePrimaryLight
import com.example.efficiency.ui.theme.HyperosBluePrimaryLight
import com.example.efficiency.ui.theme.MiuiOrangePrimaryLight
import com.example.efficiency.ui.theme.MintPrimaryLight
import com.example.efficiency.ui.theme.SakuraPrimaryLight
import com.example.efficiency.ui.theme.PrimaryLight

/**
 * 设置页：主题切换 + 激励通知 + 关于。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    // Android 13+ 通知权限请求
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.tab_settings)) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // 外观
            SettingsSection(title = stringResource(R.string.settings_appearance)) {
                Text(
                    text = stringResource(R.string.settings_color_theme),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(8.dp))
                ThemeSwatchRow(
                    selected = uiState.appTheme,
                    onSelect = viewModel::setAppTheme,
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = stringResource(R.string.settings_dark_mode),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ThemeMode.entries.forEach { mode ->
                        FilterChip(
                            selected = uiState.themeMode == mode,
                            onClick = { viewModel.setThemeMode(mode) },
                            label = { Text(themeLabel(mode)) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            // 激励通知
            SettingsSection(title = stringResource(R.string.settings_notifications)) {
                SettingsSwitchRow(
                    title = stringResource(R.string.settings_instant_notify),
                    subtitle = stringResource(R.string.settings_instant_notify_desc),
                    checked = uiState.instantNotifyEnabled,
                    onCheckedChange = { enabled ->
                        requestNotificationPermissionIfNeeded(context, permissionLauncher)
                        viewModel.setInstantNotifyEnabled(enabled)
                    },
                )
                Spacer(modifier = Modifier.height(4.dp))
                SettingsSwitchRow(
                    title = stringResource(R.string.settings_evening_reminder),
                    subtitle = stringResource(R.string.settings_evening_reminder_desc),
                    checked = uiState.eveningReminderEnabled,
                    onCheckedChange = { enabled ->
                        requestNotificationPermissionIfNeeded(context, permissionLauncher)
                        viewModel.setEveningReminderEnabled(enabled)
                    },
                )

                if (uiState.eveningReminderEnabled) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.settings_reminder_time),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        listOf(21 to 0, 22 to 0, 23 to 0).forEach { (hour, minute) ->
                            FilterChip(
                                selected = uiState.reminderHour == hour,
                                onClick = { viewModel.setReminderTime(hour, minute) },
                                label = { Text("%02d:%02d".format(hour, minute)) },
                            )
                        }
                    }
                }
            }

            // 关于
            SettingsSection(title = stringResource(R.string.settings_about)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = stringResource(R.string.settings_version),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = stringResource(R.string.settings_copyright),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }
                    Text(
                        text = "✨",
                        style = MaterialTheme.typography.titleLarge,
                    )
                }
            }
        }
    }
}

/** 主题色块选择行 */
@Composable
private fun ThemeSwatchRow(
    selected: AppTheme,
    onSelect: (AppTheme) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(AppTheme.entries) { theme ->
            ThemeSwatch(
                theme = theme,
                selected = selected == theme,
                onClick = { onSelect(theme) },
            )
        }
    }
}

/** 单个主题色块（圆形预览 + 名称） */
@Composable
private fun ThemeSwatch(
    theme: AppTheme,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val color = themePreviewColor(theme)
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(color)
                .then(
                    if (selected) {
                        Modifier
                            .border(
                                width = 3.dp,
                                color = MaterialTheme.colorScheme.onSurface,
                                shape = CircleShape,
                            )
                    } else {
                        Modifier
                    }
                )
                .clickable(onClick = onClick),
        )
        Text(
            text = themeLabel(theme),
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
            modifier = Modifier.padding(top = 6.dp),
        )
    }
}

/** 主题预览色（浅色模式主色） */
private fun themePreviewColor(theme: AppTheme): Color = when (theme) {
    AppTheme.DEFAULT -> PrimaryLight
    AppTheme.HYPEROS_BLUE -> HyperosBluePrimaryLight
    AppTheme.MIUI_ORANGE -> MiuiOrangePrimaryLight
    AppTheme.HARMONY_BLUE -> HarmonyBluePrimaryLight
    AppTheme.SAKURA_PINK -> SakuraPrimaryLight
    AppTheme.MINT -> MintPrimaryLight
}

/** 主题中文名 */
@Composable
private fun themeLabel(theme: AppTheme): String = when (theme) {
    AppTheme.DEFAULT -> stringResource(R.string.theme_default)
    AppTheme.HYPEROS_BLUE -> stringResource(R.string.theme_hyperos)
    AppTheme.MIUI_ORANGE -> stringResource(R.string.theme_miui)
    AppTheme.HARMONY_BLUE -> stringResource(R.string.theme_harmony)
    AppTheme.SAKURA_PINK -> stringResource(R.string.theme_sakura)
    AppTheme.MINT -> stringResource(R.string.theme_mint)
}

/** 设置分组卡片 */
@Composable
private fun SettingsSection(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface,
            ),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
            ) {
                content()
            }
        }
    }
}

/** 开关行 */
@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 2.dp),
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
        )
    }
}

/** 主题选项中文名 */
@Composable
private fun themeLabel(mode: ThemeMode): String = when (mode) {
    ThemeMode.SYSTEM -> stringResource(R.string.theme_system)
    ThemeMode.LIGHT -> stringResource(R.string.theme_light)
    ThemeMode.DARK -> stringResource(R.string.theme_dark)
}

/** Android 13+ 未授权时请求通知权限 */
private fun requestNotificationPermissionIfNeeded(
    context: android.content.Context,
    launcher: androidx.activity.compose.ManagedActivityResultLauncher<String, Boolean>,
) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS,
        ) == PackageManager.PERMISSION_GRANTED
        if (!granted) {
            launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}
