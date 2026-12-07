package com.ghostgram.app

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Night = Color(0xFF09070F)
private val Panel = Color(0xFF171222)
private val Purple = Color(0xFF9B5CFF)
private val Gold = Color(0xFFFFC857)
private val Muted = Color(0xFFAAA2B8)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { GhostGramApp(this) }
    }
}

@Composable
fun GhostGramApp(context: Context) {
    var page by remember { mutableStateOf("Главная") }
    val prefs = remember { context.getSharedPreferences("ghostgram", Context.MODE_PRIVATE) }
    var stars by remember { mutableFloatStateOf(prefs.getInt("visual_stars", 1250).toFloat()) }
    var ghostMode by remember { mutableStateOf(false) }
    val pages = listOf("Главная", "Чаты", "Звёзды", "Premium", "Профиль")
    MaterialTheme(colorScheme = darkColorScheme(background = Night, surface = Panel, primary = Purple, secondary = Gold, onBackground = Color.White, onSurface = Color.White)) {
        Scaffold(
            containerColor = Night,
            bottomBar = {
                NavigationBar(containerColor = Panel) {
                    val icons = listOf(Icons.Default.Home, Icons.Default.Chat, Icons.Default.Star, Icons.Default.Diamond, Icons.Default.Person)
                    pages.forEachIndexed { index, name ->
                        NavigationBarItem(
                            selected = page == name,
                            onClick = { page = name },
                            icon = { Icon(icons[index], contentDescription = name) },
                            label = { Text(name, fontSize = 10.sp) },
                            colors = NavigationBarItemDefaults.colors(selectedIconColor = Gold, selectedTextColor = Gold, indicatorColor = Purple.copy(alpha = .18f), unselectedIconColor = Muted, unselectedTextColor = Muted)
                        )
                    }
                }
            }
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 18.dp)) {
                Row(Modifier.fillMaxWidth().padding(top = 18.dp, bottom = 18.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(42.dp).background(Purple.copy(alpha = .18f), CircleShape), contentAlignment = Alignment.Center) { Text("👻", fontSize = 25.sp) }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("GhostGram", fontSize = 23.sp, fontWeight = FontWeight.Bold)
                        Text("Твой приватный мир", color = Muted, fontSize = 12.sp)
                    }
                    Icon(Icons.Default.Search, null, tint = Gold, modifier = Modifier.size(26.dp))
                }
                when (page) {
                    "Главная" -> HomeScreen(ghostMode, { ghostMode = it }, { page = it }, stars)
                    "Чаты" -> SimpleScreen("Мои чаты", "Здесь появятся Telegram-чаты после подключения официального API.", Icons.Default.Chat)
                    "Звёзды" -> StarsScreen(stars) {
                        stars = it
                        prefs.edit().putInt("visual_stars", it.toInt()).apply()
                    }
                    "Premium" -> SimpleScreen("Ghost Premium", "Локальные темы, оформление и быстрые действия. Это не Telegram Premium.", Icons.Default.Diamond)
                    else -> SimpleScreen("Профиль", "Твой профиль GhostGram и коллекция Ghost Creator.", Icons.Default.Person)
                }
            }
        }
    }
}

@Composable
private fun HomeScreen(ghostMode: Boolean, onGhostChange: (Boolean) -> Unit, navigate: (String) -> Unit, stars: Float) {
    Text("Добро пожаловать 👑", fontSize = 25.sp, fontWeight = FontWeight.Bold)
    Text("Управляй приватностью и своим стилем.", color = Muted)
    Spacer(Modifier.height(18.dp))
    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(22.dp)) {
        Column(Modifier.fillMaxWidth().padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("👻", fontSize = 30.sp)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("Ghost Mode", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text("Переключатель интерфейса", color = Muted, fontSize = 12.sp)
                }
                Switch(checked = ghostMode, onCheckedChange = onGhostChange)
            }
            Text(if (ghostMode) "Режим включён в интерфейсе" else "Режим выключен", color = if (ghostMode) Gold else Muted)
        }
    }
    Spacer(Modifier.height(16.dp))
    Text("ТВОИ ИНСТРУМЕНТЫ", color = Purple, fontWeight = FontWeight.Bold, fontSize = 12.sp)
    Spacer(Modifier.height(8.dp))
    FeatureCard("✨  Ghost AI", "Переводчик и помощник — следующий этап", "Скоро")
    FeatureCard("🎨  Ghost Creator", "Создавай декоративные звёзды и подарки", "Открыть") { navigate("Звёзды") }
    FeatureCard("⭐  Ghost Stars Visual", stars.toInt().toString() + " декоративных звёзд", "Настроить") { navigate("Звёзды") }
    FeatureCard("💬  Мои чаты", "Подключение Telegram — отдельный этап", "Открыть") { navigate("Чаты") }
    Spacer(Modifier.height(12.dp))
    Text("Ghost Mode пока меняет только локальный интерфейс и не скрывает статус в Telegram.", color = Muted, fontSize = 11.sp)
}

@Composable
private fun FeatureCard(title: String, subtitle: String, action: String, onClick: () -> Unit = {}) {
    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp).clickable(onClick = onClick), colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
        Row(Modifier.fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.SemiBold)
                Text(subtitle, color = Muted, fontSize = 12.sp)
            }
            Text(action, color = Gold, fontSize = 12.sp)
        }
    }
}

@Composable
private fun StarsScreen(stars: Float, onStarsChange: (Float) -> Unit) {
    Text("Ghost Stars", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Gold)
    Text("Визуальные звёзды для твоего профиля", color = Muted)
    Spacer(Modifier.height(18.dp))
    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(22.dp)) {
        Column(Modifier.fillMaxWidth().padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("⭐", fontSize = 54.sp)
            Text("%,d".format(stars.toInt()), fontSize = 30.sp, fontWeight = FontWeight.Bold, color = Gold)
            Text("ДЕКОРАТИВНЫЕ GHOST STARS", color = Muted, fontSize = 10.sp)
            Spacer(Modifier.height(16.dp))
            Slider(value = stars, onValueChange = onStarsChange, valueRange = 0f..20_000_000f, colors = SliderDefaults.colors(thumbColor = Gold, activeTrackColor = Purple))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("0", color = Muted, fontSize = 11.sp)
                Text("20 000 000", color = Muted, fontSize = 11.sp)
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(1000f, 10000f, 100000f).forEach { amount ->
                    OutlinedButton(onClick = { onStarsChange(amount) }) { Text(amount.toInt().toString()) }
                }
            }
        }
    }
    Spacer(Modifier.height(14.dp))
    Text("Ghost Creator", fontSize = 20.sp, fontWeight = FontWeight.Bold)
    Text("Создание декоративных подарков и коллекции добавим следующим этапом.", color = Muted)
    Spacer(Modifier.height(12.dp))
    Text("Это не настоящие Telegram Stars и не влияет на баланс Telegram.", color = Gold, fontSize = 12.sp)
}

@Composable
private fun SimpleScreen(title: String, description: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Spacer(Modifier.height(35.dp))
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, null, tint = Purple, modifier = Modifier.size(54.dp))
            Spacer(Modifier.height(16.dp))
            Text(title, fontSize = 25.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text(description, color = Muted)
        }
    }
}