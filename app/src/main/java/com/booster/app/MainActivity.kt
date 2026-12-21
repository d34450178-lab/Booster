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
private val Panel = Color(0xFF121D31)
private val Cyan = Color(0xFF4DE3F5)
private val Muted = Color(0xFF93A4BD)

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
        var blur by remember { mutableStateOf(false) }
        var optimize by remember { mutableStateOf(true) }
        var showPicker by remember { mutableStateOf(false) }

        MaterialTheme(
            colorScheme = darkColorScheme(
                background = Night, surface = Panel, primary = Cyan,
                onBackground = Color.White, onSurface = Color.White
            )
        ) {
            Box(
                Modifier.fillMaxSize().background(
                    Brush.verticalGradient(listOf(Color(0xFF101D36), Night, Color(0xFF070A12)))
                )
            ) {
                Column(Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 22.dp)) {
                    Row(
                        Modifier.fillMaxWidth().padding(top = 18.dp, bottom = 28.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            Modifier.size(44.dp).background(Cyan.copy(alpha = .14f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Bolt, null, tint = Cyan, modifier = Modifier.size(27.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("БУСТЕР", fontSize = 21.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                            Text("ИГРОВОЙ РЕЖИМ", color = Muted, fontSize = 10.sp, letterSpacing = 2.sp)
                        }
                        Spacer(Modifier.weight(1f))
                        IconButton(onClick = {
                            startActivity(Intent(Settings.ACTION_DISPLAY_SETTINGS))
                        }) { Icon(Icons.Default.Settings, "Настройки", tint = Muted) }
                    }

                    Text("Готов к игре?", fontSize = 30.sp, fontWeight = FontWeight.Bold)
                    Text("Выбери игру и подготовь устройство.", color = Muted, modifier = Modifier.padding(top = 6.dp, bottom = 22.dp))

                    Card(
                        colors = CardDefaults.cardColors(containerColor = Panel.copy(alpha = .96f)),
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier.fillMaxWidth().clickable { showPicker = true }
                    ) {
                        Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(52.dp).background(Color(0xFF22344E), RoundedCornerShape(16.dp)), contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.SportsEsports, null, tint = Cyan, modifier = Modifier.size(27.dp))
                            }
                            Spacer(Modifier.width(14.dp))
                            Column(Modifier.weight(1f)) {
                                Text("ВЫБРАННАЯ ИГРА", color = Muted, fontSize = 10.sp, letterSpacing = 1.5.sp)
                                Text(selected?.label ?: "Выбрать игру", fontSize = 17.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 4.dp))
                            }
                            Icon(Icons.Default.ChevronRight, null, tint = Cyan)
                        }
                    }

                    Text("ПАРАМЕТРЫ", color = Muted, fontSize = 11.sp, letterSpacing = 2.sp,
                        modifier = Modifier.padding(top = 28.dp, bottom = 12.dp))

                    SettingRow(
                        icon = Icons.Default.AutoAwesome,
                        title = "Motion Blur",
                        subtitle = "Эффект размытия движения",
                        checked = blur,
                        onChecked = { blur = it }
                    )
                    SettingRow(
                        icon = Icons.Default.Tune,
                        title = "Подготовка устройства",
                        subtitle = "Быстрый переход к системным настройкам",
                        checked = optimize,
                        onChecked = { optimize = it }
                    )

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
                        colors = ButtonDefaults.buttonColors(containerColor = Cyan, contentColor = Night, disabledContainerColor = Color(0xFF26364B))
                    ) {
                        Icon(Icons.Default.PlayArrow, null)
                        Spacer(Modifier.width(8.dp))
                        Text("ЗАПУСТИТЬ ИГРУ", fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    }
                    Text(
                        "Важно: приложение не может принудительно менять FPS или графику другой игры. Motion Blur пока отображается как настройка интерфейса и не накладывает эффект на игру.",
                        color = Muted, fontSize = 10.sp, lineHeight = 15.sp,
                        modifier = Modifier.padding(top = 12.dp, bottom = 18.dp)
                    )
                }

                if (showPicker) {
                    AlertDialog(
                        onDismissRequest = { showPicker = false },
                        title = { Text("Выбери игру") },
                        text = {
                            if (apps.isEmpty()) Text("Не удалось найти приложения с ярлыками запуска.")
                            else LazyColumn(Modifier.heightIn(max = 360.dp)) {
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
                                        Text(app.label, modifier = Modifier.weight(1f))
                                        if (selected?.packageName == app.packageName) Icon(Icons.Default.Check, null, tint = Cyan)
                                    }
                                }
                            }
                        },
                        confirmButton = {
                            TextButton(onClick = { apps = loadApps() }) { Text("Обновить") }
                        },
                        dismissButton = {
                            TextButton(onClick = { showPicker = false }) { Text("Закрыть") }
                        },
                        containerColor = Panel
                    )
                }
            }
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
private fun SettingRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onChecked: (Boolean) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Panel.copy(alpha = .9f)),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, null, tint = Cyan, modifier = Modifier.size(23.dp))
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Text(subtitle, color = Muted, fontSize = 11.sp, modifier = Modifier.padding(top = 3.dp))
            }
            Switch(checked = checked, onCheckedChange = onChecked)
        }
    }
}
