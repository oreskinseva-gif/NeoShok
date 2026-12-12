package dev.neodeck.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Orange = Color(0xFFFFA000)

private val DarkScheme = darkColorScheme(
    primary = Orange,
    onPrimary = Color(0xFF1A1200),
    primaryContainer = Color(0xFF3A2A00),
    onPrimaryContainer = Color(0xFFFFD98A),
    secondary = Color(0xFF35D0BA),
    onSecondary = Color(0xFF00201B),
    background = Color(0xFF0B0B0D),
    onBackground = Color(0xFFEDEDED),
    surface = Color(0xFF141417),
    onSurface = Color(0xFFEDEDED),
    surfaceVariant = Color(0xFF232327),
    onSurfaceVariant = Color(0xFFB9B9C0),
    outline = Color(0xFF3A3A40),
    error = Color(0xFFFF6B6B),
)

private val LightScheme = lightColorScheme(
    primary = Color(0xFFB26A00),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFE0A8),
    onPrimaryContainer = Color(0xFF3A2600),
    secondary = Color(0xFF00796B),
    onSecondary = Color.White,
    background = Color(0xFFF7F5F0),
    onBackground = Color(0xFF1A1A1C),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF1A1A1C),
    surfaceVariant = Color(0xFFEDEAE3),
    onSurfaceVariant = Color(0xFF4A4A50),
    outline = Color(0xFFC9C5BC),
    error = Color(0xFFBA1A1A),
)

@Composable
fun NeoDeckTheme(mode: Int, content: @Composable () -> Unit) {
    val dark = when (mode) {
        1 -> true
        2 -> false
        else -> isSystemInDarkTheme()
    }
    MaterialTheme(
        colorScheme = if (dark) DarkScheme else LightScheme,
        content = content,
    )
}
