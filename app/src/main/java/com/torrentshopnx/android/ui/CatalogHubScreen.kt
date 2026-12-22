package com.torrentshopnx.android.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * One catalog hub with source-specific sections.
 * Nintendo Switch remains the TorrentShopNX torrent catalog; Recompa contributes native ports
 * as a separate platform/source, not as a replacement for Switch.
 */
@Composable
fun CatalogHubScreen(search: String, onSearch: (String) -> Unit) {
    var selectedCatalog by remember { mutableIntStateOf(0) }
    val sections = listOf("Nintendo Switch", "Native Ports", "Retro / PC / Homebrew")

    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        ScrollableTabRow(selectedTabIndex = selectedCatalog) {
            sections.forEachIndexed { index, title ->
                Tab(
                    selected = selectedCatalog == index,
                    onClick = { selectedCatalog = index },
                    text = { Text(title, maxLines = 1) }
                )
            }
        }
        when (selectedCatalog) {
            0 -> TorrentCatalogScreen(search, onSearch, 0, {})
            1 -> RecompaCatalogScreen(search, onSearch)
            else -> Column(Modifier.padding(16.dp)) {
                Text("Retro / PC / Homebrew", style = MaterialTheme.typography.titleLarge)
                Text("This section will connect to its own platform catalog sources. Recompa Native Ports is available in the Native Ports section.")
            }
        }
    }
}
