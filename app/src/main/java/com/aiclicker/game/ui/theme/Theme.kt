package com.aiclicker.game.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val TerminalBg = Color(0xFF090D12)
val TerminalSurface = Color(0xFF111822)
val TerminalBorder = Color(0xFF1F2D3D)
val NeonGreen = Color(0xFF00E676)
val NeonCyan = Color(0xFF00E5FF)
val TextPrimary = Color(0xFFE6EDF3)
val TextSecondary = Color(0xFF8B949E)

private val AiClickerColorScheme = darkColorScheme(
    primary = NeonGreen,
    onPrimary = TerminalBg,
    secondary = NeonCyan,
    onSecondary = TerminalBg,
    background = TerminalBg,
    onBackground = TextPrimary,
    surface = TerminalSurface,
    onSurface = TextPrimary,
    surfaceVariant = Color(0xFF16202C),
    onSurfaceVariant = TextSecondary,
    outline = TerminalBorder
)

@Composable
fun AiClickerTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AiClickerColorScheme,
        content = content
    )
}
