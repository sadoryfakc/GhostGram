package com.ghostgram.app

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.Image
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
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
    val prefs = remember { context.getSharedPreferences("ghostgram", Context.MODE_PRIVATE) }
    var page by remember { mutableStateOf("Главная") }
    var stars by remember { mutableFloatStateOf(prefs.getInt("visual_stars", 1250).toFloat()) }
    var ghostMode by remember { mutableStateOf(prefs.getBoolean("ghost_mode", false)) }
    var theme by remember { mutableStateOf(prefs.getString("theme", "Фиолетовый неон") ?: "Фиолетовый неон") }
    var giftName by remember { mutableStateOf(prefs.getString("gift_name", "Корона призрака") ?: "Корона призрака") }
    var rarity by remember { mutableStateOf(prefs.getString("gift_rarity", "Эпический") ?: "Эпический") }
    var effect by remember { mutableStateOf(prefs.getString("gift_effect", "Сияние") ?: "Сияние") }
    var collection by remember { mutableStateOf(prefs.getStringSet("collection", emptySet())?.toList() ?: emptyList()) }
    var plugins by remember { mutableStateOf(prefs.getStringSet("plugins", setOf("Переводчик", "Антиспам")) ?: setOf("Переводчик", "Антиспам")) }
    var vaultNote by remember { mutableStateOf(prefs.getString("vault_note", "") ?: "") }
    val pages = listOf("Главная", "Чаты", "Звёзды", "Premium", "Профиль")
    fun save(key: String, value: String) { prefs.edit().putString(key, value).apply() }
    MaterialTheme(colorScheme = darkColorScheme(background = Night, surface = Panel, primary = Purple, secondary = Gold, onBackground = Color.White, onSurface = Color.White)) {
        Scaffold(containerColor = Night, bottomBar = {
            NavigationBar(containerColor = Panel) {
                val icons = listOf(Icons.Default.Home, Icons.Default.Chat, Icons.Default.Star, Icons.Default.Diamond, Icons.Default.Person)
                pages.forEachIndexed { index, name ->
                    NavigationBarItem(selected = page == name, onClick = { page = name }, icon = { Icon(icons[index], name) }, label = { Text(name, fontSize = 10.sp) },
                        colors = NavigationBarItemDefaults.colors(selectedIconColor = Gold, selectedTextColor = Gold, indicatorColor = Purple.copy(alpha = .18f), unselectedIconColor = Muted, unselectedTextColor = Muted))
                }
            }
        }) { padding ->
            Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp)) {
                Row(Modifier.fillMaxWidth().padding(top = 16.dp, bottom = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Image(painter = painterResource(R.drawable.ghostgram_avatar), contentDescription = "GhostGram", modifier = Modifier.size(42.dp).clip(CircleShape), contentScale = androidx.compose.ui.layout.ContentScale.Crop)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text("GhostGram", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        Text("Твой приватный мир", color = Muted, fontSize = 12.sp)
                    }
                    Text("👑", fontSize = 23.sp)
                }
                when (page) {
                    "Главная" -> HomeScreen(ghostMode, { ghostMode = it; prefs.edit().putBoolean("ghost_mode", it).apply() }, { page = it }, stars)
                    "Чаты" -> ChatsScreen()
                    "Звёзды" -> CreatorScreen(stars, { stars = it; prefs.edit().putInt("visual_stars", it.toInt()).apply() },
                        giftName, { giftName = it; save("gift_name", it) }, rarity, { rarity = it; save("gift_rarity", it) },
                        effect, { effect = it; save("gift_effect", it) }, collection,
                        { collection = (collection + it).distinct(); prefs.edit().putStringSet("collection", collection.toSet()).apply() })
                    "Premium" -> PremiumScreen(theme) { theme = it; save("theme", it) }
                    else -> ProfileScreen(collection, plugins, { plugins = it; prefs.edit().putStringSet("plugins", it).apply() }, vaultNote, { vaultNote = it; save("vault_note", it) }, { page = it })
                }
            }
        }
    }
}

