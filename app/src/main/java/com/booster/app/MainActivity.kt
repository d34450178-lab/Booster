package com.booster.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Night = Color(0xFF080D19)
private val Panel = Color(0xFF142238)
private val Cyan = Color(0xFF4DE3F5)
private val Muted = Color(0xFFB2C0D4)
private val MainText = Color(0xFFF3F7FF)

private val aspectOptions = listOf("Оригинал", "4:3", "16:9", "18:9", "20:9", "21:9")

data class GameApp(val label: String, val packageName: String)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { BoosterScreen() }
    }

    @Composable
    private fun BoosterScreen() {
        var apps by remember { mutableStateOf(loadApps()) }
        var selected by remember { mutableStateOf<GameApp?>(null) }
        var showPicker by remember { mutableStateOf(false) }
        var showAspectPicker by remember { mutableStateOf(false) }
        var showBlurInfo by remember { mutableStateOf(false) }
        var blurActive by remember { mutableStateOf(false) }
        var showOptimizeInfo by remember { mutableStateOf(false) }
        var aspect by remember { mutableStateOf("Оригинал") }

        MaterialTheme(
            colorScheme = darkColorScheme(
                background = Night,
                surface = Panel,
                primary = Cyan,
                onBackground = MainText,
                onSurface = MainText,
                onPrimary = Night
            )
        ) {
            CompositionLocalProvider(LocalContentColor provides MainText) {
                Box(
                    Modifier.fillMaxSize().background(
                        Brush.verticalGradient(listOf(Color(0xFF132541), Night, Color(0xFF070A12)))
                    )
                ) {
                    Column(
                        Modifier.fillMaxSize().statusBarsPadding()
                            .navigationBarsPadding().padding(horizontal = 22.dp)
                    ) {
                        Row(
                            Modifier.fillMaxWidth().padding(top = 18.dp, bottom = 28.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                Modifier.size(48.dp).background(Cyan.copy(alpha = .16f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Bolt, null, tint = Cyan, modifier = Modifier.size(29.dp))
                            }
                            Spacer(Modifier.width(13.dp))
                            Column {
                                Text("БУСТЕР", color = MainText, fontSize = 22.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                                Text("ИГРОВОЙ РЕЖИМ", color = Muted, fontSize = 10.sp, letterSpacing = 2.sp)
                            }
                            Spacer(Modifier.weight(1f))
                            IconButton(onClick = { openSystemSettings() }) {
                                Icon(Icons.Default.Settings, "Настройки", tint = Muted)
                            }
                        }

                        Text("Готов к игре?", color = MainText, fontSize = 30.sp, fontWeight = FontWeight.Bold)
                        Text(
                            "Выбери игру и настрой отображение.",
                            color = Muted,
                            modifier = Modifier.padding(top = 6.dp, bottom = 22.dp)
                        )

                        Card(
                            colors = CardDefaults.cardColors(containerColor = Panel),
                            shape = RoundedCornerShape(24.dp),
                            modifier = Modifier.fillMaxWidth().clickable { showPicker = true }
                        ) {
                            Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    Modifier.size(54.dp).background(Color(0xFF263B59), RoundedCornerShape(16.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.SportsEsports, null, tint = Cyan, modifier = Modifier.size(28.dp))
                                }
                                Spacer(Modifier.width(14.dp))
                                Column(Modifier.weight(1f)) {
                                    Text("ВЫБРАННАЯ ИГРА", color = Muted, fontSize = 10.sp, letterSpacing = 1.5.sp)
                                    Text(
                                        selected?.label ?: "Выбрать игру",
                                        color = MainText,
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(top = 4.dp)
                                    )
                                }
                                Icon(Icons.Default.ChevronRight, null, tint = Cyan)
                            }
                        }

                        Text(
                            "ИЗОБРАЖЕНИЕ И ПРОИЗВОДИТЕЛЬНОСТЬ",
                            color = Muted, fontSize = 10.sp, letterSpacing = 1.4.sp,
                            modifier = Modifier.padding(top = 27.dp, bottom = 12.dp)
                        )

                        InfoRow(
                            icon = Icons.Default.BlurOn,
                            title = "Супер мыло",
                            subtitle = if (blurActive) "Системное размытие включено" else "Размытие экрана через плавающее окно",
                            action = if (blurActive) "Выключить" else "Включить",
                            onClick = {
                                if (blurActive) {
                                    startService(Intent(this@MainActivity, BlurOverlayService::class.java).setAction(BlurOverlayService.ACTION_STOP))
                                    blurActive = false
                                } else if (!Settings.canDrawOverlays(this@MainActivity)) {
                                    startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
                                } else {
                                    startService(Intent(this@MainActivity, BlurOverlayService::class.java).setAction(BlurOverlayService.ACTION_START))
                                    blurActive = true
                                }
                            }
                        )
                        Spacer(Modifier.height(10.dp))
                        InfoRow(
                            icon = Icons.Default.Tune,
                            title = "Подготовка устройства",
                            subtitle = "Открыть системные настройки",
                            action = "Открыть",
                            onClick = { showOptimizeInfo = true }
                        )
                        Spacer(Modifier.height(10.dp))
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Panel),
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.fillMaxWidth().clickable { showAspectPicker = true }
                        ) {
                            Row(
                                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 17.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.AspectRatio, null, tint = Cyan, modifier = Modifier.size(24.dp))
                                Spacer(Modifier.width(14.dp))
                                Column(Modifier.weight(1f)) {
                                    Text("Растяжение / формат экрана", color = MainText, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                    Text("Выбрано: $aspect", color = Muted, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
                                }
                                Icon(Icons.Default.ChevronRight, null, tint = Cyan)
                            }
                        }

                        Spacer(Modifier.weight(1f))
                        Button(
                            onClick = {
                                val game = selected
                                if (game != null) {
                                    val launch = packageManager.getLaunchIntentForPackage(game.packageName)
                                    if (launch != null) startActivity(launch)
                                } else showPicker = true
                            },
                            enabled = selected != null,
                            modifier = Modifier.fillMaxWidth().height(58.dp),
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Cyan,
                                contentColor = Night,
                                disabledContainerColor = Color(0xFF26364B),
                                disabledContentColor = Muted
                            )
                        ) {
                            Icon(Icons.Default.PlayArrow, null)
                            Spacer(Modifier.width(8.dp))
                            Text("ЗАПУСТИТЬ ИГРУ", fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                        }
                        Text(
                            "Важно: приложение не может само изменить FPS, графику или пропорции изображения внутри другой игры. Выбор формата пока служит настройкой-подсказкой; применить его можно только средствами системы, если HyperOS это поддерживает.",
                            color = Muted, fontSize = 10.sp, lineHeight = 15.sp,
                            modifier = Modifier.padding(top = 12.dp, bottom = 14.dp)
                        )
                    }

                    if (showPicker) {
                        AlertDialog(
                            onDismissRequest = { showPicker = false },
                            title = { Text("Выбери игру", color = MainText) },
                            text = {
                                if (apps.isEmpty()) Text("Не удалось найти приложения с ярлыками запуска.", color = Muted)
                                else LazyColumn(Modifier.heightIn(max = 380.dp)) {
                                    items(apps) { app ->
                                        Row(
                                            Modifier.fillMaxWidth().clickable {
                                                selected = app
                                                showPicker = false
                                            }.padding(vertical = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Default.Apps, null, tint = Cyan)
                                            Spacer(Modifier.width(12.dp))
                                            Text(app.label, color = MainText, modifier = Modifier.weight(1f))
                                            if (selected?.packageName == app.packageName) {
                                                Icon(Icons.Default.Check, null, tint = Cyan)
                                            }
                                        }
                                    }
                                }
                            },
                            confirmButton = {
                                TextButton(onClick = { apps = loadApps() }) { Text("Обновить", color = Cyan) }
                            },
                            dismissButton = {
                                TextButton(onClick = { showPicker = false }) { Text("Закрыть", color = Cyan) }
                            },
                            containerColor = Panel,
                            titleContentColor = MainText,
                            textContentColor = MainText
                        )
                    }

                    if (showAspectPicker) {
                        AlertDialog(
                            onDismissRequest = { showAspectPicker = false },
                            title = { Text("Формат изображения", color = MainText) },
                            text = {
                                Column {
                                    aspectOptions.forEach { option ->
                                        Row(
                                            Modifier.fillMaxWidth().clickable {
                                                aspect = option
                                                showAspectPicker = false
                                            }.padding(vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            RadioButton(
                                                selected = aspect == option,
                                                onClick = {
                                                    aspect = option
                                                    showAspectPicker = false
                                                },
                                                colors = RadioButtonDefaults.colors(selectedColor = Cyan)
                                            )
                                            Spacer(Modifier.width(8.dp))
                                            Text(option, color = MainText)
                                        }
                                    }
                                    Text(
                                        "Это пока сохраняет выбранный формат в Бустере, но не растягивает картинку игры. Android не разрешает обычному приложению менять чужой игровой кадр.",
                                        color = Muted, fontSize = 11.sp, lineHeight = 16.sp,
                                        modifier = Modifier.padding(top = 8.dp)
                                    )
                                }
                            },
                            confirmButton = {
                                TextButton(onClick = { showAspectPicker = false }) { Text("Готово", color = Cyan) }
                            },
                            containerColor = Panel
                        )
                    }

                    if (showBlurInfo) {
                        AlertDialog(
                            onDismissRequest = { showBlurInfo = false },
                            title = { Text("Супер мыло", color = MainText) },
                            text = {
                                Text(
                                    "Супер мыло использует системное размытие фона плавающего окна Android. Разреши Бустеру показываться поверх других приложений. Если HyperOS отключила размытие окон, эффект может быть недоступен. Это размывает изображение целиком, а не меняет текстуры игры.",
                                    color = Muted
                                )
                            },
                            confirmButton = {
                                TextButton(onClick = { showBlurInfo = false }) { Text("Понятно", color = Cyan) }
                            },
                            containerColor = Panel
                        )
                    }

                    if (showOptimizeInfo) {
                        AlertDialog(
                            onDismissRequest = { showOptimizeInfo = false },
                            title = { Text("Подготовка устройства", color = MainText) },
                            text = {
                                Text(
                                    "Бустер не может безопасно закрывать любые фоновые процессы или гарантировать прирост FPS. Можно открыть настройки Android и вручную включить доступные режимы производительности, отключить энергосбережение и проверить частоту экрана.",
                                    color = Muted
                                )
                            },
                            confirmButton = {
                                TextButton(onClick = {
                                    showOptimizeInfo = false
                                    openSystemSettings()
                                }) { Text("Открыть настройки", color = Cyan) }
                            },
                            dismissButton = {
                                TextButton(onClick = { showOptimizeInfo = false }) { Text("Закрыть", color = Cyan) }
                            },
                            containerColor = Panel
                        )
                    }
                }
            }
        }
    }

    private fun openSystemSettings() {
        try {
            startActivity(Intent(Settings.ACTION_SETTINGS))
        } catch (_: Exception) {
            startActivity(Intent(Settings.ACTION_DISPLAY_SETTINGS))
        }
    }

    private fun loadApps(): List<GameApp> {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        return packageManager.queryIntentActivities(intent, 0)
            .map { GameApp(it.loadLabel(packageManager).toString(), it.activityInfo.packageName) }
            .filter { it.packageName != packageName }
            .distinctBy { it.packageName }
            .sortedBy { it.label.lowercase() }
    }
}

@Composable
private fun InfoRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    action: String,
    onClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Panel),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, null, tint = Cyan, modifier = Modifier.size(24.dp))
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(title, color = MainText, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Text(subtitle, color = Muted, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
            }
            Text(action, color = Cyan, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}
