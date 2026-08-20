package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = IceBluePrimary,
    onPrimary = Color(0xFF121316),
    primaryContainer = DarkSurfaceVariant,
    onPrimaryContainer = IceBluePrimary,
    secondary = IceBlueSoft,
    onSecondary = Color(0xFF121316),
    secondaryContainer = DarkSurfaceVariant,
    onSecondaryContainer = IceBlueSoft,
    tertiary = IceBlueBadge,
    onTertiary = Color(0xFF121316),
    tertiaryContainer = DarkSurfaceVariant,
    onTertiaryContainer = IceBlueBadge,
    background = DarkBackground,
    onBackground = TextPrimary,
    surface = DarkSurface,
    onSurface = TextPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = TextSecondary,
    surfaceContainer = DarkSurfaceVariant,
    surfaceContainerHigh = DarkBorderGlow,
    outline = DarkBorder,
    outlineVariant = DarkBorderGlow,
    error = ElegantAlert,
    onError = Color(0xFF121316)
)

@Composable
fun PulseBioTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = Typography,
        content = content
    )
}

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    PulseBioTheme(darkTheme = darkTheme, content = content)
}

