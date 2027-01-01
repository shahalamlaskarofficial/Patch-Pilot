package com.patchpilot.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val ObsidianBg = Color(0xFF050507)
val ObsidianSurface = Color(0xFF0D0F14)
val ObsidianSurfaceElevated = Color(0xFF151821)
val ObsidianBorder = Color(0xFF232836)
val ObsidianBorderSubtle = Color(0xFF181C26)
val CrispWhite = Color(0xFFFFFFFF)
val SoftGrey = Color(0xFFA1A7B3)
val MutedGrey = Color(0xFF6B7280)
val AccentGreen = Color(0xFF22C55E)
val AccentAmber = Color(0xFFF59E0B)
val AccentRed = Color(0xFFEF4444)

private val PatchPilotColorScheme = darkColorScheme(
    primary = CrispWhite,
    onPrimary = ObsidianBg,
    secondary = Color(0xFFD1D5DB),
    onSecondary = ObsidianBg,
    background = ObsidianBg,
    onBackground = CrispWhite,
    surface = ObsidianSurface,
    onSurface = CrispWhite,
    surfaceVariant = ObsidianSurfaceElevated,
    onSurfaceVariant = SoftGrey,
    outline = ObsidianBorder,
    error = AccentRed,
    onError = CrispWhite
)

@Composable
fun PatchPilotTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = PatchPilotColorScheme,
        content = content
    )
}
