package com.example.efficiency.data.model

/**
 * 应用主题配色方案。
 * 每套主题均包含浅色与深色两套配色。
 */
enum class AppTheme(val value: String) {
    DEFAULT("default"),
    HYPEROS_BLUE("hyperos_blue"),
    MIUI_ORANGE("miui_orange"),
    HARMONY_BLUE("harmony_blue"),
    SAKURA_PINK("sakura_pink"),
    MINT("mint"),
    ;

    companion object {
        fun from(value: String): AppTheme =
            entries.firstOrNull { it.value == value } ?: DEFAULT
    }
}
