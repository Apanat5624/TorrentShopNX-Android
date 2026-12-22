package com.torrentshopnx.android.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

/**
 * Adapter for Recompa's public native-port catalog.
 *
 * Recompa is a catalog of Android-native game ports, not a Nintendo Switch ROM/torrent feed.
 * Keep this data source separate from TorrentShopNX's own JSON/RSS/magnet sources.
 */
data class RecompaPort(
    val id: String,
    val name: String,
    val game: String,
    val originalPlatform: String,
    val type: String,
    val description: String,
    val license: String,
    val artUrl: String?,
    val coverUrl: String?,
    val forks: List<RecompaFork>,
    val genres: List<String>,
    val addedAt: String?
)

data class RecompaFork(
    val name: String,
    val repo: String,
    val releaseUrl: String?,
    val version: String?,
    val assets: List<RecompaAsset>
)

data class RecompaAsset(
    val name: String,
    val url: String,
    val sha256: String?
)

data class RecompaCatalog(
    val schemaVersion: Int,
    val generatedAt: String,
    val ports: List<RecompaPort>
)

class RecompaCatalogRepository(
    private val cacheFile: File,
    private val catalogUrls: List<String> = DEFAULT_CATALOG_URLS
) {
    suspend fun load(): RecompaCatalog = withContext(Dispatchers.IO) {
        var lastError: Exception? = null
        for (address in catalogUrls) {
            try {
                val connection = (URL(address).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 10000
                    readTimeout = 25000
                    requestMethod = "GET"
                    setRequestProperty("Accept", "application/json")
                    setRequestProperty("User-Agent", "TorrentShopNX-Android/RecompaCatalog")
                    cacheFile.takeIf { it.exists() }?.let {
                        // ETag is stored in a sidecar alongside the last known good index.
                        val etag = File(it.parentFile, "recompa-index.etag")
                        if (etag.exists()) setRequestProperty("If-None-Match", etag.readText())
                    }
                }
                try {
                    if (connection.responseCode == HttpURLConnection.HTTP_NOT_MODIFIED) {
                        return@withContext readCache()
                            ?: throw IllegalStateException("Server returned 304 but no cached Recompa catalog exists")
                    }
                    if (connection.responseCode !in 200..299) {
                        throw IllegalStateException("HTTP ${connection.responseCode} from $address")
                    }
                    val body = connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                    val parsed = parse(body)
                    cacheFile.parentFile?.mkdirs()
                    cacheFile.writeText(body)
                    connection.getHeaderField("ETag")?.let {
                        File(cacheFile.parentFile, "recompa-index.etag").writeText(it)
                    }
                    return@withContext parsed
                } finally {
                    connection.disconnect()
                }
            } catch (e: Exception) {
                lastError = e
            }
        }
        readCache() ?: throw (lastError ?: IllegalStateException("No Recompa catalog server available"))
    }

    fun readCache(): RecompaCatalog? =
        runCatching { if (cacheFile.exists()) parse(cacheFile.readText()) else null }.getOrNull()

    private fun parse(body: String): RecompaCatalog {
        val root = JSONObject(body)
        val schema = root.optInt("schema_version", 0)
        require(schema in 1..SUPPORTED_SCHEMA_VERSION) {
            "Unsupported Recompa catalog schema $schema (supported: 1..$SUPPORTED_SCHEMA_VERSION)"
        }
        val portsJson = root.optJSONArray("ports") ?: JSONArray()
        val ports = buildList {
            for (i in 0 until portsJson.length()) {
                val item = portsJson.optJSONObject(i) ?: continue
                val id = item.optString("id")
                val name = item.optString("name")
                if (id.isBlank() || name.isBlank() || id == "recompa-app") continue
                val media = item.optJSONObject("media")
                val art = item.optJSONObject("art")
                val coverUrl = firstString(item, "cover")
                    ?: firstString(media, "cover", "capsule", "poster")
                    ?: firstString(art, "cover", "capsule", "poster")
                val artUrl = firstString(media, "hero", "banner", "screenshot")
                    ?: firstString(art, "hero", "banner", "screenshot")
                val forks = parseForks(item.optJSONArray("forks"))
                val genres = parseStringArray(item.optJSONArray("genres"))
                add(
                    RecompaPort(
                        id = id,
                        name = name,
                        game = item.optString("game", name),
                        originalPlatform = item.optString("original_platform", "Other"),
                        type = item.optString("type", "port"),
                        description = item.optString("description"),
                        license = item.optString("license"),
                        artUrl = artUrl,
                        coverUrl = coverUrl,
                        forks = forks,
                        genres = genres,
                        addedAt = item.optString("added_at").takeIf { it.isNotBlank() }
                    )
                )
            }
        }
        return RecompaCatalog(schema, root.optString("generated_at"), ports)
    }

    private fun parseForks(array: JSONArray?): List<RecompaFork> = buildList {
        if (array == null) return@buildList
        for (i in 0 until array.length()) {
            val fork = array.optJSONObject(i) ?: continue
            val repo = fork.optString("repo")
            if (repo.isBlank()) continue
            add(
                RecompaFork(
                    name = fork.optString("name", repo.substringAfter('/')),
                    repo = repo,
                    releaseUrl = fork.optString("release_url").takeIf { it.startsWith("https://") },
                    version = fork.optString("version").takeIf { it.isNotBlank() },
                    assets = parseAssets(fork.optJSONArray("assets"))
                )
            )
        }
    }

    private fun parseAssets(array: JSONArray?): List<RecompaAsset> = buildList {
        if (array == null) return@buildList
        for (i in 0 until array.length()) {
            val asset = array.optJSONObject(i) ?: continue
            val url = asset.optString("url")
            if (!url.startsWith("https://")) continue
            add(RecompaAsset(asset.optString("name"), url, asset.optString("sha256").takeIf { it.isNotBlank() }))
        }
    }

    private fun parseStringArray(array: JSONArray?): List<String> = buildList {
        if (array == null) return@buildList
        for (i in 0 until array.length()) array.optString(i).takeIf { it.isNotBlank() }?.let(::add)
    }

    private fun firstString(obj: JSONObject?, vararg keys: String): String? {
        if (obj == null) return null
        for (key in keys) {
            val candidate = obj.optString(key)
            if (candidate.startsWith("https://")) return candidate
            if (candidate.startsWith("/")) return "https://recompa.app" + candidate
        }
        return null
    }

    companion object {
        const val SUPPORTED_SCHEMA_VERSION = 1
        val DEFAULT_CATALOG_URLS = listOf(
            "https://recompa.app/index.json",
            "https://files.recompa.app/index.json",
            "https://recompa-web.recompa.workers.dev/files/index.json"
        )
    }
}
