package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

@Immutable
data class ArenaExtendedColors(
    val cardBorder: Color,
    val surfaceElevated: Color,
    val accentGreen: Color,
    val accentGreenContainer: Color,
    val accentRed: Color,
    val accentRedContainer: Color,
    val accentTeal: Color,
    val accentGold: Color,
    val accentOrangeSoft: Color,
    val cyberBlueAccent: Color,
    val accentViolet: Color = ArenaViolet,
    val accentRose: Color = ArenaMagenta,
    val isDark: Boolean,
)

val LocalArenaColors = staticCompositionLocalOf {
    ArenaExtendedColors(
        cardBorder = ArenaBorderDark,
        surfaceElevated = ArenaNavyElevated,
        accentGreen = ArenaGreen,
        accentGreenContainer = ArenaGreenContainer,
        accentRed = ArenaRed,
        accentRedContainer = ArenaRedContainer,
        accentTeal = ArenaTeal,
        accentGold = ArenaGold,
        accentOrangeSoft = ArenaOrangeDim,
        cyberBlueAccent = ArenaCyan,
        accentViolet = ArenaViolet,
        accentRose = ArenaMagenta,
        isDark = true,
    )
}

private val ArenaDarkColorScheme = darkColorScheme(
    primary = ArenaOrange,
    onPrimary = Color.White,
    primaryContainer = ArenaOrangeDim,
    onPrimaryContainer = ArenaOrangeBright,
    secondary = ArenaGreen,
    onSecondary = Color.White,
    secondaryContainer = ArenaGreenContainer,
    onSecondaryContainer = ArenaGreen,
    tertiary = ArenaCyan,
    onTertiary = Color.White,
    background = ArenaNavyDeep,
    onBackground = ArenaTextWhite,
    surface = ArenaNavySurface,
    onSurface = ArenaTextWhite,
    surfaceVariant = ArenaNavyCard,
    onSurfaceVariant = ArenaTextMutedDark,
    outline = ArenaBorderDark,
    outlineVariant = ArenaNavyElevated,
    error = ArenaRed,
    onError = Color.White,
    errorContainer = ArenaRedContainer,
    onErrorContainer = ArenaRed,
)

private val ArenaLightColorScheme = lightColorScheme(
    primary = ArenaOrange,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFE5DB),
    onPrimaryContainer = Color(0xFF9A2B00),
    secondary = ArenaGreenDark,
    onSecondary = Color.White,
    secondaryContainer = ArenaMintPillBg,
    onSecondaryContainer = ArenaMintPillText,
    tertiary = ArenaElectricBlue,
    onTertiary = Color.White,
    background = ArenaLightBg,
    onBackground = ArenaTextDark,
    surface = ArenaLightSurface,
    onSurface = ArenaTextDark,
    surfaceVariant = ArenaLightCard,
    onSurfaceVariant = ArenaTextMutedLight,
    outline = ArenaBorderLight,
    outlineVariant = ArenaLightElevated,
    error = ArenaRedDark,
    onError = Color.White,
    errorContainer = Color(0xFFFEE2E2),
    onErrorContainer = Color(0xFF991B1B),
)

val ArenaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun BattleArenaTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) ArenaDarkColorScheme else ArenaLightColorScheme
    val extended = if (darkTheme) {
        ArenaExtendedColors(
            cardBorder = ArenaBorderDark,
            surfaceElevated = ArenaNavyElevated,
            accentGreen = ArenaGreen,
            accentGreenContainer = ArenaGreenContainer,
            accentRed = ArenaRed,
            accentRedContainer = ArenaRedContainer,
            accentTeal = ArenaCyan,
            accentGold = ArenaGold,
            accentOrangeSoft = ArenaOrangeDim,
            cyberBlueAccent = ArenaCyan,
            accentViolet = ArenaViolet,
            accentRose = ArenaMagenta,
            isDark = true,
        )
    } else {
        ArenaExtendedColors(
            cardBorder = ArenaBorderLight,
            surfaceElevated = ArenaLightElevated,
            accentGreen = ArenaGreenDark,
            accentGreenContainer = ArenaMintPillBg,
            accentRed = ArenaRedDark,
            accentRedContainer = Color(0xFFFEE2E2),
            accentTeal = ArenaElectricBlue,
            accentGold = ArenaGold,
            accentOrangeSoft = Color(0xFFFFEDE6),
            cyberBlueAccent = ArenaElectricBlue,
            accentViolet = Color(0xFF7C3AED),
            accentRose = Color(0xFFDB2777),
            isDark = false,
        )
    }

    CompositionLocalProvider(LocalArenaColors provides extended) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = ArenaShapes,
            content = content,
        )
    }
}
