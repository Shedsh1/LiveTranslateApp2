package com.example.livetranslate.engine

import com.example.livetranslate.data.Lang
import kotlinx.coroutines.delay

/**
 * Интерфейс переводчика. Основная реализация — ML Kit (MlKitEngines.kt),
 * DemoTranslator оставлен как запасной вариант для тестов без модели.
 */
interface Translator {
    suspend fun translate(text: String, from: Lang, to: Lang): String
}

/** Демо-переводчик (запасной, для тестов): словарь + кэш. Позже — ML Kit Translate / Google API. */
class DemoTranslator : Translator {
    private val dict = mapOf(
        "welcome to London" to "Добро пожаловать в Лондон",
        "open 24 hours" to "Открыто 24 часа",
        "mind the gap" to "Осторожно, зазор между поездом и платформой",
        "exit →" to "Выход →",
        "exit" to "Выход",
        "hello" to "Привет",
        "thank you" to "Спасибо",
        "danger" to "Опасно",
        "no smoking" to "Не курить",
        "push" to "От себя",
        "pull" to "К себе"
    )
    // Оптимизация: LruCache — один и тот же текст не переводится дважды
    private val cache = android.util.LruCache<String, String>(200)

    override suspend fun translate(text: String, from: Lang, to: Lang): String {
        val key = "${from.code}-${to.code}:$text"
        cache.get(key)?.let { return it }
        delay(60)
        val result = if (from == Lang.RU && to == Lang.EN) {
            dict.entries.firstOrNull { it.value.equals(text, true) }?.key ?: "[EN] $text"
        } else {
            dict[text.lowercase()] ?: text.split(" ").joinToString(" ") { w ->
                dict[w.lowercase()] ?: w
            }
        }
        cache.put(key, result)
        return result
    }
}
