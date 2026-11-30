package ru.moirashody.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Orange = Color(0xFFFF7A1A)
val Black = Color(0xFF111111)
val White = Color(0xFFFFFFFF)
val Turquoise = Color(0xFF1CC8C8)
val Surface = Color(0xFF1E1E1E)
val MutedText = Color(0xFF9A9A9A)

private val AppColors = darkColorScheme(
    primary = Orange,
    onPrimary = Black,
    secondary = Turquoise,
    onSecondary = Black,
    background = Black,
    onBackground = White,
    surface = Surface,
    onSurface = White,
    surfaceVariant = Surface,
    onSurfaceVariant = MutedText
)

@Composable
fun MoiRashodyTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = AppColors, content = content)
}
