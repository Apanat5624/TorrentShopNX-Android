package com.torrentshopnx.android.data

import com.torrentshopnx.android.domain.TorrentTask
import com.torrentshopnx.android.engine.TorrentEngine
import kotlinx.coroutines.flow.Flow

/** Single entry point for UI and service; persistence will be added in a later milestone. */
class TorrentRepository(private val engine: TorrentEngine) {
    val tasks: Flow<List<TorrentTask>> = engine.tasks
    suspend fun addMagnet(uri: String) = engine.addMagnet(uri)
    suspend fun addTorrentFile(bytes: ByteArray) = engine.addTorrentFile(bytes)
    suspend fun pause(id: String) = engine.pause(id)
    suspend fun resume(id: String) = engine.resume(id)
    suspend fun remove(id: String, deleteData: Boolean) = engine.remove(id, deleteData)
}
