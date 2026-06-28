package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = CosmicIndigo,
    onPrimary = CosmicMidnight,
    primaryContainer = CosmicDarkCard,
    onPrimaryContainer = TextMainDark,
    secondary = CosmicTeal,
    onSecondary = CosmicMidnight,
    secondaryContainer = CosmicSlateBorder,
    onSecondaryContainer = TextMainDark,
    tertiary = CosmicCoral,
    background = CosmicMidnight,
    surface = CosmicDarkCard,
    onBackground = TextMainDark,
    onSurface = TextMainDark,
    surfaceVariant = CosmicSlateBorder,
    onSurfaceVariant = TextMutedDark,
    outline = CosmicSlateBorder
)

private val LightColorScheme = lightColorScheme(
    primary = IndigoLight,
    onPrimary = Color.White,
    primaryContainer = SurfaceLight,
    onPrimaryContainer = Color.Black,
    secondary = TealAccentLight,
    onSecondary = Color.White,
    tertiary = WarmCoralLight,
    background = BackgroundLight,
    surface = SurfaceLight,
    onBackground = Color.Black,
    onSurface = Color.Black,
    outline = BentoWhiteCardBorder
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
