package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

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

val ElaraShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun ElaraTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ElaraDarkColorScheme,
        typography = ElaraTypography,
        shapes = ElaraShapes,
        content = content
    )
}
