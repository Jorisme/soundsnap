package com.soundsnap.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary = SoundSnapPrimary,
    onPrimary = SoundSnapOnPrimary,
    secondary = SoundSnapSecondary,
    onSecondary = SoundSnapOnSecondary,
    tertiary = SoundSnapTertiary,
    background = SoundSnapBackgroundLight,
    onBackground = SoundSnapOnBackgroundLight,
    surface = SoundSnapSurfaceLight,
    onSurface = SoundSnapOnBackgroundLight,
)

private val DarkColors = darkColorScheme(
    primary = SoundSnapPrimary,
    onPrimary = SoundSnapOnPrimary,
    secondary = SoundSnapSecondary,
    onSecondary = SoundSnapOnSecondary,
    tertiary = SoundSnapTertiary,
    background = SoundSnapBackgroundDark,
    onBackground = SoundSnapOnBackgroundDark,
    surface = SoundSnapSurfaceDark,
    onSurface = SoundSnapOnBackgroundDark,
)

@Composable
fun SoundSnapTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = SoundSnapTypography,
        content = content,
    )
}
