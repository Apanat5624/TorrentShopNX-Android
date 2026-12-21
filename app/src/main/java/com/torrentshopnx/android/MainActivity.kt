package com.torrentshopnx.android

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.torrentshopnx.android.ui.AppDestination
import com.torrentshopnx.android.ui.defaultCatalogSections
import com.torrentshopnx.android.ui.defaultSettingsSections



/** Launcher activity with a visible fallback instead of an unexplained process crash. */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            setContent { TorrentShopApp() }
        } catch (error: Throwable) {
            Log.e("TorrentShopNX", "Failed to compose main screen", error)
            setContent {
                MaterialTheme {
                    Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("TorrentShopNX could not start", style = MaterialTheme.typography.titleLarge)
                        Text(error.message ?: error.javaClass.simpleName)
                        Text("Please share the crash log with the developer.", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TorrentShopApp() {
    var destination by remember { mutableStateOf(AppDestination.DASHBOARD) }
    var search by remember { mutableStateOf("") }
    var catalogTab by remember { mutableStateOf(0) }
    var settingsTab by remember { mutableStateOf(0) }

    MaterialTheme {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text("TorrentShopNX")
                            Text("Android Port · 0.1.0", style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    },
                    actions = {
                        TextButton(onClick = { destination = AppDestination.REMOTE_ADD }) {
                            Text("＋ Magnet")
                        }
                    }
                )
            },
            bottomBar = {
                NavigationBar {
                    val navItems = listOf(AppDestination.DASHBOARD, AppDestination.CATALOG,
                        AppDestination.DOWNLOADS, AppDestination.LIBRARY, AppDestination.SETTINGS)
                    navItems.forEach { item ->
                        NavigationBarItem(
                            selected = destination == item,
                            onClick = { destination = item },
                            icon = {
                                BadgedBox(badge = {
                                    if (item == AppDestination.DOWNLOADS) Badge { Text("0") }
                                }) { Text(item.title.take(1)) }
                            },
                            label = { Text(if (item == AppDestination.DASHBOARD) "Home" else item.title,
                                maxLines = 1, overflow = TextOverflow.Ellipsis) }
                        )
                    }
                }
            }
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding)) {
                when (destination) {
                    AppDestination.DASHBOARD -> DashboardScreen(
                        onNavigate = { destination = it },
                        onRemoteAdd = { destination = AppDestination.REMOTE_ADD }
                    )
                    AppDestination.CATALOG -> CatalogScreen(search, { search = it }, catalogTab, { catalogTab = it })
                    AppDestination.RETRO -> RetroScreen()
                    AppDestination.LIBRARY -> LibraryScreen()
                    AppDestination.DOWNLOADS -> DownloadsScreen()
                    AppDestination.FILE_MANAGER -> FileManagerScreen()
                    AppDestination.REMOTE_ADD -> RemoteAddScreen()
                    AppDestination.SETTINGS -> SettingsScreen(settingsTab, { settingsTab = it })
                }
            }
        }
    }
}

