package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val CineStreamDarkScheme = darkColorScheme(
    primary = CinemaCrimson,
    onPrimary = CrispWhite,
    primaryContainer = CrimsonContainer,
    onPrimaryContainer = CrispWhite,
    secondary = CastCyan,
    onSecondary = ObsidianBlack,
    secondaryContainer = ElevatedHigh,
    onSecondaryContainer = CrispWhite,
    tertiary = MatchEmerald,
    onTertiary = ObsidianBlack,
    background = ObsidianBlack,
    onBackground = CrispWhite,
    surface = TheaterSurface,
    onSurface = CrispWhite,
    surfaceVariant = ElevatedCard,
    onSurfaceVariant = MutedSlate,
    surfaceContainerLowest = ObsidianBlack,
    surfaceContainerLow = TheaterSurface,
    surfaceContainer = ElevatedCard,
    surfaceContainerHigh = ElevatedHigh,
    surfaceContainerHighest = HairlineOutline,
    outline = HairlineOutline,
    outlineVariant = ElevatedHigh,
    error = LivePulseRed,
    onError = CrispWhite,
)

private val CineStreamShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

@Composable
fun CineStreamTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = CineStreamDarkScheme,
        typography = CineStreamTypography,
        shapes = CineStreamShapes,
        content = content,
    )
}
