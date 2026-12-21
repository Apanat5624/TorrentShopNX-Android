# Android port architecture

## Runtime boundary

```text
Compose UI
   |
TorrentRepository
   |
TorrentEngine (stable Kotlin contract)
   |
JNI adapter
   |
Portable native BitTorrent core
   |
Android platform adapters (network, storage, logging)
```

Compose must not own sockets, disk writes or torrent engine objects. UI observes immutable task snapshots and sends intents through the repository.

## Android platform responsibilities

- Foreground service: own active transfer runtime and persistent notification.
- Storage: use app-private storage or Storage Access Framework content URIs; persist URI grants where needed.
- Networking: use Android-compatible sockets/TLS, network-state awareness and explicit metered-network preferences.
- Lifecycle: do not bind continuous transfers to Activity lifetime; shut down explicitly and persist resume state.
- UI: Compose/Material 3; do not include Borealis or libnx in Android targets.

## Native boundary

Expose opaque task IDs and stable operations only:
- addTorrentFile / addMagnet
- pause / resume / remove
- getSnapshot / observe events
- setTransferLimits
- shutdown

Do not expose C++ object pointers or platform-specific types to Kotlin. Validate every JNI input and marshal callbacks safely.

## Reliability and security

- Parse torrent metadata as untrusted input; apply size and nesting limits.
- Verify piece hashes before marking content complete.
- Avoid path traversal when mapping torrent paths to storage.
- Keep network and filesystem work off the main thread.
- Persist task state transactionally and recover incomplete operations after process restart.
- Add tests for malformed metainfo, peer disconnects, disk-full, URI permission loss and network changes.

## Current state

The repository contains a scaffold, task models, a Kotlin engine contract, a JNI ping stub and a foreground service skeleton. The native adapter is intentionally not implemented. There is no working peer protocol, DHT, tracker client, payload download or seeding implementation yet.
