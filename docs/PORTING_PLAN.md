# TorrentShopNX Android Port Plan

## Phase 0 — Legal and source baseline
- Keep upstream read-only.
- Record the exact upstream commit before importing code.
- Preserve GPL-3.0 headers and notices; audit submodules and dependencies.
- Maintain an import ledger: copied, modified, replaced, excluded.

## Phase 1 — Android shell
- Kotlin, Jetpack Compose and Material 3.
- Responsive layout for phones, tablets and Android handhelds.
- Navigation: Home, Catalog, Downloads, Files, Settings.
- JNI smoke test, service lifecycle and CI build.
- No claim of working torrent transfers until the native engine is connected.

## Phase 2 — Portable protocol core
Audit candidate source modules and port one bounded unit at a time:
- Bencode and torrent metadata.
- Magnet URI parsing and metadata exchange.
- Tracker announce/scrape and peer-wire protocol.
- Piece selection, buffers, hashing and verification.
- DHT, PEX, uTP and MSE after basic peer transfer is stable.

Replace or isolate:
- libnx and Switch-only service calls.
- Switch SD/NAND filesystem abstractions and fixed paths.
- Borealis UI and controller-specific input.
- NSP/NSZ/XCI installation and Switch USB workflows.
- Switch power, sleep and backlight handling.

## Phase 3 — Android runtime
- JNI boundary exposes stable operations: add, pause, resume, remove, snapshot, limits and shutdown.
- Storage Access Framework and persisted URI permissions; never assume arbitrary filesystem paths.
- Foreground service and user-visible notifications for active transfers.
- Persistent queue and resume data.
- Metered-network policy, connectivity changes, battery and storage constraints.

## Phase 4 — Catalog and file workflows
- Reuse catalog schemas only after source and terms audit.
- Search, sorting, filters, favorites, details and image caching.
- Allow user-configured source URLs and show source attribution.
- No copyrighted game/application payloads are bundled.

## Phase 5 — Hardening and release
- Unit tests for parsers, hashing, queue state and resume logic.
- Native tests and fuzz tests for untrusted torrent metadata.
- Device tests for pause/resume, process death, reboot, network change and low storage.
- Reproducible debug/release APK/AAB builds and signing configuration.
- GPL-3.0 source distribution and notices for every distributed binary.

## Acceptance gates
1. App shell opens on supported Android devices.
2. .torrent and magnet metadata parse safely.
3. Legal test torrents download, verify, pause, resume and seed correctly.
4. Downloads survive Activity recreation and expected process lifecycle events.
5. Tests pass on arm64-v8a; add other ABIs only after validating native dependencies.
