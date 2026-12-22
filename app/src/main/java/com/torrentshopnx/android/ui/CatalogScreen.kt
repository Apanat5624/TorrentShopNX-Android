package com.torrentshopnx.android.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.launch
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale

private data class CatalogEntryUi(
    val title: String,
    val category: String,
    val size: String,
    val description: String,
    val cover: String,
    val magnet: String,
    val version: String,
    val sourceUrl: String
)

private class JsonCatalogRepository(private val context: Context) {
    private val prefs = context.getSharedPreferences("catalog_sources", Context.MODE_PRIVATE)
    fun sources(): List<String> = prefs.getStringSet("urls", emptySet()).orEmpty().toList().sorted()
    fun addSource(url: String) {
        val updated = prefs.getStringSet("urls", emptySet()).orEmpty().toMutableSet()
        updated.add(url.trim())
        prefs.edit().putStringSet("urls", updated).apply()
    }
    fun removeSource(url: String) {
        val updated = prefs.getStringSet("urls", emptySet()).orEmpty().toMutableSet()
        updated.remove(url)
        prefs.edit().putStringSet("urls", updated).apply()
    }

    suspend fun load(): List<CatalogEntryUi> = withContext(Dispatchers.IO) {
        val result = mutableListOf<CatalogEntryUi>()
        sources().forEach { address ->
            val connection = (URL(address).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 12000
                readTimeout = 20000
                setRequestProperty("Accept", "application/json")
                setRequestProperty("User-Agent", "TorrentShopNX-Android/0.1")
            }
            try {
                if (connection.responseCode !in 200..299) throw IllegalStateException("HTTP ${connection.responseCode}: $address")
                val body = connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                val array = when {
                    body.trimStart().startsWith("[") -> JSONArray(body)
                    else -> {
                        val root = JSONObject(body)
                        root.optJSONArray("entries") ?: root.optJSONArray("games") ?: root.optJSONArray("catalog") ?: JSONArray()
                    }
                }
                for (i in 0 until array.length()) {
                    val item = array.optJSONObject(i) ?: continue
                    val title = item.optString("title").ifBlank { item.optString("name") }
                    if (title.isBlank()) continue
                    result += CatalogEntryUi(
                        title = title,
                        category = item.optString("category", "Games"),
                        size = item.optString("size"),
                        description = item.optString("description"),
                        cover = item.optString("cover").ifBlank { item.optString("icon") },
                        magnet = item.optString("magnet").ifBlank { item.optString("magnet_uri") },
                        version = item.optString("version"),
                        sourceUrl = address
                    )
                }
            } finally { connection.disconnect() }
        }
        result.distinctBy { it.title.lowercase() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TorrentCatalogScreen(search: String, onSearch: (String) -> Unit, selectedTab: Int, onTab: (Int) -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val repository = remember(context) { JsonCatalogRepository(context) }
    var entries by remember { mutableStateOf<List<CatalogEntryUi>>(emptyList()) }
    var sources by remember { mutableStateOf(repository.sources()) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var showAddSource by remember { mutableStateOf(false) }
    var newUrl by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var selectedGame by remember { mutableStateOf<CatalogEntryUi?>(null) }
    var showEngineInfo by remember { mutableStateOf(false) }
    val tabs = listOf("All Catalog", "Ports", "Favorites", "New Releases", "Top 100")

    suspend fun refresh() {
        loading = true; error = null
        try { entries = repository.load() } catch (e: Exception) { error = e.message ?: "Unable to load catalog" }
        finally { loading = false; sources = repository.sources() }
    }
    LaunchedEffect(Unit) { if (sources.isNotEmpty()) refresh() }
    val visible = entries.filter {
        (search.isBlank() || (it.title + " " + it.category + " " + it.description).contains(search, true)) &&
            (selectedCategory == "All" || it.category.equals(selectedCategory, true))
    }

    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (selectedGame != null) {
            val game = selectedGame!!
            TextButton(onClick = { selectedGame = null }) { Text("‹ Back to Nintendo Switch") }
            if (game.cover.isNotBlank()) AsyncImage(model = game.cover, contentDescription = game.title,
                modifier = Modifier.fillMaxWidth().height(190.dp), contentScale = ContentScale.Crop)
            Text(game.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(listOf(game.category, game.version, game.size).filter { it.isNotBlank() }.joinToString(" · "),
                color = MaterialTheme.colorScheme.primary)
            if (game.description.isNotBlank()) Text(game.description)
            Text("Catalog source: ${game.sourceUrl}", style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (game.magnet.isNotBlank()) {
                Button(onClick = { showEngineInfo = true }, modifier = Modifier.fillMaxWidth()) { Text("Add to Torrent Queue") }
                OutlinedButton(onClick = {
                    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(game.magnet))) }
                }, modifier = Modifier.fillMaxWidth()) { Text("Open magnet link externally") }
            } else Text("No magnet link is provided for this catalog entry.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("Torrent engine integration is still in development. Queueing is not active yet.",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
        } else {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column(Modifier.weight(1f)) {
                    Text("Nintendo Switch", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text("${entries.size} games · ${sources.size} JSON sources", style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                TextButton(onClick = { showAddSource = true }) { Text("+ Source") }
                TextButton(enabled = !loading && sources.isNotEmpty(), onClick = { scope.launch { refresh() } }) {
                    Text(if (loading) "Loading…" else "Refresh")
                }
            }
            OutlinedTextField(value = search, onValueChange = onSearch, modifier = Modifier.fillMaxWidth(),
                label = { Text("Search Nintendo Switch games") }, singleLine = true)
            ScrollableTabRow(selectedTabIndex = selectedTab.coerceIn(0, tabs.lastIndex)) {
                tabs.forEachIndexed { index, label -> Tab(selected = selectedTab == index, onClick = { onTab(index) }, text = { Text(label) }) }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("All", "Games", "Ports", "Homebrew").forEach { category ->
                    FilterChip(selected = selectedCategory == category, onClick = { selectedCategory = category }, label = { Text(category) })
                }
            }
            if (loading) LinearProgressIndicator(Modifier.fillMaxWidth())
            error?.let { Text("Catalog error: $it", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            if (sources.isEmpty()) {
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("No catalog source configured", style = MaterialTheme.typography.titleMedium)
                        Text("Add an HTTPS JSON source containing Nintendo Switch catalog entries.")
                        Button(onClick = { showAddSource = true }) { Text("Add JSON source") }
                    }
                }
            } else if (!loading && visible.isEmpty()) {
                Text(if (entries.isEmpty()) "No games returned by your sources." else "No games match this search or filter.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(visible, key = { it.title }) { game ->
                        Card(Modifier.fillMaxWidth().clickable { selectedGame = game }) {
                            Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                if (game.cover.isNotBlank()) AsyncImage(model = game.cover, contentDescription = null,
                                    modifier = Modifier.width(88.dp).height(112.dp), contentScale = ContentScale.Crop)
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(game.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                    Text(listOf(game.category, game.version, game.size).filter { it.isNotBlank() }.joinToString(" · "),
                                        style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                    if (game.description.isNotBlank()) Text(game.description, maxLines = 3,
                                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(if (game.magnet.isNotBlank()) "Magnet available · View details" else "View details",
                                        style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }
            }
            if (sources.isNotEmpty()) {
                Text("Sources", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                sources.forEach { source ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(source, modifier = Modifier.weight(1f), maxLines = 1, style = MaterialTheme.typography.bodySmall)
                        TextButton(onClick = { repository.removeSource(source); sources = repository.sources(); entries = emptyList() }) { Text("Remove") }
                    }
                }
            }
        }
    }

    if (showAddSource) AlertDialog(
        onDismissRequest = { showAddSource = false }, title = { Text("Add Nintendo Switch JSON source") },
        text = { OutlinedTextField(value = newUrl, onValueChange = { newUrl = it },
            label = { Text("https://…/catalog.json") }, singleLine = true) },
        confirmButton = { TextButton(onClick = {
            val candidate = newUrl.trim()
            if (candidate.startsWith("https://")) {
                repository.addSource(candidate); sources = repository.sources(); newUrl = ""; showAddSource = false
                scope.launch { refresh() }
            } else error = "Only HTTPS catalog URLs are accepted."
        }) { Text("Add & Load") } },
        dismissButton = { TextButton(onClick = { showAddSource = false }) { Text("Cancel") } }
    )
    if (showEngineInfo) AlertDialog(
        onDismissRequest = { showEngineInfo = false },
        title = { Text("Torrent engine not ready") },
        text = { Text("The catalog entry has a magnet link, but the BitTorrent engine has not been integrated yet. You can open the magnet in another installed app.") },
        confirmButton = { TextButton(onClick = { showEngineInfo = false }) { Text("OK") } }
    )
}
