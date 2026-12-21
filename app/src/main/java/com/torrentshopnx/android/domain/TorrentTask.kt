package com.torrentshopnx.android.domain

/** Immutable UI-safe snapshot of a torrent transfer. */
data class TorrentTask(
    val id: String,
    val name: String,
    val source: String,
    val status: TorrentStatus = TorrentStatus.QUEUED,
    val downloadedBytes: Long = 0,
    val totalBytes: Long? = null,
    val downloadBytesPerSecond: Long = 0,
    val uploadBytesPerSecond: Long = 0,
    val progress: Float = 0f,
) {
    val downloadedLabel: String get() = formatBytes(downloadedBytes)
    val totalLabel: String get() = totalBytes?.let(::formatBytes) ?: "Unknown size"
}

enum class TorrentStatus { QUEUED, CHECKING, DOWNLOADING, SEEDING, PAUSED, COMPLETED, ERROR }

private fun formatBytes(value: Long): String {
    if (value < 1024) return "$value B"
    val units = listOf("KB", "MB", "GB", "TB")
    var amount = value.toDouble()
    var index = -1
    do { amount /= 1024.0; index++ } while (amount >= 1024 && index < units.lastIndex)
    return "%.1f %s".format(amount, units[index])
}
