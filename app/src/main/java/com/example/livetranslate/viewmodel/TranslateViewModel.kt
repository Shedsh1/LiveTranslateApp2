package com.example.livetranslate.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.livetranslate.data.TranslatedBlock
import com.example.livetranslate.data.UiState
import com.example.livetranslate.engine.MlKitTextRecognizer
import com.example.livetranslate.engine.MlKitTranslator
import com.example.livetranslate.engine.Translator
import com.google.mlkit.vision.common.InputImage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class TranslateViewModel(
    private val recognizer: MlKitTextRecognizer = MlKitTextRecognizer(),
    private val translator: Translator = MlKitTranslator()
) : ViewModel() {

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state

    private var busy = false // защита от параллельных распознаваний

    // Кэш переводов: один и тот же текст не переводится и не «мигает» заново
    private val translationCache = mutableMapOf<String, String>()

    fun onFps(fps: Int) = _state.update { it.copy(fps = fps) }

    /** Кадр от FrameAnalyzer. release() нужно вызвать при любом исходе. */
    fun onFrame(image: InputImage, width: Int, height: Int, release: () -> Unit) {
        val s = _state.value
        if (!s.isRunning || busy) { release(); return }
        busy = true
        viewModelScope.launch {
            try {
                val blocks = recognizer.recognize(image, width, height)
                val translated = blocks.map {
                    val tr = translationCache.getOrPut(it.original) {
                        translator.translate(it.original, s.source, s.target)
                    }
                    TranslatedBlock(it, tr)
                }
                // OCR на миг потерял текст — не стираем предыдущий результат,
                // чтобы перевод не мигал при дрожании камеры
                if (translated.isEmpty() && s.blocks.isNotEmpty()) {
                    return@launch
                }
                _state.update {
                    it.copy(
                        blocks = translated,
                        status = if (translated.isEmpty()) "Наведите камеру на текст"
                                 else "Найдено фраз: ${translated.size}"
                    )
                }
            } catch (e: Exception) {
                // Чаще всего: модель перевода ещё скачивается
                _state.update { it.copy(status = "Загрузка модели перевода…") }
            } finally {
                busy = false
                release()
            }
        }
    }

    fun toggleRun() = _state.update { it.copy(isRunning = !it.isRunning) }
    fun toggleFlash() = _state.update { it.copy(isFlashOn = !it.isFlashOn) }

    fun swapLanguages() {
        translationCache.clear() // переводы старой пары языков больше не нужны
        _state.update {
            it.copy(source = it.target, target = it.source, blocks = emptyList())
        }
    }

    fun select(id: Int?) = _state.update { it.copy(selectedId = id) }
}
