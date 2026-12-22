# TorrentShopNX Android

An Android-first porting project based on [Langegen/TorrentShopNX](https://github.com/Langegen/TorrentShopNX).

> **Status:** Bootstrap / architecture stage. The BitTorrent engine has not yet been ported. This repository does not claim to be a functional torrent client or installer.

## Goals

- Android application for phones, tablets, and Android-based handheld devices.
- Kotlin + Jetpack Compose user interface.
- Native C/C++ engine integration through Android NDK/JNI where practical.
- Background transfers using Android foreground services and notifications.
- User-controlled storage destinations, network use, and transfer lifecycle.
- Platform-independent BitTorrent protocol code isolated from Android-specific code.

## Current app foundation

- Compose navigation: Home, Catalog, Downloads, Files, Settings.
- Domain model for transfer tasks and states.
- `TorrentEngine` interface and `TorrentRepository` boundary.
- JNI/CMake smoke-test stub.
- Android foreground download-service scaffold.
- GitHub Actions debug-APK workflow.

The native engine adapter deliberately reports `NotImplementedError` until the protocol engine is ported. This is not yet a working torrent downloader.

## Porting roadmap

1. Audit upstream modules and pin an exact upstream commit.
2. Preserve GPL-3.0 notices and audit vendored dependencies/submodules.
3. Port protocol/data pieces incrementally: bencode, magnet parsing, metadata, trackers, peer wire, hashing, piece selection, DHT, PEX, uTP and MSE.
4. Replace Switch networking, filesystem, threading, UI and device-specific code with Android-compatible implementations.
5. Integrate Android Storage Access Framework, persistent queue/resume data, foreground service notifications, and metered-network controls.
6. Add parser/engine tests, device tests and reproducible APK/AAB builds.

## Build

Open in Android Studio with a compatible Android SDK, JDK 17, Android NDK and CMake. The project is at scaffold stage; the build workflow and wrapper are still being hardened. Do not treat a successful UI build as proof that BitTorrent transfers work.

## Upstream and license

- Upstream: https://github.com/Langegen/TorrentShopNX
- Upstream license: GNU GPL v3. Any derivative distribution must meet applicable GPL obligations, including corresponding source and required notices.
- See [UPSTREAM.md](UPSTREAM.md) for provenance and [docs/PORTING_PLAN.md](docs/PORTING_PLAN.md) for the full plan.
- This project is independent and is not affiliated with or endorsed by the upstream maintainer.

## Intended use

A general-purpose BitTorrent port. Users are responsible for ensuring that downloaded or shared content is lawful and that they have the rights to access it. No copyrighted game or application content is bundled.

## Recompa native ports catalog integration

TorrentShopNX Android includes a separate **Native Ports** catalog tab adapted from
[Recompa](https://github.com/kalasyan/recompa) (GPL-3.0). It reads Recompa's public
`index.json` catalog with fallback hosts and a local last-known-good cache. This is a
catalog/browser integration only: Recompa's full installer, game-file wizard, signature
verification and compatibility-report services are not represented as implemented here.

The Nintendo Switch torrent catalog and Recompa native-port catalog remain separate.
Recompa lists Android-native ports of games and tools; it is not a source of Switch ROMs
or torrent magnets. No copyrighted game files are bundled.

The Recompa-derived catalog adapter is in
`app/src/main/java/com/torrentshopnx/android/data/RecompaCatalog.kt`.
