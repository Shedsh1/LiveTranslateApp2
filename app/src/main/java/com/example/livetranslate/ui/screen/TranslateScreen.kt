package com.example.livetranslate.ui.screen

import android.Manifest
import android.content.pm.PackageManager
import android.util.Size
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.livetranslate.engine.FrameAnalyzer
import com.example.livetranslate.ui.theme.Ink
import com.example.livetranslate.ui.theme.LocalPalette
import com.example.livetranslate.ui.theme.TextMuted
import com.example.livetranslate.viewmodel.TranslateViewModel
import java.util.concurrent.Executors

@Composable
fun TranslateScreen(vm: TranslateViewModel = viewModel()) {
    val state by vm.state.collectAsState()
    val context = LocalContext.current
    val palette = LocalPalette.current
    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { hasPermission = it }

    LaunchedEffect(Unit) { if (!hasPermission) launcher.launch(Manifest.permission.CAMERA) }

    Column(
        Modifier.fillMaxSize().background(palette.bg).statusBarsPadding()
    ) {
        // ── Статус и FPS ────────────────────────────────────────────────
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                state.status,
                style = MaterialTheme.typography.labelSmall,
                color = palette.accentSoft,
                modifier = Modifier.weight(1f)
            )
            AssistChip(
                onClick = {},
                label = {
                    Text(
                        "${state.fps} FPS",
                        style = MaterialTheme.typography.labelMedium,
                        color = Ink
                    )
                },
                colors = AssistChipDefaults.assistChipColors(
                    containerColor = palette.surface
                ),
                border = androidx.compose.foundation.BorderStroke(1.dp, palette.border),
                leadingIcon = { Icon(Icons.Default.Speed, null, Modifier.size(14.dp)) }
            )
        }

        // ── Выбор языков: EN ⇄ RU ───────────────────────────────────────
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            LanguageChip(state.source.flag, state.source.label, Modifier.weight(1f))
            IconButton(onClick = vm::swapLanguages) {
                Icon(Icons.Default.SwapHoriz, "Поменять языки", tint = palette.accent)
            }
            LanguageChip(state.target.flag, state.target.label, Modifier.weight(1f))
        }

        Spacer(Modifier.height(14.dp))

        // ── Камера + оверлей перевода ───────────────────────────────────
        Box(
            Modifier.fillMaxWidth().weight(1f).padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(28.dp)).background(palette.surface)
                .border(1.dp, palette.border, RoundedCornerShape(28.dp))
        ) {
            if (hasPermission) {
                CameraPreview(
                    isRunning = state.isRunning,
                    isFlashOn = state.isFlashOn,
                    onFps = vm::onFps,
                    onFrame = vm::onFrame,
                    modifier = Modifier.fillMaxSize()
                )
                // Рамки и перевод ПОВЕРХ видео.
                // Превью FILL_CENTER масштабирует кадр и обрезает края —
                // учитываем масштаб и обрезку, иначе рамки «уезжают» от текста.
                val accentForCanvas = palette.accent
                Canvas(Modifier.fillMaxSize()) {
                    val imgW = 1920f; val imgH = 1080f
                    val scale = maxOf(size.width / imgW, size.height / imgH)
                    val offX = (imgW * scale - size.width) / 2f
                    val offY = (imgH * scale - size.height) / 2f
                    state.blocks.forEach { tb ->
                        val r = tb.block.bounds
                        val left = r.left * imgW * scale - offX
                        val top = r.top * imgH * scale - offY
                        val rectSize = androidx.compose.ui.geometry.Size(
                            r.width * imgW * scale, r.height * imgH * scale
                        )
                        drawRoundRect(
                            Color(0xF2FFFFFF), Offset(left, top), rectSize,
                            CornerRadius(14f, 14f)
                        )
                        drawRoundRect(
                            accentForCanvas, Offset(left, top), rectSize,
                            CornerRadius(14f, 14f),
                            style = androidx.compose.ui.graphics.drawscope.Stroke(2f)
                        )
                    }
                }
                if (!state.isRunning) {
                    Box(
                        Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.45f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.Pause, null, tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                "ПАУЗА", color = Color.White,
                                style = MaterialTheme.typography.titleMedium,
                                letterSpacing = 2.sp
                            )
                        }
                    }
                }
            } else {
                Column(
                    Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        Icons.Default.PhotoCamera, null, Modifier.size(48.dp),
                        tint = palette.accentSoft
                    )
                    Spacer(Modifier.height(12.dp))
                    Text("Нужен доступ к камере", color = TextMuted)
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = { launcher.launch(Manifest.permission.CAMERA) }) {
                        Text("Разрешить")
                    }
                }
            }

            // Кнопки поверх камеры: вспышка, пауза, снимок
            Row(
                Modifier.align(Alignment.BottomCenter).padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                FloatingActionButton(
                    onClick = vm::toggleFlash,
                    containerColor = palette.surface,
                    modifier = Modifier.size(50.dp)
                ) {
                    Icon(
                        if (state.isFlashOn) Icons.Default.FlashOn else Icons.Default.FlashOff,
                        "Вспышка", tint = palette.accentSoft
                    )
                }
                FloatingActionButton(
                    onClick = vm::toggleRun,
                    containerColor = palette.accent,
                    modifier = Modifier.size(58.dp)
                ) {
                    Icon(
                        if (state.isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                        "Пауза/Старт", tint = Color.White
                    )
                }
                FloatingActionButton(
                    onClick = {
                        Toast.makeText(context, "Фото: скоро", Toast.LENGTH_SHORT).show()
                    },
                    containerColor = palette.surface,
                    modifier = Modifier.size(50.dp)
                ) {
                    Icon(Icons.Default.CameraAlt, "Снимок", tint = palette.accentSoft)
                }
            }
        }

        // ── Нижняя панель: результаты (тап = скопировать) ───────────────
        AnimatedVisibility(state.blocks.isNotEmpty()) {
            LazyColumn(
                Modifier.fillMaxWidth().heightIn(max = 220.dp).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(state.blocks, key = { it.block.id }) { tb ->
                    TranslationCard(tb.block.original, tb.translation) { vm.select(tb.block.id) }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun LanguageChip(flag: String, label: String, modifier: Modifier = Modifier) {
    val palette = LocalPalette.current
    Box(
        modifier.height(44.dp).clip(RoundedCornerShape(14.dp))
            .background(palette.surface)
            .border(1.dp, palette.border, RoundedCornerShape(14.dp)),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            // Флаг — в плашке фиксированной ширины: эмодзи всегда по центру
            Box(Modifier.width(26.dp), contentAlignment = Alignment.Center) {
                Text(flag, fontSize = 15.sp, textAlign = TextAlign.Center)
            }
            Spacer(Modifier.width(6.dp))
            Text(
                label,
                style = MaterialTheme.typography.labelMedium,
                color = Ink,
                fontSize = 13.sp
            )
        }
    }
}

@Composable
private fun TranslationCard(original: String, translation: String, onClick: () -> Unit) {
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current
    val palette = LocalPalette.current
    Card(
        modifier = Modifier.fillMaxWidth().clickable {
            clipboard.setText(AnnotatedString(translation))
            Toast.makeText(context, "Скопировано", Toast.LENGTH_SHORT).show()
            onClick()
        },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, palette.border),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text(original, style = MaterialTheme.typography.labelSmall, color = TextMuted)
            Spacer(Modifier.height(3.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    translation,
                    style = MaterialTheme.typography.titleMedium,
                    color = Ink,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    Icons.Default.ContentCopy, null, Modifier.size(16.dp),
                    tint = palette.accentSoft
                )
            }
        }
    }
}

