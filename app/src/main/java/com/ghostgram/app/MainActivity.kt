package com.ghostgram.app

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import org.json.JSONObject

private data class GhostPalette(val background: Color, val panel: Color, val accent: Color, val highlight: Color, val muted: Color)
private val LocalGhostPalette = androidx.compose.runtime.staticCompositionLocalOf {
    GhostPalette(Color(0xFF09070F), Color(0xFF171222), Color(0xFF9B5CFF), Color(0xFFFFC857), Color(0xFFAAA2B8))
}
private val Night: Color @Composable get() = LocalGhostPalette.current.background
private val Panel: Color @Composable get() = LocalGhostPalette.current.panel
private val Purple: Color @Composable get() = LocalGhostPalette.current.accent
private val Gold: Color @Composable get() = LocalGhostPalette.current.highlight
private val Muted: Color @Composable get() = LocalGhostPalette.current.muted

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
    var ghostMode by remember { mutableStateOf(prefs.getBoolean("ghost_mode", false)) }
    var theme by remember { mutableStateOf(prefs.getString("theme", "Фиолетовый неон") ?: "Фиолетовый неон") }
    var plugins by remember { mutableStateOf(prefs.getStringSet("plugins", setOf("Переводчик", "Антиспам")) ?: setOf("Переводчик", "Антиспам")) }
    var pluginRepos by remember { mutableStateOf(prefs.getStringSet("plugin_repos", emptySet()) ?: emptySet()) }
    var vaultNote by remember { mutableStateOf(prefs.getString("vault_note", "") ?: "") }
    var deletedArchiveEnabled by remember { mutableStateOf(prefs.getBoolean("deleted_archive_enabled", true)) }
    val palette = when (theme) {
        "Telegram Blue" -> GhostPalette(Color(0xFF17212B), Color(0xFF202B36), Color(0xFF5288C1), Color(0xFF6AB2F2), Color(0xFF9EADB9))
        "Midnight Black" -> GhostPalette(Color(0xFF050505), Color(0xFF151515), Color(0xFF777777), Color(0xFFE0E0E0), Color(0xFF999999))
        "Emerald" -> GhostPalette(Color(0xFF07130F), Color(0xFF10251D), Color(0xFF26A879), Color(0xFFB4E6C9), Color(0xFF9CB7AA))
        "Rose" -> GhostPalette(Color(0xFF180C14), Color(0xFF291522), Color(0xFFD45B9B), Color(0xFFFFB4D6), Color(0xFFC0A0B1))
        "Ocean" -> GhostPalette(Color(0xFF07121C), Color(0xFF102536), Color(0xFF269CCB), Color(0xFF8EDCFF), Color(0xFF9AB7C7))
        "Gold" -> GhostPalette(Color(0xFF151006), Color(0xFF28200F), Color(0xFFC18A27), Color(0xFFFFD978), Color(0xFFB7A98A))
        else -> GhostPalette(Color(0xFF09070F), Color(0xFF171222), Color(0xFF9B5CFF), Color(0xFFFFC857), Color(0xFFAAA2B8))
    }
    fun save(key: String, value: String) { prefs.edit().putString(key, value).apply() }
    CompositionLocalProvider(LocalGhostPalette provides palette) {
        MaterialTheme(colorScheme = darkColorScheme(background = palette.background, surface = palette.panel, primary = palette.accent, secondary = palette.highlight, onBackground = Color.White, onSurface = Color.White)) {
            Scaffold(containerColor = Night, bottomBar = {
                NavigationBar(containerColor = Panel) {
                    val pages = listOf("Главная", "Контакты", "Настройки")
                    val icons = listOf(Icons.Default.Chat, Icons.Default.People, Icons.Default.Settings)
                    pages.forEachIndexed { index, name ->
                        NavigationBarItem(selected = page == name || (name == "Главная" && page == "Ghost Hub"), onClick = { page = name }, icon = { Icon(icons[index], name) }, label = { Text(name, fontSize = 10.sp) },
                            colors = NavigationBarItemDefaults.colors(selectedIconColor = Gold, selectedTextColor = Gold, indicatorColor = Purple.copy(alpha = .18f), unselectedIconColor = Muted, unselectedTextColor = Muted))
                    }
                }
            }) { padding ->
                Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 12.dp)) {
                    Row(Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            onClick = { page = "Ghost Hub" },
                            color = Panel,
                            shape = RoundedCornerShape(24.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(Modifier.padding(horizontal = 10.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                                Image(painter = painterResource(R.drawable.ghostgram_avatar), contentDescription = "GhostGram", modifier = Modifier.size(38.dp).clip(CircleShape), contentScale = androidx.compose.ui.layout.ContentScale.Crop)
                                Spacer(Modifier.width(10.dp))
                                Column(Modifier.weight(1f)) {
                                    Text("GhostGram", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                    Text(if (page == "Ghost Hub") "Дополнительные функции" else "Кнопка GhostGram · настройки и функции", color = Muted, fontSize = 10.sp)
                                }
                                Icon(Icons.Default.Extension, "Открыть GhostGram", tint = Gold)
                            }
                        }
                    }
                    when (page) {
                        "Главная" -> ChatsScreen(context, deletedArchiveEnabled)
                        "Чаты" -> ChatsScreen(context, deletedArchiveEnabled)
                        "Ghost Hub" -> GhostHubScreen(
                            ghostMode, { ghostMode = it; prefs.edit().putBoolean("ghost_mode", it).apply() },
                            { page = it }, plugins, { plugins = it; prefs.edit().putStringSet("plugins", it).apply() },
                            vaultNote, { vaultNote = it; save("vault_note", it) }
                        )
                        "Рынок" -> GiftMarketScreen()
                        "Плагины" -> PluginCatalogScreen(plugins, { plugins = it; prefs.edit().putStringSet("plugins", it).apply() }, pluginRepos, { pluginRepos = it; prefs.edit().putStringSet("plugin_repos", it).apply() })
                        "Вход в Telegram" -> TelegramLoginScreen()
                        "Удалённые сообщения" -> DeletedMessagesScreen(context, deletedArchiveEnabled, { enabled -> deletedArchiveEnabled = enabled; prefs.edit().putBoolean("deleted_archive_enabled", enabled).apply() })
                        "Контакты" -> ContactsScreen()
                        "AyuGram" -> AyuGramSettingsScreen(ghostMode, { ghostMode = it; prefs.edit().putBoolean("ghost_mode", it).apply() }, deletedArchiveEnabled, { deletedArchiveEnabled = it; prefs.edit().putBoolean("deleted_archive_enabled", it).apply() }, theme, { theme = it; save("theme", it) })
                        "Настройки" -> AyuGramSettingsScreen(ghostMode, { ghostMode = it; prefs.edit().putBoolean("ghost_mode", it).apply() }, deletedArchiveEnabled, { deletedArchiveEnabled = it; prefs.edit().putBoolean("deleted_archive_enabled", it).apply() }, theme, { theme = it; save("theme", it) })
                        "Темы" -> AyuGramSettingsScreen(ghostMode, { ghostMode = it; prefs.edit().putBoolean("ghost_mode", it).apply() }, deletedArchiveEnabled, { deletedArchiveEnabled = it; prefs.edit().putBoolean("deleted_archive_enabled", it).apply() }, theme, { theme = it; save("theme", it) })
                    }
                }
            }
        }
    }
}

