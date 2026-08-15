package com.example.efficiency.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.example.efficiency.data.model.AppTheme

private val LightColorScheme = lightColorScheme(
    primary = PrimaryLight,
    onPrimary = OnPrimaryLight,
    primaryContainer = PrimaryContainerLight,
    onPrimaryContainer = OnPrimaryContainerLight,
    secondary = SecondaryLight,
    onSecondary = OnSecondaryLight,
    secondaryContainer = SecondaryContainerLight,
    onSecondaryContainer = OnSecondaryContainerLight,
    tertiary = TertiaryLight,
    onTertiary = OnTertiaryLight,
    tertiaryContainer = TertiaryContainerLight,
    onTertiaryContainer = OnTertiaryContainerLight,
    background = BackgroundLight,
    onBackground = OnBackgroundLight,
    surface = SurfaceLight,
    onSurface = OnSurfaceLight,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = OnSurfaceVariantLight,
    outline = OutlineLight,
)

private val DarkColorScheme = darkColorScheme(
    primary = PrimaryDark,
    onPrimary = OnPrimaryDark,
    primaryContainer = PrimaryContainerDark,
    onPrimaryContainer = OnPrimaryContainerDark,
    secondary = SecondaryDark,
    onSecondary = OnSecondaryDark,
    secondaryContainer = SecondaryContainerDark,
    onSecondaryContainer = OnSecondaryContainerDark,
    tertiary = TertiaryDark,
    onTertiary = OnTertiaryDark,
    tertiaryContainer = TertiaryContainerDark,
    onTertiaryContainer = OnTertiaryContainerDark,
    background = BackgroundDark,
    onBackground = OnBackgroundDark,
    surface = SurfaceDark,
    onSurface = OnSurfaceDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = OnSurfaceVariantDark,
    outline = OutlineDark,
)

// ---- 澎湃蓝 ----
private val HyperosLightScheme = buildLightScheme(
    primary = HyperosBluePrimaryLight,
    onPrimary = HyperosBlueOnPrimaryLight,
    primaryContainer = HyperosBluePrimaryContainerLight,
    onPrimaryContainer = HyperosBlueOnPrimaryContainerLight,
    secondary = HyperosBlueSecondaryLight,
    secondaryContainer = HyperosBlueSecondaryContainerLight,
)
private val HyperosDarkScheme = buildDarkScheme(
    primary = HyperosBluePrimaryDark,
    onPrimary = HyperosBlueOnPrimaryDark,
    primaryContainer = HyperosBluePrimaryContainerDark,
    onPrimaryContainer = HyperosBlueOnPrimaryContainerDark,
    secondary = HyperosBlueSecondaryDark,
    secondaryContainer = HyperosBlueSecondaryContainerDark,
)

// ---- 小米橙 ----
private val MiuiLightScheme = buildLightScheme(
    primary = MiuiOrangePrimaryLight,
    onPrimary = MiuiOrangeOnPrimaryLight,
    primaryContainer = MiuiOrangePrimaryContainerLight,
    onPrimaryContainer = MiuiOrangeOnPrimaryContainerLight,
    secondary = MiuiOrangeSecondaryLight,
    secondaryContainer = MiuiOrangeSecondaryContainerLight,
)
private val MiuiDarkScheme = buildDarkScheme(
    primary = MiuiOrangePrimaryDark,
    onPrimary = MiuiOrangeOnPrimaryDark,
    primaryContainer = MiuiOrangePrimaryContainerDark,
    onPrimaryContainer = MiuiOrangeOnPrimaryContainerDark,
    secondary = MiuiOrangeSecondaryDark,
    secondaryContainer = MiuiOrangeSecondaryContainerDark,
)

// ---- 鸿蒙蓝 ----
private val HarmonyLightScheme = buildLightScheme(
    primary = HarmonyBluePrimaryLight,
    onPrimary = HarmonyBlueOnPrimaryLight,
    primaryContainer = HarmonyBluePrimaryContainerLight,
    onPrimaryContainer = HarmonyBlueOnPrimaryContainerLight,
    secondary = HarmonyBlueSecondaryLight,
    secondaryContainer = HarmonyBlueSecondaryContainerLight,
)
private val HarmonyDarkScheme = buildDarkScheme(
    primary = HarmonyBluePrimaryDark,
    onPrimary = HarmonyBlueOnPrimaryDark,
    primaryContainer = HarmonyBluePrimaryContainerDark,
    onPrimaryContainer = HarmonyBlueOnPrimaryContainerDark,
    secondary = HarmonyBlueSecondaryDark,
    secondaryContainer = HarmonyBlueSecondaryContainerDark,
)

// ---- 樱花粉 ----
private val SakuraLightScheme = buildLightScheme(
    primary = SakuraPrimaryLight,
    onPrimary = SakuraOnPrimaryLight,
    primaryContainer = SakuraPrimaryContainerLight,
    onPrimaryContainer = SakuraOnPrimaryContainerLight,
    secondary = SakuraSecondaryLight,
    secondaryContainer = SakuraSecondaryContainerLight,
)
private val SakuraDarkScheme = buildDarkScheme(
    primary = SakuraPrimaryDark,
    onPrimary = SakuraOnPrimaryDark,
    primaryContainer = SakuraPrimaryContainerDark,
    onPrimaryContainer = SakuraOnPrimaryContainerDark,
    secondary = SakuraSecondaryDark,
    secondaryContainer = SakuraSecondaryContainerDark,
)