@Composable
private fun CameraPreview(
    isRunning: Boolean,
    isFlashOn: Boolean,
    onFps: (Int) -> Unit,
    onFrame: (com.google.mlkit.vision.common.InputImage, Int, Int, () -> Unit) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val analyzer = remember { FrameAnalyzer(onFps = onFps, onImage = onFrame) }
    analyzer.enabled = isRunning
    var camera by remember { mutableStateOf<androidx.camera.core.Camera?>(null) }

    LaunchedEffect(isFlashOn) { camera?.cameraControl?.enableTorch(isFlashOn) }

    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            val previewView = PreviewView(ctx).apply {
                scaleType = PreviewView.ScaleType.FILL_CENTER
            }
            val providerFuture = ProcessCameraProvider.getInstance(ctx)
            providerFuture.addListener({
                val provider = providerFuture.get()
                val preview = Preview.Builder().build().also {
                    it.setSurfaceProvider(previewView.surfaceProvider)
                }
                // Анализ в 1080p: OCR заметно точнее на мелком тексте
                val analysis = ImageAnalysis.Builder()
                    .setTargetResolution(Size(1920, 1080))
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()
                    .also {
                        it.setAnalyzer(Executors.newSingleThreadExecutor(), analyzer)
                    }

                provider.unbindAll()
                camera = provider.bindToLifecycle(
                    lifecycleOwner, CameraSelector.DEFAULT_BACK_CAMERA, preview, analysis
                )
            }, ContextCompat.getMainExecutor(ctx))
            previewView
        }
    )
}package com.example.livetranslate.ui.screen