@Composable
private fun GhostHubScreen(
    ghost: Boolean, onGhost: (Boolean) -> Unit, go: (String) -> Unit,
    plugins: Set<String>, onPlugins: (Set<String>) -> Unit, note: String, onNote: (String) -> Unit
) {
    @Composable
    fun HubRow(icon: String, title: String, subtitle: String, route: String, tag: String? = null) {
        Row(
            Modifier.fillMaxWidth().clickable { go(route) }.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.size(42.dp).background(Purple.copy(alpha = .14f), RoundedCornerShape(13.dp)), contentAlignment = Alignment.Center) {
                Text(icon, fontSize = 21.sp)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(title, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Text(subtitle, color = Muted, fontSize = 11.sp)
            }
            if (tag != null) {
                Surface(color = Gold.copy(alpha = .14f), shape = RoundedCornerShape(20.dp)) {
                    Text(tag, color = Gold, fontSize = 9.sp, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                }
            }
            Spacer(Modifier.width(5.dp))
            Text("›", color = Muted, fontSize = 24.sp)
        }
    }
    @Composable
    fun HubGroup(title: String, content: @Composable ColumnScope.() -> Unit) {
        Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
            Text(title, color = Gold, fontWeight = FontWeight.Bold, fontSize = 11.sp, modifier = Modifier.padding(start = 5.dp, bottom = 7.dp, top = 7.dp))
            Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
                Column(content = content)
            }
        }
    }
    LazyColumn(verticalArrangement = Arrangement.spacedBy(11.dp), contentPadding = PaddingValues(bottom = 22.dp)) {
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(22.dp)) {
                Column(Modifier.fillMaxWidth().padding(17.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(painter = painterResource(R.drawable.ghostgram_avatar), contentDescription = "GhostGram", modifier = Modifier.size(58.dp).clip(CircleShape), contentScale = androidx.compose.ui.layout.ContentScale.Crop)
                        Spacer(Modifier.width(13.dp))
                        Column(Modifier.weight(1f)) {
                            Text("GHOSTGRAM", color = Gold, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
                            Text("Центр расширенных возможностей", color = Muted, fontSize = 11.sp)
                        }
                        Surface(color = Purple.copy(alpha = .18f), shape = RoundedCornerShape(20.dp)) {
                            Text("HUB", color = Purple, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                        }
                    }
                    Spacer(Modifier.height(13.dp))
                    Text("Настраивай Telegram-подобный клиент под себя: приватность, оформление, инструменты и дополнения — в одном месте.", fontSize = 12.sp, color = Muted)
                }
            }
        }
        item {
            HubGroup("ПРИВАТНОСТЬ И СООБЩЕНИЯ") {
                Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("👻", fontSize = 22.sp)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Ghost Mode", fontWeight = FontWeight.SemiBold)
                        Text("Локальный переключатель; Telegram-статус пока не меняется", color = Muted, fontSize = 10.sp)
                    }
                    Switch(checked = ghost, onCheckedChange = onGhost)
                }
                HorizontalDivider(color = Muted.copy(alpha = .12f), modifier = Modifier.padding(horizontal = 12.dp))
                HubRow("🛡️", "Ghost Privacy", "Настройки приватности и видимости", "Настройки")
                HorizontalDivider(color = Muted.copy(alpha = .12f), modifier = Modifier.padding(horizontal = 12.dp))
                HubRow("📱", "Войти в Telegram", "Подключение аккаунта по номеру телефона", "Вход в Telegram", "SETUP")
                HorizontalDivider(color = Muted.copy(alpha = .12f), modifier = Modifier.padding(horizontal = 12.dp))
                HubRow("🗑️", "Удалённые сообщения", "Архив сообщений, удалённых после сохранения", "Удалённые сообщения", "BETA")
                HorizontalDivider(color = Muted.copy(alpha = .12f), modifier = Modifier.padding(horizontal = 12.dp))
                HubRow("💬", "Настройки чатов", "Вид сообщений, папки и список диалогов", "Настройки")
            }
        }
        item {
            HubGroup("ПОДАРКИ И TELEGRAM STARS") {
                HubRow("🎁", "Рынок подарков", "Визуальная витрина и простой список", "Рынок", "КАТАЛОГ")
                HorizontalDivider(color = Muted.copy(alpha = .12f), modifier = Modifier.padding(horizontal = 12.dp))
                HubRow("⭐", "Telegram Stars", "Реальный баланс и операции после подключения", "Рынок")
                HorizontalDivider(color = Muted.copy(alpha = .12f), modifier = Modifier.padding(horizontal = 12.dp))
                HubRow("🎨", "Ghost Creator", "Создание локальных визуальных подарков и коллекции", "Настройки")
                HorizontalDivider(color = Muted.copy(alpha = .12f), modifier = Modifier.padding(horizontal = 12.dp))
                HubRow("🏆", "Коллекция и достижения", "Твои локальные предметы и прогресс", "Настройки")
            }
        }
        item {
            HubGroup("ПЕРСОНАЛИЗАЦИЯ") {
                HubRow("🎨", "Темы и оформление", "Цветовые схемы всего приложения", "Темы", "THEME STUDIO")
                HorizontalDivider(color = Muted.copy(alpha = .12f), modifier = Modifier.padding(horizontal = 12.dp))
            }
        }
        item {
            HubGroup("УМНЫЕ ИНСТРУМЕНТЫ") {
                HubRow("🤖", "Ghost AI", "Переводчик, пересказ и помощь с ответами", "Настройки")
                HorizontalDivider(color = Muted.copy(alpha = .12f), modifier = Modifier.padding(horizontal = 12.dp))
                HubRow("🔊", "Voice Changer", "Эффекты голоса и предварительное прослушивание", "Настройки")
                HorizontalDivider(color = Muted.copy(alpha = .12f), modifier = Modifier.padding(horizontal = 12.dp))
                HubRow("🧩", "Ghost Plugins", "Каталог, категории, репозитории и управление модулями", "Плагины")
                HorizontalDivider(color = Muted.copy(alpha = .12f), modifier = Modifier.padding(horizontal = 12.dp))
                HubRow("🔐", "Ghost Vault", "Локальные заметки и личное хранилище", "Настройки")
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.fillMaxWidth().padding(14.dp)) {
                    Text("GHOST VAULT", color = Gold, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    OutlinedTextField(value = note, onValueChange = onNote, modifier = Modifier.fillMaxWidth(), label = { Text("Локальная заметка") }, minLines = 2)
                    Text("Заметка хранится на устройстве; шифрование ещё не реализовано.", color = Muted, fontSize = 10.sp)
                }
            }
        }
        item {
            Text("Некоторые разделы пока являются подготовленными интерфейсами. Реальные Telegram Stars, подарки, статусы, сообщения и вход появятся только после подключения официального Telegram API.", color = Muted, fontSize = 10.sp, modifier = Modifier.padding(horizontal = 4.dp))
        }
    }
}


