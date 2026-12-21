# TorrentShopNX Android

An Android-first porting project based on [Langegen/TorrentShopNX](https://github.com/Langegen/TorrentShopNX).

> **Status:** Bootstrap / architecture stage. The BitTorrent engine has not yet been ported. This repository does not claim to be a functional torrent client or installer.

## Goals

- Android application for phones, tablets, and Android-based handheld devices.
- Kotlin + Jetpack Compose user interface.
- Native C/C++ engine integration through Android NDK/JNI where practical.
- Background transfers using Android foreground services and notifications.
- Explicit user control over storage destinations, network use, and transfer lifecycle.
- Keep platform-specific Android code separated from portable torrent logic.

## Planned modules

| Module | Responsibility | Status |
|---|---|---|
| app | Compose UI, navigation, app lifecycle | Bootstrap |
| core/model | Torrent, file, and task models | Planned |
| core/engine-api | Engine abstraction and events | Planned |
| core/data | Repository and persistence | Planned |
| core/download | Queue and transfer orchestration | Planned |
| platform/android | Foreground service, notifications, SAF | Planned |
| native | JNI / CMake integration | Stub |
| engine-port | Portable BitTorrent implementation | Not started |

## Porting strategy

1. Audit the upstream source and identify portable components.
2. Preserve attribution and license notices for any reused code.
3. Isolate Nintendo Switch-only APIs and UI from portable logic.
4. Port and test bencode, magnet parsing, metadata, tracker and peer protocol layers.
5. Add piece scheduling, hashing, storage, resume data, DHT and uTP incrementally.
6. Integrate the engine with Android lifecycle and Storage Access Framework.
7. Add integration tests, device testing, and reproducible APK builds.

## Build

Open this project in Android Studio with a compatible Android SDK and NDK installation. The initial scaffold is not yet a verified build; Gradle wrapper and CI hardening will be completed in the next milestone.

## Upstream and license

- Upstream: https://github.com/Langegen/TorrentShopNX
- The upstream repository is licensed under GNU GPL v3. Any derivative distribution must comply with the applicable GPL terms, including providing corresponding source and retaining required notices.
- This project is a separate Android port and is not affiliated with or endorsed by the upstream maintainer.

## Safety and intended use

This project is a general-purpose BitTorrent client port. Users are responsible for ensuring that content they download, share, or install is lawful and that they have the rights to access it. No copyrighted game or application content is bundled with this project.
