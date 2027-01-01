package com.suyash.planner2027.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// Palette
val Navy = Color(0xFF172554)
val Sage = Color(0xFF789581)
val Ivory = Color(0xFFE8E5DC)
val Gold = Color(0xFFC6A56B)
val Charcoal = Color(0xFF333B46)

private val SurfaceLight = Color(0xFFF5F2EA)
private val CardLight = Color(0xFFFFFDF8)

private val BgDark = Color(0xFF0F1626)
private val SurfaceDark = Color(0xFF161F33)
private val CardDark = Color(0xFF1C2740)

private val LightColors = lightColorScheme(
    primary = Navy,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD9E0EF),
    onPrimaryContainer = Navy,
    secondary = Sage,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDCE7DD),
    onSecondaryContainer = Color(0xFF203A2B),
    tertiary = Gold,
    onTertiary = Color(0xFF2B2310),
    background = Ivory,
    onBackground = Charcoal,
    surface = SurfaceLight,
    onSurface = Charcoal,
    surfaceVariant = CardLight,
    onSurfaceVariant = Color(0xFF5A636E),
    outline = Color(0xFFCCC6B6),
    outlineVariant = Color(0xFFDED9C9)
)

private val DarkColors = darkColorScheme(
    primary = Sage,
    onPrimary = Color(0xFF10261B),
    primaryContainer = Color(0xFF2A3D30),
    onPrimaryContainer = Color(0xFFCFE5D3),
    secondary = Gold,
    onSecondary = Color(0xFF2B2310),
    secondaryContainer = Color(0xFF3B3320),
    onSecondaryContainer = Color(0xFFF0E2C4),
    tertiary = Gold,
    onTertiary = Color(0xFF2B2310),
    background = BgDark,
    onBackground = Ivory,
    surface = SurfaceDark,
    onSurface = Ivory,
    surfaceVariant = CardDark,
    onSurfaceVariant = Color(0xFFB4BAC6),
    outline = Color(0xFF3A465E),
    outlineVariant = Color(0xFF2A3350)
)

private val AppType = Typography(
    headlineLarge = Typography().headlineLarge.copy(fontWeight = FontWeight.Bold, letterSpacing = (-0.5).sp),
    headlineMedium = Typography().headlineMedium.copy(fontWeight = FontWeight.Bold, letterSpacing = (-0.4).sp),
    titleLarge = Typography().titleLarge.copy(fontWeight = FontWeight.SemiBold, letterSpacing = (-0.2).sp),
    titleMedium = Typography().titleMedium.copy(fontWeight = FontWeight.SemiBold),
    labelLarge = Typography().labelLarge.copy(fontWeight = FontWeight.SemiBold)
)

@Composable
fun Planner2027Theme(themeMode: Int, content: @Composable () -> Unit) {
    val dark = when (themeMode) {
        1 -> false
        2 -> true
        else -> isSystemInDarkTheme()
    }
    MaterialTheme(
        colorScheme = if (dark) DarkColors else LightColors,
        typography = AppType,
        content = content
    )
}