// ---- 薄荷绿 ----
private val MintLightScheme = buildLightScheme(
    primary = MintPrimaryLight,
    onPrimary = MintOnPrimaryLight,
    primaryContainer = MintPrimaryContainerLight,
    onPrimaryContainer = MintOnPrimaryContainerLight,
    secondary = MintSecondaryLight,
    secondaryContainer = MintSecondaryContainerLight,
)
private val MintDarkScheme = buildDarkScheme(
    primary = MintPrimaryDark,
    onPrimary = MintOnPrimaryDark,
    primaryContainer = MintPrimaryContainerDark,
    onPrimaryContainer = MintOnPrimaryContainerDark,
    secondary = MintSecondaryDark,
    secondaryContainer = MintSecondaryContainerDark,
)

/** 浅色配色构造：secondary 配套色按通用规则生成 */
private fun buildLightScheme(
    primary: androidx.compose.ui.graphics.Color,
    onPrimary: androidx.compose.ui.graphics.Color,
    primaryContainer: androidx.compose.ui.graphics.Color,
    onPrimaryContainer: androidx.compose.ui.graphics.Color,
    secondary: androidx.compose.ui.graphics.Color,
    secondaryContainer: androidx.compose.ui.graphics.Color,
): ColorScheme = lightColorScheme(
    primary = primary,
    onPrimary = onPrimary,
    primaryContainer = primaryContainer,
    onPrimaryContainer = onPrimaryContainer,
    secondary = secondary,
    onSecondary = androidx.compose.ui.graphics.Color.White,
    secondaryContainer = secondaryContainer,
    onSecondaryContainer = androidx.compose.ui.graphics.Color(0xFF1A1C2E),
    tertiary = TertiaryLight,
    onTertiary = OnTertiaryLight,
    tertiaryContainer = TertiaryContainerLight,
    onTertiaryContainer = OnTertiaryContainerLight,
    background = BackgroundLight,
    onBackground = OnBackgroundLight,
    surface = SurfaceLight,
    onSurface = OnSurfaceLight,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = OnSurfaceVariantLight,
    outline = OutlineLight,
)

/** 深色配色构造 */
private fun buildDarkScheme(
    primary: androidx.compose.ui.graphics.Color,
    onPrimary: androidx.compose.ui.graphics.Color,
    primaryContainer: androidx.compose.ui.graphics.Color,
    onPrimaryContainer: androidx.compose.ui.graphics.Color,
    secondary: androidx.compose.ui.graphics.Color,
    secondaryContainer: androidx.compose.ui.graphics.Color,
): ColorScheme = darkColorScheme(
    primary = primary,
    onPrimary = onPrimary,
    primaryContainer = primaryContainer,
    onPrimaryContainer = onPrimaryContainer,
    secondary = secondary,
    onSecondary = androidx.compose.ui.graphics.Color(0xFF26293B),
    secondaryContainer = secondaryContainer,
    onSecondaryContainer = androidx.compose.ui.graphics.Color(0xFFE0E1F9),
    tertiary = TertiaryDark,
    onTertiary = OnTertiaryDark,
    tertiaryContainer = TertiaryContainerDark,
    onTertiaryContainer = OnTertiaryContainerDark,
    background = BackgroundDark,
    onBackground = OnBackgroundDark,
    surface = SurfaceDark,
    onSurface = OnSurfaceDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = OnSurfaceVariantDark,
    outline = OutlineDark,
)

/** 按主题与深浅模式选择配色 */
private fun schemeFor(theme: AppTheme, dark: Boolean): ColorScheme = when (theme) {
    AppTheme.DEFAULT -> if (dark) DarkColorScheme else LightColorScheme
    AppTheme.HYPEROS_BLUE -> if (dark) HyperosDarkScheme else HyperosLightScheme
    AppTheme.MIUI_ORANGE -> if (dark) MiuiDarkScheme else MiuiLightScheme
    AppTheme.HARMONY_BLUE -> if (dark) HarmonyDarkScheme else HarmonyLightScheme
    AppTheme.SAKURA_PINK -> if (dark) SakuraDarkScheme else SakuraLightScheme
    AppTheme.MINT -> if (dark) MintDarkScheme else MintLightScheme
}

/**
 * 全局 Material 3 主题。
 *
 * Android 12+ 优先使用系统动态取色（壁纸色），
 * 低版本回退到内置的浅/深色配色。
 */
@Composable
fun EfficiencyTheme(
    appTheme: AppTheme = AppTheme.DEFAULT,
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        // 动态取色仅对默认主题生效；自定义主题始终使用内置配色
        appTheme == AppTheme.DEFAULT && dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        else -> schemeFor(appTheme, darkTheme)
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content,
    )
}
