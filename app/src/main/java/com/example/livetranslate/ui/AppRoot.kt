package com.example.livetranslate.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.livetranslate.ui.screen.*
import com.example.livetranslate.ui.theme.*

enum class Tab(val label: String, val icon: ImageVector) {
    CAMERA("Камера", Icons.Default.PhotoCamera),
    SCREEN("Экран", Icons.Default.ScreenShare),
    PHOTO("Скриншот", Icons.Default.Image),
    TEXT("Переводчик", Icons.Default.Translate)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppRoot(
    startTab: Tab = Tab.CAMERA,
    palette: AppPalette = Palettes[0],
    onPaletteChange: (AppPalette) -> Unit = {}
) {
    var tab by remember(startTab) { mutableStateOf(startTab) }
    var showSettings by remember { mutableStateOf(false) }
    val currentPalette = LocalPalette.current

    Scaffold(
        containerColor = currentPalette.bg,
        // ── Верхняя панель: настройки — в ВЕРХНЕМ ЛЕВОМ углу ──
        topBar = {
            Row(
                Modifier.fillMaxWidth().background(currentPalette.bg)
                    .statusBarsPadding().padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (showSettings) {
                    // В самих настройках слева — стрелка «Назад»
                    IconButton(onClick = { showSettings = false }) {
                        Icon(Icons.Default.ArrowBack, "Назад", tint = currentPalette.accentSoft)
                    }
                    Text("Настройки", color = Ink, fontWeight = FontWeight.Bold)
                } else {
                    IconButton(onClick = { showSettings = true }) {
                        Icon(Icons.Default.Settings, "Настройки", tint = currentPalette.accentSoft)
                    }
                    Text("Live Translate", color = Ink, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.weight(1f))
                // Индикатор текущей темы справа
                Text(palette.emoji, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.width(12.dp))
            }
        },
        bottomBar = {
            NavigationBar(containerColor = currentPalette.surface, contentColor = Ink) {
                Tab.entries.forEach { t ->
                    NavigationBarItem(
                        selected = tab == t && !showSettings,
                        onClick = { tab = t; showSettings = false },
                        icon = { Icon(t.icon, t.label) },
                        label = { Text(t.label, style = MaterialTheme.typography.labelSmall) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = currentPalette.accentSoft,
                            selectedTextColor = currentPalette.accentSoft,
                            indicatorColor = currentPalette.surfaceHigh,
                            unselectedIconColor = TextMuted,
                            unselectedTextColor = TextMuted
                        )
                    )
                }
            }
        }
    ) { padding ->
        Box(Modifier.padding(padding)) {
            if (showSettings) {
                SettingsScreen(palette, onPaletteChange)
            } else {
                when (tab) {
                    Tab.CAMERA -> TranslateScreen()
                    Tab.SCREEN -> ScreenTranslateScreen()
                    Tab.PHOTO -> ScreenshotScreen()
                    Tab.TEXT -> TextTranslatorScreen()
                }
            }
        }
    }
}