import android.Manifest
import android.content.pm.PackageManager
import android.util.Size
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.livetranslate.engine.FrameAnalyzer
import com.example.livetranslate.ui.theme.Ink
import com.example.livetranslate.ui.theme.LocalPalette
import com.example.livetranslate.ui.theme.TextMuted
import com.example.livetranslate.viewmodel.TranslateViewModel
import java.util.concurrent.Executors

@Composable
fun TranslateScreen(vm: TranslateViewModel = viewModel()) {
    val state by vm.state.collectAsState()
    val context = LocalContext.current
    val palette = LocalPalette.current
    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { hasPermission = it }

    LaunchedEffect(Unit) { if (!hasPermission) launcher.launch(Manifest.permission.CAMERA) }

    Column(
        Modifier.fillMaxSize().background(palette.bg).statusBarsPadding()
    ) {
        // ── Статус и FPS ────────────────────────────────────────────────
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                state.status,
                style = MaterialTheme.typography.labelSmall,
                color = palette.accentSoft,
                modifier = Modifier.weight(1f)
            )
            AssistChip(
                onClick = {},
                label = {
                    Text(
                        "${state.fps} FPS",
                        style = MaterialTheme.typography.labelMedium,
                        color = Ink
                    )
                },
                colors = AssistChipDefaults.assistChipColors(
                    containerColor = palette.surface
                ),
                border = androidx.compose.foundation.BorderStroke(1.dp, palette.border),
                leadingIcon = { Icon(Icons.Default.Speed, null, Modifier.size(14.dp)) }
            )
        }

        // ── Выбор языков: EN ⇄ RU ───────────────────────────────────────
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            LanguageChip(state.source.flag, state.source.label, Modifier.weight(1f))
            IconButton(onClick = vm::swapLanguages) {
                Icon(Icons.Default.SwapHoriz, "Поменять языки", tint = palette.accent)
            }
            LanguageChip(state.target.flag, state.target.label, Modifier.weight(1f))
        }

        Spacer(Modifier.height(14.dp))

        // ── Камера + оверлей перевода ───────────────────────────────────
        Box(
            Modifier.fillMaxWidth().weight(1f).padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(28.dp)).background(palette.surface)
                .border(1.dp, palette.border, RoundedCornerShape(28.dp))
        ) {
            if (hasPermission) {
                CameraPreview(
                    isRunning = state.isRunning,
                    isFlashOn = state.isFlashOn,
                    onFps = vm::onFps,
                    onFrame = vm::onFrame,
                    modifier = Modifier.fillMaxSize()
                )
                // Рамки и перевод ПОВЕРХ видео.
                // Превью FILL_CENTER масштабирует кадр и обрезает края —
                // учитываем масштаб и обрезку, иначе рамки «уезжают» от текста.
                val accentForCanvas = palette.accent
                Canvas(Modifier.fillMaxSize()) {
                    val imgW = 1920f; val imgH = 1080f
                    val scale = maxOf(size.width / imgW, size.height / imgH)
                    val offX = (imgW * scale - size.width) / 2f
                    val offY = (imgH * scale - size.height) / 2f
                    state.blocks.forEach { tb ->
                        val r = tb.block.bounds
                        val left = r.left * imgW * scale - offX
                        val top = r.top * imgH * scale - offY
                        val rectSize = androidx.compose.ui.geometry.Size(
                            r.width * imgW * scale, r.height * imgH * scale
                        )
                        drawRoundRect(
                            Color(0xF2FFFFFF), Offset(left, top), rectSize,
                            CornerRadius(14f, 14f)
                        )
                        drawRoundRect(
                            accentForCanvas, Offset(left, top), rectSize,
                            CornerRadius(14f, 14f),
                            style = androidx.compose.ui.graphics.drawscope.Stroke(2f)
                        )
                    }
                }
                if (!state.isRunning) {
                    Box(
                        Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.45f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.Pause, null, tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                "ПАУЗА", color = Color.White,
                                style = MaterialTheme.typography.titleMedium,
                                letterSpacing = 2.sp
                            )
                        }
                    }
                }
            } else {
                Column(
                    Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        Icons.Default.PhotoCamera, null, Modifier.size(48.dp),
                        tint = palette.accentSoft
                    )
                    Spacer(Modifier.height(12.dp))
                    Text("Нужен доступ к камере", color = TextMuted)
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = { launcher.launch(Manifest.permission.CAMERA) }) {
                        Text("Разрешить")
                    }
                }
            }

            // Кнопки поверх камеры: вспышка, пауза, снимок
            Row(
                Modifier.align(Alignment.BottomCenter).padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                FloatingActionButton(
                    onClick = vm::toggleFlash,
                    containerColor = palette.surface,
                    modifier = Modifier.size(50.dp)
                ) {
                    Icon(
                        if (state.isFlashOn) Icons.Default.FlashOn else Icons.Default.FlashOff,
                        "Вспышка", tint = palette.accentSoft
                    )
                }
                FloatingActionButton(
                    onClick = vm::toggleRun,
                    containerColor = palette.accent,
                    modifier = Modifier.size(58.dp)
                ) {
                    Icon(
                        if (state.isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                        "Пауза/Старт", tint = Color.White
                    )
                }
                FloatingActionButton(
                    onClick = {
                        Toast.makeText(context, "Фото: скоро", Toast.LENGTH_SHORT).show()
                    },
                    containerColor = palette.surface,
                    modifier = Modifier.size(50.dp)
                ) {
                    Icon(Icons.Default.CameraAlt, "Снимок", tint = palette.accentSoft)
                }
            }
        }

        // ── Нижняя панель: результаты (тап = скопировать) ───────────────
        AnimatedVisibility(state.blocks.isNotEmpty()) {
            LazyColumn(
                Modifier.fillMaxWidth().heightIn(max = 220.dp).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(state.blocks, key = { it.block.id }) { tb ->
                    TranslationCard(tb.block.original, tb.translation) { vm.select(tb.block.id) }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun LanguageChip(flag: String, label: String, modifier: Modifier = Modifier) {
    val palette = LocalPalette.current
    Box(
        modifier.height(44.dp).clip(RoundedCornerShape(14.dp))
            .background(palette.surface)
            .border(1.dp, palette.border, RoundedCornerShape(14.dp)),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            // Флаг — в плашке фиксированной ширины: эмодзи всегда по центру
            Box(Modifier.width(26.dp), contentAlignment = Alignment.Center) {
                Text(flag, fontSize = 15.sp, textAlign = TextAlign.Center)
            }
            Spacer(Modifier.width(6.dp))
            Text(
                label,
                style = MaterialTheme.typography.labelMedium,
                color = Ink,
                fontSize = 13.sp
            )
        }
    }
}

@Composable
private fun TranslationCard(original: String, translation: String, onClick: () -> Unit) {
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current
    val palette = LocalPalette.current
    Card(
        modifier = Modifier.fillMaxWidth().clickable {
            clipboard.setText(AnnotatedString(translation))
            Toast.makeText(context, "Скопировано", Toast.LENGTH_SHORT).show()
            onClick()
        },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, palette.border),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text(original, style = MaterialTheme.typography.labelSmall, color = TextMuted)
            Spacer(Modifier.height(3.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    translation,
                    style = MaterialTheme.typography.titleMedium,
                    color = Ink,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    Icons.Default.ContentCopy, null, Modifier.size(16.dp),
                    tint = palette.accentSoft
                )
            }
        }
    }
}

