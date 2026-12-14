package com.easystudy.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Bg = Color(0xFFF3F7F4)
val BgElevated = Color(0xFFFFFFFF)
val Ink = Color(0xFF1C2B24)
val InkMuted = Color(0xFF5B6B63)
val Primary = Color(0xFF1F7A5C)
val PrimarySoft = Color(0xFFD8F0E6)
val Accent = Color(0xFFE09F3E)
val Danger = Color(0xFFC45C4A)
val Border = Color(0xFFD5E0DA)
val Chinese = Color(0xFF3A6EA5)
val MathColor = Color(0xFF1F7A5C)
val English = Color(0xFFB86B2B)

private val LightColors = lightColorScheme(
    primary = Primary,
    onPrimary = Color.White,
    secondary = Accent,
    background = Bg,
    surface = BgElevated,
    onBackground = Ink,
    onSurface = Ink,
    error = Danger,
    outline = Border,
)

@Composable
fun EasyStudyTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        content = content,
    )
}
