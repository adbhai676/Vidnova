package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = ElectricBlue,
    secondary = PurpleNeon,
    tertiary = Cyan,
    background = DeepBlack,
    surface = DarkGray,
    surfaceVariant = SurfaceGray,
    onPrimary = White,
    onSecondary = White,
    onTertiary = DeepBlack,
    onBackground = White,
    onSurface = White,
    onSurfaceVariant = TextGray
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // Force dark
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    MaterialTheme(colorScheme = DarkColorScheme, typography = Typography, content = content)
}
