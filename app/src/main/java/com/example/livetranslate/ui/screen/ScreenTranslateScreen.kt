package com.example.livetranslate.ui.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.livetranslate.ui.theme.*
import kotlinx.coroutines.delay

/**
 * Раздел 1: АВТОПЕРЕВОД ЭКРАНА В РЕАЛЬНОМ ВРЕМЕНИ.
 * Демо-режим: имитирует захват экрана другого приложения и перевод поверх него.
 * Настоящий захват: MediaProjection API + Foreground Service + SYSTEM_ALERT_WINDOW
 * (оверлей поверх других приложений) — точки подключения помечены TODO ниже.
 */
@Composable
fun ScreenTranslateScreen() {
    var isRunning by remember { mutableStateOf(false) }
    var bubbleEnabled by remember { mutableStateOf(true) }
    var tick by remember { mutableIntStateOf(0) }

    // Имитация «живого» экрана: фразы обновляются каждые 2 секунды
    LaunchedEffect(isRunning) {
        while (isRunning) { delay(2000); tick++ }
    }

    val phrases = listOf(
        "Settings" to "Настройки",
        "Notifications" to "Уведомления",
        "Privacy & Security" to "Конфиденциальность",
        "Display brightness" to "Яркость экрана",
        "Download update" to "Скачать обновление"
    )
    val visibleCount = if (isRunning) 3 + (tick % 3) else 0

    Column(Modifier.fillMaxSize().background(LocalPalette.current.bg).padding(20.dp)) {
        Text("Перевод экрана", style = MaterialTheme.typography.labelSmall, color = LocalPalette.current.accentSoft)
        Text("Экран в реальном времени", style = MaterialTheme.typography.headlineMedium, color = Ink)
        Spacer(Modifier.height(6.dp))
        Text(
            "Переводит текст прямо поверх любого приложения — браузера, мессенджера или игры. Просто включите режим и читайте на русском.",
            color = TextMuted, fontSize = 14.sp, lineHeight = 20.sp
        )
        Spacer(Modifier.height(20.dp))

        // «Экран телефона» с оверлеем перевода
        Box(
            Modifier.fillMaxWidth().weight(1f).clip(RoundedCornerShape(28.dp))
                .background(LocalPalette.current.surface).border(1.dp, LocalPalette.current.border, RoundedCornerShape(28.dp))
                .padding(18.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Apps, null, tint = LocalPalette.current.accentSoft)
                    Spacer(Modifier.width(8.dp))
                    Text(if (isRunning) "Другое приложение · LIVE" else "Другое приложение",
                        color = Ink, fontWeight = FontWeight.SemiBold)
                    if (isRunning) {
                        Spacer(Modifier.width(8.dp))
                        Box(Modifier.size(8.dp).clip(RoundedCornerShape(50)).background(Color(0xFFEF4444)))
                    }
                }
                phrases.forEachIndexed { i, (en, ru) ->
                    Column {
                        Text(en, style = MaterialTheme.typography.labelSmall, color = TextMuted)
                        AnimatedVisibility(isRunning && i < visibleCount) {
                            Text(ru, color = LocalPalette.current.accentSoft, fontWeight = FontWeight.SemiBold, fontSize = 17.sp)
                        }
                        if (!(isRunning && i < visibleCount)) {
                            Text(en, color = Ink, fontSize = 17.sp)
                        }
                    }
                }
                if (!isRunning) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.PlayArrow, null, tint = LocalPalette.current.accentSoft, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Нажмите «Включить перевод экрана» ниже", color = TextMuted, fontSize = 13.sp)
                    }
                }
            }
            // Плавающий пузырь-переводчик
            if (isRunning && bubbleEnabled) {
                Box(
                    Modifier.align(Alignment.BottomEnd).size(56.dp)
                        .clip(RoundedCornerShape(50)).background(LocalPalette.current.accent)
                        .border(2.dp, LocalPalette.current.accentSoft, RoundedCornerShape(50)),
                    contentAlignment = Alignment.Center
                ) { Icon(Icons.Default.Translate, null, tint = Color.White) }
            }
        }

        Spacer(Modifier.height(16.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Плавающий пузырь", color = Ink, fontWeight = FontWeight.Medium)
                Text("Кнопка перевода поверх приложений", color = TextMuted, fontSize = 12.sp)
            }
            Switch(checked = bubbleEnabled, onCheckedChange = { bubbleEnabled = it },
                colors = SwitchDefaults.colors(checkedTrackColor = LocalPalette.current.accent))
        }
        Spacer(Modifier.height(12.dp))

        Button(
            onClick = {
                // TODO (настоящий режим): запросить MediaProjection через
                // MediaProjectionManager.createScreenCaptureIntent(), запустить
                // Foreground Service захвата и WindowManager-оверлей с переводами.
                isRunning = !isRunning
            },
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = if (isRunning) LocalPalette.current.accentDeep else LocalPalette.current.accent)
        ) {
            Icon(if (isRunning) Icons.Default.Stop else Icons.Default.PlayArrow, null)
            Spacer(Modifier.width(8.dp))
            Text(if (isRunning) "Остановить перевод" else "Включить перевод экрана",
                fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(8.dp))
        Text(
            "Распознавание и перевод здесь уже настоящие (ML Kit). Остался захват чужого экрана — подключается через MediaProjection API (TODO в коде).",
            color = TextMuted, fontSize = 11.sp, lineHeight = 15.sp
        )
    }
}
