package com.minimal.launcher.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.minimal.launcher.data.LauncherThemeMode

data class LauncherPalette(
    val pureBlack: Color,
    val surfaceDark: Color,
    val surfaceElevated: Color,
    val hairlineBorder: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val accentWhite: Color
)

val DarkLauncherPalette = LauncherPalette(
    pureBlack = Color(0xFF000000),
    surfaceDark = Color(0xFF0E0E0F),
    surfaceElevated = Color(0xFF171719),
    hairlineBorder = Color(0xFF262629),
    textPrimary = Color(0xFFF4F4F5),
    textSecondary = Color(0xFF9A9AA0),
    textMuted = Color(0xFF636369),
    accentWhite = Color(0xFFFFFFFF)
)

val LightLauncherPalette = LauncherPalette(
    pureBlack = Color(0xFFF5F5F7),
    surfaceDark = Color(0xFFFFFFFF),
    surfaceElevated = Color(0xFFEAEAEF),
    hairlineBorder = Color(0xFFD4D4DC),
    textPrimary = Color(0xFF111114),
    textSecondary = Color(0xFF52525B),
    textMuted = Color(0xFF71717A),
    accentWhite = Color(0xFF111114)
)

val LocalLauncherPalette = staticCompositionLocalOf { DarkLauncherPalette }
val LocalLauncherIsDark = staticCompositionLocalOf { true }

val PureBlack: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalLauncherPalette.current.pureBlack

val SurfaceDark: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalLauncherPalette.current.surfaceDark

val SurfaceElevated: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalLauncherPalette.current.surfaceElevated

val HairlineBorder: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalLauncherPalette.current.hairlineBorder

val TextPrimary: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalLauncherPalette.current.textPrimary

val TextSecondary: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalLauncherPalette.current.textSecondary

val TextMuted: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalLauncherPalette.current.textMuted

val AccentWhite: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalLauncherPalette.current.accentWhite

@Composable
fun resolveIsDarkTheme(themeMode: LauncherThemeMode): Boolean = when (themeMode) {
    LauncherThemeMode.DARK -> true
    LauncherThemeMode.LIGHT -> false
    LauncherThemeMode.SYSTEM -> isSystemInDarkTheme()
}

private fun minimalTypography(palette: LauncherPalette) = Typography(
    displayLarge = TextStyle(
        fontSize = 52.sp,
        fontWeight = FontWeight.Light,
        letterSpacing = (-1.5).sp,
        color = palette.textPrimary
    ),
    headlineMedium = TextStyle(
        fontSize = 24.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = (-0.5).sp,
        color = palette.textPrimary
    ),
    titleMedium = TextStyle(
        fontSize = 17.sp,
        fontWeight = FontWeight.Medium,
        color = palette.textPrimary
    ),
    bodyLarge = TextStyle(
        fontSize = 16.sp,
        fontWeight = FontWeight.Normal,
        color = palette.textPrimary
    ),
    bodyMedium = TextStyle(
        fontSize = 14.sp,
        fontWeight = FontWeight.Normal,
        color = palette.textSecondary
    ),
    labelMedium = TextStyle(
        fontSize = 12.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.4.sp,
        color = palette.textSecondary
    )
)

@Composable
fun MinimalLauncherTheme(
    themeMode: LauncherThemeMode = LauncherThemeMode.DARK,
    content: @Composable () -> Unit
) {
    val isDark = resolveIsDarkTheme(themeMode)
    val palette = if (isDark) DarkLauncherPalette else LightLauncherPalette
    val colorScheme = if (isDark) {
        darkColorScheme(
            primary = palette.accentWhite,
            onPrimary = palette.pureBlack,
            secondary = Color(0xFFD4D4D8),
            onSecondary = palette.pureBlack,
            background = palette.pureBlack,
            onBackground = palette.textPrimary,
            surface = palette.surfaceDark,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.surfaceElevated,
            onSurfaceVariant = palette.textSecondary,
            outline = palette.hairlineBorder
        )
    } else {
        lightColorScheme(
            primary = palette.accentWhite,
            onPrimary = palette.pureBlack,
            secondary = Color(0xFF3F3F46),
            onSecondary = palette.pureBlack,
            background = palette.pureBlack,
            onBackground = palette.textPrimary,
            surface = palette.surfaceDark,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.surfaceElevated,
            onSurfaceVariant = palette.textSecondary,
            outline = palette.hairlineBorder
        )
    }

    CompositionLocalProvider(
        LocalLauncherPalette provides palette,
        LocalLauncherIsDark provides isDark
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = minimalTypography(palette),
            content = content
        )
    }
}
