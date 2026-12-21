# Cadence Feature Audit (Dec 2026)

Ten parallel audits over the OliveWave codebase. Goal: decide what a clean
Cadence (Apple-Music-like) music app keeps, hides, or removes.
Nothing in this document has been deleted yet - it is the approval list.

## 1. Safe cleanup (dead code, unreachable UI, duplicates)

High confidence - no user-facing feature is lost.

### Dead / unreachable
- Jam bottom sheet `OliveWaveJamSheet` (2nd Jam UI) + dead hosts in Home/Settings/MainShell.
- `PodcastsScreen` (route unreachable; feed shelves and show page work).
- Home: `PodiumSection*`, `HomeNowPlayingBanner`, dead Jam sheet block.
- Playlist: unreachable `TrackContextMenuSheet`, unused `expandedIds`/`regenerateLatest`, `CountPill`.
- Stats: 12 unused components in `ListeningStatsComponents.kt`, unused VM outputs, dead Genre/avg-session enum values.
- Dock: `onOpenGenerator` FAB wiring (nothing renders it), unused `Screen.Home`/`Screen.Playlist`, unused `FeedBackAction`.
- Widgets: classic Now Playing + orphaned Obsidian Glass receivers/update pipeline, duplicate `WidgetActions`.
- Player: `BottomNavigationOverlay`, `PlayerCastMenuRow`, `YouTubeLikeButton`, `DeckWaveform`, `SongVideoPillSwitcher`, floating lyrics font slider, old lyrics renderer (`ui/player/oldlyrics`, ~4k lines).
- Wrapped debug archetype chips + debug prototype path.
- Auth: stranded Last.fm auth code in `AuthViewModel`.
- Discover: unused `refresh()`/`dismissError()`.
- Moods phone UI (unreachable; TV keeps its own).

### Duplicates
- Cover editor, rename dialog, delete confirm (PlaylistScreen vs PlaylistDetail).
- "Locate playing song" twice in PlaylistDetail; two reorder entry points.
- Download-lyrics setting in 3 places; rotating-background setting in 2.
- Two playlist detail screens (local vs feed/Spotify).
- Two Jam UIs; six widget providers; two update state holders.
- Cancel-all twice in Downloads; destructive "delete all" in Storage AND Downloads.
- Launcher: 9 icon aliases for one app (keep picker, trim aliases).

## 2. Off-mandate extras (decide: REMOVE / HIDE / KEEP)

| Feature | Recommendation |
|---|---|
| Support/donation prompt in Now Playing | REMOVE |
| Libre.fm scrobbler | REMOVE |
| Discord Rich Presence (default ON) | HIDE (opt-in) |
| Jam sessions (social listening) | HIDE |
| Podcasts vertical | HIDE (toggle already exists) |
| Wrapped | HIDE |
| Music recognition button | HIDE |
| Addons / plugin modules / JioSaavn | HIDE |
| Spotify account extras (keep public playlist import) | HIDE |
| New releases screen | KEEP (notification mandate) |
| Stats tab in dock | REMOVE from dock; stats stays as pushed screen |
| Launcher icon variants | HIDE picker extras / keep default |

## 3. Audiophile stack (decide: REMOVE / HIDE in Advanced / KEEP)

| Feature | Recommendation |
|---|---|
| Parametric EQ | HIDE (Settings > Audio) |
| AutoEQ catalog | REMOVE |
| USB DAC exclusive / bit-perfect, internal/Qualcomm direct, DSD | HIDE in Advanced |
| Loudness normalization | KEEP (default off) |
| Music haptics | REMOVE |
| Clarity / Studio Master presets | REMOVE |
| System effects bridge | REMOVE |
| Crossfade | KEEP |
| AutoMix + AutoMix popup | HIDE |
| Cast / Android Auto | HIDE |
| Signal path dialog | HIDE (Settings) |

## 4. Player cleanup (biggest cuts)

REMOVE: alternate seekbar styles, 4 alternate transport designs, queue lock,
inline player lyrics (4th mode), audio controls sheet extras (speed/pitch,
in-app volume, AutoEQ, haptics), AutoMix popup, video/canvas modes, fluid &
beat backgrounds, lyric ambient orbs, Monet engines, draggable Now Playing
bubble, badge-as-debug-launcher, lyrics style presets except Wave, lyrics
source picker, alignment setting, sync-type chip, provider credit.

KEEP: core transport, seekbar, queue (list, reorder, swipe-delete, undo),
lyrics (synced/karaoke, tap-to-seek, offset, share), sleep timer, like +
burst, add-to-playlist, quality badge, mini player (untouched), canvas,
blurred artwork background.

## 5. Downloads & Storage

- Keep one download manager (Downloads). Storage stays a cache manager:
  remove its duplicate "delete all downloads".
- Move folder/location settings to Storage; Downloads menu keeps lyrics,
  open in file manager, clear history, delete all.
- HIDE the 7-layout folder organization matrix behind Advanced.
- REMOVE the draggable floating download bubble (duplicate of the list).

## 6. Settings tree

- HIDE developer surfaces: cookie login, Spotify `sp_dc`, Last.fm key/secret,
  USB driver/buffer, Qualcomm/internal direct, DSD, addon URLs/race,
  diagnostics export, Jam server URL.
- HIDE niche: bass swap, haptics, USB volume mode, DSD, AMOLED? (keep),
  hide-nav-tabs, legacy track menu, canvas gradient blur.
- MERGE duplicates listed in section 1.
- MOVE: Language out of About, stats provider out of Scrobblers,
  recommendation source out of Spotify.
- ADD: playback notification settings (mandate gap).

## 7. Shell / navigation

- Dock: Home / Search / Library (Search promoted to the middle tab;
  Stats moves to the account sheet / Listening Stats route).
- One dock presentation (keep liquid Tabs, drop compact rail, classic MD3 bar).
- Rename dock label "Feed" -> "Home".
- REMOVE hide-nav-tabs setting.