@Composable
private fun CameraPreview(
    isRunning: Boolean,
    isFlashOn: Boolean,
    onFps: (Int) -> Unit,
    onFrame: (com.google.mlkit.vision.common.InputImage, Int, Int, () -> Unit) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val analyzer = remember { FrameAnalyzer(onFps = onFps, onImage = onFrame) }
    analyzer.enabled = isRunning
    var camera by remember { mutableStateOf<androidx.camera.core.Camera?>(null) }

    LaunchedEffect(isFlashOn) { camera?.cameraControl?.enableTorch(isFlashOn) }

    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            val previewView = PreviewView(ctx).apply {
                scaleType = PreviewView.ScaleType.FILL_CENTER
            }
            val providerFuture = ProcessCameraProvider.getInstance(ctx)
            providerFuture.addListener({
                val provider = providerFuture.get()
                val preview = Preview.Builder().build().also {
                    it.setSurfaceProvider(previewView.surfaceProvider)
                }
                // Анализ в 1080p: OCR заметно точнее на мелком тексте
                val analysis = ImageAnalysis.Builder()
                    .setTargetResolution(Size(1920, 1080))
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()
                    .also {
                        it.setAnalyzer(Executors.newSingleThreadExecutor(), analyzer)
                    }

                provider.unbindAll()
                camera = provider.bindToLifecycle(
                    lifecycleOwner, CameraSelector.DEFAULT_BACK_CAMERA, preview, analysis
                )
            }, ContextCompat.getMainExecutor(ctx))
            previewView
        }
    )
}
