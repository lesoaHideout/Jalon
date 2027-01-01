package com.example.jalon.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Blue, onPrimary = Color.White,
    background = Mist, onBackground = Graphite,
    surface = Color.White, onSurface = Graphite,
    onSurfaceVariant = Color(0xFF636366),
    error = Color(0xFFD70015),
)

private val DarkColors = darkColorScheme(
    primary = BlueNight, onPrimary = Obsidian,
    background = Obsidian, onBackground = Mist,
    surface = Graphite, onSurface = Mist,
    onSurfaceVariant = Color(0xFFAEAEB2),
    error = Color(0xFFFF6961),
)

@Composable
fun JalonTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = Typography,
        content = content,
    )
}