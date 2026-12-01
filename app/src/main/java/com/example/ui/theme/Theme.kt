package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val ArenaDarkColorScheme = darkColorScheme(
    primary = NeonCyan,
    onPrimary = Color.Black,
    secondary = NeonOrange,
    onSecondary = Color.Black,
    tertiary = NeonEmerald,
    onTertiary = Color.Black,
    background = ArenaObsidian,
    onBackground = TextPrimary,
    surface = ArenaDeepSlate,
    onSurface = TextPrimary,
    surfaceVariant = ArenaCardSurface,
    onSurfaceVariant = TextSecondary,
    outline = ArenaCardBorder,
    error = NeonCrimson,
    onError = Color.White
)

@Composable
fun StickmanDuelTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ArenaDarkColorScheme,
        typography = Typography,
        content = content
    )
}
