package com.example.livetranslate.ui.theme

import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * СВЕТЛАЯ «воздушная» тема: мягкий цветной фон, белые поверхности,
 * спокойный акцент. accentSoft — более тёмный оттенок для текста и иконок
 * (чтобы читался на белом), accent — яркий для кнопок и рамок.
 */
data class AppPalette(
    val id: String,
    val name: String,
    val emoji: String,
    val accent: Color,
    val accentSoft: Color,
    val accentDeep: Color,
    val bg: Color,
    val surface: Color,
    val surfaceHigh: Color,
    val border: Color
)

val Palettes = listOf(
    AppPalette("mint", "Свежая мята", "🌿",
        Color(0xFF14B8A6), Color(0xFF0F766E), Color(0xFF115E59),
        Color(0xFFF2F7F5), Color(0xFFFFFFFF), Color(0xFFE4F0EC), Color(0xFFD5E6E1)),
    AppPalette("sky", "Небо", "☁️",
        Color(0xFF38BDF8), Color(0xFF0284C7), Color(0xFF075985),
        Color(0xFFF2F7FC), Color(0xFFFFFFFF), Color(0xFFE2EEF9), Color(0xFFCFE2F2)),
    AppPalette("lavender", "Лаванда", "🪻",
        Color(0xFFA78BFA), Color(0xFF7C3AED), Color(0xFF5B21B6),
        Color(0xFFF6F4FC), Color(0xFFFFFFFF), Color(0xFFECE7F9), Color(0xFFDDD3F2)),
    AppPalette("peach", "Персик", "🍑",
        Color(0xFFFB923C), Color(0xFFEA580C), Color(0xFF9A3412),
        Color(0xFFFDF6F0), Color(0xFFFFFFFF), Color(0xFFFBEADD), Color(0xFFF3D9C4)),
    AppPalette("rose", "Роза", "🌸",
        Color(0xFFFB7185), Color(0xFFE11D48), Color(0xFF9F1239),
        Color(0xFFFDF3F5), Color(0xFFFFFFFF), Color(0xFFFBE4E9), Color(0xFFF2CED8)),
    AppPalette("lemon", "Лимон", "🍋",
        Color(0xFFEAB308), Color(0xFFA16207), Color(0xFF713F12),
        Color(0xFFFBF8EC), Color(0xFFFFFFFF), Color(0xFFF5EED3), Color(0xFFEAE0B5))
)

val LocalPalette = compositionLocalOf { Palettes[0] }

fun paletteById(id: String?): AppPalette = Palettes.firstOrNull { it.id == id } ?: Palettes[0]
