package com.example.livetranslate.engine

import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.google.mlkit.vision.common.InputImage
import java.util.concurrent.atomic.AtomicLong

/**
 * ОПТИМИЗИРОВАННЫЙ анализатор кадров для ML Kit OCR:
 * 1) KEEP_ONLY_LATEST — камера не копит очередь, нет лагов;
 * 2) Троттлинг — OCR не чаще раза в [intervalMs];
 * 3) Хэш яркости — статичный кадр не обрабатывается повторно;
 * 4) Кадр закрывается СТРОГО после завершения OCR (через release),
 *    иначе ML Kit получит уже освобождённый буфер.
 *
 * @param onImage кадр для распознавания + размеры после поворота + release()
 */
class FrameAnalyzer(
    private val intervalMs: Long = 450L,
    private val onFps: (Int) -> Unit,
    private val onImage: (image: InputImage, width: Int, height: Int, release: () -> Unit) -> Unit
) : ImageAnalysis.Analyzer {

    private val lastRun = AtomicLong(0)
    private var lastHash = 0
    private var frames = 0
    private var fpsWindowStart = System.currentTimeMillis()
    @Volatile var enabled = true

    override fun analyze(image: ImageProxy) {
        val now = System.currentTimeMillis()

        // FPS считаем по всем кадрам, даже пропущенным
        frames++
        if (now - fpsWindowStart >= 1000) { onFps(frames); frames = 0; fpsWindowStart = now }

        if (!enabled || now - lastRun.get() < intervalMs) { image.close(); return }

        val hash = lumaHash(image)
        if (kotlin.math.abs(hash - lastHash) < 2) { image.close(); return }
        lastHash = hash; lastRun.set(now)

        val mediaImage = image.image
        if (mediaImage == null) { image.close(); return }

        val rotation = image.imageInfo.rotationDegrees
        val input = InputImage.fromMediaImage(mediaImage, rotation)
        // Размеры кадра после поворота — для относительных координат рамок
        val swapped = rotation % 180 != 0
        val w = if (swapped) image.height else image.width
        val h = if (swapped) image.width else image.height

        // НЕ закрываем image здесь: ViewModel вызовет release() после OCR
        onImage(input, w, h) { image.close() }
    }

    private fun lumaHash(image: ImageProxy): Int {
        val buffer = image.planes[0].buffer
        val step = maxOf(1, buffer.capacity() / 256)
        var hash = 0; var i = 0
        while (i < buffer.capacity()) { hash = 31 * hash + buffer.get(i).toInt(); i += step }
        return hash
    }
}
