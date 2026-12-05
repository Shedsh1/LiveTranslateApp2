package com.example.livetranslate.data

import androidx.compose.ui.geometry.Rect

/** Один распознанный блок текста с координатами в кадре (0f..1f — относительные). */
data class TextBlock(
    val id: Int,
    val original: String,
    val bounds: Rect,          // относительные координаты — не зависят от разрешения
    val confidence: Float = 1f
)

data class TranslatedBlock(
    val block: TextBlock,
    val translation: String
)

enum class Lang(val code: String, val label: String, val flag: String) {
    EN("en", "English", "🇬🇧"),
    RU("ru", "Русский", "🇷🇺")
}

data class UiState(
    val source: Lang = Lang.EN,
    val target: Lang = Lang.RU,
    val isRunning: Boolean = true,
    val isFlashOn: Boolean = false,
    val blocks: List<TranslatedBlock> = emptyList(),
    val fps: Int = 0,
    val status: String = "Наведите камеру на текст",
    val selectedId: Int? = null
)
