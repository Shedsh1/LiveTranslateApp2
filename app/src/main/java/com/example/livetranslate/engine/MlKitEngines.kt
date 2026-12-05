package com.example.livetranslate.engine

import android.graphics.Rect as AndroidRect
import androidx.compose.ui.geometry.Rect
import com.example.livetranslate.data.Lang
import com.example.livetranslate.data.TextBlock
import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.nl.translate.TranslateLanguage
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.TranslatorOptions
import com.google.mlkit.nl.translate.Translator as MlKitTranslatorClient
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * НАСТОЯЩИЙ OCR — ML Kit Text Recognition (на устройстве, бесплатно, офлайн).
 * Распознаём ПО СТРОКАМ: рамки точнее, перевод не «прыгает» между блоками.
 */
class MlKitTextRecognizer {
    private val client = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

    /**
     * @param displayWidth/displayHeight размеры кадра ПОСЛЕ поворота
     * (для перевода пиксельных рамок ML Kit в относительные 0..1).
     */
    suspend fun recognize(image: InputImage, displayWidth: Int, displayHeight: Int): List<TextBlock> =
        suspendCancellableCoroutine { cont ->
            client.process(image)
                .addOnSuccessListener { result ->
                    val w = displayWidth.coerceAtLeast(1).toFloat()
                    val h = displayHeight.coerceAtLeast(1).toFloat()
                    val blocks = result.textBlocks
                        .flatMap { it.lines }
                        .mapIndexedNotNull { i, line ->
                            val box: AndroidRect = line.boundingBox
                                ?: return@mapIndexedNotNull null
                            TextBlock(
                                id = i,
                                original = line.text.trim(),
                                bounds = Rect(
                                    box.left / w, box.top / h,
                                    box.right / w, box.bottom / h
                                ),
                                confidence = 1f
                            )
                        }
                        .filter { it.original.length >= 2 }
                    if (cont.isActive) cont.resume(blocks)
                }
                .addOnFailureListener { e ->
                    if (cont.isActive) cont.resumeWithException(e)
                }
        }
}

/**
 * НАСТОЯЩИЙ ПЕРЕВОД — ML Kit Translate (на устройстве, офлайн).
 * Модель EN<->RU (~30 МБ) скачивается один раз при первом переводе.
 * Переводы кэшируются в LruCache, клиенты — по паре языков.
 */
class MlKitTranslator : Translator {
    private val clients = mutableMapOf<String, MlKitTranslatorClient>()
    private val readyPairs = mutableSetOf<String>()
    private val cache = android.util.LruCache<String, String>(200)

    private fun mlLang(lang: Lang): String = when (lang) {
        Lang.EN -> TranslateLanguage.ENGLISH
        Lang.RU -> TranslateLanguage.RUSSIAN
    }

    private fun clientFor(from: Lang, to: Lang): MlKitTranslatorClient {
        val key = "${from.code}-${to.code}"
        return clients.getOrPut(key) {
            Translation.getClient(
                TranslatorOptions.Builder()
                    .setSourceLanguage(mlLang(from))
                    .setTargetLanguage(mlLang(to))
                    .build()
            )
        }
    }

    /** Скачивает языковую модель, если её ещё нет (один раз на пару языков). */
    private suspend fun ensureModel(from: Lang, to: Lang) {
        val key = "${from.code}-${to.code}"
        if (key in readyPairs) return
        val client = clientFor(from, to)
        suspendCancellableCoroutine<Unit> { cont ->
            client.downloadModelIfNeeded(DownloadConditions.Builder().build())
                .addOnSuccessListener { if (cont.isActive) cont.resume(Unit) }
                .addOnFailureListener { e -> if (cont.isActive) cont.resumeWithException(e) }
        }
        readyPairs += key
    }

    override suspend fun translate(text: String, from: Lang, to: Lang): String {
        if (text.isBlank() || from == to) return text
        val key = "${from.code}-${to.code}:$text"
        cache.get(key)?.let { return it }
        ensureModel(from, to)
        val client = clientFor(from, to)
        val result = suspendCancellableCoroutine<String> { cont ->
            client.translate(text)
                .addOnSuccessListener { if (cont.isActive) cont.resume(it) }
                .addOnFailureListener { e -> if (cont.isActive) cont.resumeWithException(e) }
        }
        cache.put(key, result)
        return result
    }
}
