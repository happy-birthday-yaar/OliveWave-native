# OliveWave (LastWave) — Existing Feature Inventory

Inventory taken from the working tree before the final Cadence UI pass. The UI redesign changes appearance and layout only; every feature below stays wired to its existing screen, ViewModel, repository, service or preference.

## App identity and build

- Native Android app in Kotlin + Jetpack Compose + Material 3.
- Application ID `com.olivewave.app` (vivo build switches to `com.tencent.qqmusic` with `-PvivoOrigin=true`).
- `versionName 1.1`, `versionCode 43`; `minSdk 29` (legacy `-PminSdk=24`), `targetSdk 35`, `compileSdk 37`.
- Modules: `:app`, `:core`, `:audio:decent-usb-audio-driver`.
- CI builds through GitHub Actions (`.github/workflows/build.yml`); local Gradle builds are intentionally avoided in this workspace.
- Build types: `debug`, `release` (R8/resource shrinking), `rawRelease` (release signed, no shrinking).

## Architecture

- **Entry:** `OliveWaveApplication` (`@HiltAndroidApp`), `MainActivity` / launcher aliases, `OliveWaveNavHost` in `ui/navigation/NavGraph.kt`.
- **Shell:** `MainShell` hosts a three-tab pager — Feed/Home, Stats, Library/Playlists — with the floating mini player and liquid-glass navigation dock; detail screens, Search, New Releases, Settings, auth and login screens push on top.
- **UI:** Compose screens split by feature under `ui/`; shared design tokens in `ui/theme/` (`CadenceTokens`, `Md3SchemeBuilder`, `OliveTokens`); shared components in `ui/common/` and `ui/feed/cards/`.
- **State/DI:** Hilt ViewModels per feature, Kotlin Coroutines/StateFlow, DataStore preferences (`SettingsPreferences`), Room (`AppDatabase` v15), Retrofit/OkHttp, Jsoup, Coil, Glance widgets.
- **Playback:** Media3 ExoPlayer + MediaSession, `MusicPlayer` queue/session/cast/automix companions, custom Oboe/SoXR C++ pipeline, parametric EQ and AutoEQ, bit-perfect USB DAC path, lossless/Hi-Res resolution and addon/provider modules.
- **Navigation routes:** Feed/Home, Stats, Playlists/Library, Search, Discover, Genres, New Releases, Album, Artist, Playlist/Feed Playlist detail, Now Playing/Lyrics/Queue, Downloads, Storage, Settings and their subpages, imports, login, Jam, Stats/Wrapped, generator, podcasts, modules, equalizer, audio controls and dialogs.

## Screens and navigation