private data class GhostPluginInfo(val id: String, val name: String, val description: String, val category: String, val version: String, val permissions: String)

@Composable
private fun PluginCatalogScreen(plugins: Set<String>, onPlugins: (Set<String>) -> Unit, repositories: Set<String>, onRepositories: (Set<String>) -> Unit) {
    val catalog = listOf(
        GhostPluginInfo("translator", "Переводчик", "Перевод выбранного текста.", "Инструменты", "1.0.0", "Только выбранный текст"),
        GhostPluginInfo("anti_spam", "Антиспам", "Подсветка подозрительных ссылок и повторов.", "Безопасность", "1.0.0", "Локальный анализ текста"),
        GhostPluginInfo("ghost_ai", "Ghost AI", "Пересказ и помощь с формулировками.", "Инструменты", "0.9.0", "Только выбранный текст"),
        GhostPluginInfo("chat_tweaks", "Chat Tweaks", "Дополнительные настройки списка чатов.", "Оформление", "1.0.0", "Настройки интерфейса"),
        GhostPluginInfo("media_tools", "Media Tools", "Действия с выбранными медиафайлами.", "Медиа", "0.8.0", "Только выбранные файлы"),
        GhostPluginInfo("smart_archive", "Smart Archive", "Сортировка локальных заметок и архивов.", "Инструменты", "1.0.0", "Локальное хранилище GhostGram")
    )
    var category by remember { mutableStateOf("Все") }
    var repoUrl by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf<GhostPluginInfo?>(null) }
    val categories = listOf("Все", "Инструменты", "Безопасность", "Оформление", "Медиа")
    val shown = catalog.filter { category == "Все" || it.category == category }
    if (selected != null) {
        val plugin = selected
        Column(Modifier.fillMaxSize()) {
            Text("‹ Каталог плагинов", color = Gold, modifier = Modifier.clickable { selected = null }.padding(vertical = 10.dp))
            Text(plugin?.name.orEmpty(), fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text("Версия " + plugin?.version + " · " + plugin?.category, color = Muted, fontSize = 12.sp)
            Spacer(Modifier.height(12.dp))
            Text(plugin?.description.orEmpty())
            Spacer(Modifier.height(16.dp))
            Text("ЗАПРАШИВАЕМЫЕ ДОСТУПЫ", color = Gold, fontWeight = FontWeight.Bold, fontSize = 11.sp)
            Text(plugin?.permissions.orEmpty(), color = Muted, fontSize = 13.sp)
            Spacer(Modifier.height(18.dp))
            Text("Каталог пока содержит локальные демонстрационные модули. Загрузка и запуск стороннего кода ещё не включены.", color = Muted, fontSize = 11.sp)
            Spacer(Modifier.height(12.dp))
            Button(onClick = { val n = plugin?.name.orEmpty(); onPlugins(if (plugins.contains(n)) plugins - n else plugins + n) }, colors = ButtonDefaults.buttonColors(containerColor = Purple)) {
                Text(if (plugins.contains(plugin?.name.orEmpty())) "Отключить модуль" else "Включить модуль")
            }
        }
        return
    }
    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 24.dp)) {
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(20.dp)) {
                Column(Modifier.fillMaxWidth().padding(15.dp)) {
                    Text("GHOST PLUGINS", color = Gold, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                    Text("Модули, расширения и источники дополнений", color = Muted, fontSize = 11.sp)
                    Spacer(Modifier.height(10.dp))
                    Text(plugins.size.toString() + " включено · " + catalog.size + " в каталоге", color = Gold, fontSize = 11.sp)
                }
            }
        }
        item {
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                categories.forEach { item -> FilterChip(selected = category == item, onClick = { category = item }, label = { Text(item) }) }
            }
        }
        items(shown, key = { it.id }) { p ->
            Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth().clickable { selected = p }) {
                Row(Modifier.padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(42.dp).background(Purple.copy(alpha = .16f), RoundedCornerShape(13.dp)), contentAlignment = Alignment.Center) {
                        Text(when(p.category) { "Безопасность" -> "🛡️"; "Оформление" -> "🎨"; "Медиа" -> "🎬"; else -> "🧩" }, fontSize = 20.sp)
                    }
                    Spacer(Modifier.width(11.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(p.name, fontWeight = FontWeight.SemiBold)
                        Text(p.description, color = Muted, fontSize = 10.sp, maxLines = 2)
                        Text("v" + p.version + " · " + p.category, color = Gold, fontSize = 9.sp)
                    }
                    Switch(checked = plugins.contains(p.name), onCheckedChange = { onPlugins(if (it) plugins + p.name else plugins - p.name) })
                }
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.fillMaxWidth().padding(14.dp)) {
                    Text("РЕПОЗИТОРИИ ПЛАГИНОВ", color = Gold, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    Text("Добавляй HTTPS-источники для будущей синхронизации каталога.", color = Muted, fontSize = 10.sp)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(value = repoUrl, onValueChange = { repoUrl = it }, modifier = Modifier.fillMaxWidth(), singleLine = true, label = { Text("HTTPS URL репозитория") })
                    Button(onClick = {
                        val url = repoUrl.trim()
                        if (url.startsWith("https://") && url.length > 12) { onRepositories(repositories + url); repoUrl = ""; message = "Источник сохранён на устройстве" }
                        else message = "Нужен корректный HTTPS-адрес"
                    }, colors = ButtonDefaults.buttonColors(containerColor = Purple)) { Text("Добавить источник") }
                    if (message.isNotBlank()) Text(message, color = Gold, fontSize = 10.sp)
                    repositories.forEach { url ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(url, Modifier.weight(1f), color = Muted, fontSize = 10.sp, maxLines = 2)
                            IconButton(onClick = { onRepositories(repositories - url) }) { Icon(Icons.Default.Delete, contentDescription = "Удалить источник", tint = Muted) }
                        }
                    }
                    Text("Сейчас URL сохраняются локально. Скачивание, SHA-256-проверка и установка будут отдельным этапом.", color = Muted, fontSize = 10.sp)
                }
            }
        }
        item { Text("Перед установкой расширение должно показывать автора, версию, совместимость, контрольную сумму и запрашиваемые разрешения.", color = Muted, fontSize = 10.sp) }
    }
}

