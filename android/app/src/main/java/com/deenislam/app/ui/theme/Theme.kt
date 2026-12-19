package com.deenislam.app.ui.theme

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.deenislam.app.R
import com.deenislam.app.data.ThemeMode

// Deen Islam palette — deep emerald, warm gold and soft ivory paper
val EmeraldPrimary = Color(0xFF0B5E4A)
val EmeraldDeep = Color(0xFF073D31)
val EmeraldRich = Color(0xFF0F7C61)
val EmeraldLight = Color(0xFF10B981)
val EmeraldSoft = Color(0xFFDDEFE7)
val GoldAccent = Color(0xFFC9A227)
val GoldLight = Color(0xFFE8CE7A)
val GoldSoft = Color(0xFFFBF1D3)
val SandBackground = Color(0xFFFAF6EC)
val SandSurface = Color(0xFFF3EBD9)
val CardIvory = Color(0xFFFFFDF7)
val InkDark = Color(0xFF1C2B26)
val InkMuted = Color(0xFF5F6F69)
val NightBackground = Color(0xFF071A15)
val NightSurface = Color(0xFF102A22)
val NightCard = Color(0xFF16362C)

val AmiriFamily = FontFamily(
    Font(R.font.amiri_regular, FontWeight.Normal),
    Font(R.font.amiri_bold, FontWeight.Bold),
)

private val DeenTypography = Typography(
    headlineLarge = TextStyle(fontSize = 30.sp, lineHeight = 36.sp, fontWeight = FontWeight.Bold),
    headlineMedium = TextStyle(fontSize = 26.sp, lineHeight = 32.sp, fontWeight = FontWeight.Bold),
    headlineSmall = TextStyle(fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.Bold),
    titleLarge = TextStyle(fontSize = 20.sp, lineHeight = 26.sp, fontWeight = FontWeight.SemiBold),
    titleMedium = TextStyle(fontSize = 17.sp, lineHeight = 24.sp, fontWeight = FontWeight.SemiBold),
    titleSmall = TextStyle(fontSize = 15.sp, lineHeight = 21.sp, fontWeight = FontWeight.SemiBold),
    bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 24.sp),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 21.sp),
    bodySmall = TextStyle(fontSize = 12.sp, lineHeight = 18.sp),
    labelLarge = TextStyle(fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.SemiBold),
    labelMedium = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Medium),
    labelSmall = TextStyle(fontSize = 11.sp, lineHeight = 15.sp, fontWeight = FontWeight.Medium),
)

private val DeenShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

private val LightColors = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = Color.White,
    primaryContainer = EmeraldSoft,
    onPrimaryContainer = EmeraldDeep,
    secondary = GoldAccent,
    onSecondary = Color(0xFF3A2D05),
    secondaryContainer = GoldSoft,
    onSecondaryContainer = Color(0xFF5A4708),
    tertiary = EmeraldRich,
    onTertiary = Color.White,
    background = SandBackground,
    onBackground = InkDark,
    surface = CardIvory,
    onSurface = InkDark,
    surfaceVariant = SandSurface,
    onSurfaceVariant = InkMuted,
    outline = Color(0xFFCDBFA2),
    outlineVariant = Color(0xFFE5DAC2),
    error = Color(0xFFB3261E),
    onError = Color.White,
    errorContainer = Color(0xFFF9DEDC),
    onErrorContainer = Color(0xFF410E0B),
)

private val DarkColors = darkColorScheme(
    primary = EmeraldLight,
    onPrimary = EmeraldDeep,
    primaryContainer = Color(0xFF164B3D),
    onPrimaryContainer = Color(0xFFDFF5EC),
    secondary = GoldLight,
    onSecondary = Color(0xFF3A2D05),
    secondaryContainer = Color(0xFF42360F),
    onSecondaryContainer = GoldSoft,
    background = NightBackground,
    onBackground = Color(0xFFE9F2ED),
    surface = NightCard,
    onSurface = Color(0xFFE9F2ED),
    surfaceVariant = NightSurface,
    onSurfaceVariant = Color(0xFFB4C6BD),
    outline = Color(0xFF6B857A),
    outlineVariant = Color(0xFF2C473D),
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410),
    errorContainer = Color(0xFF8C1D18),
    onErrorContainer = Color(0xFFF9DEDC),
)

private fun Context.findActivity(): Activity? {
    var current: Context = this
    while (current is ContextWrapper) {
        if (current is Activity) return current
        current = current.baseContext
    }
    return null
}

@Composable
fun DeenIslamTheme(themeMode: ThemeMode = ThemeMode.SYSTEM, content: @Composable () -> Unit) {
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = view.context.findActivity()?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !darkTheme
                controller.isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = DeenTypography,
        shapes = DeenShapes,
        content = content,
    )
}