- **Home / Feed (`ui/feed/`):** personalised feed with large Home header, search and avatar actions, pinned mood chips (All + home chips), pull-to-refresh, quick-access carousel, taste/genre strip, data-driven shelves (Top Picks/featured, Quick picks rows, Discover, Preview Queues, Because You Listen To, Fresh Finds, Jump Back In, Mixes, Top Artists, Heavy Rotation, Albums in Rotation, Trending Charts, Podcasts, YouTube Music shelves and community shelves), loading skeleton, empty/error states, refresh/retry snackbar, pagination, section pin/hide menu, long-press section menus, track context menu and mini-tray bottom sheet.
- **Stats (`ui/home/`, `ui/stats/`):** listening statistics sourced from Last.fm/ListenBrainz/Libre.fm or local history, Wrapped, listening stats and related detail flows.
- **Library / Playlists (`ui/playlist/`):** playlist library with search, filter pills, sort modes, multi-select Edit/Done mode, create playlist, delete confirm, cover editor/picker, Liked Songs pinning, downloaded card, Recently Added grid, playlist detail with play/shuffle/edit/cover/menu actions, import/export and Spotify/YouTube synced playlists.
- **New Releases (`ui/newreleases/`):** latest-release carousel, singles/EPs grid, updated playlists rows, track-play state, notification deep link, retry/loading/empty states.
- **Search (`ui/search/`):** query input with clear, recent searches (removable chips + Clear), live suggestions, filter tabs/results across tracks, albums, artists, playlists, videos and podcasts, top-result card, long-press menus, playback state integration.
- **Album (`ui/album/`), Artist (`ui/artist/`), Playlist Detail (`ui/playlist/PlaylistDetailScreen.kt`):** hero artwork/header, metadata, play/shuffle, track rows with index/artwork/like/menu/duration, download/offline state, album/artist navigation, related sections, long-press track tray.
- **Player (`ui/player/`):** full Now Playing overlay with blurred/ambient/artwork backgrounds, Back/Playing-from context, track metadata, favourite and YouTube-like actions, seekbar with elapsed/remaining time, quality/Hi-Res/lossless badge, transport controls, shuffle/repeat, lyrics/audio controls/queue utilities, artist navigation, context menu, signal path, video/fullscreen, synced video; landscape/tablet layout.
- **Lyrics (`ModernLyricsView.kt`, `ModernLyricsControls.kt`, `PlayerLyrics.kt`):** synced, word-synced, plain and instrumental states; provider fallback/selection; offset/font-size/alignment/style controls; translation/romanization; fullscreen; share lyrics (line share and full snapshot); keep-awake; progress/transport dock; auto-hiding controls; old lyric style remains selectable.
- **Queue / Up Next (`QueuePanel.kt`):** current-track context, shuffle/repeat modes, lock, Clear with confirmation, reorder via drag handle, swipe to remove with Undo, swipe to add to playlist, per-row menu, display numbers, auto-follow current track, autoplay-similar setting exists in Settings and is exposed in the redesigned queue footer.
- **Mini player (`MiniPlayer.kt`):** compact dock/card with artwork, title/artist, play/pause, skip next/previous, progress, swipe between tracks or dismiss, draggable button alternative, timeline option, queue/lyrics entry via full player.
- **Equalizer & audio controls (`SettingsEqualizerSheet.kt`, `AudioControlsSheet.kt`, `VolumeSlider.kt`):** enable toggle, 10-band EQ curve/graph, band categories and gain controls, presets, user presets (save/rename/delete), AutoEQ/parametric EQ access, volume and audio controls sheet.
- **Settings (`ui/settings/`):** root identity card and searchable settings index covering Audio & Playback, Appearance, Accent, Lyrics, Now Playing, Library & Content, Home sections, Integrations, Connectors, Scrobblers, Downloads/Storage, Modules, Experimental, About/Updates, backup/restore, excluded songs, import flows, dialogs and bottom sheets. All existing toggles, sliders, pickers, links and callbacks remain in place.
- **Other existing flows:** Discover, Genres, Generate, Podcasts (show/episode), Downloads, Storage, Jam/Listen Together, Spotify/YouTube login and imports, external playlist import, Support, update dialog, widgets and Android Auto.

## Settings and persistence

- Theme mode, dynamic/Monet accent, saved accent presets, bold/custom font, collapsing navigation bar, mini-player options.
- Streaming quality (Wi-Fi/cellular), download/auto-save quality, Hi-Res streaming preference/start mode, provider modules, lossless/lossless addon state.
- Bit-perfect USB DAC, USB buffer/volume, DSD output, internal/Qualcomm direct, clarity preset and Atmos bypass, loudness mode, crossfade seconds, autoplay similar, music haptics.
- Equalizer enabled/gains/preset/user presets.
- Lyrics provider, style, font scale, offset, centring, translation language, word-by-word, contribution, keep-awake, button auto-hide, lyrics downloads.
- Now Playing design/background/Monet/artwork-seed, music-video options, mini-lyrics, seekbar style, wavy seekbar.
- YouTube Music/Last.fm/ListenBrainz/Libre.fm/Spotify connections, sync toggles, scrobbling, Discord presence, Jam, Home section order/pins/hidden sections, playlist visibility, backup/restore, cache/data clearing and diagnostics.

## Playback, data and services (unchanged by the UI redesign)

- YouTube Music/InnerTube browsing, streaming resolution, search, charts, recommendations and radio/autoplay.
- Lossless/Hi-Res streaming preference, provider modules and addons (playback candidates unchanged).
- Queue operations: play now/next, enqueue, shuffle, repeat off/all/one, move, remove, insert, clear, jump, endless/radio queue, autoplay toggle.
- Offline downloads: resolver, transfer, payload validation, MP4/FLAC remux, audio restore scan, clear-all, auto-save liked, download lyrics.
- Local music import/library, embedded metadata/artwork, scrobbling, backups, Canvas, synced video, lyrics fetching/caching/translation.
- Native audio: Oboe output, DspProcessor, ParametricEq, SoXR resampling, AutoMix, USB bit-perfect/DSD, 16 KB page alignment.
- Services: `MusicPlaybackService`, media notification, Android Auto media library, Cast, Discord Rich Presence, Glance widgets, update manager.

## Design tokens for this pass

- Brand accent: lime/olive (`#C9FB00`, `#012226`, `#486300`, `#E0FE5B`) mapped through MaterialTheme roles; no crimson/rose UI hex literals.
- Cadence base spacing 4/8/12/16/20/24/32/40/48 dp; page margin 20 dp; section gap 28 dp; radii 8/12/16/20/24/full; tonal surfaces; glass only for floating chrome.