private fun saveDeletedMessage(context: Context, chat: String, message: String) {
    val prefs = context.getSharedPreferences("ghostgram", Context.MODE_PRIVATE)
    val existing = runCatching { JSONArray(prefs.getString("deleted_messages", "[]")) }.getOrElse { JSONArray() }
    existing.put(JSONObject().put("chat", chat).put("message", message).put("saved_at", System.currentTimeMillis()))
    prefs.edit().putString("deleted_messages", existing.toString()).apply()
}

@Composable
private fun DeletedMessagesScreen(context: Context, enabled: Boolean, onEnabled: (Boolean) -> Unit) {
    val prefs = remember(context) { context.getSharedPreferences("ghostgram", Context.MODE_PRIVATE) }
    var refresh by remember { mutableIntStateOf(0) }
    val archived = remember(refresh) {
        runCatching {
            val array = JSONArray(prefs.getString("deleted_messages", "[]"))
            List(array.length()) { index ->
                val item = array.getJSONObject(index)
                Triple(item.optString("chat"), item.optString("message"), item.optLong("saved_at"))
            }.reversed()
        }.getOrDefault(emptyList())
    }
    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(bottom = 24.dp)) {
        item {
            Text("Удалённые сообщения", fontSize = 25.sp, fontWeight = FontWeight.Bold)
            Text("Локальный архив GhostGram", color = Muted, fontSize = 12.sp)
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
                Row(Modifier.fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Сохранять сообщения в демо-чатах", fontWeight = FontWeight.SemiBold)
                        Text("Копия сохраняется на устройстве до отметки удаления", color = Muted, fontSize = 11.sp)
                    }
                    Switch(checked = enabled, onCheckedChange = onEnabled)
                }
            }
        }
        item { Text("СОХРАНЁННЫЕ СООБЩЕНИЯ · ${archived.size}", color = Gold, fontWeight = FontWeight.Bold, fontSize = 11.sp) }
        if (archived.isEmpty()) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
                    Column(Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("🗑️", fontSize = 44.sp)
                        Text("Архив пока пуст", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text("Открой демонстрационный чат, удержи входящее сообщение и выбери «Удалить сообщение». Если архив включён, копия появится здесь.", color = Muted, fontSize = 12.sp)
                    }
                }
            }
        } else {
            items(archived.size) { index ->
                val entry = archived[index]
                Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(16.dp)) {
                    Column(Modifier.fillMaxWidth().padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(entry.first, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                            Text(java.text.SimpleDateFormat("dd.MM.yy HH:mm", java.util.Locale.getDefault()).format(java.util.Date(entry.third)), color = Muted, fontSize = 10.sp)
                        }
                        Spacer(Modifier.height(7.dp))
                        Text(entry.second, fontSize = 14.sp)
                        Text("Локальная копия до удаления", color = Gold, fontSize = 10.sp, modifier = Modifier.padding(top = 6.dp))
                    }
                }
            }
        }
        item {
            Text("Архив сохраняет только сообщения из локального демонстрационного чата, которые GhostGram успел записать до отметки удаления. Автоматический перехват удалений в Telegram требует подключения аккаунта и пока не реализован.", color = Muted, fontSize = 11.sp)
        }
    }
}


