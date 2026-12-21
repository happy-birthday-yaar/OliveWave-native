package com.olivewave.app.ui.home

import androidx.compose.foundation.border
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Brush
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import com.olivewave.app.R
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Headset
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import com.olivewave.app.playback.toPlayableTrack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.ui.text.style.TextOverflow
import com.olivewave.app.ui.common.ArtworkImage
import com.olivewave.app.ui.common.ExpressiveHeader
import com.olivewave.app.ui.common.HeaderActionIcon
import com.olivewave.app.ui.common.safeHorizontalContentPadding
import com.olivewave.app.ui.common.staggeredEntrance
import com.olivewave.app.ui.common.adaptiveContentWidth
import com.olivewave.app.ui.common.TrackContextMenuSheet
import com.olivewave.app.ui.common.TrackMenuCapabilities
import com.olivewave.app.ui.common.TrackMenuTarget
import com.olivewave.app.ui.common.TrackMiniTrayData
import com.olivewave.app.ui.common.TrackMiniTraySheet
import com.olivewave.app.ui.theme.ArtworkShape
import com.olivewave.app.ui.theme.BadgePillShape
import com.olivewave.app.ui.theme.ExpressiveHeroShape
import com.olivewave.app.ui.theme.ExpressivePillShape
import com.olivewave.app.ui.theme.HeroInnerShape
import com.olivewave.app.ui.theme.ListContainerShape
import com.olivewave.app.ui.theme.NowPlayingCardShape
import com.olivewave.app.ui.theme.OliveRadii
import com.olivewave.app.ui.theme.StatPillShape
import com.olivewave.app.ui.theme.TrackRowShape
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.Scaffold
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.animation.expandVertically

import androidx.compose.animation.fadeIn
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment

import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.text.font.FontWeight
import com.olivewave.app.ui.shell.FloatingNavDefaults
import coil.compose.SubcomposeAsyncImage
import com.olivewave.app.data.repository.HomeAlbum
import com.olivewave.app.data.repository.HomeArtistItem
import com.olivewave.app.data.repository.HomeSortMode
import com.olivewave.app.data.repository.HomeTrack
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

// Immutable shapes hoisted out of composition: previously each of these was
// constructed inline inside row/card composables, i.e. re-allocated for every
// row on every recomposition. Rows are the hottest path while scrolling, so
// they must not allocate.

internal val ListContainerShape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
internal val TrackRowShape = RoundedCornerShape(12.dp)
internal val NowPlayingCardShape = RoundedCornerShape(16.dp)
internal val ArtworkShape = RoundedCornerShape(8.dp)
internal val BadgePillShape = OliveRadii.Pill
internal val StatPillShape = RoundedCornerShape(12.dp)
internal val HeroInnerShape = RoundedCornerShape(16.dp)

