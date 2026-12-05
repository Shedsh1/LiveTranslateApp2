package com.example.livetranslate

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.livetranslate.ui.AppRoot
import com.example.livetranslate.ui.Tab
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.livetranslate.ui.theme.LiveTranslateTheme
import com.example.livetranslate.ui.theme.paletteById

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Виджет может попросить открыть конкретный раздел: intent extra "tab"
        val startTab = when (intent?.getStringExtra(EXTRA_TAB)) {
            "screen" -> Tab.SCREEN
            "photo" -> Tab.PHOTO
            "text" -> Tab.TEXT
            else -> Tab.CAMERA
        }
        // Сохранённая тема оформления (SharedPreferences)
        val prefs = getSharedPreferences("settings", MODE_PRIVATE)
        setContent {
            var palette by remember { mutableStateOf(paletteById(prefs.getString("palette", null))) }
            LiveTranslateTheme(palette = palette) {
                AppRoot(
                    startTab = startTab,
                    palette = palette,
                    onPaletteChange = {
                        palette = it
                        prefs.edit().putString("palette", it.id).apply()
                    }
                )
            }
        }
    }

    companion object { const val EXTRA_TAB = "tab" }
}