@Composable
private fun ContactsScreen() {
    val contacts = listOf(
        Triple("Александр", "Был недавно", "А"),
        Triple("Мария", "В сети в демо-режиме", "М"),
        Triple("GhostGram Новости", "Канал · обновления проекта", "G"),
        Triple("Команда GhostGram", "Группа · идеи и предложения", "К"),
        Triple("Избранное", "Личные заметки", "★")
    )
    var query by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf<String?>(null) }
    val visible = contacts.filter { it.first.contains(query, ignoreCase = true) }
    if (selected != null) {
        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("‹ Назад", color = Gold, modifier = Modifier.clickable { selected = null }.padding(8.dp))
                Text("Контакт", fontSize = 21.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(36.dp))
            Box(Modifier.size(92.dp).background(Purple.copy(alpha = .2f), CircleShape), contentAlignment = Alignment.Center) {
                Text(contacts.first { it.first == selected }.third, color = Gold, fontSize = 38.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(12.dp))
            Text(selected ?: "", fontSize = 23.sp, fontWeight = FontWeight.Bold)
            Text("Профиль-пример · данные Telegram ещё не подключены", color = Muted, fontSize = 11.sp)
            Spacer(Modifier.height(22.dp))
            Button(onClick = { selected = null }, colors = ButtonDefaults.buttonColors(containerColor = Purple)) {
                Text("Вернуться к контактам")
            }
        }
    } else {
        Column(Modifier.fillMaxSize()) {
            Text("Контакты", fontSize = 26.sp, fontWeight = FontWeight.Bold)
            Text("Люди и пространства", color = Muted, fontSize = 12.sp)
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = query, onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth(), singleLine = true,
                placeholder = { Text("Поиск контактов") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) IconButton(onClick = { query = "" }) {
                        Icon(Icons.Default.Close, contentDescription = "Очистить")
                    }
                },
                shape = RoundedCornerShape(24.dp)
            )
            Spacer(Modifier.height(8.dp))
            LazyColumn(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                items(visible, key = { it.first }) { contact ->
                    Row(
                        Modifier.fillMaxWidth().clickable { selected = contact.first }.padding(vertical = 10.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(Modifier.size(50.dp).background(Panel, CircleShape), contentAlignment = Alignment.Center) {
                            Text(contact.third, color = Gold, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(contact.first, fontWeight = FontWeight.SemiBold)
                            Text(contact.second, color = Muted, fontSize = 11.sp)
                        }
                        Icon(Icons.Default.ChevronRight, contentDescription = "Открыть", tint = Muted)
                    }
                    HorizontalDivider(color = Panel)
                }
                if (visible.isEmpty()) item {
                    Text("Контакты не найдены", color = Muted, modifier = Modifier.padding(18.dp))
                }
                item {
                    Text("Это демонстрационные записи. Реальные контакты и статусы появятся после подключения Telegram.", color = Muted, fontSize = 10.sp, modifier = Modifier.padding(vertical = 12.dp))
                }
            }
        }
    }
}

