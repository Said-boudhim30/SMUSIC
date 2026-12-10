package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.example.data.AppLanguage
import com.example.data.AppSettings
import com.example.data.ContrastLevel
import com.example.data.SeedColorPreset
import com.example.data.SeekbarStyle
import com.example.data.ThemeMode
import com.example.data.TypographyPreset
import com.example.i18n.LocalSmusicStrings
import com.example.i18n.stringsFor

data class SmusicUiConfig(
    val seekbarStyle: SeekbarStyle = SeekbarStyle.WAVY,
    val cornerRadiusDp: Dp = 24.dp,
    val hapticFeedback: Boolean = true,
    val showFormatBadges: Boolean = true,
    val artworkGlowEnabled: Boolean = true,
    val highContrastOutlines: Boolean = false,
    val extraTouchTargets: Boolean = false,
    val animationScale: Float = 1f,
    val reducedMotion: Boolean = false
)

val LocalSmusicUiConfig = staticCompositionLocalOf { SmusicUiConfig() }

@Composable
fun SmusicTheme(
    settings: AppSettings,
    dynamicTrackColor: Color,
    content: @Composable () -> Unit
) {
    val themeMode = runCatching { ThemeMode.valueOf(settings.themeMode) }.getOrDefault(ThemeMode.SYSTEM)
    val seedPreset = runCatching { SeedColorPreset.valueOf(settings.seedColorPreset) }.getOrDefault(SeedColorPreset.SAGE_ORGANIC)
    val contrastLevel = runCatching { ContrastLevel.valueOf(settings.contrastLevel) }.getOrDefault(ContrastLevel.STANDARD)
    val typoPreset = runCatching { TypographyPreset.valueOf(settings.typographyPreset) }.getOrDefault(TypographyPreset.ORGANIC_SANS)
    val seekbarStyle = runCatching { SeekbarStyle.valueOf(settings.seekbarStyle) }.getOrDefault(SeekbarStyle.WAVY)
    val language = runCatching { AppLanguage.valueOf(settings.language) }.getOrDefault(AppLanguage.EN)

    val systemDark = isSystemInDarkTheme()
    val isDark = when (themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK, ThemeMode.AMOLED -> true
    }
    val isAmoled = themeMode == ThemeMode.AMOLED

    val colorScheme = buildSmusicColorScheme(
        isDark = isDark,
        isAmoled = isAmoled,
        seedPreset = seedPreset,
        dynamicTrackColor = dynamicTrackColor,
        contrastLevel = contrastLevel
    )

    val r = settings.cornerRadiusDp.coerceIn(0f, 40f)
    val shapes = Shapes(
        extraSmall = RoundedCornerShape((r * 0.35f).dp),
        small = RoundedCornerShape((r * 0.55f).dp),
        medium = RoundedCornerShape((r * 0.8f).dp),
        large = RoundedCornerShape(r.dp),
        extraLarge = RoundedCornerShape((r * 1.15f).coerceAtMost(44f).dp)
    )

    val typography = buildSmusicTypography(typoPreset, language)
    val uiConfig = SmusicUiConfig(
        seekbarStyle = seekbarStyle,
        cornerRadiusDp = r.dp,
        hapticFeedback = settings.hapticFeedback,
        showFormatBadges = settings.showFormatBadges,
        artworkGlowEnabled = settings.artworkGlowEnabled,
        highContrastOutlines = settings.highContrastOutlines,
        extraTouchTargets = settings.extraTouchTargets,
        animationScale = if (settings.reducedMotion) 0.1f else settings.animationScale,
        reducedMotion = settings.reducedMotion
    )

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = !isDark
                    isAppearanceLightNavigationBars = !isDark
                }
            }
        }
    }

    val layoutDirection = if (language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    val strings = stringsFor(language)

    CompositionLocalProvider(
        LocalLayoutDirection provides layoutDirection,
        LocalSmusicStrings provides strings,
        LocalSmusicUiConfig provides uiConfig
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = shapes,
            content = content
        )
    }
}
