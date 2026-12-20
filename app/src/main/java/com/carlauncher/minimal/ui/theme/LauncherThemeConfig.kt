package com.carlauncher.minimal.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

data class LauncherThemeConfig(
    val id: String,
    val name: String,
    val description: String,
    val backgroundColor: Color,
    val surfaceColor: Color,
    val surfaceElevatedColor: Color,
    val borderColor: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val cardCornerRadius: Dp,
    val buttonCornerRadius: Dp,
    val cardBorderWidth: Dp,
    val defaultAccent: Color
)

object LauncherThemes {
    val OemClean = LauncherThemeConfig(
        id = "oem_clean",
        name = "OEM Clean",
        description = "Visual estilo montadora com bordas sutis e leitura limpa (Polestar / Volvo).",
        backgroundColor = Color(0xFF0E1014),
        surfaceColor = Color(0xFF171A21),
        surfaceElevatedColor = Color(0xFF1E222B),
        borderColor = Color(0xFF2A2F3A),
        textPrimary = Color(0xFFF4F6F9),
        textSecondary = Color(0xFF9AA3B2),
        textTertiary = Color(0xFF667085),
        cardCornerRadius = 24.dp,
        buttonCornerRadius = 18.dp,
        cardBorderWidth = 1.dp,
        defaultAccent = Color(0xFF3B82F6)
    )

    val OemCleanLight = LauncherThemeConfig(
        id = "oem_clean",
        name = "OEM Clean",
        description = "Visual estilo montadora com bordas sutis e leitura limpa (Polestar / Volvo).",
        backgroundColor = Color(0xFFEEF1F5),
        surfaceColor = Color(0xFFFFFFFF),
        surfaceElevatedColor = Color(0xFFF3F6FA),
        borderColor = Color(0xFFD6DCE6),
        textPrimary = Color(0xFF11141A),
        textSecondary = Color(0xFF556070),
        textTertiary = Color(0xFF838E9E),
        cardCornerRadius = 24.dp,
        buttonCornerRadius = 18.dp,
        cardBorderWidth = 1.dp,
        defaultAccent = Color(0xFF3B82F6)
    )

    val availableThemes: List<LauncherThemeConfig> = listOf(OemClean)

    fun resolve(id: String, isDark: Boolean): LauncherThemeConfig =
        if (isDark) OemClean else OemCleanLight

    val accentSwatches: List<Long> = listOf(
        0xFF3B82F6L, // Blue
        0xFF06B6D4L, // Cyan
        0xFFF59E0BL, // Amber
        0xFF10B981L, // Emerald
        0xFFEF4444L, // Red
        0xFF94A3B8L  // Slate
    )
}
