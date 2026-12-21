# Android UI parity plan

## Goal
Rebuild the Android application around the same product structure and workflows as TorrentShopNX, not a generic torrent app. This is a native Android UI implementation using Compose. Preserve names, hierarchy, information architecture, states, and feature parity where platform capabilities allow. Do not copy Nintendo Switch-only interactions as fake Android controls.

## Source screens reviewed
- Dashboard: 5 primary tiles — Catalog, Retro Games, Library, Downloads, Settings — plus dashboard summary, storage/library/download statistics, quick actions, refresh, File Manager and Remote Add.
- Catalog: master-detail layout; All Catalog, Ports, Favorites, New Releases, Top 100 Metacritic; genre collections; search, multi-filter, sorting and language badges.
- Game Detail: artwork/banner, title, metadata, screenshots, description, favorite, download/release selection, variant selection and update/mod actions.
- Downloads: grouped queue, per-task and per-file progress, download/install progress, speed, peers/seeds/DHT, elapsed time, pause/resume/retry/cancel/remove, queue ordering and persisted state.
- Library: installed titles, update sections, component manager, update-ignore, update-all, uninstall and installed-port management.
- Remote Add: QR code and local network endpoint for sending magnet links to the device.
- File Manager: two-pane browser, path navigation, multi-select, copy/move/delete/rename/new folder, archive actions and storage/free-space display.
- Settings: General, Updates, Appearance, Downloads, Retro, Storage, Report, About; language, catalog language/source/mirrors, theme and background, font scale, cache, network/download settings, listen port, MSE preference, battery auto-pause, keep awake, update settings.

## Android-specific adaptation
- Dashboard layout is responsive to portrait/landscape and touch. Keep same five primary destinations.
- Android File Manager must use Storage Access Framework (SAF) and persisted document-tree permissions, not Switch SD/NAND paths.
- "Library" on Android means app-managed local downloads/imports and user-selected folders; do not pretend that Switch-installed title IDs/components exist.
- Remove Switch-only features (NAND install, NSP/NSZ/XCI install to console, Nexus-USB, SDK compatibility checks for Switch firmware, ModCD/ModKitNX, Switch forwarder NSPs, Homebrew system modules) or adapt only when there is a genuine Android equivalent.
- Retro/PC/Homebrew catalogs can be generic metadata/catalog experiences but must not imply automatic installation of console emulator BIOS/firmware. Launch/open actions use Android-supported file intents or app-specific workflows.
- Remote Add QR advertises a local Android transfer endpoint; requires LAN permission/network checks, lifecycle management and clear authentication/confirmation before accepting data.
- BitTorrent engine is a separate milestone; UI must display "Engine not integrated" until real operations are implemented. Never show fake progress or success.

## UI design tokens to adapt
Upstream's design tokens define 8px spacing scale (4/8/16/24/32), radii (chip 6, cover 8, card 12, panel 16), focus border 3 and 1.03 scale, readable accent/status colors, type scale (14-32). Android should scale density-aware with Compose Material 3, preserving the visual hierarchy and card/badge style.

## Phased parity implementation
1. Native Compose navigation and dashboard, primary destinations and status/summary cards.
2. Catalog master-detail, search/filter/sort, cards, category/genre navigation and game detail.
3. Downloads manager UI wired to persistent queue repository (all actions initially disabled until engine API supports them).
4. Library and Android SAF file manager.
5. Remote Add QR + LAN intake with validation/security.
6. Settings tabs and persistent preferences with supported Android options.
7. Connect each feature to real catalog/network/torrent/storage services and add integration tests.

## Reference
Upstream: https://github.com/Langegen/TorrentShopNX
Primary screenshot references: docs/screenshots/dashboard.jpg, catalog.jpg, settings.jpg, retro_games.jpg, pc_autorun.jpg.
Upstream source files reviewed: source/ui/MainMenu.cpp/.hpp, CatalogView.hpp, GameDetailView.hpp, DownloadsView.hpp, LibraryView.hpp, RemoteAddView.hpp, FileManagerView.hpp, SettingsTab.hpp, HubComponents.hpp, style/UiTokens.hpp, source/download/download_manager.h, source/torrent/torrent_manager.h, source/catalog/catalog_manager.h, source/config/config.h.
