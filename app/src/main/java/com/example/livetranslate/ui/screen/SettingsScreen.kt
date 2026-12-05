package com.example.livetranslate.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.livetranslate.ui.theme.*

/** Раздел «Настройки»: выбор цвета оформления. Выбор сохраняется в SharedPreferences. */
@Composable
fun SettingsScreen(
    current: AppPalette,
    onPaletteChange: (AppPalette) -> Unit
) {
    val palette = LocalPalette.current

    LazyColumn(
        Modifier.fillMaxSize().background(palette.bg).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Оформление", style = MaterialTheme.typography.headlineMedium, color = Ink)
            Spacer(Modifier.height(6.dp))
            Text("Выберите акцентный цвет — интерфейс, кнопки, рамки перевода и свечение перекрасятся мгновенно.",
                color = TextMuted, fontSize = 14.sp, lineHeight = 20.sp)
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Palette, null, tint = palette.accentSoft, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Цвет оформления", color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
            }
            Spacer(Modifier.height(4.dp))
        }

        items(Palettes, key = { it.id }) { p ->
            val selected = p.id == current.id
            Card(
                modifier = Modifier.fillMaxWidth()
                    .clickable { onPaletteChange(p) }
                    .border(if (selected) 2.dp else 1.dp,
                        if (selected) p.accent else palette.border,
                        RoundedCornerShape(20.dp)),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = palette.surface)
            ) {
                Row(
                    Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Эмодзи — в отдельной круглой плашке с фиксированным размером:
                    // так иконка всегда строго по центру и не «прыгает» из-за разной ширины эмодзи
                    Box(
                        Modifier.size(46.dp).clip(CircleShape).background(p.surfaceHigh)
                            .border(1.dp, p.accent, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(p.emoji, fontSize = 21.sp, textAlign = TextAlign.Center)
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(p.name, color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                        Spacer(Modifier.height(6.dp))
                        // Полоска-превью из трёх оттенков палитры
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(p.accentDeep, p.accent, p.accentSoft).forEach { c ->
                                Box(Modifier.width(34.dp).height(8.dp)
                                    .clip(RoundedCornerShape(50)).background(c))
                            }
                        }
                    }
                    if (selected) {
                        Box(
                            Modifier.size(28.dp).clip(CircleShape).background(p.accent),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Check, "Выбрано", tint = Color.White,
                                modifier = Modifier.size(17.dp))
                        }
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(6.dp))
            Text("Текущая тема: ${current.emoji}  ${current.name}",
                color = palette.accentSoft, fontWeight = FontWeight.Medium, fontSize = 14.sp)
            Spacer(Modifier.height(4.dp))
            Text("Настройка сохраняется и применяется при следующем запуске. Виджет на главном экране оформлен в фирменной мятной теме.",
                color = TextMuted, fontSize = 12.sp, lineHeight = 17.sp)
        }
    }
}
