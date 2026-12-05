package com.example.livetranslate.ui.screen

import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.livetranslate.engine.MlKitTextRecognizer
import com.example.livetranslate.engine.MlKitTranslator
import com.example.livetranslate.data.Lang
import com.example.livetranslate.ui.theme.*
import kotlinx.coroutines.launch

/** Раздел 2: ПЕРЕВОД СКРИНШОТА / КАРТИНКИ ИЗ ГАЛЕРЕИ. */
@Composable
fun ScreenshotScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val translator = remember { MlKitTranslator() }
    val recognizer = remember { MlKitTextRecognizer() }

    var bitmap by remember { mutableStateOf<android.graphics.Bitmap?>(null) }
    var results by remember { mutableStateOf<List<Pair<String, String>>>(emptyList()) }
    var isTranslating by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            context.contentResolver.openInputStream(uri)?.use {
                bitmap = BitmapFactory.decodeStream(it)
            }
            results = emptyList()
        }
    }


    Column(Modifier.fillMaxSize().background(LocalPalette.current.bg).padding(20.dp)) {
        Text("Перевод по фото", style = MaterialTheme.typography.labelSmall, color = LocalPalette.current.accentSoft)
        Text("Перевод скриншота", style = MaterialTheme.typography.headlineMedium, color = Ink)
        Spacer(Modifier.height(6.dp))
        Text("Загрузите скриншот или фото с иностранным текстом — перевод появится прямо под картинкой.",
            color = TextMuted, fontSize = 14.sp)
        Spacer(Modifier.height(20.dp))

        Box(
            Modifier.fillMaxWidth().weight(1f).clip(RoundedCornerShape(28.dp))
                .background(LocalPalette.current.surface).border(1.dp, LocalPalette.current.border, RoundedCornerShape(28.dp)),
            contentAlignment = Alignment.Center
        ) {
            val bmp = bitmap
            if (bmp != null) {
                Image(bmp.asImageBitmap(), "Выбранное изображение",
                    Modifier.fillMaxSize().clip(RoundedCornerShape(28.dp)),
                    contentScale = ContentScale.Crop)
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Image, null, Modifier.size(52.dp), tint = LocalPalette.current.accentSoft)
                    Spacer(Modifier.height(10.dp))
                    Text("Картинка не выбрана", color = TextMuted)
                }
            }
            if (isTranslating) CircularProgressIndicator(color = LocalPalette.current.accent)
        }

        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(
                onClick = { picker.launch("image/*") },
                modifier = Modifier.weight(1f).height(50.dp),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, LocalPalette.current.accent)
            ) {
                Icon(Icons.Default.PhotoLibrary, null, tint = LocalPalette.current.accentSoft)
                Spacer(Modifier.width(6.dp))
                Text("Выбрать фото", color = Ink)
            }
            Button(
                onClick = {
                    if (bitmap == null) return@Button
                    isTranslating = true
                    val bmp = bitmap ?: return@Button
                    scope.launch {
                        try {
                            error = null
                            val blocks = recognizer.recognize(
                                com.google.mlkit.vision.common.InputImage.fromBitmap(bmp, 0),
                                bmp.width, bmp.height
                            )
                            results = blocks.map {
                                it.original to translator.translate(it.original, Lang.EN, Lang.RU)
                            }
                            if (results.isEmpty()) error = "Текст на картинке не найден"
                        } catch (e: Exception) {
                            error = "Не удалось перевести. Проверьте интернет при первой загрузке модели."
                        } finally { isTranslating = false }
                    }
                },
                enabled = bitmap != null && !isTranslating,
                modifier = Modifier.weight(1f).height(50.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = LocalPalette.current.accent)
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
            LazyColumn(Modifier.heightIn(max = 180.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(results) { (orig, tr) ->
                    Card(shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = LocalPalette.current.surface),
                        border = androidx.compose.foundation.BorderStroke(1.dp, LocalPalette.current.border)) {
                        Column(Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                            Text(orig, style = MaterialTheme.typography.labelSmall, color = TextMuted)
                            Text(tr, color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                        }
                    }
                }
            }
        }
    }
}