@Composable
private fun HomeScreen(ghost: Boolean, onGhost: (Boolean) -> Unit, go: (String) -> Unit, stars: Float) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        item {
            Text("Добро пожаловать 👑", fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text("Настрой свой приватный мир.", color = Muted)
            Spacer(Modifier.height(8.dp))
            Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(20.dp)) {
                Column(Modifier.fillMaxWidth().padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(painter = painterResource(R.drawable.ghostgram_avatar), contentDescription = "GhostGram mascot", modifier = Modifier.size(42.dp).clip(CircleShape), contentScale = androidx.compose.ui.layout.ContentScale.Crop); Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) { Text("Ghost Mode", fontWeight = FontWeight.Bold, fontSize = 18.sp); Text("Локальный переключатель настроек", color = Muted, fontSize = 11.sp) }
                        Switch(checked = ghost, onCheckedChange = onGhost)
                    }
                    Text(if (ghost) "Включён локально" else "Выключен", color = if (ghost) Gold else Muted, fontSize = 12.sp)
                }
            }
            Spacer(Modifier.height(8.dp))
            Text("ТВОИ ИНСТРУМЕНТЫ", color = Purple, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        }
        item { FeatureCard("✨ Ghost AI", "Помощник и переводчик — интерфейс готовится", "Открыть") { go("Профиль") } }
        item { FeatureCard("🎨 Ghost Creator", "Создание звёзд и коллекционных подарков", "Создать") { go("Звёзды") } }
        item { FeatureCard("⭐ Ghost Stars Visual", "%,d декоративных звёзд".format(stars.toInt()), "Настроить") { go("Звёзды") } }
        item { FeatureCard("🎙 Voice Changer", "Панель эффектов и настройки голоса", "Открыть") { go("Профиль") } }
        item { FeatureCard("🧩 Ghost Plugins", "Включай и выключай локальные дополнения", "Открыть") { go("Профиль") } }
        item { FeatureCard("🔐 Ghost Vault", "Локальная заметка в хранилище приложения", "Открыть") { go("Профиль") } }
        item { FeatureCard("🎭 Ghost Premium", "Локальное оформление и темы", "Открыть") { go("Premium") } }
        item { Text("Ghost Mode пока не меняет онлайн-статус Telegram. Реальная приватность появится после подключения Telegram API.", color = Muted, fontSize = 11.sp) }
    }
}

@Composable
private fun FeatureCard(title: String, subtitle: String, action: String, onClick: () -> Unit) {
    Card(Modifier.fillMaxWidth().clickable { onClick() }, colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(17.dp)) {
        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) { Text(title, fontWeight = FontWeight.SemiBold); Text(subtitle, color = Muted, fontSize = 12.sp) }
            Text(action, color = Gold, fontSize = 12.sp)
        }
    }
}

@Composable
private fun CreatorScreen(stars: Float, onStars: (Float) -> Unit, name: String, onName: (String) -> Unit, rarity: String, onRarity: (String) -> Unit,
                          effect: String, onEffect: (String) -> Unit, collection: List<String>, add: (String) -> Unit) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Text("Ghost Creator", fontSize = 25.sp, fontWeight = FontWeight.Bold, color = Gold)
            Text("Создавай локальные звёзды и подарки для своей коллекции.", color = Muted)
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(20.dp)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("⭐", fontSize = 48.sp)
                    Text("%,d".format(stars.toInt()), fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Gold)
                    Text("ДЕКОРАТИВНЫЕ GHOST STARS", color = Muted, fontSize = 10.sp)
                    Slider(value = stars, onValueChange = onStars, valueRange = 0f..20_000_000f)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text("0", color = Muted); Text("20 000 000", color = Muted) }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(1000f, 10000f, 100000f).forEach { amount -> OutlinedButton(onClick = { onStars(amount) }) { Text("%,d".format(amount.toInt())) } }
                    }
                }
            }
        }
        item { Text("Создать подарок", fontSize = 19.sp, fontWeight = FontWeight.Bold) }
        item { OutlinedTextField(value = name, onValueChange = onName, label = { Text("Название подарка") }, modifier = Modifier.fillMaxWidth(), singleLine = true) }
        item { Text("Редкость", color = Gold) }
        item { ChoiceRow(listOf("Обычный", "Редкий", "Эпический", "Легендарный"), rarity, onRarity) }
        item { Text("Эффект", color = Gold) }
        item { ChoiceRow(listOf("Сияние", "Искры", "Неон", "Без эффекта"), effect, onEffect) }
        item { Button(onClick = { if (name.isNotBlank()) add("🎁 $name · $rarity · $effect") }, modifier = Modifier.fillMaxWidth()) { Text("Добавить в мою коллекцию") } }
        item { Text("Моя коллекция", fontSize = 19.sp, fontWeight = FontWeight.Bold) }
        if (collection.isEmpty()) item { Text("Пока пусто. Создай свой первый подарок!", color = Muted) }
        items(collection) { item -> Card(colors = CardDefaults.cardColors(containerColor = Panel), modifier = Modifier.fillMaxWidth()) { Text(item, Modifier.padding(14.dp)) } }
        item { Text("Это декоративные предметы GhostGram, не настоящие Telegram Stars или подарки.", color = Gold, fontSize = 11.sp) }
    }
}

