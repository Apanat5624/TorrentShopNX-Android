package com.torrentshopnx.android.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import com.torrentshopnx.android.data.RecompaCatalog
import com.torrentshopnx.android.data.RecompaCatalogRepository
import com.torrentshopnx.android.data.RecompaPort
import kotlinx.coroutines.launch
import java.io.File

@Composable
fun RecompaCatalogScreen(search: String, onSearch: (String) -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val repository = remember(context) { RecompaCatalogRepository(File(context.filesDir, "catalog/recompa-index.json")) }
    var catalog by remember { mutableStateOf<RecompaCatalog?>(repository.readCache()) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var platform by remember { mutableStateOf("All") }
    var selected by remember { mutableStateOf<RecompaPort?>(null) }
    var preparePort by remember { mutableStateOf<RecompaPort?>(null) }

    fun refresh() {
        if (loading) return
        scope.launch {
            loading = true; error = null
            try { catalog = repository.load() }
            catch (e: Exception) { error = e.message ?: "Could not load Recompa catalog" }
            finally { loading = false }
        }
    }
    LaunchedEffect(Unit) { if (catalog == null) refresh() }
    val all = catalog?.ports.orEmpty()
    val platforms = listOf("All") + all.map { it.originalPlatform }.distinct().sorted()
    val visible = all.filter { port ->
        (platform == "All" || port.originalPlatform == platform) &&
            (search.isBlank() || listOf(port.name, port.game, port.originalPlatform, port.description, port.genres.joinToString(" "))
                .any { it.contains(search, true) })
    }

    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (selected != null) {
            val port = selected!!
            TextButton(onClick = { selected = null }) { Text("‹ Back to Native Ports") }
            port.artUrl?.let { url ->
                AsyncImage(model = url, contentDescription = port.name, modifier = Modifier.fillMaxWidth().height(190.dp),
                    contentScale = ContentScale.Crop)
            } ?: port.coverUrl?.let { url ->
                AsyncImage(model = url, contentDescription = port.name, modifier = Modifier.fillMaxWidth().height(190.dp),
                    contentScale = ContentScale.Crop)
            }
            Text(port.name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text("${port.game} · ${port.originalPlatform} · ${port.type}", color = MaterialTheme.colorScheme.primary)
            if (port.description.isNotBlank()) Text(port.description)
            if (port.genres.isNotEmpty()) Text("Genres: ${port.genres.joinToString()}", style = MaterialTheme.typography.bodySmall)
            if (port.license.isNotBlank()) Text("License: ${port.license}", style = MaterialTheme.typography.bodySmall)
            Text("Available releases", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            if (port.forks.isEmpty()) Text("No release variants listed.")
            LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(port.forks, key = { it.repo }) { fork ->
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Text(fork.name, fontWeight = FontWeight.SemiBold)
                            Text(fork.repo, style = MaterialTheme.typography.bodySmall)
                            fork.version?.let { Text("Version $it", style = MaterialTheme.typography.labelSmall) }
                            if (fork.assets.isNotEmpty()) {
                                fork.assets.forEach { asset ->
                                    Text(asset.name.ifBlank { "Release asset" }, style = MaterialTheme.typography.bodySmall)
                                    if (asset.sha256 != null) Text("SHA-256: ${asset.sha256}", style = MaterialTheme.typography.labelSmall)
                                    OutlinedButton(onClick = {
                                        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(asset.url))) }
                                    }, modifier = Modifier.fillMaxWidth()) { Text("Open release asset") }
                                }
                            } else {
                                Button(onClick = {
                                    val url = fork.releaseUrl ?: "https://github.com/${fork.repo}/releases"
                                    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
                                }, modifier = Modifier.fillMaxWidth()) { Text("View releases") }
                            }
                        }
                    }
                }
            }
            OutlinedButton(onClick = { preparePort = port }, modifier = Modifier.fillMaxWidth()) {
                Text("Prepare Game Files")
            }
            Text("Recompa catalog browsing is integrated. Automated download, SHA-256 verification and game-file setup are not implemented yet.",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
        } else {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column(Modifier.weight(1f)) {
                    Text("Native Ports", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text("Recompa · ${all.size} ports · ${catalog?.generatedAt ?: "Catalog not loaded"}",
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                TextButton(enabled = !loading, onClick = ::refresh) { Text(if (loading) "Loading…" else "Refresh") }
            }
            androidx.compose.material3.OutlinedTextField(value = search, onValueChange = onSearch, modifier = Modifier.fillMaxWidth(),
                label = { Text("Search native ports") }, singleLine = true)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                platforms.take(5).forEach { value ->
                    FilterChip(selected = platform == value, onClick = { platform = value }, label = { Text(value) })
                }
            }
            if (loading) LinearProgressIndicator(Modifier.fillMaxWidth())
            error?.let { Text("Catalog unavailable: $it", color = MaterialTheme.colorScheme.error) }
            if (visible.isEmpty() && !loading) {
                Text(if (catalog == null) "No cached catalog yet. Refresh to try the public catalog." else "No matching ports.")
            } else {
                LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(visible, key = { it.id }) { port ->
                        Card(Modifier.fillMaxWidth().clickable { selected = port }) {
                            Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                port.coverUrl?.let { url ->
                                    AsyncImage(model = url, contentDescription = port.name,
                                        modifier = Modifier.width(92.dp).height(116.dp), contentScale = ContentScale.Crop)
                                }
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(port.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                    Text("${port.game} · ${port.originalPlatform}", color = MaterialTheme.colorScheme.primary,
                                        style = MaterialTheme.typography.labelMedium)
                                    if (port.description.isNotBlank()) Text(port.description, maxLines = 2,
                                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("${port.forks.size} release variants · Details",
                                        style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    preparePort?.let { port ->
        AlertDialog(
            onDismissRequest = { preparePort = null },
            title = { Text("Prepare ${port.game}") },
            text = { Text("This port requires the compatible game data described by its release instructions. TorrentShopNX Android does not download copyrighted game data or configure the port automatically yet. Open a release page and follow the developer's documented setup using files you own.") },
            confirmButton = { TextButton(onClick = {
                val url = port.forks.firstOrNull()?.releaseUrl
                    ?: port.forks.firstOrNull()?.let { "https://github.com/${it.repo}/releases" }
                if (url != null) runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
                preparePort = null
            }) { Text("Open setup instructions") } },
            dismissButton = { TextButton(onClick = { preparePort = null }) { Text("Close") } }
        )
    }
}
