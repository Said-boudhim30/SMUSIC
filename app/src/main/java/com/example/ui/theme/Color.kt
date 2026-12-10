package com.example.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import com.example.data.ContrastLevel
import com.example.data.SeedColorPreset

// Light Material You Surfaces (Warm Organic Sage)
val WarmCream = Color(0xFFFBF8F4)
val TonalCard = Color(0xFFF1ECE4)
val ElevatedCard = Color(0xFFE9E2D8)
val HighestCard = Color(0xFFE0D8CC)
val PrimarySage = Color(0xFF3F624D)
val SecondaryTerracotta = Color(0xFFC86D51)
val OnSurfaceInk = Color(0xFF1C1B18)
val OnSurfaceVariantInk = Color(0xFF49473F)

// Dark & AMOLED Surfaces
val DeepForestSage = Color(0xFF141E17)
val DarkSurface = Color(0xFF1A251D)
val DarkSurfaceCard = Color(0xFF223026)
val DarkSurfaceHigh = Color(0xFF2B3B2F)
val PureBlack = Color(0xFF000000)
val AmoledCard = Color(0xFF0C110D)
val AmoledHigh = Color(0xFF151C16)
val DarkOnSurface = Color(0xFFEDEBE4)

fun buildSmusicColorScheme(
    isDark: Boolean,
    isAmoled: Boolean,
    seedPreset: SeedColorPreset,
    dynamicTrackColor: Color,
    contrastLevel: ContrastLevel
): ColorScheme {
    val seedPrimary = when (seedPreset) {
        SeedColorPreset.DYNAMIC_TRACK -> dynamicTrackColor
        else -> Color(seedPreset.hex)
    }

    val lightPrimary = when (contrastLevel) {
        ContrastLevel.HIGH -> lerp(seedPrimary, Color.Black, 0.22f)
        ContrastLevel.MEDIUM -> lerp(seedPrimary, Color.Black, 0.10f)
        ContrastLevel.STANDARD -> seedPrimary
    }

    val darkPrimary = when (contrastLevel) {
        ContrastLevel.HIGH -> lerp(seedPrimary, Color.White, 0.65f)
        ContrastLevel.MEDIUM -> lerp(seedPrimary, Color.White, 0.52f)
        ContrastLevel.STANDARD -> lerp(seedPrimary, Color.White, 0.44f)
    }

    val secondaryLight = if (seedPreset == SeedColorPreset.TERRACOTTA_CLAY) PrimarySage else SecondaryTerracotta
    val secondaryDark = lerp(secondaryLight, Color.White, 0.38f)

    return if (isDark) {
        val bg = if (isAmoled) PureBlack else DeepForestSage
        val surface = if (isAmoled) PureBlack else DeepForestSage
        val container = if (isAmoled) AmoledCard else DarkSurface
        val containerHigh = if (isAmoled) AmoledHigh else DarkSurfaceCard
        val containerHighest = if (isAmoled) Color(0xFF1E2620) else DarkSurfaceHigh
        val onSurf = if (contrastLevel == ContrastLevel.HIGH) Color.White else DarkOnSurface
        val outline = if (contrastLevel == ContrastLevel.HIGH) Color(0xFF9FB2A5) else Color(0xFF536358)

        darkColorScheme(
            primary = darkPrimary,
            onPrimary = Color(0xFF0C1C12),
            primaryContainer = lerp(seedPrimary, bg, 0.45f),
            onPrimaryContainer = Color(0xFFD9F2E1),
            secondary = secondaryDark,
            onSecondary = Color(0xFF2D1108),
            secondaryContainer = lerp(secondaryLight, bg, 0.55f),
            onSecondaryContainer = Color(0xFFFFDBD0),
            tertiary = lerp(seedPrimary, secondaryDark, 0.5f),
            onTertiary = Color(0xFF121814),
            background = bg,
            onBackground = onSurf,
            surface = surface,
            onSurface = onSurf,
            surfaceVariant = container,
            onSurfaceVariant = Color(0xFFC2C8C0),
            surfaceContainerLowest = bg,
            surfaceContainerLow = container,
            surfaceContainer = container,
            surfaceContainerHigh = containerHigh,
            surfaceContainerHighest = containerHighest,
            outline = outline,
            outlineVariant = outline.copy(alpha = 0.45f)
        )
    } else {
        val onSurf = if (contrastLevel == ContrastLevel.HIGH) Color.Black else OnSurfaceInk
        val bg = if (contrastLevel == ContrastLevel.HIGH) Color(0xFFFFFFFF) else WarmCream
        val card = if (contrastLevel == ContrastLevel.HIGH) Color(0xFFECE6DC) else TonalCard
        val elev = if (contrastLevel == ContrastLevel.HIGH) Color(0xFFE0D8CB) else ElevatedCard
        val outline = if (contrastLevel == ContrastLevel.HIGH) Color(0xFF3E3C35) else Color(0xFF8A8579)

        lightColorScheme(
            primary = lightPrimary,
            onPrimary = Color.White,
            primaryContainer = lerp(seedPrimary, Color.White, 0.78f),
            onPrimaryContainer = lerp(seedPrimary, Color.Black, 0.65f),
            secondary = secondaryLight,
            onSecondary = Color.White,
            secondaryContainer = lerp(secondaryLight, Color.White, 0.78f),
            onSecondaryContainer = lerp(secondaryLight, Color.Black, 0.60f),
            tertiary = lerp(lightPrimary, secondaryLight, 0.45f),
            onTertiary = Color.White,
            background = bg,
            onBackground = onSurf,
            surface = bg,
            onSurface = onSurf,
            surfaceVariant = card,
            onSurfaceVariant = OnSurfaceVariantInk,
            surfaceContainerLowest = Color(0xFFFFFDF9),
            surfaceContainerLow = card,
            surfaceContainer = card,
            surfaceContainerHigh = elev,
            surfaceContainerHighest = HighestCard,
            outline = outline,
            outlineVariant = outline.copy(alpha = 0.35f)
        )
    }
}