/**
 * Faithful port of home.html/home.js's layout, top to bottom:
 *  1. Header row — username pill (left) + live listen timer (right)
 *  2. Stats card — big "Scrobbles" number + arrow-to-Genres, then a
 *     Tracks / Artists / Albums row
 *  3. Mix card — "List" title + sort dropdown (Recent / Most Played /
 *     Last 7 Days / Last 30 Days), then the track list itself, with the
 *     Now Playing row always pinned first when present.
 * There's no separate "Now Playing card" — that was an earlier, simplified
 * substitute; the real app renders it as the first row of the same list.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onOpenSettings: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenDiscover: () -> Unit,
    onOpenGenres: () -> Unit = {},
    onOpenListeningStats: () -> Unit = {},
    onOpenDownloads: () -> Unit = {},
    avatarUrl: String? = null,
    viewModel: HomeViewModel = hiltViewModel(),
    artistAlbumNavigator: com.olivewave.app.ui.navigation.ArtistAlbumNavigator = hiltViewModel<ArtistAlbumNavBridgeHome>().navigator,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val jamViewModel: com.olivewave.app.ui.jam.OliveWaveJamViewModel = hiltViewModel()
    var showJamSheet by remember { mutableStateOf(false) }
    val lifecycleOwner = LocalLifecycleOwner.current

    val visible = com.olivewave.app.ui.common.LocalAmbientAnimationsActive.current
    LaunchedEffect(viewModel, lifecycleOwner, visible) {
        if (visible) lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.pollWhileActive()
        }
    }

    var menuTrack by remember { mutableStateOf<HomeTrack?>(null) }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            ExpressiveHeader(
                title = stringResource(R.string.nav_stats),
                actions = {
                    val settingsLabel = stringResource(R.string.settings)
                    HeaderActionIcon(Icons.Rounded.Search, "Search", onOpenSearch)
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier.semantics { contentDescription = settingsLabel },
                    ) {
                        ProfileAvatar(avatarUrl = avatarUrl, modifier = Modifier.size(38.dp))
                    }
                },
            )
        },
    ) { scaffoldPadding ->
        if (uiState.isLoading) {
            Column(Modifier.fillMaxSize().padding(scaffoldPadding).safeHorizontalContentPadding()) {
                HeaderRow(
                    displayUsername = uiState.username.ifBlank { "On this device" },
                    viewModel = viewModel,
                )
                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    com.olivewave.app.ui.common.ExpressiveLoadingIndicator(message = "Loading your listening history")
                }
            }
            return@Scaffold
        }

        // Hoisted so the stats header can tell when the list is back at its top.
        val listState = rememberLazyListState()
        val statsCollapse = rememberStatsHeaderCollapse()
        val statsScrollConnection = remember(statsCollapse, listState) { statsCollapse.connection(listState) }
        Box(
            modifier = Modifier.fillMaxSize().padding(scaffoldPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                Modifier
                    .fillMaxSize()
                    .adaptiveContentWidth(maxWidth = 860.dp)
                    .safeHorizontalContentPadding()
                    .nestedScroll(statsScrollConnection),
            ) {
            HeaderRow(
                displayUsername = when {
                    uiState.username.isNotBlank() -> uiState.username
                    uiState.isLocalStatsMode -> "On this device"
                    else -> uiState.username
                },
                viewModel = viewModel,
            )
            val stats = uiState.stats
            if (stats != null) {
                // Honest label: local Room aggregates are plays, not global scrobbles.
                val headlineLabel = if (uiState.isLocalStatsMode) "Plays" else "Scrobbles"
                // Banner and card condense into one row as the list scrolls up,
                // and open again when the list is scrolled back to its top.
                CollapsingStatsHeader(
                    state = statsCollapse,
                    listState = listState,
                    expanded = {
                        Column {
                            StatsCard(
                                scrobbles = stats.scrobbles,
                                trackCount = stats.trackCount,
                                artistCount = stats.artistCount,
                                albumCount = stats.albumCount,
                                headlineLabel = headlineLabel,
                                onOpenGenres = onOpenGenres,
                                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 0.dp, bottom = 0.dp),
                            )
                        }
                    },
                    compact = {
                        StatsCompactRow(
                            scrobbles = stats.scrobbles,
                            trackCount = stats.trackCount,
                            artistCount = stats.artistCount,
                            albumCount = stats.albumCount,
                            headlineLabel = headlineLabel,
                            onExpand = statsCollapse::expand,
                            onOpenGenres = onOpenGenres,
                            modifier = Modifier.padding(horizontal = 16.dp),
                        )
                    },
                )
                Spacer(Modifier.height(16.dp))
            }


            val pullState = androidx.compose.material3.pulltorefresh.rememberPullToRefreshState()
            PullToRefreshBox(
                isRefreshing = uiState.isRefreshing,
                onRefresh = viewModel::refresh,
                state = pullState,
                indicator = {
                    androidx.compose.material3.pulltorefresh.PullToRefreshDefaults.LoadingIndicator(
                        state = pullState,
                        isRefreshing = uiState.isRefreshing,
                        modifier = Modifier.align(Alignment.TopCenter),
                    )
                },
                modifier = Modifier.weight(1f).fillMaxWidth(),
            ) {
                LaunchedEffect(listState, uiState.allTracks.size) {
                    snapshotFlowNearEnd(listState) { viewModel.loadNextPage() }
                }

                // Computed off the main thread in HomeViewModel — see its
                // doc comment on `rows` for why this used to jank on every
                // Last.fm poll tick when it ran inline here instead.
                val rows by viewModel.rows.collectAsStateWithLifecycle()
                val playbackQueue = remember(rows) {
                    rows.mapNotNull { row ->
                        (row as? HomeRow.Track)?.track?.let { track ->
                            com.olivewave.app.playback.PlayableTrack(
                                title = track.name,
                                artist = track.artist,
                                artworkUrl = track.artworkUrl,
                                videoId = track.videoId,
                            )
                        }
                    }
                }
                val playbackIndexByRow = remember(rows) {
                    var nextPlaybackIndex = 0
                    IntArray(rows.size) { rowIndex ->
                        if (rows[rowIndex] is HomeRow.Track) nextPlaybackIndex++ else -1
                    }
                }
                // Content keys without the row index. Suffixing the index made
                // every key shift by one whenever a scrobble or now-playing row
                // landed on top, so the list threw away and rebuilt every
                // visible row (covers flashed, scroll jumped). Duplicates (the
                // same track scrobbled twice in a second) get an occurrence
                // counter instead, which stays stable as rows are prepended.
                val rowKeys = remember(rows) {
                    val seen = HashMap<String, Int>(rows.size)
                    Array(rows.size) { i ->
                        val base = when (val row = rows[i]) {
                            is HomeRow.DateHeader -> "date_${row.label}"
                            is HomeRow.Track -> if (row.track.isNowPlaying) {
                                "nowplaying_${row.track.key}"
                            } else {
                                "track_${row.track.key}_${row.track.timestampMillis}"
                            }
                            is HomeRow.Album -> "album_${row.album.artist}_${row.album.name}"
                            is HomeRow.Artist -> "artist_${row.artist.name}"
                        }
                        val n = seen[base] ?: 0
                        seen[base] = n + 1
                        if (n == 0) base else "${base}#$n"
                    }
                }
                val musicPlayer = com.olivewave.app.ui.player.LocalMusicPlayer.current
                // Long-press (deep press) on a track row opens the mini tray;
                // the 3-dot button keeps opening the full menu sheet.
                var miniTrayRowIndex by remember { mutableStateOf<Int?>(null) }

                Column(
                    Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp)
                        .clip(ListContainerShape)
                        .background(MaterialTheme.colorScheme.surfaceContainer),
                ) {
                    Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp)) {
                        MixHeader(sortMode = uiState.sortMode, onSortModeChange = viewModel::setSortMode)
                    }

                    if (uiState.extraService != null || uiState.statsSource == HomeStatsSource.LOCAL) {
                        val message = uiState.error ?: uiState.notice
                        if (message != null) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(message, style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
                                if (uiState.error != null) TextButton(onClick = viewModel::refresh) { Text("Retry") }
                            }
                        }
                    }

                    LazyColumn(
                        state = listState,
                        contentPadding = PaddingValues(
                            start = 8.dp,
                            end = 8.dp,
                            top = 0.dp,
                            bottom = FloatingNavDefaults.contentBottomPadding(),
                        ),
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        itemsIndexed(
                            rows,
                            key = { index, _ -> rowKeys.getOrNull(index) ?: index.toString() },
                            contentType = { _, row ->
                                when (row) {
                                    is HomeRow.DateHeader -> "date"
                                    is HomeRow.Track -> "track"
                                    is HomeRow.Album -> "album"
                                    is HomeRow.Artist -> "artist"
                                }
                            },
                        ) { rowIndex, row ->
                            Box(Modifier.animateItem().staggeredEntrance(rowIndex)) {
                                when (row) {
                                    is HomeRow.DateHeader -> DateHeaderRow(row.label)
                                    is HomeRow.Track -> TrackRow(
                                        track = row.track,
                                        badge = row.badge,
                                        onClick = {
                                            musicPlayer.playQueue(
                                                tracks = playbackQueue,
                                                startIndex = playbackIndexByRow.getOrElse(rowIndex) { 0 },
                                                sourceLabel = "Home",
                                            )
                                        },
                                        onLongClick = { miniTrayRowIndex = rowIndex },
                                        onMenuClick = { menuTrack = row.track },
                                    )
                                    is HomeRow.Album -> AlbumRow(
                                        album = row.album,
                                        badge = row.badge,
                                        onClick = {
                                            artistAlbumNavigator.openAlbum(
                                                title = row.album.name,
                                                artist = row.album.artist,
                                                browseId = "", // The room DB doesn't have browseId for HomeAlbum easily accessible here unless we added it, but HomeAlbum has no browseId field. It will search.
                                            )
                                        }
                                    )
                                    is HomeRow.Artist -> ArtistRow(
                                        artist = row.artist,
                                        badge = row.badge,
                                        onClick = {
                                            artistAlbumNavigator.openArtist(
                                                name = row.artist.name,
                                                browseId = "", // Will search by name
                                            )
                                        }
                                    )
                                }
                            }
                        }

                        if (rows.isEmpty()) {
                            item(key = "empty", contentType = "empty") {
                                Column(
                                    Modifier.fillMaxWidth().padding(vertical = 48.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                        modifier = Modifier.size(64.dp),
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                Icons.Rounded.MusicNote,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(28.dp),
                                            )
                                        }
                                    }
                                    Spacer(Modifier.height(12.dp))
                                    Text(
                                        stringResource(R.string.home_no_tracks),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }

                    miniTrayRowIndex?.let { trayIndex ->
                        (rows.getOrNull(trayIndex) as? HomeRow.Track)?.let { trayRow ->
                            TrackMiniTraySheet(
                                data = TrackMiniTrayData(
                                    title = trayRow.track.name,
                                    artist = trayRow.track.artist,
                                    artworkUrl = trayRow.track.artworkUrl,
                                    sourceLabel = "Home",
                                    onPlay = {
                                        musicPlayer.playQueue(
                                            tracks = playbackQueue,
                                            startIndex = playbackIndexByRow.getOrElse(trayIndex) { 0 },
                                            sourceLabel = "Home",
                                        )
                                    },
                                ),
                                onDismiss = { miniTrayRowIndex = null },
                            )
                        }
                    }
                }
            }
        }
    }
    }

    menuTrack?.let { track ->
        com.olivewave.app.ui.common.TrackContextMenuSheet(
            target = com.olivewave.app.ui.common.TrackMenuTarget.Track(track.name, track.artist, track.artworkUrl.orEmpty()),
            capabilities = com.olivewave.app.ui.common.TrackMenuCapabilities(showDeleteScrobble = true),
            playbackSourceLabel = "Home",
            onDismiss = { menuTrack = null },
        )
    }

    if (showJamSheet) {
        com.olivewave.app.ui.jam.OliveWaveJamSheet(
            viewModel = jamViewModel,
            onDismiss = { showJamSheet = false },
        )
    }
}

internal suspend fun snapshotFlowNearEnd(listState: LazyListState, onNearEnd: () -> Unit) {
    snapshotFlow {
        val info = listState.layoutInfo
        val total = info.totalItemsCount
        val lastVisible = info.visibleItemsInfo.lastOrNull()?.index ?: 0
        total > 0 && lastVisible >= total - 5
    }.collect { isNear -> if (isNear) onNearEnd() }
}

@dagger.hilt.android.lifecycle.HiltViewModel
class ArtistAlbumNavBridgeHome @javax.inject.Inject constructor(
    val navigator: com.olivewave.app.ui.navigation.ArtistAlbumNavigator
) : androidx.lifecycle.ViewModel()