private data class GiftItem(val title: String, val emoji: String, val price: Int, val category: String, val rarity: String)

@Composable
private fun GiftMarketScreen() {
    var visual by remember { mutableStateOf(true) }
    var category by remember { mutableStateOf("Все") }
    var selected by remember { mutableStateOf<GiftItem?>(null) }
    val gifts = listOf(
        GiftItem("Цветочный букет", "💐", 50, "Цветы", "Обычный"),
        GiftItem("Плюшевый мишка", "🧸", 100, "Игрушки", "Обычный"),
        GiftItem("Праздничный торт", "🎂", 150, "Праздник", "Редкий"),
        GiftItem("Королевская корона", "👑", 250, "Украшения", "Эпический"),
        GiftItem("Алмазное кольцо", "💍", 500, "Украшения", "Эпический"),
        GiftItem("Ракета", "🚀", 750, "Особые", "Легендарный"),
        GiftItem("Золотая звезда", "🌟", 1000, "Особые", "Легендарный"),
        GiftItem("Подарочная коробка", "🎁", 200, "Праздник", "Редкий")
    )
    val shown = gifts.filter { category == "Все" || it.category == category }
    if (selected != null) {
        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("‹ Назад", color = Gold, modifier = Modifier.clickable { selected = null }.padding(8.dp))
                Text("Подарок", fontSize = 22.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(35.dp))
            Text(selected!!.emoji, fontSize = 100.sp)
            Text(selected!!.title, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text(selected!!.rarity, color = Purple)
            Text("⭐ " + selected!!.price, color = Gold, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(16.dp))
            Button(onClick = {}, enabled = false) { Text("Покупка станет доступна после подключения Telegram") }
            Text("Пока это демонстрационный каталог. Покупка не списывает звёзды и не выдаёт подарок.", color = Muted, fontSize = 11.sp)
        }
    } else {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                Text("Рынок подарков", fontSize = 26.sp, fontWeight = FontWeight.Bold)
                Text("Каталог подарков и покупки за Telegram Stars", color = Muted, fontSize = 12.sp)
                Spacer(Modifier.height(8.dp))
                Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
                    Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("⭐ Telegram Stars", color = Gold, fontWeight = FontWeight.Bold)
                            Text("Баланс будет загружаться из Telegram", color = Muted, fontSize = 11.sp)
                        }
                        Text("—", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = visual, onClick = { visual = true }, label = { Text("Визуальный рынок") })
                    FilterChip(selected = !visual, onClick = { visual = false }, label = { Text("Простой список") })
                }
            }
            item { Text(if (visual) "ПОДБОРКА ПОДАРКОВ" else "ВСЕ ПОДАРКИ", color = Purple, fontWeight = FontWeight.Bold, fontSize = 11.sp) }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    listOf("Все", "Цветы", "Игрушки", "Праздник", "Украшения", "Особые").forEach { cat ->
                        FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat, fontSize = 10.sp) })
                    }
                }
            }
            if (visual) {
                items(shown.chunked(2)) { pair ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        pair.forEach { gift ->
                            Card(Modifier.weight(1f).clickable { selected = gift }, colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
                                Column(Modifier.fillMaxWidth().padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(gift.emoji, fontSize = 48.sp)
                                    Text(gift.title, fontWeight = FontWeight.SemiBold, maxLines = 1)
                                    Text("⭐ " + gift.price, color = Gold, fontWeight = FontWeight.Bold)
                                    Text(gift.rarity, color = Muted, fontSize = 10.sp)
                                }
                            }
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            } else {
                items(shown) { gift ->
                    Row(Modifier.fillMaxWidth().clickable { selected = gift }.background(Panel, RoundedCornerShape(12.dp)).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(gift.emoji, fontSize = 30.sp)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(gift.title, fontWeight = FontWeight.SemiBold)
                            Text(gift.category + " · " + gift.rarity, color = Muted, fontSize = 11.sp)
                        }
                        Text("⭐ " + gift.price, color = Gold, fontWeight = FontWeight.Bold)
                    }
                }
            }
            item { Text("Важно: названия, изображения и цены здесь демонстрационные, не официальный каталог Telegram. Реальный список, точные цены, баланс и покупка оригинальных подарков будут загружаться через официальный Telegram API после подключения аккаунта.", color = Gold, fontSize = 11.sp) }
        }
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

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ChatsScreen(context: Context, archiveEnabled: Boolean) {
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
        (category == "Все" || (category == "Непрочитанные" && it.unread > 0) || it.kind == category) &&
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
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (search.isNotEmpty()) IconButton(onClick = { search = "" }) {
                        Icon(Icons.Default.Close, contentDescription = "Очистить поиск")
                    }
                },
                shape = RoundedCornerShape(24.dp)
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) {
                listOf("Все", "Непрочитанные", "Личные", "Группы", "Каналы").forEach { label ->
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
                                        if (archiveEnabled && !message.mine) {
                                            saveDeletedMessage(context, selectedChat ?: "Демо-чат", message.text)
                                        }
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
private fun AyuGramSettingsScreen(
    ghostMode: Boolean,
    onGhostMode: (Boolean) -> Unit,
    archiveEnabled: Boolean,
    onArchive: (Boolean) -> Unit,
    theme: String,
    onTheme: (String) -> Unit
) {
    var hideRead by remember { mutableStateOf(false) }
    var hideTyping by remember { mutableStateOf(false) }
    var hideOnline by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(true) }
    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(bottom = 24.dp)) {
        item {
            Text("Настройки GhostGram", fontSize = 26.sp, fontWeight = FontWeight.Bold)
            Text("Дополнительные настройки приватности и поведения клиента", color = Muted, fontSize = 12.sp)
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.fillMaxWidth().padding(15.dp)) {
                    Text("ПРИЗРАЧНЫЙ РЕЖИМ", color = Gold, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    SettingSwitch("Ghost Mode", "Общий переключатель приватных функций", ghostMode, onGhostMode)
                    HorizontalDivider(color = Muted.copy(alpha = .14f))
                    SettingSwitch("Не отправлять отметку о прочтении", "Будет работать только при поддержке Telegram API", hideRead, { hideRead = it })
                    SettingSwitch("Скрывать статус набора текста", "Пока визуальная настройка; требует интеграции", hideTyping, { hideTyping = it })
                    SettingSwitch("Скрывать онлайн-статус", "Не меняет серверный статус без подключения API", hideOnline, { hideOnline = it })
                }
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.fillMaxWidth().padding(15.dp)) {
                    Text("СООБЩЕНИЯ", color = Gold, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    SettingSwitch("Архив удалённых сообщений", "Сохранять локально демо-сообщения до удаления", archiveEnabled, onArchive)
                    SettingSwitch("Подтверждать удаление", "Защита от случайного удаления в интерфейсе", confirmDelete, { confirmDelete = it })
                }
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.fillMaxWidth().padding(15.dp)) {
                    Text("ОФОРМЛЕНИЕ", color = Gold, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    listOf("Фиолетовый неон", "Telegram Blue", "Midnight Black", "Emerald", "Rose", "Ocean", "Gold").forEach { option ->
                        Row(Modifier.fillMaxWidth().clickable { onTheme(option) }.padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(if (theme == option) "🔘" else "⚪")
                            Spacer(Modifier.width(10.dp))
                            Text(option, Modifier.weight(1f))
                            if (theme == option) Text("Выбрано", color = Gold, fontSize = 11.sp)
                        }
                    }
                }
            }
        }
        item {
            Text("Важно: переключатели приватности показаны как интерфейс будущей интеграции. Пока Telegram API не подключён, они не могут менять реальные отметки прочтения, набор текста или онлайн-статус.", color = Muted, fontSize = 11.sp)
        }
    }
}