@Composable
private fun ScreenTitle(title: String, subtitle: String? = null) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun DashboardScreen(onNavigate: (AppDestination) -> Unit, onRemoteAdd: () -> Unit) {
    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            Spacer(Modifier.height(4.dp))
            ScreenTitle("Dashboard", "Downloads, catalog and storage at a glance")
        }
        item {
            Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("TORRENTSHOP NX", style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary)
                    Text("Your content hub", style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold)
                    Text("Catalog · Downloads · Library · File Manager",
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AssistChip(onClick = onRemoteAdd, label = { Text("Remote Add") })
                        AssistChip(onClick = {}, label = { Text("Refresh") })
                        AssistChip(onClick = { onNavigate(AppDestination.FILE_MANAGER) }, label = { Text("Files") })
                    }
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricCard("Downloads", "0", "Active tasks", Modifier.weight(1f))
                MetricCard("Completed", "0", "Saved items", Modifier.weight(1f))
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricCard("Download speed", "0 B/s", "Current", Modifier.weight(1f))
                MetricCard("Storage", "—", "Choose folder", Modifier.weight(1f))
            }
        }
        item { Text("Main Sections", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold) }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                DashboardTile("Catalog", "Browse, search and filter releases", "01") { onNavigate(AppDestination.CATALOG) }
                DashboardTile("Retro / PC / Homebrew", "Browse platform collections", "02") { onNavigate(AppDestination.RETRO) }
                DashboardTile("Library", "Manage downloaded content", "03") { onNavigate(AppDestination.LIBRARY) }
                DashboardTile("Downloads", "Queue, progress and transfer controls", "04") { onNavigate(AppDestination.DOWNLOADS) }
                DashboardTile("Settings", "Appearance, sources and preferences", "05") { onNavigate(AppDestination.SETTINGS) }
            }
        }
        item {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Engine status", style = MaterialTheme.typography.titleMedium)
                    Text("Not integrated", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.SemiBold)
                    Text("Transfers remain disabled until the native BitTorrent engine is ported and tested.",
                        style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun MetricCard(label: String, value: String, note: String, modifier: Modifier = Modifier) {
    Card(modifier) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(note, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun DashboardTile(title: String, description: String, index: String, onClick: () -> Unit) {
    Card(Modifier.fillMaxWidth().clickable(onClick = onClick), shape = RoundedCornerShape(14.dp)) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Box(Modifier.width(42.dp).height(42.dp).clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.primaryContainer), contentAlignment = Alignment.Center) {
                Text(index, color = MaterialTheme.colorScheme.onPrimaryContainer, fontWeight = FontWeight.Bold)
            }
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text("›", style = MaterialTheme.typography.headlineMedium)
        }
    }
}

@Composable
private fun CatalogScreen(search: String, onSearch: (String) -> Unit, selectedTab: Int, onTab: (Int) -> Unit) {
    val tabs = defaultCatalogSections
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ScreenTitle("Catalog", "Master–detail discovery and release browsing")
        OutlinedTextField(value = search, onValueChange = onSearch, modifier = Modifier.fillMaxWidth(),
            label = { Text("Search catalog") }, singleLine = true)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = false, onClick = {}, label = { Text("Filters") })
            FilterChip(selected = false, onClick = {}, label = { Text("Sort") })
            FilterChip(selected = false, onClick = {}, label = { Text("Language") })
        }
        TabRow(selectedTabIndex = selectedTab.coerceIn(0, tabs.lastIndex)) {
            tabs.forEachIndexed { idx, item ->
                Tab(selected = selectedTab == idx, onClick = { onTab(idx) },
                    text = { Text(item.title, maxLines = 1, overflow = TextOverflow.Ellipsis) })
            }
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item { Text(tabs[selectedTab.coerceIn(0, tabs.lastIndex)].subtitle,
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            item {
                ScreenTitle("Catalog Sources", "JSON · RSS · Magnet · Torrent")
                CatalogRow("Community Catalog", "JSON source · Not loaded")
                CatalogRow("RSS Feed", "RSS source · Not loaded")
            }
            item {
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text("No catalog data yet", style = MaterialTheme.typography.titleMedium)
                        Text("Configure source URLs in Settings → General → Catalog Sources.",
                            style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

@Composable
private fun CatalogRow(title: String, subtitle: String) {
    Card(Modifier.fillMaxWidth()) {
        Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Column(Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.SemiBold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text("›")
        }
    }
}

@Composable
private fun RetroScreen() {
    LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { ScreenTitle("Retro / PC / Homebrew", "One hub for platform collections") }
        items(listOf("Retro Games", "PC Games", "Homebrew", "Emulators")) { name ->
            DashboardTile(name, "Browse $name collection", "•") {}
        }
        item {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp)) {
                    Text("Android platform adaptation", fontWeight = FontWeight.SemiBold)
                    Text("Switch firmware, NAND and console-only installers are excluded. Android open/download actions will be used.")
                }
            }
        }
    }
}

@Composable
private fun DownloadsScreen() {
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ScreenTitle("Downloads", "Grouped queue · transfer and install progress")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AssistChip(onClick = {}, label = { Text("Pause All") })
            AssistChip(onClick = {}, label = { Text("Resume All") })
            AssistChip(onClick = {}, label = { Text("Sort Queue") })
        }
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Download queue is empty", style = MaterialTheme.typography.titleMedium)
                Text("Queued torrents will appear with grouped task and file-level progress.")
                Text("Engine not integrated", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

@Composable
private fun LibraryScreen() {
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ScreenTitle("Library", "Downloaded files and locally managed content")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = true, onClick = {}, label = { Text("All") })
            FilterChip(selected = false, onClick = {}, label = { Text("Completed") })
            FilterChip(selected = false, onClick = {}, label = { Text("Updates") })
        }
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Your library is empty", style = MaterialTheme.typography.titleMedium)
                Text("Completed files will be managed here.")
                Text("Switch-installed title IDs and NSP component management are not available on Android.")
            }
        }
    }
}

