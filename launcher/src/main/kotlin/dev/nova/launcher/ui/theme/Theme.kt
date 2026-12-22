package dev.nova.launcher.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object NovaColors {
    val Bg = Color(0xFF0B0F14)
    val Surface = Color(0xFF131A22)
    val SurfaceHi = Color(0xFF1B2530)
    val Accent = Color(0xFF4FC3F7)
    val Accent2 = Color(0xFF7C4DFF)
    val Text = Color(0xFFE6EDF3)
    val TextDim = Color(0xFF8B98A5)
    val Error = Color(0xFFFF6B6B)
    val Warn = Color(0xFFFFC857)
    val Game = Color(0xFF9BE08F)
}

private val Scheme = darkColorScheme(
    primary = NovaColors.Accent,
    onPrimary = Color(0xFF00212E),
    secondary = NovaColors.Accent2,
    background = NovaColors.Bg,
    surface = NovaColors.Surface,
    surfaceVariant = NovaColors.SurfaceHi,
    onSurface = NovaColors.Text,
    onBackground = NovaColors.Text,
    onSurfaceVariant = NovaColors.TextDim,
    error = NovaColors.Error,
)

@Composable
fun NovaTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Scheme, typography = Typography(), content = content)
}
