package com.example.livetranslate.ui.screen

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.livetranslate.data.Lang
import com.example.livetranslate.data.TranslatedBlock
import com.example.livetranslate.engine.MlKitTextRecognizer
import com.example.livetranslate.engine.MlKitTranslator
import com.example.livetranslate.ui.theme.*
import com.google.mlkit.vision.common.InputImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * ПЕРЕВОД СКРИНШОТА — переделанная версия:
 * - картинка уменьшается до 2048px (нет падений по памяти);
 * - OCR по строкам находит текст и его координаты;
 * - перевод рисуется ПРЯМО поверх картинки в точных местах
 *   (картинка Fit — отображаемый прямоугольник считается честно);
 * - список карточек внизу остаётся для чтения и копирования.
 */
@Composable
fun ScreenshotScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val translator = remember { MlKitTranslator() }
    val recognizer = remember { MlKitTextRecognizer() }
    val palette = LocalPalette.current

    var bitmap by remember { mutableStateOf<Bitmap?>(null) }
    var results by remember { mutableStateOf<List<TranslatedBlock>>(emptyList()) }
    var isTranslating by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            scope.launch {
                bitmap = withContext(Dispatchers.IO) { decodeDownsampled(context, uri) }
                results = emptyList()
                error = null
            }
        }
    }

    Column(Modifier.fillMaxSize().background(palette.bg).padding(20.dp)) {
        Text("Перевод по фото", style = MaterialTheme.typography.labelSmall, color = palette.accentSoft)
        Text("Перевод скриншота", style = MaterialTheme.typography.headlineMedium, color = Ink)
        Spacer(Modifier.height(6.dp))
        Text(
            "Загрузите скриншот или фото с иностранным текстом — перевод появится прямо на картинке.",
            color = TextMuted, fontSize = 14.sp
        )
        Spacer(Modifier.height(20.dp))

        // Картинка + оверлей перевода в точных координатах
        Box(
            Modifier.fillMaxWidth().weight(1f).clip(RoundedCornerShape(28.dp))
                .background(palette.surface)
                .border(1.dp, palette.border, RoundedCornerShape(28.dp)),
            contentAlignment = Alignment.Center
        ) {
            val bmp = bitmap
            if (bmp != null) {
                Image(
                    bmp.asImageBitmap(), "Выбранное изображение",
                    Modifier.fillMaxSize().clip(RoundedCornerShape(28.dp)),
                    contentScale = ContentScale.Fit
                )
                // Оверлей: считаем, где картинка реально отрисована внутри бокса (Fit)
                val accent = palette.accent
                Canvas(Modifier.fillMaxSize()) {
                    val scale = minOf(size.width / bmp.width, size.height / bmp.height)
                    val dw = bmp.width * scale
                    val dh = bmp.height * scale
                    val ox = (size.width - dw) / 2f
                    val oy = (size.height - dh) / 2f
                    results.forEach { tb ->
                        val r = tb.block.bounds
                        val left = ox + r.left * dw
                        val top = oy + r.top * dh
                        val rectSize = androidx.compose.ui.geometry.Size(r.width * dw, r.height * dh)
                        drawRoundRect(Color(0xF2FFFFFF), Offset(left, top), rectSize, CornerRadius(10f, 10f))
                        drawRoundRect(accent, Offset(left, top), rectSize, CornerRadius(10f, 10f),
                            style = androidx.compose.ui.graphics.drawscope.Stroke(2f))
                        // Текст перевода внутри рамки
                        with(drawContext.canvas.nativeCanvas) {
                            val paint = android.graphics.Paint().apply {
                                color = android.graphics.Color.rgb(20, 16, 31)
                                textSize = (rectSize.height * 0.62f).coerceIn(18f, 64f)
                                isFakeBoldText = true
                                isAntiAlias = true
                            }
                            val maxW = rectSize.width - 12f
                            var text = tb.translation
                            while (text.isNotEmpty() && paint.measureText(text) > maxW) {
                                text = text.dropLast(1)
                            }
                            drawText(text, left + 6f, top + rectSize.height * 0.74f, paint)
                        }
                    }
                }
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Image, null, Modifier.size(52.dp), tint = palette.accentSoft)
                    Spacer(Modifier.height(10.dp))
                    Text("Картинка не выбрана", color = TextMuted)
                }
            }
            if (isTranslating) CircularProgressIndicator(color = palette.accent)
        }

        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(
                onClick = { picker.launch("image/*") },
                modifier = Modifier.weight(1f).height(50.dp),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, palette.accent)
            ) {
                Icon(Icons.Default.PhotoLibrary, null, tint = palette.accentSoft)
                Spacer(Modifier.width(6.dp))
                Text("Выбрать фото", color = Ink)
            }
            Button(
                onClick = {
                    val bmp = bitmap ?: return@Button
                    isTranslating = true
                    scope.launch {
                        try {
                            error = null
                            val blocks = recognizer.recognize(
                                InputImage.fromBitmap(bmp, 0), bmp.width, bmp.height
                            )
                            results = blocks.map {
                                TranslatedBlock(it, translator.translate(it.original, Lang.EN, Lang.RU))
                            }
                            if (results.isEmpty()) error = "Текст на картинке не найден"
                        } catch (e: Exception) {
                            error = "Не удалось перевести. При первой загрузке модели нужен интернет."
                        } finally {
                            isTranslating = false
                        }
                    }
                },
                enabled = bitmap != null && !isTranslating,
                modifier = Modifier.weight(1f).height(50.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = palette.accent)
            ) {
                Icon(Icons.Default.Translate, null)
                Spacer(Modifier.width(6.dp))
                Text("Перевести", fontWeight = FontWeight.Bold)
            }
        }

        if (error != null) {
            Spacer(Modifier.height(10.dp))
            Text(error!!, color = Color(0xFFDC2626), fontSize = 13.sp)
        }

        if (results.isNotEmpty()) {
            Spacer(Modifier.height(14.dp))
            LazyColumn(
                Modifier.heightIn(max = 180.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(results, key = { it.block.id }) { tb ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = palette.surface),
                        border = androidx.compose.foundation.BorderStroke(1.dp, palette.border)
                    ) {
                        Column(Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                            Text(tb.block.original, style = MaterialTheme.typography.labelSmall, color = TextMuted)
                            Text(tb.translation, color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                        }
                    }
                }
            }
        }
    }
}

/** Декодирование с уменьшением: большие скриншоты не съедают всю память. */
private fun decodeDownsampled(context: android.content.Context, uri: Uri): Bitmap? {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    context.contentResolver.openInputStream(uri)?.use {
        BitmapFactory.decodeStream(it, null, bounds)
    }
    var sample = 1
    val maxSide = 2048
    while (bounds.outWidth / sample > maxSide || bounds.outHeight / sample > maxSide) sample *= 2
    val opts = BitmapFactory.Options().apply { inSampleSize = sample }
    return context.contentResolver.openInputStream(uri)?.use {
        BitmapFactory.decodeStream(it, null, opts)
    }
}