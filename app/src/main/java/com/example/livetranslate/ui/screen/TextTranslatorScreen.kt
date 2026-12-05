package com.example.livetranslate.ui.screen

import android.widget.Toast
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.livetranslate.data.Lang
import com.example.livetranslate.engine.MlKitTranslator
import com.example.livetranslate.ui.theme.*
import kotlinx.coroutines.launch

/** Раздел 3: ОБЫЧНЫЙ ТЕКСТОВЫЙ ПЕРЕВОДЧИК. */
@Composable
fun TextTranslatorScreen() {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    val translator = remember { MlKitTranslator() }

    var input by remember { mutableStateOf("") }
    var output by remember { mutableStateOf("") }
    var from by remember { mutableStateOf(Lang.EN) }
    var to by remember { mutableStateOf(Lang.RU) }
    var history by remember { mutableStateOf<List<Pair<String, String>>>(emptyList()) }
    var busy by remember { mutableStateOf(false) }

    fun doTranslate() {
        val text = input.trim()
        if (text.isEmpty() || busy) return
        busy = true
        scope.launch {
            try {
                val result = translator.translate(text, from, to)
                output = result
                history = (listOf(text to result) + history).take(20)
            } catch (e: Exception) {
                Toast.makeText(context, "Модель перевода загружается, попробуйте ещё раз через минуту", Toast.LENGTH_LONG).show()
            } finally { busy = false }
        }
    }

    Column(Modifier.fillMaxSize().background(LocalPalette.current.bg).padding(20.dp)) {
        Text("Текстовый перевод", style = MaterialTheme.typography.labelSmall, color = LocalPalette.current.accentSoft)
        Text("Переводчик текста", style = MaterialTheme.typography.headlineMedium, color = Ink)
        Spacer(Modifier.height(18.dp))

        // Пара языков
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()) {
            LangChip(from.flag, from.label, Modifier.weight(1f))
            IconButton(onClick = { val t = from; from = to; to = t; input = output; output = "" }) {
                Icon(Icons.Default.SwapHoriz, "Поменять", tint = LocalPalette.current.accentSoft)
            }
            LangChip(to.flag, to.label, Modifier.weight(1f))
        }
        Spacer(Modifier.height(14.dp))

        // Ввод
        OutlinedTextField(
            value = input, onValueChange = { if (it.length <= 500) input = it },
            modifier = Modifier.fillMaxWidth().height(130.dp),
            placeholder = { Text("Введите текст…", color = TextMuted) },
            shape = RoundedCornerShape(20.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = LocalPalette.current.accent, unfocusedBorderColor = LocalPalette.current.border,
                focusedContainerColor = LocalPalette.current.surface, unfocusedContainerColor = LocalPalette.current.surface,
                focusedTextColor = Ink, unfocusedTextColor = Ink
            )
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically) {
            Text("${input.length} / 500", color = TextMuted, fontSize = 12.sp)
            TextButton(onClick = { input = ""; output = "" }) { Text("Очистить", color = LocalPalette.current.accentSoft) }
        }

        Button(
            onClick = ::doTranslate, enabled = input.isNotBlank() && !busy,
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = LocalPalette.current.accent)
        ) {
            if (busy) CircularProgressIndicator(Modifier.size(20.dp), color = androidx.compose.ui.graphics.Color.White)
            else Icon(Icons.Default.Translate, null)
            Spacer(Modifier.width(8.dp))
            Text("Перевести", fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(14.dp))

        // Результат
        if (output.isNotEmpty()) {
            Card(shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = LocalPalette.current.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, LocalPalette.current.accent),
                modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Перевод", style = MaterialTheme.typography.labelSmall, color = LocalPalette.current.accentSoft,
                            modifier = Modifier.weight(1f))
                        IconButton(onClick = {
                            clipboard.setText(AnnotatedString(output))
                            Toast.makeText(context, "Скопировано", Toast.LENGTH_SHORT).show()
                        }, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Default.ContentCopy, null, tint = LocalPalette.current.accentSoft, modifier = Modifier.size(18.dp))
                        }
                    }
                    Text(output, color = Ink, fontSize = 19.sp, fontWeight = FontWeight.SemiBold, lineHeight = 26.sp)
                }
            }
        }

        // История
        if (history.isNotEmpty()) {
            Spacer(Modifier.height(18.dp))
            Text("История", style = MaterialTheme.typography.labelSmall, color = TextMuted)
            Spacer(Modifier.height(8.dp))
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(history) { (orig, tr) ->
                    Card(shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = LocalPalette.current.surface),
                        border = androidx.compose.foundation.BorderStroke(1.dp, LocalPalette.current.border),
                        modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(horizontal = 14.dp, vertical = 9.dp)) {
                            Text(orig, color = TextMuted, fontSize = 13.sp, maxLines = 1)
                            Text(tr, color = Ink, fontWeight = FontWeight.Medium, maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LangChip(flag: String, label: String, modifier: Modifier = Modifier) {
    Box(modifier.height(44.dp).clip(RoundedCornerShape(14.dp)).background(LocalPalette.current.surface)
        .border(1.dp, LocalPalette.current.border, RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
            Box(Modifier.width(26.dp), contentAlignment = Alignment.Center) {
                Text(flag, fontSize = 15.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            }
            Spacer(Modifier.width(6.dp))
            Text(label, style = MaterialTheme.typography.labelMedium, color = Ink, fontSize = 13.sp)
        }
    }
}
