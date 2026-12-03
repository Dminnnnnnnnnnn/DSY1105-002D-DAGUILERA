package com.duoc.loginapp.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val GuardianDarkColorScheme = darkColorScheme(
    primary = GuardianPalette.PrimaryCyan,
    onPrimary = Color.White,
    background = GuardianPalette.Background,
    onBackground = GuardianPalette.TextPrimary,
    surface = GuardianPalette.SurfaceCard,
    onSurface = GuardianPalette.TextPrimary,
    surfaceVariant = GuardianPalette.SurfaceElevated,
    onSurfaceVariant = GuardianPalette.TextSecondary,
    outline = GuardianPalette.BorderSubtle,
    error = GuardianPalette.CrimsonAlert
)

@Composable
fun LoginAppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = GuardianDarkColorScheme,
        content = content
    )
}