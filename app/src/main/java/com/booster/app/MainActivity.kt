package com.booster.app

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap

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
        window.statusBarColor = android.graphics.Color.rgb(10, 17, 31)
        window.navigationBarColor = android.graphics.Color.rgb(8, 13, 25)
        setContent { BoosterScreen() }
    }

    @Composable
    private fun BoosterScreen() {
        var apps by remember { mutableStateOf(loadApps()) }
        var selected by remember {
            mutableStateOf(loadApps().firstOrNull { it.packageName == prefs.getString("last_game", null) })
        }
        var showPicker by remember { mutableStateOf(false) }
        var showSettings by remember { mutableStateOf(false) }
        var search by remember { mutableStateOf("") }
        var gamesOnly by remember { mutableStateOf(true) }
        val visibleApps = apps.filter { (!gamesOnly || it.isGame) && it.label.contains(search, ignoreCase = true) }

        MaterialTheme(colorScheme = darkColorScheme(background = Night, surface = Panel, primary = Cyan, onSurface = MainText)) {
            Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF142B49), Night, Color(0xFF070A12))))) {
                Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(horizontal = 22.dp)) {
                    Row(Modifier.fillMaxWidth().padding(top = 20.dp, bottom = 34.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(54.dp).background(Brush.linearGradient(listOf(Cyan, Color(0xFF3977D8))), RoundedCornerShape(18.dp)), contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Bolt, null, tint = Night, modifier = Modifier.size(34.dp))
                        }
                        Spacer(Modifier.width(14.dp))
                        Column {
                            Text("БУСТЕР", color = MainText, fontSize = 23.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                            Text("АВТОЗАПУСК ИГР", color = Muted, fontSize = 10.sp, letterSpacing = 2.sp)
                        }
                        Spacer(Modifier.weight(1f))
                        IconButton(onClick = { showSettings = true }) {
                            Icon(Icons.Default.Settings, "Настройки", tint = Muted)
                        }
                    }

                    Text("Твой игровой запуск", color = MainText, fontSize = 27.sp, fontWeight = FontWeight.Bold)
                    Text("Выбери игру один раз — Бустер запомнит её.", color = Muted, fontSize = 13.sp, modifier = Modifier.padding(top = 7.dp, bottom = 22.dp))

                    Card(colors = CardDefaults.cardColors(containerColor = Panel.copy(alpha = .96f)), shape = RoundedCornerShape(24.dp),
                        modifier = Modifier.fillMaxWidth().clickable { search = ""; showPicker = true }) {
                        Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                            GameAvatar(selected?.packageName)
                            Spacer(Modifier.width(14.dp))
                            Column(Modifier.weight(1f)) {
                                Text("ВЫБРАННАЯ ИГРА", color = Muted, fontSize = 10.sp, letterSpacing = 1.5.sp)
                                Text(selected?.label ?: "Найти установленную игру", color = MainText, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 5.dp))
                                Text("Нажми, чтобы сменить", color = Muted, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
                            }
                            Icon(Icons.Default.ChevronRight, null, tint = Cyan)
                        }
                    }

                    Spacer(Modifier.height(18.dp))
                    Button(
                        onClick = {
                            val app = selected
                            if (app == null) {
                                search = ""
                                showPicker = true
                            } else {
                                val launch = packageManager.getLaunchIntentForPackage(app.packageName)
                                if (launch != null) {
                                    launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    startActivity(launch)
                                } else {
                                    apps = loadApps()
                                    selected = null
                                    prefs.edit().remove("last_game").apply()
                                    showPicker = true
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(60.dp),
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Cyan, contentColor = Night)
                    ) {
                        Icon(Icons.Default.PlayArrow, null, modifier = Modifier.size(25.dp))
                        Spacer(Modifier.width(9.dp))
                        Text("АВТОЗАПУСК ИГРЫ", fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
                    }

                    Spacer(Modifier.height(22.dp))
                    Text("ЧТО БУСТЕР ДЕЛАЕТ САМ", color = Muted, fontSize = 10.sp, letterSpacing = 1.5.sp)
                    Spacer(Modifier.height(12.dp))
                    FeatureLine(Icons.Default.Save, "Запоминает последнюю игру")
                    FeatureLine(Icons.Default.Search, "Находит установленные игры")
                    FeatureLine(Icons.Default.RocketLaunch, "Открывает выбранную игру напрямую")
                    Spacer(Modifier.weight(1f))
                    Text(
                        "Важно: Android не даёт стороннему приложению менять кадры другой игры, растягивать её изображение или снижать качество её текстур. Бустер не будет имитировать эти функции и не закрывает приложения принудительно.",
                        color = Muted, fontSize = 10.sp, lineHeight = 15.sp,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                }

                if (showSettings) {
                    AlertDialog(
                        onDismissRequest = { showSettings = false },
                        title = { Text("Настройки Бустера", color = MainText) },
                        text = {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text("Плавающее окно и растяжение", color = Cyan, fontWeight = FontWeight.Bold)
                                Text(
                                    "На твоих скриншотах игра открыта в плавающем окне HyperOS. Бустер запускает игру и уходит в фон автоматически. Самостоятельно включить режим плавающего окна или менять размер чужого окна Android стороннему приложению не разрешает.",
                                    color = MainText, fontSize = 13.sp
                                )
                                Text(
                                    "Как открыть игру в окне: запусти её из Бустера → открой список недавних приложений → нажми на значок Standoff 2 → выбери «Плавающее окно» (если этот пункт доступен на твоей версии HyperOS). Размер окна меняется средствами HyperOS.",
                                    color = Muted, fontSize = 12.sp
                                )
                                Text("Быстрые действия", color = Cyan, fontWeight = FontWeight.Bold)
                                TextButton(onClick = {
                                    val pkg = selected?.packageName
                                    if (pkg != null) {
                                        try { startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, android.net.Uri.parse("package:$pkg"))) }
                                        catch (_: Exception) { startActivity(Intent(Settings.ACTION_SETTINGS)) }
                                    }
                                }) {
                                    Icon(Icons.Default.BatteryChargingFull, null)
                                    Spacer(Modifier.width(8.dp))
                                    Text("Настройки игры и батареи")
                                }
                                TextButton(onClick = {
                                    try { startActivity(Intent(Settings.ACTION_DISPLAY_SETTINGS)) }
                                    catch (_: Exception) { startActivity(Intent(Settings.ACTION_SETTINGS)) }
                                }) {
                                    Icon(Icons.Default.DisplaySettings, null)
                                    Spacer(Modifier.width(8.dp))
                                    Text("Настройки экрана телефона")
                                }
                                Text(
                                    "Для плавающего окна: запусти игру → открой Недавние приложения → нажми значок Standoff 2 → выбери «Плавающее окно». Размер меняет HyperOS. Сам Бустер не может менять размер чужого окна или качество игровых текстур без системного доступа.",
                                    color = Muted, fontSize = 12.sp
                                )
                            }
                        },
                        confirmButton = {
                            TextButton(onClick = { showSettings = false; apps = loadApps() }) {
                                Text("Обновить список игр", color = Cyan)
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { showSettings = false }) { Text("Закрыть", color = Cyan) }
                        },
                        containerColor = Panel
                    )
                }

                if (showPicker) {
                    AlertDialog(
                        onDismissRequest = { showPicker = false },
                        title = { Text("Найти игру", color = MainText) },
                        text = {
                            Column {
                                OutlinedTextField(
                                    value = search, onValueChange = { search = it }, singleLine = true,
                                    placeholder = { Text("Поиск по названию") },
                                    leadingIcon = { Icon(Icons.Default.Search, null) },
                                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Cyan, unfocusedBorderColor = Muted)
                                )
                                Row(Modifier.padding(vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                                    FilterChip(selected = gamesOnly, onClick = { gamesOnly = true }, label = { Text("Игры") })
                                    Spacer(Modifier.width(8.dp))
                                    FilterChip(selected = !gamesOnly, onClick = { gamesOnly = false }, label = { Text("Все приложения") })
                                }
                                if (visibleApps.isEmpty()) {
                                    Text("Ничего не найдено. Проверь фильтр или обнови список.", color = Muted, modifier = Modifier.padding(12.dp))
                                } else {
                                    LazyColumn(Modifier.heightIn(max = 360.dp)) {
                                        items(visibleApps, key = { it.packageName }) { app ->
                                            Row(
                                                Modifier.fillMaxWidth().clickable {
                                                    selected = app
                                                    prefs.edit().putString("last_game", app.packageName).apply()
                                                    showPicker = false
                                                }.padding(vertical = 10.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                GameAvatar(app.packageName, 38)
                                                Spacer(Modifier.width(12.dp))
                                                Text(app.label, color = MainText, modifier = Modifier.weight(1f))
                                                if (selected?.packageName == app.packageName) Icon(Icons.Default.Check, null, tint = Cyan)
                                            }
                                        }
                                    }
                                }
                            }
                        },
                        confirmButton = { TextButton(onClick = { apps = loadApps() }) { Text("Обновить", color = Cyan) } },
                        dismissButton = { TextButton(onClick = { showPicker = false }) { Text("Закрыть", color = Cyan) } },
                        containerColor = Panel
                    )
                }
            }
        }
    }

    @Composable
    private fun GameAvatar(packageName: String?, size: Int = 56) {
        val bitmap = remember(packageName) {
            if (packageName == null) null else try {
                packageManager.getApplicationIcon(packageName).toBitmap(96, 96).asImageBitmap()
            } catch (_: Exception) { null }
        }
        if (bitmap != null) {
            Image(bitmap, contentDescription = "Иконка игры", modifier = Modifier.size(size.dp))
        } else {
            Box(Modifier.size(size.dp).background(Color(0xFF263B59), RoundedCornerShape(16.dp)), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.SportsEsports, null, tint = Cyan, modifier = Modifier.size((size * .52f).dp))
            }
        }
    }

    @Composable
    private fun FeatureLine(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String) {
        Row(Modifier.fillMaxWidth().padding(vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(34.dp).background(Cyan.copy(alpha = .12f), CircleShape), contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = Cyan, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.width(12.dp))
            Text(label, color = MainText, fontSize = 13.sp)
        }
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
