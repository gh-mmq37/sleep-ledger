package com.sleepledger.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Indigo,
    onPrimary = Cloud,
    primaryContainer = IndigoContainer,
    onPrimaryContainer = Color(0xFF1B1B4B),
    secondary = Amber,
    onSecondary = Cloud,
    background = Cloud,
    onBackground = Color(0xFF1A1A22),
    surface = Cloud,
    onSurface = Color(0xFF1A1A22),
    surfaceVariant = SurfaceLight,
    onSurfaceVariant = Color(0xFF46464F),
    outline = Color(0xFF777680),
    outlineVariant = Color(0xFFD9D6E3),
)

private val DarkColors = darkColorScheme(
    primary = IndigoLight,
    onPrimary = Color(0xFF1B1B4B),
    primaryContainer = IndigoContainerDark,
    onPrimaryContainer = IndigoContainer,
    secondary = AmberLight,
    onSecondary = Color(0xFF3A2600),
    background = Night,
    onBackground = Color(0xFFE6E1E9),
    surface = Night,
    onSurface = Color(0xFFE6E1E9),
    surfaceVariant = NightSurface,
    onSurfaceVariant = Color(0xFFC7C5D0),
    outline = Color(0xFF918F9A),
    outlineVariant = Color(0xFF3A3946),
)

@Composable
fun SleepLedgerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = AppTypography,
        content = content,
    )
}
