package com.example.proyectojulio.core.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = CivicGreenPrimaryDark,
    onPrimary = CivicGreenOnPrimaryDark,
    primaryContainer = CivicGreenContainerDark,
    onPrimaryContainer = CivicGreenOnContainerDark,
    secondary = CivicTealContainer,
    onSecondary = CivicTealOnContainer,
    tertiary = CivicAmberContainer,
    onTertiary = CivicAmberOnContainer,
    background = CivicSurfaceDark,
    surface = CivicSurfaceDark,
    surfaceVariant = CivicSurfaceContainerDark,
    onBackground = CivicOnSurfaceDark,
    onSurface = CivicOnSurfaceDark
)

private val LightColorScheme = lightColorScheme(
    primary = CivicGreenPrimary,
    onPrimary = CivicGreenOnPrimary,
    primaryContainer = CivicGreenContainer,
    onPrimaryContainer = CivicGreenOnContainer,
    secondary = CivicTealSecondary,
    onSecondary = CivicTealOnSecondary,
    secondaryContainer = CivicTealContainer,
    onSecondaryContainer = CivicTealOnContainer,
    tertiary = CivicAmberTertiary,
    onTertiary = CivicAmberOnTertiary,
    tertiaryContainer = CivicAmberContainer,
    onTertiaryContainer = CivicAmberOnContainer,
    error = CivicError,
    errorContainer = CivicErrorContainer,
    background = CivicSurfaceLight,
    surface = CivicSurfaceLight,
    surfaceVariant = CivicSurfaceContainerLight,
    onBackground = CivicOnSurfaceLight,
    onSurface = CivicOnSurfaceLight
)

@Composable
fun CiudadActivaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = CiudadActivaTypography,
        content = content
    )
}
