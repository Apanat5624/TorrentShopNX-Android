package com.torrentshopnx.android.engine

import com.torrentshopnx.android.domain.TorrentTask
import kotlinx.coroutines.flow.Flow

/** Stable boundary between Android UI/runtime and the portable torrent engine. */
interface TorrentEngine {
    val tasks: Flow<List<TorrentTask>>
    suspend fun addMagnet(uri: String): Result<String>
    suspend fun addTorrentFile(bytes: ByteArray): Result<String>
    suspend fun pause(taskId: String): Result<Unit>
    suspend fun resume(taskId: String): Result<Unit>
    suspend fun remove(taskId: String, deleteData: Boolean): Result<Unit>
    suspend fun shutdown()
}
