package com.playerstream.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val scheme = darkColorScheme(
    primary = PsColors.Accent,
    onPrimary = PsColors.Bg,
    background = PsColors.Bg,
    onBackground = PsColors.Text,
    surface = PsColors.Bg,
    onSurface = PsColors.Text,
    surfaceVariant = PsColors.Panel,
    onSurfaceVariant = PsColors.Muted,
    outline = PsColors.Line,
)

@Composable
fun PlayerStreamTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = scheme, typography = PsTypography) {
        Surface(color = PsColors.Bg, contentColor = PsColors.Text, content = content)
    }
}
