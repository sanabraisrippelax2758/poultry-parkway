package com.pidtino0.hohxit.core.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val ParkwayColorScheme = lightColorScheme(
    primary = SageGreen,
    onPrimary = SandCream,
    primaryContainer = SageDeep,
    onPrimaryContainer = SandCream,
    secondary = Terracotta,
    onSecondary = SandCream,
    secondaryContainer = PlankMid,
    onSecondaryContainer = InkDark,
    tertiary = ShieldBlue,
    onTertiary = SandCream,
    background = PlankLight,
    onBackground = InkDark,
    surface = PlankLight,
    onSurface = InkDark,
    surfaceVariant = PlankMid,
    onSurfaceVariant = InkMid,
    outline = PlankEdge,
    outlineVariant = InkMuted,
    error = HazardRed,
    onError = SandCream
)

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ParkwayColorScheme,
        typography = AppTypography,
        content = content
    )
}