@Composable
private fun ChoiceRow(options: List<String>, selected: String, choose: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        options.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { option -> FilterChip(selected = selected == option, onClick = { choose(option) }, label = { Text(option) }) }
            }
        }
    }
}

private data class DemoMessage(val text: String, val mine: Boolean, val time: String, val deleted: Boolean = false, val revealed: Boolean = false)
private data class DemoChat(val title: String, val preview: String, val time: String, val kind: String, val unread: Int = 0, val pinned: Boolean = false)

@Composable
private fun ChatsScreen() {
    val chats = listOf(
        DemoChat("GhostGram Новости", "Добро пожаловать в GhostGram!", "12:45", "Каналы", 3, true),
        DemoChat("Избранное", "Заметки и сохранённые сообщения", "Вчера", "Личные", 0, true),
        DemoChat("Тестовая группа", "Здесь будут сообщения группы", "Пн", "Группы", 2),
        DemoChat("Ghost AI", "Помогу перевести и разобрать текст", "Вс", "Личные"),
        DemoChat("Идеи GhostGram", "Обсуждение новых функций", "Сб", "Группы", 5)
    )
    var selectedChat by remember { mutableStateOf<String?>(null) }
    var search by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Все") }
    var draft by remember { mutableStateOf("") }
    var messageMenuIndex by remember { mutableIntStateOf(-1) }
    val messages = remember { mutableStateListOf<DemoMessage>(
        DemoMessage("Привет! Это демонстрационный чат GhostGram.", false, "12:40"),
        DemoMessage("Интерфейс будет максимально привычным, как в Telegram.", true, "12:41"),
        DemoMessage("Сообщения пока хранятся только в этом экране.", false, "12:42")
    ) }
    val filteredChats = chats.filter {
        (category == "Все" || it.kind == category) &&
            (it.title.contains(search, ignoreCase = true) || it.preview.contains(search, ignoreCase = true))
    }

    if (selectedChat == null) {
        Column(Modifier.fillMaxSize()) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Чаты", fontSize = 25.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text("✎", fontSize = 23.sp, color = Gold, modifier = Modifier.clickable { category = "Все"; search = "" }.padding(8.dp))
                Text("⋮", fontSize = 25.sp, color = Gold, modifier = Modifier.padding(8.dp))
            }
            OutlinedTextField(
                value = search, onValueChange = { search = it },
                modifier = Modifier.fillMaxWidth(), singleLine = true,
                placeholder = { Text("Поиск сообщений и чатов") },
                leadingIcon = { Text("⌕", fontSize = 22.sp) },
                shape = RoundedCornerShape(24.dp)
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                listOf("Все", "Личные", "Группы", "Каналы").forEach { label ->
                    FilterChip(
                        selected = category == label,
                        onClick = { category = label },
                        label = { Text(label, fontSize = 11.sp) }
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            if (filteredChats.isEmpty()) {
                Column(Modifier.fillMaxWidth().weight(1f), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    Text("⌕", fontSize = 44.sp, color = Muted)
                    Text("Ничего не найдено", fontWeight = FontWeight.SemiBold)
                    Text("Попробуй изменить запрос или категорию", color = Muted, fontSize = 12.sp)
                }
            } else {
                LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    items(filteredChats, key = { it.title }) { chat ->
                        Row(
                            Modifier.fillMaxWidth().clickable { selectedChat = chat.title }.padding(vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(Modifier.size(54.dp).background(Panel, CircleShape), contentAlignment = Alignment.Center) {
                                Image(painter = painterResource(R.drawable.ghostgram_avatar), contentDescription = "Аватар чата", modifier = Modifier.size(54.dp).clip(CircleShape), contentScale = androidx.compose.ui.layout.ContentScale.Crop)
                            }
                            Spacer(Modifier.width(11.dp))
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(chat.title, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f), maxLines = 1)
                                    Text(chat.time, color = Muted, fontSize = 10.sp)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text((if (chat.pinned) "📌 " else "") + chat.preview, color = Muted, fontSize = 12.sp, modifier = Modifier.weight(1f), maxLines = 1)
                                    if (chat.unread > 0) {
                                        Surface(color = Purple, shape = CircleShape) {
                                            Text(chat.unread.toString(), modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp), color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                        HorizontalDivider(color = Panel)
                    }
                }
            }
            Text("Демонстрационные чаты · Telegram пока не подключён", color = Muted, fontSize = 10.sp, modifier = Modifier.padding(vertical = 7.dp))
        }
    } else {
        Column(Modifier.fillMaxSize()) {
            Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("‹", fontSize = 32.sp, color = Gold, modifier = Modifier.clickable { selectedChat = null }.padding(end = 12.dp))
                Image(painter = painterResource(R.drawable.ghostgram_avatar), contentDescription = "Аватар", modifier = Modifier.size(42.dp).clip(CircleShape), contentScale = androidx.compose.ui.layout.ContentScale.Crop)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(selectedChat ?: "", fontWeight = FontWeight.Bold, maxLines = 1)
                    Text("демонстрационный чат", color = Muted, fontSize = 11.sp)
                }
                Text("☎", color = Gold, fontSize = 20.sp, modifier = Modifier.padding(horizontal = 8.dp))
                Text("⋮", color = Gold, fontSize = 22.sp)
            }
            HorizontalDivider(color = Panel)
            LazyColumn(Modifier.weight(1f).fillMaxWidth().padding(vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(messages.size) { index ->
                    val message = messages[index]
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = if (message.mine) Arrangement.End else Arrangement.Start) {
                        Column(
                            Modifier.widthIn(max = 285.dp)
                                .background(if (message.mine) Color(0xFF49306C) else Panel, RoundedCornerShape(18.dp))
                                .combinedClickable(
                                    onClick = {
                                        if (message.deleted) messages[index] = message.copy(revealed = !message.revealed)
                                    },
                                    onLongClick = { if (!message.deleted) messageMenuIndex = index }
                                )
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            if (message.deleted && !message.revealed) {
                                Text("🚫 Сообщение удалено", color = Gold, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                Text("Нажми, чтобы открыть сохранённый текст", color = Muted, fontSize = 10.sp)
                            } else {
                                Text(message.text, fontSize = 14.sp)
                                if (message.deleted) {
                                    Text("Сохранено GhostGram до удаления · нажми, чтобы скрыть", color = Gold, fontSize = 9.sp)
                                }
                            }
                            Text(message.time + if (message.mine) "  ✓✓" else "", color = Muted, fontSize = 9.sp, modifier = Modifier.align(Alignment.End))
                            DropdownMenu(expanded = messageMenuIndex == index, onDismissRequest = { messageMenuIndex = -1 }) {
                                DropdownMenuItem(
                                    text = { Text("Удалить сообщение (демо)") },
                                    onClick = {
                                        messages[index] = message.copy(deleted = true, revealed = false)
                                        messageMenuIndex = -1
                                    }
                                )
                            }
                        }
                    }
                }
            }
            Row(Modifier.fillMaxWidth().padding(bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("＋", fontSize = 25.sp, color = Muted, modifier = Modifier.padding(horizontal = 8.dp))
                OutlinedTextField(
                    value = draft, onValueChange = { draft = it },
                    modifier = Modifier.weight(1f), placeholder = { Text("Сообщение") },
                    shape = RoundedCornerShape(25.dp), singleLine = true
                )
                Spacer(Modifier.width(6.dp))
                Surface(color = Purple, shape = CircleShape, modifier = Modifier.size(44.dp).clickable {
                    if (draft.isNotBlank()) {
                        messages.add(DemoMessage(draft.trim(), true, "Сейчас"))
                        draft = ""
                    }
                }) {
                    Box(contentAlignment = Alignment.Center) { Text("➤", color = Color.White, fontSize = 20.sp) }
                }
            }
            Text("Удержи сообщение → «Удалить сообщение (демо)». Сохранённый текст можно открыть нажатием. Реальный перехват удалений появится после подключения Telegram.", color = Muted, fontSize = 10.sp, modifier = Modifier.padding(bottom = 4.dp))
        }
    }
}

@Composable
private fun PremiumScreen(theme: String, onTheme: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Ghost Premium", fontSize = 25.sp, fontWeight = FontWeight.Bold, color = Gold)
        Text("Локальная персонализация GhostGram. Это не подписка Telegram Premium.", color = Muted)
        Text("Выбери тему", fontWeight = FontWeight.Bold)
        listOf("Фиолетовый неон", "Золотая корона", "Ледяной призрак", "Аметист").forEach { option ->
            Card(Modifier.fillMaxWidth().clickable { onTheme(option) }, colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(16.dp)) {
                Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(if (theme == option) "🔘" else "⚪"); Spacer(Modifier.width(10.dp)); Text(option, Modifier.weight(1f)); if (theme == option) Text("Выбрано", color = Gold)
                }
            }
        }
        Text("Текущая тема: $theme", color = Gold)
        Text("Пока тема сохраняется как настройка. Полное перекрашивание всех экранов будет отдельным этапом.", color = Muted, fontSize = 11.sp)
    }
}

@Composable
private fun ProfileScreen(collection: List<String>, plugins: Set<String>, onPlugins: (Set<String>) -> Unit, note: String, onNote: (String) -> Unit, go: (String) -> Unit) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { Text("Профиль и инструменты", fontSize = 24.sp, fontWeight = FontWeight.Bold) }
        item { Text("Ghost Plugins", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = Gold) }
        items(listOf("Переводчик", "Антиспам", "Ghost AI", "Автоархив", "Конструктор тем")) { plugin ->
            Row(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(14.dp)).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(plugin, Modifier.weight(1f)); Switch(checked = plugins.contains(plugin), onCheckedChange = { enabled -> onPlugins(if (enabled) plugins + plugin else plugins - plugin) })
            }
        }
        item { Text("Ghost Vault", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = Gold) }
        item { OutlinedTextField(value = note, onValueChange = onNote, modifier = Modifier.fillMaxWidth(), label = { Text("Локальная заметка") }, minLines = 3) }
        item { Text("Заметка сохраняется на этом устройстве в настройках приложения. Это базовая локальная заметка, пока не защищённое шифрованное хранилище.", color = Muted, fontSize = 11.sp) }
        item { Text("Voice Changer", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = Gold) }
        item { Text("Эффекты: Demon, Robot, Chipmunk, Alien, Anonymizer, Echo и Custom.", color = Muted) }
        item { Text("Запись, обработка и изменение голоса в звонках ещё не подключены.", color = Gold, fontSize = 11.sp) }
        item { Text("Ghost AI", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = Gold) }
        item { Text("Здесь будет переводчик, пересказ сообщений и помощь с ответами. Для настоящего AI потребуется подключение модели или сервиса.", color = Muted) }
        item { Text("Ghost Achievements", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = Gold) }
        item { Text("Создано подарков: ${collection.size}  ·  Дополнения включены: ${plugins.size}", color = Muted) }
        item { OutlinedButton(onClick = { go("Звёзды") }, modifier = Modifier.fillMaxWidth()) { Text("Открыть Ghost Creator") } }
    }
}
