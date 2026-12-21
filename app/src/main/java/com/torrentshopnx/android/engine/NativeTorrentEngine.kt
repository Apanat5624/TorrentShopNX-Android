package com.torrentshopnx.android.engine

import com.torrentshopnx.android.domain.TorrentTask
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

/** JNI adapter placeholder. No BitTorrent protocol implementation is wired in this milestone. */
class NativeTorrentEngine : TorrentEngine {
    override val tasks: Flow<List<TorrentTask>> = MutableStateFlow(emptyList())

    override suspend fun addMagnet(uri: String) =
        Result.failure<String>(NotImplementedError("Native torrent engine not ported"))

    override suspend fun addTorrentFile(bytes: ByteArray) =
        Result.failure<String>(NotImplementedError("Native torrent engine not ported"))

    override suspend fun pause(taskId: String) =
        Result.failure<Unit>(NotImplementedError("Native torrent engine not ported"))

    override suspend fun resume(taskId: String) =
        Result.failure<Unit>(NotImplementedError("Native torrent engine not ported"))

    override suspend fun remove(taskId: String, deleteData: Boolean) =
        Result.failure<Unit>(NotImplementedError("Native torrent engine not ported"))

    override suspend fun shutdown() = Unit
}
