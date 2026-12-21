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

data class GameApp(val label: String, val packageName: String, val isGame: Boolean)

class MainActivity : ComponentActivity() {
    private val prefs by lazy { getSharedPreferences("booster_settings", MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { BoosterScreen() }
    }

    @Composable
    private fun BoosterScreen() {
        var apps by remember { mutableStateOf(loadApps()) }
        var selected by remember {
            mutableStateOf<GameApp?>(loadApps().firstOrNull { it.packageName == prefs.getString("last_game", null) })
        }
        var showPicker by remember { mutableStateOf(false) }
        var showStretchInfo by remember { mutableStateOf(false) }
        var showOptimizeInfo by remember { mutableStateOf(false) }
        var search by remember { mutableStateOf("") }
        var gamesOnly by remember { mutableStateOf(true) }
        val visibleApps = apps.filter {
            (!gamesOnly || it.isGame) && it.label.contains(search, ignoreCase = true)
        }

        MaterialTheme(colorScheme = darkColorScheme(
            background = Night, surface = Panel, primary = Cyan,
            onBackground = MainText, onSurface = MainText, onPrimary = Night
        )) {
            CompositionLocalProvider(LocalContentColor provides MainText) {
                Box(Modifier.fillMaxSize().background(
                    Brush.verticalGradient(listOf(Color(0xFF132541), Night, Color(0xFF070A12)))
                )) {
                    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(horizontal = 22.dp)) {
                        Row(Modifier.fillMaxWidth().padding(top = 18.dp, bottom = 28.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(48.dp).background(Cyan.copy(alpha = .16f), CircleShape), contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Bolt, null, tint = Cyan, modifier = Modifier.size(29.dp))
                            }
                            Spacer(Modifier.width(13.dp))
                            Column {
                                Text("БУСТЕР", color = MainText, fontSize = 22.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                                Text("ИГРОВОЙ РЕЖИМ", color = Muted, fontSize = 10.sp, letterSpacing = 2.sp)
                            }
                            Spacer(Modifier.weight(1f))
                            IconButton(onClick = { openSystemSettings() }) { Icon(Icons.Default.Settings, "Настройки", tint = Muted) }
                        }
                        Text("Готов к игре?", color = MainText, fontSize = 30.sp, fontWeight = FontWeight.Bold)
                        Text("Последняя игра сохраняется автоматически.", color = Muted, modifier = Modifier.padding(top = 6.dp, bottom = 22.dp))
                        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(24.dp),
                            modifier = Modifier.fillMaxWidth().clickable { search = ""; showPicker = true }) {
                            Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(Modifier.size(54.dp).background(Color(0xFF263B59), RoundedCornerShape(16.dp)), contentAlignment = Alignment.Center) {
                                    Icon(Icons.Default.SportsEsports, null, tint = Cyan, modifier = Modifier.size(28.dp))
                                }
                                Spacer(Modifier.width(14.dp))
                                Column(Modifier.weight(1f)) {
                                    Text("ПОСЛЕДНЯЯ ИГРА", color = Muted, fontSize = 10.sp, letterSpacing = 1.5.sp)
                                    Text(selected?.label ?: "Найти игру", color = MainText, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 4.dp))
                                }
                                Icon(Icons.Default.Search, null, tint = Cyan)
                            }
                        }
                        Text("НАСТРОЙКИ", color = Muted, fontSize = 10.sp, letterSpacing = 1.4.sp, modifier = Modifier.padding(top = 27.dp, bottom = 12.dp))
                        InfoRow(Icons.Default.AspectRatio, "Растяжение экрана", "Проверить системные настройки HyperOS", "Открыть") { showStretchInfo = true }
                        Spacer(Modifier.height(10.dp))
                        InfoRow(Icons.Default.Tune, "Подготовка устройства", "Настройки батареи и производительности", "Открыть") { showOptimizeInfo = true }
                        Spacer(Modifier.weight(1f))
                        Button(onClick = {
                            selected?.let { app ->
                                packageManager.getLaunchIntentForPackage(app.packageName)?.let { startActivity(it) } ?: run { search = ""; showPicker = true }
                            } ?: run { search = ""; showPicker = true }
                        }, modifier = Modifier.fillMaxWidth().height(58.dp), shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Cyan, contentColor = Night)) {
                            Icon(Icons.Default.PlayArrow, null); Spacer(Modifier.width(8.dp))
                            Text("ЗАПУСТИТЬ ИГРУ", fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                        }
                        Text("Бустер не внедряется в игру и не меняет её файлы. Android ограничивает изменение чужого изображения и принудительное закрытие других приложений.",
                            color = Muted, fontSize = 10.sp, lineHeight = 15.sp, modifier = Modifier.padding(top = 12.dp, bottom = 14.dp))
                    }

                    if (showPicker) {
                        AlertDialog(onDismissRequest = { showPicker = false },
                            title = { Text("Поиск игр", color = MainText) },
                            text = {
                                Column {
                                    OutlinedTextField(value = search, onValueChange = { search = it }, singleLine = true,
                                        placeholder = { Text("Название игры или приложения") },
                                        leadingIcon = { Icon(Icons.Default.Search, null) },
                                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Cyan, unfocusedBorderColor = Muted))
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 8.dp)) {
                                        FilterChip(selected = gamesOnly, onClick = { gamesOnly = true }, label = { Text("Игры") })
                                        Spacer(Modifier.width(8.dp))
                                        FilterChip(selected = !gamesOnly, onClick = { gamesOnly = false }, label = { Text("Все приложения") })
                                    }
                                    if (visibleApps.isEmpty()) Text("Ничего не найдено. Попробуй «Все приложения».", color = Muted, modifier = Modifier.padding(12.dp))
                                    else LazyColumn(Modifier.heightIn(max = 350.dp)) {
                                        items(visibleApps, key = { it.packageName }) { app ->
                                            Row(Modifier.fillMaxWidth().clickable {
                                                selected = app
                                                prefs.edit().putString("last_game", app.packageName).apply()
                                                showPicker = false
                                            }.padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                                                Icon(if (app.isGame) Icons.Default.SportsEsports else Icons.Default.Apps, null, tint = Cyan)
                                                Spacer(Modifier.width(12.dp))
                                                Text(app.label, color = MainText, modifier = Modifier.weight(1f))
                                                if (selected?.packageName == app.packageName) Icon(Icons.Default.Check, null, tint = Cyan)
                                            }
                                        }
                                    }
                                }
                            },
                            confirmButton = { TextButton(onClick = { apps = loadApps() }) { Text("Обновить", color = Cyan) } },
                            dismissButton = { TextButton(onClick = { showPicker = false }) { Text("Закрыть", color = Cyan) } },
                            containerColor = Panel)
                    }
                    if (showStretchInfo) {
                        AlertDialog(onDismissRequest = { showStretchInfo = false },
                            title = { Text("Растяжение экрана", color = MainText) },
                            text = { Text("Сейчас HyperOS не предоставляет обычным приложениям API для локального растягивания кадров другой игры. Бустер не будет показывать фальшивый переключатель. Открой настройки экрана и проверь доступные параметры полноэкранного режима для приложений.", color = Muted) },
                            confirmButton = { TextButton(onClick = { showStretchInfo = false; openDisplaySettings() }) { Text("Настройки экрана", color = Cyan) } },
                            dismissButton = { TextButton(onClick = { showStretchInfo = false }) { Text("Закрыть", color = Cyan) } },
                            containerColor = Panel)
                    }
                    if (showOptimizeInfo) {
                        AlertDialog(onDismissRequest = { showOptimizeInfo = false },
                            title = { Text("Подготовка устройства", color = MainText) },
                            text = { Text("Android не разрешает Бустеру принудительно завершать чужие приложения. Можно открыть системные настройки батареи, включить производительный режим (если доступен) и ограничить фоновую активность вручную. Это не гарантирует рост FPS.", color = Muted) },
                            confirmButton = { TextButton(onClick = { showOptimizeInfo = false; openBatterySettings() }) { Text("Настройки батареи", color = Cyan) } },
                            dismissButton = { TextButton(onClick = { showOptimizeInfo = false }) { Text("Закрыть", color = Cyan) } },
                            containerColor = Panel)
                    }
                }
            }
        }
    }

    private fun openSystemSettings() = launchSettings(Intent(Settings.ACTION_SETTINGS))
    private fun openDisplaySettings() = launchSettings(Intent(Settings.ACTION_DISPLAY_SETTINGS))
    private fun openBatterySettings() = launchSettings(Intent(Settings.ACTION_BATTERY_SAVER_SETTINGS))
    private fun launchSettings(intent: Intent) {
        try { startActivity(intent) } catch (_: Exception) { startActivity(Intent(Settings.ACTION_SETTINGS)) }
    }

    private fun loadApps(): List<GameApp> {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        return packageManager.queryIntentActivities(intent, 0)
            .map { info ->
                val appInfo = info.activityInfo.applicationInfo
                GameApp(info.loadLabel(packageManager).toString(), info.activityInfo.packageName,
                    appInfo.category == android.content.pm.ApplicationInfo.CATEGORY_GAME)
            }
            .filter { it.packageName != packageName }
            .distinctBy { it.packageName }
            .sortedBy { it.label.lowercase() }
    }
}

@Composable
private fun InfoRow(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, subtitle: String, action: String, onClick: () -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = Cyan, modifier = Modifier.size(24.dp)); Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(title, color = MainText, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Text(subtitle, color = Muted, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
            }
            Text(action, color = Cyan, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}
