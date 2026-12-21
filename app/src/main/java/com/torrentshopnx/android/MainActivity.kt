package com.torrentshopnx.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { TorrentShopApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TorrentShopApp() {
    var selected by remember { mutableStateOf("Home") }
    val tabs = listOf("Home", "Catalog", "Downloads", "Files", "Settings")

    MaterialTheme {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("TorrentShopNX") },
                    actions = { Text("Android · 0.1.0", modifier = Modifier.padding(end = 16.dp)) }
                )
            },
            bottomBar = {
                NavigationBar {
                    tabs.forEach { tab ->
                        NavigationBarItem(
                            selected = selected == tab,
                            onClick = { selected = tab },
                            icon = { Spacer(Modifier) },
                            label = { Text(tab) }
                        )
                    }
                }
            }
        ) { padding ->
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text(selected, style = MaterialTheme.typography.headlineMedium)
                    Text(
                        "Android port foundation. Torrent engine integration is not enabled yet.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                item {
                    ElevatedCard(Modifier.fillMaxWidth()) {
                        Column(
                            Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("Native engine status", style = MaterialTheme.typography.titleMedium)
                            Text("JNI bridge: ready")
                            Text("BitTorrent engine: Not integrated")
                        }
                    }
                }
                item {
                    Card(Modifier.fillMaxWidth()) {
                        Column(
                            Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text("Next milestone", style = MaterialTheme.typography.titleMedium)
                            Text("Audit and port the portable protocol modules from upstream.")
                            Text("First targets: bencode, magnet parsing, torrent metadata.")
                        }
                    }
                }
            }
        }
    }
}
