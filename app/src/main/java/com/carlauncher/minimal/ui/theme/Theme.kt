package com.carlauncher.minimal.ui.theme

import android.graphics.Typeface
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.carlauncher.minimal.R
import com.carlauncher.minimal.data.model.FontPreset
import com.carlauncher.minimal.data.model.ReadingScale
import com.carlauncher.minimal.data.model.ThemeColorMode
import java.io.File

data class LauncherColors(
    val config: LauncherThemeConfig,
    val accent: Color,
    val accentSoft: Color,
    val numericFont: FontFamily,
    val uiFont: FontFamily,
    val scaleFactor: Float,
    val isDark: Boolean
)

val LocalLauncherTheme = staticCompositionLocalOf {
    LauncherColors(
        config = LauncherThemes.OemClean,
        accent = LauncherThemes.OemClean.defaultAccent,
        accentSoft = LauncherThemes.OemClean.defaultAccent.copy(alpha = 0.18f),
        numericFont = FontFamily.SansSerif,
        uiFont = FontFamily.SansSerif,
        scaleFactor = 1.0f,
        isDark = true
    )
}

@Composable
fun CarLauncherTheme(
    themeId: String,
    colorMode: ThemeColorMode,
    accentColor: Color,
    fontPreset: FontPreset,
    customFontPath: String?,
    readingScale: ReadingScale,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val isDark = when (colorMode) {
        ThemeColorMode.DARK -> true
        ThemeColorMode.LIGHT -> false
        ThemeColorMode.AUTO -> systemDark
    }
    val config = remember(themeId, isDark) { LauncherThemes.resolve(themeId, isDark) }

    val condensedFont = remember {
        FontFamily(
            Font(R.font.barlow_condensed_semibold, FontWeight.SemiBold),
            Font(R.font.barlow_condensed_bold, FontWeight.Bold)
        )
    }

    val uiFont = remember(fontPreset, customFontPath) {
        when (fontPreset) {
            FontPreset.OEM_CLEAN -> FontFamily(
                Font(R.font.inter_regular, FontWeight.Normal),
                Font(R.font.inter_medium, FontWeight.Medium),
                Font(R.font.inter_semibold, FontWeight.SemiBold),
                Font(R.font.inter_semibold, FontWeight.Bold)
            )
            FontPreset.GEOMETRIC -> FontFamily(
                Font(R.font.outfit_regular, FontWeight.Normal),
                Font(R.font.outfit_semibold, FontWeight.Medium),
                Font(R.font.outfit_semibold, FontWeight.SemiBold),
                Font(R.font.outfit_semibold, FontWeight.Bold)
            )
            FontPreset.CONDENSED -> condensedFont
            FontPreset.TECH -> FontFamily(
                Font(R.font.space_grotesk_regular, FontWeight.Normal),
                Font(R.font.space_grotesk_semibold, FontWeight.Medium),
                Font(R.font.space_grotesk_semibold, FontWeight.SemiBold),
                Font(R.font.space_grotesk_semibold, FontWeight.Bold)
            )
            FontPreset.CUSTOM -> {
                val file = customFontPath?.let { File(it) }
                if (file != null && file.exists()) {
                    runCatching { FontFamily(Typeface.createFromFile(file)) }
                        .getOrElse { FontFamily.SansSerif }
                } else {
                    FontFamily(
                        Font(R.font.inter_regular, FontWeight.Normal),
                        Font(R.font.inter_semibold, FontWeight.SemiBold)
                    )
                }
            }
        }
    }

    val s = readingScale.factor
    val typography = remember(uiFont, s) {
        Typography(
            headlineLarge = TextStyle(fontFamily = uiFont, fontWeight = FontWeight.SemiBold, fontSize = (32 * s).sp),
            headlineMedium = TextStyle(fontFamily = uiFont, fontWeight = FontWeight.SemiBold, fontSize = (24 * s).sp),
            titleLarge = TextStyle(fontFamily = uiFont, fontWeight = FontWeight.SemiBold, fontSize = (20 * s).sp),
            titleMedium = TextStyle(fontFamily = uiFont, fontWeight = FontWeight.Medium, fontSize = (17 * s).sp),
            bodyLarge = TextStyle(fontFamily = uiFont, fontWeight = FontWeight.Normal, fontSize = (16 * s).sp),
            bodyMedium = TextStyle(fontFamily = uiFont, fontWeight = FontWeight.Normal, fontSize = (14 * s).sp),
            labelLarge = TextStyle(fontFamily = uiFont, fontWeight = FontWeight.Medium, fontSize = (15 * s).sp),
            labelMedium = TextStyle(fontFamily = uiFont, fontWeight = FontWeight.Medium, fontSize = (13 * s).sp)
        )
    }

    val colorScheme = remember(config, accentColor, isDark) {
        if (isDark) {
            darkColorScheme(
                primary = accentColor,
                onPrimary = Color.White,
                background = config.backgroundColor,
                onBackground = config.textPrimary,
                surface = config.surfaceColor,
                onSurface = config.textPrimary,
                surfaceVariant = config.surfaceElevatedColor,
                onSurfaceVariant = config.textSecondary,
                outline = config.borderColor
            )
        } else {
            lightColorScheme(
                primary = accentColor,
                onPrimary = Color.White,
                background = config.backgroundColor,
                onBackground = config.textPrimary,
                surface = config.surfaceColor,
                onSurface = config.textPrimary,
                surfaceVariant = config.surfaceElevatedColor,
                onSurfaceVariant = config.textSecondary,
                outline = config.borderColor
            )
        }
    }

    val localTheme = remember(config, accentColor, condensedFont, uiFont, s, isDark) {
        LauncherColors(
            config = config,
            accent = accentColor,
            accentSoft = accentColor.copy(alpha = 0.20f),
            numericFont = condensedFont,
            uiFont = uiFont,
            scaleFactor = s,
            isDark = isDark
        )
    }

    CompositionLocalProvider(LocalLauncherTheme provides localTheme) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            content = content
        )
    }
}