@Composable
private fun SettingSwitch(title: String, subtitle: String, checked: Boolean, onChecked: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            Text(subtitle, color = Muted, fontSize = 10.sp)
        }
        Switch(checked = checked, onCheckedChange = onChecked)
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
        item { OutlinedButton(onClick = { go("Рынок") }, modifier = Modifier.fillMaxWidth()) { Text("Открыть рынок подарков") } }
    }
}


@Composable
private fun TelegramLoginScreen() {
    var step by remember { mutableStateOf(0) }
    var country by remember { mutableStateOf("Германия") }
    var dialCode by remember { mutableStateOf("+49") }
    var phone by remember { mutableStateOf("") }
    var code by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }
    val countries = listOf("Германия" to "+49", "Россия" to "+7", "Украина" to "+380", "Польша" to "+48", "США" to "+1", "Великобритания" to "+44")

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 18.dp, bottom = 32.dp)
    ) {
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Image(
                    painter = painterResource(R.drawable.ghostgram_avatar),
                    contentDescription = "GhostGram",
                    modifier = Modifier.size(82.dp).clip(CircleShape),
                    contentScale = androidx.compose.ui.layout.ContentScale.Crop
                )
                Text("GHOSTGRAM", color = Gold, fontSize = 25.sp, fontWeight = FontWeight.Black)
                Text("ТВОЙ АККАУНТ. ТВОИ ПРАВИЛА.", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
        }
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Panel),
                shape = RoundedCornerShape(24.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Purple.copy(alpha = .55f))
            ) {
                Column(
                    Modifier.fillMaxWidth().padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(15.dp)
                ) {
                    Text(
                        when (step) { 0 -> "Вход в GhostGram"; 1 -> "Проверка номера"; else -> "Дополнительная защита" },
                        color = Color.White,
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        when (step) {
                            0 -> "Введи номер, который используешь в Telegram. Мы подготовим безопасное подключение."
                            1 -> "Когда подключим Telegram API, сюда будет приходить запрос на ввод кода подтверждения."
                            else -> "Этот шаг понадобится, если в Telegram включён пароль двухэтапной проверки."
                        },
                        color = Muted,
                        fontSize = 13.sp
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        listOf("НОМЕР", "КОД", "2FA").forEachIndexed { index, label ->
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Surface(
                                    color = if (step == index) Purple else Night,
                                    shape = RoundedCornerShape(20.dp),
                                    modifier = Modifier.fillMaxWidth().height(5.dp)
                                ) {}
                                Text(label, color = if (step == index) Gold else Muted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    when (step) {
                        0 -> {
                            Text("СТРАНА", color = Gold, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Box {
                                OutlinedButton(
                                    onClick = { expanded = true },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Text("$country  $dialCode", modifier = Modifier.weight(1f))
                                    Icon(Icons.Default.ArrowDropDown, contentDescription = "Выбрать страну")
                                }
                                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                                    countries.forEach { option ->
                                        DropdownMenuItem(
                                            text = { Text(option.first + "  " + option.second) },
                                            onClick = {
                                                country = option.first
                                                dialCode = option.second
                                                expanded = false
                                            }
                                        )
                                    }
                                }
                            }
                            Text("НОМЕР ТЕЛЕФОНА", color = Gold, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            OutlinedTextField(
                                value = phone,
                                onValueChange = { phone = it.filter { ch -> ch.isDigit() || ch == ' ' || ch == '-' || ch == '(' || ch == ')' } },
                                modifier = Modifier.fillMaxWidth(),
                                placeholder = { Text("123 456 7890") },
                                leadingIcon = { Text(dialCode, color = Gold, modifier = Modifier.padding(start = 8.dp)) },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp)
                            )
                            Button(
                                onClick = { if (phone.count { it.isDigit() } >= 6) step = 1 },
                                modifier = Modifier.fillMaxWidth().height(52.dp),
                                shape = RoundedCornerShape(15.dp)
                            ) { Text("Продолжить", fontWeight = FontWeight.Bold) }
                        }
                        1 -> {
                            OutlinedTextField(
                                value = code,
                                onValueChange = { code = it.filter(Char::isDigit).take(8) },
                                modifier = Modifier.fillMaxWidth(),
                                label = { Text("Код подтверждения") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp)
                            )
                            Button(
                                onClick = { if (code.length >= 4) step = 2 },
                                modifier = Modifier.fillMaxWidth().height(52.dp),
                                shape = RoundedCornerShape(15.dp)
                            ) { Text("Продолжить") }
                            TextButton(onClick = { step = 0 }) { Text("Изменить номер") }
                        }
                        else -> {
                            OutlinedTextField(
                                value = password,
                                onValueChange = { password = it },
                                modifier = Modifier.fillMaxWidth(),
                                label = { Text("Пароль 2FA") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp)
                            )
                            Text("Ввод пароля пока демонстрационный: авторизация ещё не подключена.", color = Gold, fontSize = 11.sp)
                            TextButton(onClick = { step = 1 }) { Text("Назад к коду") }
                        }
                    }
                }
            }
        }
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Night),
                shape = RoundedCornerShape(18.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Gold.copy(alpha = .25f))
            ) {
                Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Shield, contentDescription = null, tint = Gold)
                        Spacer(Modifier.width(8.dp))
                        Text("ТВОЯ БЕЗОПАСНОСТЬ", color = Gold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                    Text(
                        "GhostGram не просит присылать коды или пароль разработчикам. Настоящая проверка будет выполняться напрямую через официальный Telegram API после подключения TDLib.",
                        color = Muted,
                        fontSize = 11.sp
                    )
                    Text("Сейчас это готовый дизайн экранов, а не работающая авторизация: код не отправляется и не проверяется.", color = Gold, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
