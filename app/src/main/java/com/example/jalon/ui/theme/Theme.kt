package com.example.jalon.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary = Ink, onPrimary = Paper,
    background = Paper, onBackground = Ink,
    surface = Paper, onSurface = Ink,
    surfaceContainer = PaperShade,
    error = MarginRed,
)

private val DarkColors = darkColorScheme(
    primary = Paper, onPrimary = Ink,
    background = Night, onBackground = Paper,
    surface = Night, onSurface = Paper,
    surfaceContainer = NightShade,
    error = MarginRedSoft,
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