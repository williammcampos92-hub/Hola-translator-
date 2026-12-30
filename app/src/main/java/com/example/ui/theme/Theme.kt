package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

import com.example.model.HoloThemePreset

private val ElaraDarkColorScheme = darkColorScheme(
    primary = HoloCyan,
    onPrimary = VoidBlack,
    primaryContainer = HoloDeepBlue,
    onPrimaryContainer = HoloCyanBright,
    secondary = HoloAzure,
    onSecondary = TextPrimary,
    secondaryContainer = ChamberNavy,
    onSecondaryContainer = TextPrimary,
    tertiary = EmotionListeningTeal,
    onTertiary = VoidBlack,
    background = VoidBlack,
    onBackground = TextPrimary,
    surface = ChamberNavy,
    onSurface = TextPrimary,
    surfaceVariant = GlassSurfaceElevated,
    onSurfaceVariant = TextSecondary,
    outline = GlassBorder,
    outlineVariant = GlassBorderSubtle,
    error = StatusMissed,
    onError = VoidBlack,
    errorContainer = ErrorSurface,
    onErrorContainer = TextPrimary
)

private val ViceSunsetColorScheme = darkColorScheme(
    primary = ViceMagenta,
    onPrimary = VoidBlack,
    primaryContainer = ViceHorizonPlum,
    onPrimaryContainer = TextPrimary,
    secondary = ViceCoral,
    onSecondary = VoidBlack,
    secondaryContainer = ViceNightSurface,
    onSecondaryContainer = TextPrimary,
    tertiary = ViceAqua,
    onTertiary = VoidBlack,
    background = ViceDeepViolet,
    onBackground = TextPrimary,
    surface = ViceNightSurface,
    onSurface = TextPrimary,
    surfaceVariant = ViceGlassElevated,
    onSurfaceVariant = TextSecondary,
    outline = ViceOutline,
    outlineVariant = ViceOutlineSubtle,
    error = StatusMissed,
    onError = VoidBlack,
    errorContainer = ErrorSurface,
    onErrorContainer = TextPrimary
)

private val ColombiaTricolorColorScheme = darkColorScheme(
    primary = ColombiaGold,
    onPrimary = VoidBlack,
    primaryContainer = ColombiaFlagBlue,
    onPrimaryContainer = TextPrimary,
    secondary = ColombiaBlue,
    onSecondary = TextPrimary,
    secondaryContainer = ColombiaNightSurface,
    onSecondaryContainer = TextPrimary,
    tertiary = ColombiaRed,
    onTertiary = TextPrimary,
    background = ColombiaDeepBlue,
    onBackground = TextPrimary,
    surface = ColombiaNightSurface,
    onSurface = TextPrimary,
    surfaceVariant = ColombiaGlassElevated,
    onSurfaceVariant = TextSecondary,
    outline = ColombiaOutline,
    outlineVariant = ColombiaOutlineSubtle,
    error = StatusMissed,
    onError = VoidBlack,
    errorContainer = ErrorSurface,
    onErrorContainer = TextPrimary
)

val ElaraShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun ElaraTheme(
    themePreset: HoloThemePreset = HoloThemePreset.CYAN,
    content: @Composable () -> Unit
) {
    val scheme = when (themePreset) {
        HoloThemePreset.VICE_SUNSET -> ViceSunsetColorScheme
        HoloThemePreset.COLOMBIA_TRICOLOR -> ColombiaTricolorColorScheme
        else -> ElaraDarkColorScheme.copy(
            primary = themePreset.primaryColor,
            secondary = themePreset.secondaryColor,
            tertiary = themePreset.accentGlowColor
        )
    }
    MaterialTheme(
        colorScheme = scheme,
        typography = ElaraTypography,
        shapes = ElaraShapes,
        content = content
    )
}
