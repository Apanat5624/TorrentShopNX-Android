package com.torrentshopnx.android.ui

enum class AppDestination(val title: String) {
    DASHBOARD("Dashboard"),
    CATALOG("Catalog"),
    RETRO("Retro / PC / Homebrew"),
    LIBRARY("Library"),
    DOWNLOADS("Downloads"),
    FILE_MANAGER("File Manager"),
    REMOTE_ADD("Remote Add"),
    SETTINGS("Settings")
}

data class DashboardMetric(
    val label: String,
    val value: String,
    val detail: String
)

data class CatalogCategory(
    val id: String,
    val title: String,
    val subtitle: String,
    val count: String = ""
)

data class CatalogGame(
    val id: String,
    val title: String,
    val category: String,
    val size: String,
    val languages: List<String> = emptyList(),
    val seeds: Int? = null,
    val leeches: Int? = null,
    val coverUrl: String? = null,
    val description: String = "",
    val magnetUri: String? = null
)

data class DownloadRow(
    val id: String,
    val title: String,
    val state: String,
    val downloaded: String,
    val total: String,
    val progress: Float,
    val downloadSpeed: String,
    val uploadSpeed: String,
    val peerSummary: String
)

val defaultCatalogSections = listOf(
    CatalogCategory("all", "All Catalog", "Browse every available entry"),
    CatalogCategory("ports", "Ports", "Homebrew ports and applications"),
    CatalogCategory("favorites", "Favorites", "Your saved entries"),
    CatalogCategory("new", "New Releases", "Recently added entries"),
    CatalogCategory("top100", "Top 100", "Highest rated entries")
)

val defaultSettingsSections = listOf(
    "General", "Updates", "Appearance", "Downloads",
    "Retro", "Storage", "Report", "About"
)
