package com.tennistracker.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val TennisGreen = Color(0xFF22C55E)
val TennisGreenDark = Color(0xFF15803D)
val ClayOrange = Color(0xFFF97316)
val SkyBlue = Color(0xFF38BDF8)
val AccentRed = Color(0xFFEF4444)
val DeepBg = Color(0xFF0A0E14)
val CardBg = Color(0xFF141A22)
val CardBg2 = Color(0xFF1F2730)

private val DarkColors = darkColorScheme(
    primary = TennisGreen,
    onPrimary = Color.Black,
    secondary = SkyBlue,
    tertiary = ClayOrange,
    background = DeepBg,
    surface = CardBg,
    surfaceVariant = CardBg2,
    onBackground = Color(0xFFE5E7EB),
    onSurface = Color(0xFFE5E7EB),
    onSurfaceVariant = Color(0xFF9CA3AF)
)

private val LightColors = lightColorScheme(
    primary = TennisGreenDark,
    secondary = SkyBlue,
    tertiary = ClayOrange
)

@Composable
fun TennisTrackerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content
    )
}