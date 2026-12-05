package com.example.livetranslate.ui.theme

import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color

data class AppPalette(
    val id: String, val name: String, val emoji: String,
    val accent: Color, val accentSoft: Color, val accentDeep: Color,
    val bg: Color, val surface: Color, val surfaceHigh: Color, val border: Color
)

val Palettes = listOf(
    AppPalette("violet", "Фиолетовая ночь", "💜",
        Color(0xFF8B5CF6), Color(0xFFA78BFA), Color(0xFF6D28D9),
        Color(0xFF0B0A10), Color(0xFF16131F), Color(0xFF1F1A2E), Color(0xFF2D2450)),
    AppPalette("ocean", "Глубокий океан", "💙",
        Color(0xFF3B82F6), Color(0xFF60A5FA), Color(0xFF1D4ED8),
        Color(0xFF070A12), Color(0xFF101827), Color(0xFF182238), Color(0xFF24365E)),
    AppPalette("emerald", "Изумрудная ночь", "💚",
        Color(0xFF10B981), Color(0xFF34D399), Color(0xFF047857),
        Color(0xFF060D0A), Color(0xFF0E1B14), Color(0xFF152820), Color(0xFF214636)),
    AppPalette("rose", "Неоновая роза", "🩷",
        Color(0xFFEC4899), Color(0xFFF472B6), Color(0xFFBE185D),
        Color(0xFF0E070C), Color(0xFF1D1019), Color(0xFF2A1725), Color(0xFF47213B)),
    AppPalette("sunset", "Закат", "🧡",
        Color(0xFFF97316), Color(0xFFFB923C), Color(0xFFC2410C),
        Color(0xFF0D0805), Color(0xFF1E140D), Color(0xFF2C1E13), Color(0xFF4B2F1C)),
    AppPalette("ice", "Ледяная ночь", "🩵",
        Color(0xFF06B6D4), Color(0xFF22D3EE), Color(0xFF0E7490),
        Color(0xFF050B0D), Color(0xFF0C1A1E), Color(0xFF13272D), Color(0xFF1D414A))
)

val LocalPalette = compositionLocalOf { Palettes[0] }
fun paletteById(id: String?): AppPalette = Palettes.firstOrNull { it.id == id } ?: Palettes[0]
