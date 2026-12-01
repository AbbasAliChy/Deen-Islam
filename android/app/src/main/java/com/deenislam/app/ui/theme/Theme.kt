package com.deenislam.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Deen Islam palette — deep emerald + gold (Islamic identity)
val EmeraldPrimary = Color(0xFF0B6E4F)
val EmeraldDark = Color(0xFF064E3B)
val EmeraldLight = Color(0xFF10B981)
val GoldAccent = Color(0xFFD4AF37)
val SandBackground = Color(0xFFF7F5EF)
val NightBackground = Color(0xFF0F1F1A)

private val LightColors = lightColorScheme(
    primary = EmeraldPrimary,
    secondary = GoldAccent,
    background = SandBackground,
    surface = Color.White
)

private val DarkColors = darkColorScheme(
    primary = EmeraldLight,
    secondary = GoldAccent,
    background = NightBackground,
    surface = Color(0xFF1A2E28)
)

@Composable
fun DeenIslamTheme(darkTheme: Boolean = false, content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content
    )
}
