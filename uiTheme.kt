package com.tennistracker.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val BgDark = Color(0xFF0B0F14)
val BgPanel = Color(0xFF121821)
val BgPanel2 = Color(0xFF1A222E)
val AccentRed = Color(0xFFF43F5E)
val AccentCoral = Color(0xFFEF4444)
val AccentTeal = Color(0xFF14B8A6)
val AccentTealDark = Color(0xFF0F766E)
val AccentGreen = Color(0xFF22C55E)
val TextPrimary = Color(0xFFF8FAFC)
val TextMuted = Color(0xFF94A3B8)
val GridLine = Color(0xFF334155)

private val DarkColors = darkColorScheme(
    primary = AccentRed,
    onPrimary = Color.White,
    secondary = AccentTeal,
    tertiary = AccentGreen,
    background = BgDark,
    surface = BgPanel,
    surfaceVariant = BgPanel2,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    onSurfaceVariant = TextMuted
)

@Composable
fun TennisTrackerTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = DarkColors, content = content)
}