@Composable
private fun FileManagerScreen() {
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ScreenTitle("File Manager", "Two-panel file operations")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AssistChip(onClick = {}, label = { Text("Open Folder") })
            AssistChip(onClick = {}, label = { Text("Select All") })
        }
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text("Storage access required", style = MaterialTheme.typography.titleMedium)
                Text("Choose a folder using Android Storage Access Framework. Operations will respect persisted URI permissions.")
            }
        }
        Text("Planned: copy · move · rename · delete · new folder · archive", style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun RemoteAddScreen() {
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ScreenTitle("Remote Add", "Send a magnet link over the local network")
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(Modifier.width(180.dp).height(180.dp).clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant), contentAlignment = Alignment.Center) {
                    Text("QR\nUnavailable", fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                }
                Text("Local receiver not started", fontWeight = FontWeight.SemiBold)
                Text("QR and authenticated LAN URL will appear when the receiver is implemented.",
                    style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun SettingsScreen(selectedTab: Int, onTab: (Int) -> Unit) {
    val tabs = defaultSettingsSections
    Column(Modifier.fillMaxSize().padding(horizontal = 12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        ScreenTitle("Settings", "Application, source, appearance and download preferences")
        TabRow(selectedTabIndex = selectedTab.coerceIn(0, tabs.lastIndex)) {
            tabs.forEachIndexed { idx, name ->
                Tab(selected = selectedTab == idx, onClick = { onTab(idx) },
                    text = { Text(name, maxLines = 1, overflow = TextOverflow.Ellipsis) })
            }
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item { SettingCard("Language", "Application language", "System") }
            item { SettingCard("Catalog language", "Language for catalog metadata", "Auto") }
            item { SettingCard("Catalog sources", "Manage JSON / RSS / Magnet / Torrent URLs", "Manage") }
            item { SettingCard("Catalog mirrors", "Select preferred CDN / mirror", "Auto") }
            item { SettingCard("Appearance", "Theme, background, font scale and image cache", "Configure") }
            item { SettingCard("Downloads", "Listen port, MSE, speed and queue policy", "Configure") }
            item { SettingCard("Battery", "Auto-pause and keep device awake", "Configure") }
            item { SettingCard("Storage", "Choose downloads folder with Android folder picker", "Choose") }
            item { SettingCard("Updates", "Check app updates", "Check") }
            item { SettingCard("About", "TorrentShopNX Android · GPL-3.0", "0.1.0") }
        }
    }
}

@Composable
private fun SettingCard(title: String, description: String, value: String) {
    Card(Modifier.fillMaxWidth()) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(value, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        }
    }
}
