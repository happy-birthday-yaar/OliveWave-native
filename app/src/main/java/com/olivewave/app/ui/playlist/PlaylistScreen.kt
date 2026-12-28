package com.olivewave.app.ui.playlist

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.olivewave.app.R
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.olivewave.app.data.generate.GeneratedTrack
import com.olivewave.app.data.playlist.SavedPlaylist
import com.olivewave.app.data.playlist.LIKED_SONGS_MODE
import com.olivewave.app.data.playlist.PlaylistImportManager
import com.olivewave.app.data.playlist.isYouTubeOnly
import com.olivewave.app.playback.toPlayableTrack
import com.olivewave.app.ui.common.ArtworkImage
import com.olivewave.app.ui.common.ExpressiveHeader
import com.olivewave.app.ui.common.PlaylistCover
import com.olivewave.app.ui.common.TrackContextMenuSheet
import com.olivewave.app.ui.common.TrackMenuCapabilities
import com.olivewave.app.ui.common.TrackMenuTarget
import com.olivewave.app.ui.common.adaptiveContentWidth
import com.olivewave.app.ui.common.staggeredEntrance
import com.olivewave.app.ui.shell.FloatingNavDefaults
import com.olivewave.app.ui.theme.CadenceRadii
import com.olivewave.app.ui.theme.ExpressivePillShape
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Faithful port of playlist.js's saved-playlists screen (§4): card list
 * backed by Room via PlaylistViewModel, expand/collapse with lazy track
 * rendering, the "just generated" regenerate bar, export bottom sheet
 * (CSV/M3U), Generate Similar, and delete — plus the shared track context
 * menu (§1.7) with Copy + Delete Scrobble enabled (this screen's full
 * capability set, matching the original's playlist.js menu exactly).
 */

internal enum class PlaylistFilter(@androidx.annotation.StringRes val labelRes: Int) {
    ALL(R.string.pl_filter_all),
    LIKED(R.string.wave_widget_playlist_liked),
    GENERATED(R.string.pl_filter_generated),
    YTMUSIC(R.string.pl_filter_ytmusic),
    SPOTIFY(R.string.pl_filter_spotify),
    IMPORTED(R.string.pl_filter_imported),
    PINNED(R.string.pl_filter_pinned),
}

private val GENERATED_MODES = setOf(
    "discover", "generate", "recommendations", "mix", "top", "recent",
    "similar-tracks", "similar-artists", "tag", "never-heard", "library", "radio"
)

/** One row in the Stitch-style divided Library list. */
private sealed interface LibraryRow {
    val key: String

    data object Downloads : LibraryRow {
        override val key = "downloads_row"
    }

    data class Spotify(val playlist: com.olivewave.app.data.playlist.SpotifyUserPlaylist) : LibraryRow {
        override val key = "sp_${playlist.id}"
    }

    data class Local(val playlist: SavedPlaylist, val pinnedShortcut: Boolean = false) : LibraryRow {
        override val key = "pl_${playlist.id}_${playlist.remotePlaylistId ?: "local"}"
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaylistScreen(
    onOpenPlaylist: (Long) -> Unit = {},
    onOpenFeedPlaylist: (String) -> Unit = {},
    onOpenGenerator: () -> Unit = {},
    viewModel: PlaylistViewModel = hiltViewModel(),
) {
    val textContext = LocalContext.current

    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val musicPlayer = com.olivewave.app.ui.player.LocalMusicPlayer.current
    val playbackState by musicPlayer.listPlaybackState.collectAsStateWithLifecycle()
    val addToPlaylist = com.olivewave.app.ui.player.LocalAddToPlaylist.current
    val haptic = androidx.compose.ui.platform.LocalHapticFeedback.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by rememberSaveable { mutableStateOf(PlaylistFilter.ALL) }
    // Mock's "Edit" nav action: enters multi-select mode so plain taps toggle
    // selection (long-press selection keeps working as before).
    var editMode by rememberSaveable { mutableStateOf(false) }
    var coverEditorPlaylistId by remember { mutableStateOf<Long?>(null) }
    var coverPickerPlaylistId by remember { mutableStateOf<Long?>(null) }
    val coverPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        val playlistId = coverPickerPlaylistId
        if (uri != null && playlistId != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            viewModel.setCustomCover(playlistId, uri.toString())
        }
        coverPickerPlaylistId = null
    }

    // Re-reads from Room whenever this tab regains visibility — this is how
    // a playlist just saved by Generate shows up here without polling.
    LifecycleResumeEffect(Unit) {
        viewModel.load()
        onPauseOrDispose { }
    }

    var menuTarget by remember { mutableStateOf<Pair<Long, GeneratedTrack>?>(null) }
    var selectedPlaylists by remember { mutableStateOf(setOf<Long>()) }
    var showMultipleDeleteConfirm by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            Modifier
                .fillMaxSize()
                .adaptiveContentWidth(maxWidth = 860.dp)
                .align(Alignment.TopCenter),
        ) {
            var sortMenuExpanded by remember { mutableStateOf(false) }
            ExpressiveHeader(
                title = if (selectedPlaylists.isNotEmpty()) stringResource(R.string.pl_selected_count, selectedPlaylists.size) else stringResource(R.string.pl_title),
                subtitle = if (selectedPlaylists.isNotEmpty()) stringResource(R.string.pl_select_more_hint) else null,
                actions = {
                    if (selectedPlaylists.isNotEmpty()) {
                        IconButton(
                            onClick = { showMultipleDeleteConfirm = true },
                            modifier = Modifier.size(40.dp),
                        ) {
                            Icon(Icons.Rounded.Delete, contentDescription = stringResource(R.string.pl_delete_selected_cd), tint = MaterialTheme.colorScheme.error)
                        }
                        IconButton(
                            onClick = {
                                selectedPlaylists = setOf()
                                editMode = false
                            },
                            modifier = Modifier.size(40.dp),
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.pl_clear_selection_cd))
                        }
                    } else {
                        // Mock's iOS-style header: Edit / Done text action, the 40dp
                        // create-playlist circle, and the listener avatar.
                        TextButton(
                            onClick = { editMode = !editMode },
                            contentPadding = PaddingValues(horizontal = 8.dp),
                        ) {
                            Text(
                                text = if (editMode) stringResource(R.string.common_done) else "Edit",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        Surface(
                            onClick = viewModel::openCreateDialog,
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            contentColor = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(40.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Rounded.Add,
                                    contentDescription = stringResource(R.string.pl_create_cd),
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        }
                        com.olivewave.app.ui.home.ProfileAvatar(
                            avatarUrl = null,
                            modifier = Modifier.size(44.dp),
                        )
                    }
                },
            )

            // Search within the library, then the category pills, then the
            // sort/count row - the Stitch Library order.
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            textContext.getString(R.string.pl_search_playlists),
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 1,
                        )
                    },
                    leadingIcon = {
                        Icon(Icons.Rounded.Search, contentDescription = textContext.getString(R.string.wave_widget_search), modifier = Modifier.size(20.dp))
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Rounded.Clear, contentDescription = textContext.getString(R.string.search_clear_cd), modifier = Modifier.size(18.dp))
                            }
                        }
                    },
                    singleLine = true,
                    shape = CadenceRadii.Default,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = androidx.compose.ui.graphics.Color.Transparent,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp),
                )

                FilledTonalButton(
                    onClick = onOpenGenerator,
                    shapes = ButtonDefaults.shapes(shape = CadenceRadii.Default),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Icon(
                        Icons.Rounded.AutoAwesome,
                        contentDescription = textContext.getString(R.string.nav_generator),
                        modifier = Modifier.size(20.dp),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        textContext.getString(R.string.nav_generator),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            // Cadence filter pills: full-round chips, primary when active.
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                PlaylistFilter.entries.forEach { filter ->
                    val isSelected = selectedFilter == filter
                    Surface(
                        onClick = {
                            haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.TextHandleMove)
                            selectedFilter = filter
                        },
                        shape = CadenceRadii.Full,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainer,
                        contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.height(32.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 16.dp)) {
                            Text(
                                text = stringResource(filter.labelRes),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }

            // Sort + item count, mirroring Stitch's "Recently played / 11 items" row.
            val totalPlaylistsCount = state.playlists.size + (if (state.isSpotifySyncEnabled) state.spotifyPlaylists.size else 0)
            // A playlist whose remote count is still unknown adds 0 rather than hiding the whole total.
            val totalTracks = state.playlists.sumOf { it.remoteTrackCount ?: it.tracks.size } +
                (if (state.isSpotifySyncEnabled) state.spotifyPlaylists.sumOf { it.trackCount ?: 0 } else 0)
            val sortLabel = stringResource(
                when (state.sortMode) {
                    PlaylistSortMode.DATE_DESC -> R.string.pl_sort_newest
                    PlaylistSortMode.DATE_ASC -> R.string.pl_sort_oldest
                    PlaylistSortMode.NAME -> R.string.pl_sort_name
                    PlaylistSortMode.TRACK_COUNT -> R.string.pl_sort_track_count
                },
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 20.dp, top = 4.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { sortMenuExpanded = true }
                                .padding(horizontal = 4.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                Icons.AutoMirrored.Rounded.Sort,
                                contentDescription = stringResource(R.string.pl_sort_cd),
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                sortLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        DropdownMenu(
                            expanded = sortMenuExpanded,
                            onDismissRequest = { sortMenuExpanded = false },
                            shape = CadenceRadii.Default,
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            tonalElevation = 4.dp,
                            shadowElevation = 10.dp,
                            modifier = Modifier.padding(vertical = 4.dp),
                        ) {
                            val sortOptions = listOf(
                                PlaylistSortMode.DATE_DESC to R.string.pl_sort_newest,
                                PlaylistSortMode.DATE_ASC to R.string.pl_sort_oldest,
                                PlaylistSortMode.NAME to R.string.pl_sort_name,
                                PlaylistSortMode.TRACK_COUNT to R.string.pl_sort_track_count,
                            )
                            sortOptions.forEach { (mode, labelRes) ->
                                val selected = state.sortMode == mode
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = stringResource(labelRes),
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                        )
                                    },
                                    trailingIcon = if (selected) {
                                        {
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(18.dp),
                                            )
                                        }
                                    } else null,
                                    onClick = {
                                        viewModel.setSortMode(mode)
                                        sortMenuExpanded = false
                                    },
                                )
                            }
                        }
                    }
                    Spacer(Modifier.weight(1f))
                    Text(
                        text = stringResource(R.string.pl_count_tracks, totalPlaylistsCount, totalTracks),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = FontFamily.Monospace,
                            fontFeatureSettings = "tnum",
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                    )
                }
                HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
            }

            val filteredPlaylists = remember(state.playlists, searchQuery, selectedFilter) {
                state.playlists
                    .filter { pl ->
                        when (selectedFilter) {
                            PlaylistFilter.ALL -> true
                            PlaylistFilter.LIKED -> pl.mode == LIKED_SONGS_MODE || pl.title.equals(textContext.getString(R.string.spotify_liked_songs_title), ignoreCase = true) || pl.remotePlaylistId?.let(PlaylistImportManager::isYtLikedId) == true || pl.remotePlaylistId == "LM"
                            PlaylistFilter.GENERATED -> pl.mode in GENERATED_MODES || pl.discoverSignature != null
                            PlaylistFilter.YTMUSIC -> pl.isYouTubeOnly || pl.remotePlaylistId != null
                            PlaylistFilter.SPOTIFY -> false
                            PlaylistFilter.IMPORTED -> pl.mode == "imported" || pl.mode == "custom"
                            PlaylistFilter.PINNED -> pl.isPinned
                        }
                    }
                    .filter { it.matchesPlaylistSearch(searchQuery) }
            }

            val filteredSpotifyPlaylists = remember(state.spotifyPlaylists, searchQuery, selectedFilter) {
                if (selectedFilter != PlaylistFilter.ALL && selectedFilter != PlaylistFilter.SPOTIFY && selectedFilter != PlaylistFilter.LIKED) {
                    emptyList()
                } else if (selectedFilter == PlaylistFilter.LIKED) {
                    state.spotifyPlaylists.filter { it.id == "liked" && (searchQuery.isBlank() || it.name.contains(searchQuery, ignoreCase = true)) }
                } else if (searchQuery.isBlank()) {
                    state.spotifyPlaylists
                } else {
                    state.spotifyPlaylists.filter {
                        it.name.contains(searchQuery, ignoreCase = true)
                    }
                }
            }

            val effectiveSpotify = if (state.isSpotifySyncEnabled) filteredSpotifyPlaylists else emptyList()
            val downloadedCount by viewModel.downloadedCount.collectAsStateWithLifecycle()
            // Mock's grouped "Library categories" card owns the Downloads entry on the
            // unfiltered view; every other view keeps the standalone Downloads row.
            val showCategoryCard = searchQuery.isBlank() && selectedFilter == PlaylistFilter.ALL &&
                !editMode && selectedPlaylists.isEmpty()
            // Downloads lives here now (it left the Home/Stats headers): always
            // shown, except while a search for something else is typed.
            val showDownloadsCard = !showCategoryCard && (searchQuery.isBlank() ||
                "downloads".contains(searchQuery.trim(), ignoreCase = true)) &&
                (selectedFilter == PlaylistFilter.ALL || selectedFilter == PlaylistFilter.IMPORTED)

            // Stitch pins Liked Songs above the rest of the library. The row
            // keeps the full playlist actions by reusing PlaylistCard.
            val pinnedLikedPlaylist = filteredPlaylists.firstOrNull { it.mode == LIKED_SONGS_MODE }
            val regularPlaylists = if (pinnedLikedPlaylist == null) {
                filteredPlaylists
            } else {
                filteredPlaylists.filterNot { it.id == pinnedLikedPlaylist.id }
            }
            val libraryRows = buildList {
                if (pinnedLikedPlaylist != null) add(LibraryRow.Local(pinnedLikedPlaylist, pinnedShortcut = true))
                if (showDownloadsCard) add(LibraryRow.Downloads)
                effectiveSpotify.forEach { add(LibraryRow.Spotify(it)) }
                regularPlaylists.forEach { add(LibraryRow.Local(it)) }
            }

            // Mock "Recently Added" grid: the four newest dated playlists,
            // only in the unfiltered library view (search/filter already
            // narrows the list directly below it).
            val recentlyAddedPlaylists = remember(state.playlists, searchQuery, selectedFilter) {
                if (searchQuery.isBlank() && selectedFilter == PlaylistFilter.ALL) {
                    state.playlists
                        .filter { it.createdAtMillis > 0L }
                        .sortedByDescending { it.createdAtMillis }
                        .take(4)
                } else {
                    emptyList()
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)),
            ) {
                when {
                    state.isLoading && state.playlists.isEmpty() && !state.isGenerating -> LoadingState()
                    !showDownloadsCard && filteredPlaylists.isEmpty() && !state.isGenerating &&
                        effectiveSpotify.isEmpty() -> EmptyState()
                    else -> LazyColumn(
                        // Keep the header gap fixed instead of scrolling extra top padding away.
                        contentPadding = PaddingValues(top = 4.dp, bottom = FloatingNavDefaults.contentBottomPadding()),
                        // One continuous Stitch list: rows sit on the canvas and
                        // hairline dividers do the separation.
                        verticalArrangement = Arrangement.spacedBy(0.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                    ) {
                        if (state.isGenerating) {
                            item(key = "generationProgress", contentType = "generationProgress") {
                                Box(Modifier.padding(vertical = 6.dp)) {
                                    com.olivewave.app.ui.common.GenerationProgressCard(message = state.generatingMessage)
                                }
                            }
                        }

                        if (state.justSavedBannerVisible) {
                            item(key = "banner") {
                                LaunchedEffect(state.justSavedBannerVisible) {
                                    kotlinx.coroutines.delay(3000)
                                    viewModel.dismissJustSavedBanner()
                                }
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 6.dp),
                                ) {
                                    Text(
                                        textContext.getString(R.string.pl_playlist_saved),
                                        modifier = Modifier.padding(14.dp),
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        fontWeight = FontWeight.Medium,
                                    )
                                }
                            }
                        }

                        if (showCategoryCard) {
                            item(key = "library_categories", contentType = "library_categories") {
                                LibraryCategoryCard(
                                    activeFilter = selectedFilter,
                                    spotifyEnabled = state.isSpotifySyncEnabled,
                                    downloadedCount = downloadedCount,
                                    onSelectFilter = { filter ->
                                        haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.TextHandleMove)
                                        selectedFilter = filter
                                    },
                                    onOpenDownloads = {
                                        haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.TextHandleMove)
                                        viewModel.openDownloads()
                                    },
                                    modifier = Modifier
                                        .padding(bottom = 28.dp)
                                        .staggeredEntrance(0),
                                )
                            }
                        }

                        if (recentlyAddedPlaylists.isNotEmpty()) {
                            item(key = "recently_added", contentType = "recently_added") {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 28.dp)
                                        .staggeredEntrance(0),
                                ) {
                                    // No "See All" action: the full library
                                    // list is directly below this grid.
                                    Text(
                                        text = "Recently Added",
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = MaterialTheme.colorScheme.onBackground,
                                    )
                                    Spacer(Modifier.height(16.dp))
                                    val recentlyAddedRows = recentlyAddedPlaylists.chunked(2)
                                    recentlyAddedRows.forEachIndexed { rowIndex, rowPlaylists ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                                        ) {
                                            rowPlaylists.forEachIndexed { cellIndex, playlist ->
                                                RecentlyAddedTile(
                                                    playlist = playlist,
                                                    onClick = { onOpenPlaylist(playlist.id) },
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .staggeredEntrance(rowIndex * 2 + cellIndex),
                                                )
                                            }
                                            if (rowPlaylists.size == 1) Spacer(Modifier.weight(1f))
                                        }
                                        if (rowIndex < recentlyAddedRows.lastIndex) {
                                            Spacer(Modifier.height(16.dp))
                                        }
                                    }
                                }
                            }
                        }

                        itemsIndexed(
                            items = libraryRows,
                            key = { _, row -> row.key },
                        ) { index, row ->
                            val showDivider = index < libraryRows.lastIndex
                            when (row) {
                                LibraryRow.Downloads -> Box(Modifier.animateItem().staggeredEntrance(index)) {
                                    DownloadsHeroCard(
                                        downloadedCount = downloadedCount,
                                        onClick = viewModel::openDownloads,
                                        showDivider = showDivider,
                                    )
                                }

                                is LibraryRow.Spotify -> Box(Modifier.animateItem().staggeredEntrance(index)) {
                                    SpotifyPlaylistCard(
                                        playlist = row.playlist,
                                        onClick = {
                                            val routeId = if (row.playlist.id == "liked") "sp_liked" else "sp_${row.playlist.id}"
                                            onOpenFeedPlaylist(routeId)
                                        },
                                        showDivider = showDivider,
                                    )
                                }

                                is LibraryRow.Local -> {
                                    val playlist = row.playlist
                                    Box(Modifier.animateItem().staggeredEntrance(index)) {
                                        PlaylistCard(
                                            playlist = playlist,
                                            isNewest = playlist.id == state.newestId,
                                            isRegenerating = state.regeneratingId == playlist.id,
                                            currentTrack = playbackState.current,
                                            isPlaying = playbackState.isPlaying,
                                            playbackSource = playbackState.sourceLabel,
                                            onClick = {
                                                if (editMode || selectedPlaylists.isNotEmpty()) {
                                                    selectedPlaylists = if (selectedPlaylists.contains(playlist.id)) selectedPlaylists - playlist.id else selectedPlaylists + playlist.id
                                                } else {
                                                    onOpenPlaylist(playlist.id)
                                                }
                                            },
                                            onExport = { viewModel.openExportSheet(playlist.id) },
                                            onRename = { viewModel.requestRename(playlist.id) },
                                            onEditCover = { coverEditorPlaylistId = playlist.id },
                                            onTogglePin = { viewModel.togglePinned(playlist.id) },
                                            onDownload = { viewModel.downloadPlaylist(playlist.id) },
                                            onRegenerate = {
                                                viewModel.regenerate(playlist.id) { newId ->
                                                    onOpenPlaylist(newId)
                                                }
                                            },
                                            onDelete = { viewModel.requestDelete(playlist.id) },
                                            onMakeLocal = { viewModel.makeLocal(playlist.id) },
                                            onPlay = {
                                                musicPlayer.playQueue(
                                                    playlist.tracks.map(GeneratedTrack::toPlayableTrack),
                                                    startIndex = 0,
                                                    sourceLabel = playlist.title,
                                                )
                                            },
                                            isSelected = selectedPlaylists.contains(playlist.id),
                                            onLongClick = {
                                                selectedPlaylists = if (selectedPlaylists.contains(playlist.id)) selectedPlaylists - playlist.id else selectedPlaylists + playlist.id
                                            },
                                            pinnedShortcut = row.pinnedShortcut,
                                            showDivider = showDivider,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (showMultipleDeleteConfirm) {
            AlertDialog(
                onDismissRequest = { showMultipleDeleteConfirm = false },
                title = { Text(stringResource(R.string.pl_delete_multi_title)) },
                text = { Text(stringResource(R.string.pl_delete_multi_text, selectedPlaylists.size)) },
                confirmButton = {
                    TextButton(
                        onClick = {
                            viewModel.deleteMultiple(selectedPlaylists)
                            selectedPlaylists = setOf()
                            showMultipleDeleteConfirm = false
                        }
                    ) {
                        Text(stringResource(R.string.common_delete), color = MaterialTheme.colorScheme.error)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showMultipleDeleteConfirm = false }) { Text(stringResource(R.string.common_cancel)) }
                },
            )
        }

        state.toastMessage?.let { msg ->
            LaunchedEffect(msg) {
                kotlinx.coroutines.delay(3000)
                viewModel.dismissToast()
            }
            Surface(
                shape = ExpressivePillShape,
                color = MaterialTheme.colorScheme.inverseSurface,
                modifier = Modifier.align(Alignment.BottomCenter)
                    .padding(bottom = FloatingNavDefaults.contentBottomPadding() + 12.dp),
            ) {
                Text(msg, color = MaterialTheme.colorScheme.inverseOnSurface, modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp))
            }
        }
    }

    // ── Export bottom sheet (§4.6) ──
    state.exportSheetForPlaylistId?.let { id ->
        ExportBottomSheet(
            onDismiss = viewModel::dismissExportSheet,
            onSaveCsv = { viewModel.exportSave(id, ExportFormat.CSV) },
            onSaveM3u = { viewModel.exportSave(id, ExportFormat.M3U) },
            onShareCsv = { viewModel.exportShare(id, ExportFormat.CSV) },
            onShareM3u = { viewModel.exportShare(id, ExportFormat.M3U) },
        )
    }

    // ── Delete confirm dialog ──
    if (state.deleteConfirmForPlaylistId != null) {
        AlertDialog(
            onDismissRequest = viewModel::dismissDeleteConfirm,
            title = { Text(stringResource(R.string.pl_delete_single_title)) },
            text = { Text(stringResource(R.string.pl_delete_undone)) },
            confirmButton = { TextButton(onClick = viewModel::confirmDelete) { Text(stringResource(R.string.common_delete)) } },
            dismissButton = { TextButton(onClick = viewModel::dismissDeleteConfirm) { Text(stringResource(R.string.common_cancel)) } },
        )
    }

    // ── Delete-scrobble authorization-required dialog ──
    if (state.createDialogVisible) {
        var title by remember(state.createDialogVisible) { mutableStateOf("") }
        // Cadence "New Playlist": a quiet sheet with one prominent name field
        // and Cancel / Create as text actions.
        AlertDialog(
            onDismissRequest = viewModel::dismissCreateDialog,
            shape = com.olivewave.app.ui.theme.CadenceRadii.Xxl,
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Text(
                    stringResource(R.string.pl_create_title),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                )
            },
            text = {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    placeholder = { Text(stringResource(R.string.pl_name_label)) },
                    textStyle = MaterialTheme.typography.headlineSmall,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = androidx.compose.ui.graphics.Color.Transparent,
                    ),
                    singleLine = true,
                )
            },
            confirmButton = {
                TextButton(onClick = { viewModel.createCustomPlaylist(title) }, enabled = title.isNotBlank()) {
                    Text(stringResource(R.string.common_create), color = MaterialTheme.colorScheme.primary)
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::dismissCreateDialog) {
                    Text(stringResource(R.string.common_cancel), color = MaterialTheme.colorScheme.primary)
                }
            },
        )
    }

    state.renamePlaylistId?.let { playlistId ->
        val playlist = state.playlists.firstOrNull { it.id == playlistId }
        var title by remember(playlistId) { mutableStateOf(playlist?.title.orEmpty()) }
        AlertDialog(
            onDismissRequest = viewModel::dismissRename,
            title = { Text(stringResource(R.string.pl_rename_title)) },
            text = {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(stringResource(R.string.pl_name_label)) },
                    singleLine = true,
                )
            },
            confirmButton = {
                TextButton(onClick = { viewModel.renamePlaylist(title) }, enabled = title.isNotBlank()) { Text(stringResource(R.string.common_rename)) }
            },
            dismissButton = { TextButton(onClick = viewModel::dismissRename) { Text(stringResource(R.string.common_cancel)) } },
        )
    }

    coverEditorPlaylistId?.let { playlistId ->
        state.playlists.firstOrNull { it.id == playlistId }?.let { playlist ->
            AlertDialog(
                onDismissRequest = { coverEditorPlaylistId = null },
                title = { Text(stringResource(R.string.pl_cover_title)) },
                text = {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        PlaylistCover(playlist = playlist, modifier = Modifier.size(132.dp), cornerRadius = 26.dp)
                        Spacer(Modifier.height(16.dp))
                        Text(
                            if (playlist.customCoverUri.isNullOrBlank()) {
                                stringResource(R.string.pl_cover_auto_desc)
                            } else {
                                stringResource(R.string.pl_cover_custom_desc)
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            coverPickerPlaylistId = playlist.id
                            coverEditorPlaylistId = null
                            com.olivewave.app.ui.common.launchSafely(coverPicker, arrayOf("image/*"), context)
                        },
                    ) {
                        Text(if (playlist.customCoverUri.isNullOrBlank()) stringResource(R.string.pl_choose_image) else stringResource(R.string.pl_change_image))
                    }
                },
                dismissButton = {
                    Row {
                        if (!playlist.customCoverUri.isNullOrBlank()) {
                            TextButton(
                                onClick = {
                                    viewModel.setCustomCover(playlist.id, null)
                                    coverEditorPlaylistId = null
                                },
                            ) { Text(stringResource(R.string.pl_use_automatic)) }
                        }
                        TextButton(onClick = { coverEditorPlaylistId = null }) { Text(stringResource(R.string.common_done)) }
                    }
                },
            )
        }
    }

    if (state.deleteScrobbleAuthRequired) {
        AlertDialog(
            onDismissRequest = viewModel::dismissDeleteScrobbleAuthRequired,
            title = { Text(stringResource(R.string.pl_scrobble_auth_title)) },
            text = { Text(stringResource(R.string.pl_scrobble_auth_text)) },
            confirmButton = { TextButton(onClick = viewModel::dismissDeleteScrobbleAuthRequired) { Text(stringResource(R.string.pl_scrobble_auth_ok)) } },
        )
    }

    // ── Shared track context menu (§1.7) ──
    menuTarget?.let { (playlistId, track) ->
        TrackContextMenuSheet(
            target = TrackMenuTarget.Track(track.name, track.artist, track.url),
            capabilities = TrackMenuCapabilities(showDeleteScrobble = true),
            playbackSourceLabel = state.playlists.firstOrNull { it.id == playlistId }?.title ?: "Playlists",
            onDismiss = { menuTarget = null },
            onDeleteScrobble = { name, artist -> viewModel.deleteScrobble(name, artist) },
            onRefreshArtwork = { viewModel.refreshArtwork(track.name, track.artist) },
        )
    }
}

private fun SavedPlaylist.matchesPlaylistSearch(query: String): Boolean =
    query.isBlank() ||
        title.contains(query, ignoreCase = true) ||
        tracks.any { t ->
            t.name.contains(query, ignoreCase = true) ||
                t.artist.contains(query, ignoreCase = true)
        }
