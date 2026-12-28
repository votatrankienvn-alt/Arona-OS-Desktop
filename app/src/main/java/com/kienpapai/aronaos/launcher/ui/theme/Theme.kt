package com.kienpapai.aronaos.launcher.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.kienpapai.aronaos.launcher.model.RenderingMode

@Immutable
data class ShittimPalette(
    val isDark: Boolean,
    val isMikuMode: Boolean = false,
    val panelGlass: Color,
    val panelSolid: Color,
    val panelBorder: Color,
    val hudAccent: Color,
    val hudAccentDeep: Color,
    val hudPink: Color,
    val hudGold: Color,
    val hudSuccess: Color,
    val hudWarning: Color,
    val hudDanger: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val gridLine: Color,
    val gridDot: Color,
    val panelDropShadow: Color
)

private val AronaDaylightPalette = ShittimPalette(
    isDark = false,
    isMikuMode = false,
    panelGlass = Color(0xEAFFFFFF),
    panelSolid = SchaleIceWhite,
    panelBorder = SchaleBorderLight,
    hudAccent = SchaleCyan,
    hudAccentDeep = SchaleBlue,
    hudPink = ArchivePink,
    hudGold = ArchiveGold,
    hudSuccess = ArchiveEmerald,
    hudWarning = ArchiveAmber,
    hudDanger = ArchiveCoral,
    textPrimary = SchaleNavy,
    textSecondary = SchaleSlate,
    gridLine = Color(0x1800B5FF),
    gridDot = Color(0x301476F2),
    panelDropShadow = Color(0x451476F2)
)

private val PlanaMidnightPalette = ShittimPalette(
    isDark = true,
    isMikuMode = false,
    panelGlass = Color(0xE8132036),
    panelSolid = PlanaCardDark,
    panelBorder = PlanaBorderDark,
    hudAccent = PlanaCyan,
    hudAccentDeep = SchaleBlue,
    hudPink = PlanaCrimson,
    hudGold = ArchiveGold,
    hudSuccess = ArchiveEmerald,
    hudWarning = ArchiveAmber,
    hudDanger = ArchiveCoral,
    textPrimary = PlanaTextPrimary,
    textSecondary = PlanaTextSecondary,
    gridLine = Color(0x1E38D4FF),
    gridDot = Color(0x3038D4FF),
    panelDropShadow = Color(0x66000000)
)

private val MikuStagePalette = ShittimPalette(
    isDark = true,
    isMikuMode = true,
    panelGlass = Color(0xE812272F),
    panelSolid = MikuCardDark,
    panelBorder = MikuTeal,
    hudAccent = MikuTealBright,
    hudAccentDeep = MikuTealDeep,
    hudPink = MikuMagenta,
    hudGold = MikuNeonGold,
    hudSuccess = MikuTeal,
    hudWarning = ArchiveAmber,
    hudDanger = ArchiveCoral,
    textPrimary = MikuTextPrimary,
    textSecondary = MikuTextSecondary,
    gridLine = Color(0x2839C5BB),
    gridDot = Color(0x45E6007E),
    panelDropShadow = Color(0x66071A1E)
)

val LocalShittimPalette = staticCompositionLocalOf { AronaDaylightPalette }
val LocalRenderingMode = staticCompositionLocalOf { RenderingMode.QUALITY }

private val LightColorScheme = lightColorScheme(
    primary = SchaleBlue,
    onPrimary = Color.White,
    primaryContainer = SchaleSkyTint,
    onPrimaryContainer = SchaleNavy,
    secondary = SchaleCyan,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD6F3FF),
    onSecondaryContainer = SchaleDeepBlue,
    tertiary = ArchivePink,
    onTertiary = Color.White,
    tertiaryContainer = ArchivePinkSoft,
    onTertiaryContainer = Color(0xFF7A1442),
    background = SchaleIceWhite,
    onBackground = SchaleNavy,
    surface = SchalePureWhite,
    onSurface = SchaleNavy,
    surfaceVariant = SchaleSkyTint,
    onSurfaceVariant = SchaleSlate,
    outline = SchaleBorderLight
)

private val DarkColorScheme = darkColorScheme(
    primary = PlanaCyan,
    onPrimary = PlanaBgDark,
    primaryContainer = PlanaCardDark,
    onPrimaryContainer = PlanaTextPrimary,
    secondary = SchaleBlue,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF1A3459),
    onSecondaryContainer = PlanaTextPrimary,
    tertiary = PlanaCrimson,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFF4B1830),
    onTertiaryContainer = Color(0xFFFFD9E4),
    background = PlanaBgDark,
    onBackground = PlanaTextPrimary,
    surface = PlanaSurfaceDark,
    onSurface = PlanaTextPrimary,
    surfaceVariant = PlanaCardDark,
    onSurfaceVariant = PlanaTextSecondary,
    outline = PlanaBorderDark
)

private val MikuColorScheme = darkColorScheme(
    primary = MikuTeal,
    onPrimary = MikuBgDark,
    primaryContainer = MikuCardDark,
    onPrimaryContainer = MikuTextPrimary,
    secondary = MikuTealDeep,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF1A434B),
    onSecondaryContainer = MikuTextPrimary,
    tertiary = MikuMagenta,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFF4B1130),
    onTertiaryContainer = Color(0xFFFFD4EA),
    background = MikuBgDark,
    onBackground = MikuTextPrimary,
    surface = MikuSurfaceDark,
    onSurface = MikuTextPrimary,
    surfaceVariant = MikuCardDark,
    onSurfaceVariant = MikuTextSecondary,
    outline = MikuBorderTeal
)

@Composable
fun AronaOsTheme(
    planaDarkMode: Boolean = false,
    mikuMode: Boolean = false,
    renderingMode: RenderingMode = RenderingMode.QUALITY,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        mikuMode -> MikuColorScheme
        planaDarkMode -> DarkColorScheme
        else -> LightColorScheme
    }
    val basePalette = when {
        mikuMode -> MikuStagePalette
        planaDarkMode -> PlanaMidnightPalette
        else -> AronaDaylightPalette
    }
    val shittimPalette = when (renderingMode) {
        RenderingMode.PERFORMANCE -> basePalette.copy(
            panelGlass = basePalette.panelSolid,
            panelDropShadow = Color.Transparent
        )
        RenderingMode.BALANCED -> basePalette.copy(
            panelGlass = basePalette.panelGlass.copy(alpha = 0.96f),
            panelDropShadow = basePalette.panelDropShadow.copy(alpha = basePalette.panelDropShadow.alpha * 0.6f)
        )
        RenderingMode.QUALITY -> basePalette
    }

    CompositionLocalProvider(
        LocalShittimPalette provides shittimPalette,
        LocalRenderingMode provides renderingMode
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            content = content
        )
    }
}
