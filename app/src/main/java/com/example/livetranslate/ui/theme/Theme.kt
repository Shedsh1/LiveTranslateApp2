package com.example.livetranslate.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// Тёмная тема по умолчанию (фиолетовая ночь). Активный цвет — из LocalPalette.
val Accent       = Color(0xFF8B5CF6)
val AccentSoft   = Color(0xFFA78BFA)
val AccentDeep   = Color(0xFF6D28D9)
val Bg           = Color(0xFF0B0A10)
val Surface      = Color(0xFF16131F)
val SurfaceHigh  = Color(0xFF1F1A2E)
val Ink          = Color(0xFFF4F2FA)   // основной текст — светлый
val TextMuted    = Color(0xFF9B93B3)   // вторичный текст
val CardBorder   = Color(0xFF2D2450)
val Mist         = SurfaceHigh

private fun colors(p: AppPalette) = darkColorScheme(
    primary = p.accent,
    onPrimary = Color.White,
    secondary = p.accentSoft,
    background = p.bg,
    onBackground = Ink,
    surface = p.surface,
    onSurface = Ink,
    surfaceVariant = p.surfaceHigh,
    onSurfaceVariant = TextMuted,
    outline = p.border
)

// Спокойная современная типографика
private val ModernTypography = Typography(
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold,
        fontSize = 27.sp, letterSpacing = (-0.4).sp, lineHeight = 34.sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold,
        fontSize = 20.sp, letterSpacing = (-0.2).sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp, letterSpacing = 0.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Normal,
        fontSize = 16.sp, letterSpacing = 0.sp, lineHeight = 24.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Normal,
        fontSize = 14.sp, letterSpacing = 0.sp, lineHeight = 21.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Medium,
        fontSize = 12.5.sp, letterSpacing = 0.2.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Medium,
        fontSize = 11.5.sp, letterSpacing = 0.4.sp
    )
)

@Composable
fun LiveTranslateTheme(
    palette: AppPalette = Palettes[0],
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalPalette provides palette) {
        MaterialTheme(
            colorScheme = colors(palette),
            typography = ModernTypography,
            content = content
        )
    }
}
