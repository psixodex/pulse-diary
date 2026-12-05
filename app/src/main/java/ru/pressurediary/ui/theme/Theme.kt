package ru.pressurediary.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import ru.pressurediary.domain.model.PressureCategory
import ru.pressurediary.domain.model.ThemeMode
import ru.pressurediary.domain.model.ThemePalette

val LocalIsDarkTheme = staticCompositionLocalOf { false }

private val VioletLightColors = lightColorScheme(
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
    error = ErrorLight,
    onError = OnErrorLight
)

private val VioletDarkColors = darkColorScheme(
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
    error = ErrorDark,
    onError = OnErrorDark
)

private val PinkLightColors = lightColorScheme(
    primary = Color(0xFFE62BBF),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFE1F3),
    onPrimaryContainer = Color(0xFF4A0038),
    secondary = Color(0xFF8B5CF6),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFEDE4FF),
    onSecondaryContainer = Color(0xFF2A1060),
    tertiary = Color(0xFFB07CFF),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFF3E8FF),
    onTertiaryContainer = Color(0xFF2A1060),
    background = Color(0xFFFFF5FB),
    onBackground = Color(0xFF2A0F24),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF2A0F24),
    surfaceVariant = Color(0xFFFBE3F2),
    onSurfaceVariant = Color(0xFF8A6B80),
    outline = Color(0xFFC9A8BE),
    error = Color(0xFFD92D4B),
    onError = Color.White
)

private val PinkDarkColors = darkColorScheme(
    primary = Color(0xFFFF4FD8),
    onPrimary = Color(0xFF3A0030),
    primaryContainer = Color(0xFF5A1A4A),
    onPrimaryContainer = Color(0xFFFFD9F4),
    secondary = Color(0xFFB07CFF),
    onSecondary = Color(0xFF2A1060),
    secondaryContainer = Color(0xFF3A2A5A),
    onSecondaryContainer = Color(0xFFEDE4FF),
    tertiary = Color(0xFFFF8FE6),
    onTertiary = Color(0xFF3A0030),
    tertiaryContainer = Color(0xFF4A1A3E),
    onTertiaryContainer = Color(0xFFFFD9F4),
    background = Color(0xFF0A060B),
    onBackground = Color(0xFFFFEAF8),
    surface = Color(0xFF130B14),
    onSurface = Color(0xFFFFEAF8),
    surfaceVariant = Color(0xFF2A1830),
    onSurfaceVariant = Color(0xFFA58A9E),
    outline = Color(0xFF6B4A62),
    error = Color(0xFFFF6B81),
    onError = Color(0xFF3A0010)
)

private val MinimalLightColors = lightColorScheme(
    primary = Color(0xFF111111), onPrimary = Color.White,
    primaryContainer = Color(0xFFF1F1F1), onPrimaryContainer = Color(0xFF111111),
    secondary = Color(0xFF555555), onSecondary = Color.White,
    secondaryContainer = Color(0xFFEDEDED), onSecondaryContainer = Color(0xFF1A1A1A),
    tertiary = Color(0xFF3A3A3A), onTertiary = Color.White,
    tertiaryContainer = Color(0xFFE4E4E4), onTertiaryContainer = Color(0xFF0A0A0A),
    background = Color(0xFFFAFAFA), onBackground = Color(0xFF0A0A0A),
    surface = Color.White, onSurface = Color(0xFF0A0A0A),
    surfaceVariant = Color(0xFFF1F1F1), onSurfaceVariant = Color(0xFF6B6B6B),
    outline = Color(0xFFE6E6E6), outlineVariant = Color(0xFFDDDDDD),
    surfaceTint = Color(0xFF111111),
    inverseSurface = Color(0xFF2A2A2A), inverseOnSurface = Color(0xFFF5F5F5),
    scrim = Color.Black,
    error = Color(0xFFD92D4B), onError = Color.White
)

private val MinimalDarkColors = darkColorScheme(
    primary = Color.White, onPrimary = Color(0xFF0A0A0A),
    primaryContainer = Color(0xFF2A2A2A), onPrimaryContainer = Color.White,
    secondary = Color(0xFFCFCFCF), onSecondary = Color(0xFF0A0A0A),
    secondaryContainer = Color(0xFF2E2E2E), onSecondaryContainer = Color(0xFFF0F0F0),
    tertiary = Color(0xFFE0E0E0), onTertiary = Color(0xFF0A0A0A),
    tertiaryContainer = Color(0xFF303030), onTertiaryContainer = Color(0xFFF5F5F5),
    background = Color(0xFF0A0A0A), onBackground = Color(0xFFF5F5F5),
    surface = Color(0xFF141414), onSurface = Color(0xFFF5F5F5),
    surfaceVariant = Color(0xFF242424), onSurfaceVariant = Color(0xFFA3A3A3),
    outline = Color(0xFF3A3A3A), outlineVariant = Color(0xFF3A3A3A),
    surfaceTint = Color.White,
    inverseSurface = Color(0xFFF5F5F5), inverseOnSurface = Color(0xFF1A1A1A),
    scrim = Color.Black,
    error = Color(0xFFFF6B81), onError = Color(0xFF3A0010)
)

private val GraphiteLightColors = lightColorScheme(
    primary = Color(0xFF3B5BDB), onPrimary = Color.White,
    primaryContainer = Color(0xFFDBE4FF), onPrimaryContainer = Color(0xFF14224D),
    secondary = Color(0xFF52617A), onSecondary = Color.White,
    secondaryContainer = Color(0xFFDDE3F0), onSecondaryContainer = Color(0xFF1A2233),
    tertiary = Color(0xFF3B5BDB), onTertiary = Color.White,
    tertiaryContainer = Color(0xFFDBE4FF), onTertiaryContainer = Color(0xFF14224D),
    background = Color(0xFFF3F5F9), onBackground = Color(0xFF121826),
    surface = Color.White, onSurface = Color(0xFF121826),
    surfaceVariant = Color(0xFFE5E9F2), onSurfaceVariant = Color(0xFF5C667A),
    outline = Color(0xFFC3CAD8), outlineVariant = Color(0xFFD5DBE6),
    surfaceTint = Color(0xFF3B5BDB),
    inverseSurface = Color(0xFF121826), inverseOnSurface = Color(0xFFF3F5F9),
    scrim = Color.Black,
    error = Color(0xFFD92D4B), onError = Color.White
)

private val GraphiteDarkColors = darkColorScheme(
    primary = Color(0xFF8FA6FF), onPrimary = Color(0xFF0A1230),
    primaryContainer = Color(0xFF23315E), onPrimaryContainer = Color(0xFFDBE4FF),
    secondary = Color(0xFFAFC0E8), onSecondary = Color(0xFF14224D),
    secondaryContainer = Color(0xFF2A3448), onSecondaryContainer = Color(0xFFDBE4FF),
    tertiary = Color(0xFF8FA6FF), onTertiary = Color(0xFF0A1230),
    tertiaryContainer = Color(0xFF23315E), onTertiaryContainer = Color(0xFFDBE4FF),
    background = Color(0xFF0E1117), onBackground = Color(0xFFE8ECF6),
    surface = Color(0xFF161A22), onSurface = Color(0xFFE8ECF6),
    surfaceVariant = Color(0xFF232A36), onSurfaceVariant = Color(0xFF98A2B8),
    outline = Color(0xFF3A4354), outlineVariant = Color(0xFF3A4354),
    surfaceTint = Color(0xFF8FA6FF),
    inverseSurface = Color(0xFFE8ECF6), inverseOnSurface = Color(0xFF161A22),
    scrim = Color.Black,
    error = Color(0xFFFF6B81), onError = Color(0xFF3A0010)
)

private val NeonLightColors = lightColorScheme(
    primary = Color(0xFFE62BBF), onPrimary = Color.White,
    primaryContainer = Color(0xFFFFE1F3), onPrimaryContainer = Color(0xFF4A0038),
    secondary = Color(0xFFB07CFF), onSecondary = Color.White,
    background = Color(0xFFFFF0FA), onBackground = Color(0xFF2A0F24),
    surface = Color.White, onSurface = Color(0xFF2A0F24),
    surfaceVariant = Color(0xFFFBE3F2), onSurfaceVariant = Color(0xFF8A6B80),
    outline = Color(0xFFC9A8BE), error = Color(0xFFD92D4B), onError = Color.White
)

private fun customScheme(accentColor: Color, dark: Boolean): ColorScheme {
    val background = if (dark) Color(0xFF0B0B10) else Color(0xFFF7F7FB)
    val surface = if (dark) Color(0xFF14141B) else Color.White
    val onSurface = if (dark) Color(0xFFF0F0F5) else Color(0xFF16161C)
    val variant = if (dark) Color(0xFF23232D) else Color(0xFFEDEDF3)
    val onVariant = if (dark) Color(0xFFB0B0BF) else Color(0xFF5F5F70)
    val outline = if (dark) Color(0xFF3A3A48) else Color(0xFFC9C9D6)
    val onAccent = if (accentColor.luminance() > 0.55f) Color(0xFF16161C) else Color.White
    val container = accentColor.copy(alpha = 0.20f).compositeOver(surface)

    return if (dark) {
        darkColorScheme(
            primary = accentColor, onPrimary = onAccent,
            primaryContainer = container, onPrimaryContainer = onSurface,
            secondary = accentColor, onSecondary = onAccent,
            background = background, onBackground = onSurface,
            surface = surface, onSurface = onSurface,
            surfaceVariant = variant, onSurfaceVariant = onVariant,
            outline = outline, error = Color(0xFFFF6B81), onError = Color(0xFF3A0010)
        )
    } else {
        lightColorScheme(
            primary = accentColor, onPrimary = onAccent,
            primaryContainer = container, onPrimaryContainer = onSurface,
            secondary = accentColor, onSecondary = onAccent,
            background = background, onBackground = onSurface,
            surface = surface, onSurface = onSurface,
            surfaceVariant = variant, onSurfaceVariant = onVariant,
            outline = outline, error = Color(0xFFD92D4B), onError = Color.White
        )
    }
}

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(12.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun PressureDiaryTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    palette: ThemePalette = ThemePalette.MINIMAL,
    customAccent: Int = 0xFFE62BBF.toInt(),
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val colorScheme = when (palette) {
        ThemePalette.PINK -> if (darkTheme) PinkDarkColors else PinkLightColors
        ThemePalette.MINIMAL -> if (darkTheme) MinimalDarkColors else MinimalLightColors
        ThemePalette.GRAPHITE -> if (darkTheme) GraphiteDarkColors else GraphiteLightColors
        ThemePalette.CUSTOM -> customScheme(Color(customAccent), darkTheme)
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val activity = view.context as? Activity ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(activity.window, view)
            controller.isAppearanceLightStatusBars = !darkTheme
            controller.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    CompositionLocalProvider(LocalIsDarkTheme provides darkTheme) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content
        )
    }
}

fun PressureCategory.color(): Color = when (this) {
    PressureCategory.LOW -> PressureLow
    PressureCategory.NORMAL -> PressureNormal
    PressureCategory.ELEVATED -> PressureElevated
    PressureCategory.HIGH -> PressureHigh
}

fun PressureCategory.containerColor(): Color = when (this) {
    PressureCategory.LOW -> PressureLowContainer
    PressureCategory.NORMAL -> PressureNormalContainer
    PressureCategory.ELEVATED -> PressureElevatedContainer
    PressureCategory.HIGH -> PressureHighContainer
}
