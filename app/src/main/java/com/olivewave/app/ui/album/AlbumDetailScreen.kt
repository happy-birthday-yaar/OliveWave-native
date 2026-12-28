package com.olivewave.app.ui.album

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.olivewave.app.R
import com.olivewave.app.data.model.ArtistAlbumItem
import com.olivewave.app.playback.PlayableTrack
import com.olivewave.app.ui.common.HeaderAnimatedVisibility
import com.olivewave.app.ui.common.ArtworkImage
import com.olivewave.app.ui.common.ExpressiveLoadingIndicator
import com.olivewave.app.ui.common.TrackContextMenuSheet
import com.olivewave.app.ui.common.TrackMenuCapabilities
import com.olivewave.app.ui.common.TrackMenuTarget
import com.olivewave.app.ui.common.safeDrawingBottomPadding
import com.olivewave.app.ui.common.staggeredEntrance
import com.olivewave.app.ui.common.safeHorizontalContentPadding
import com.olivewave.app.ui.common.adaptiveContentWidth
import com.olivewave.app.ui.player.LocalMiniPlayerScrollClearance
import com.olivewave.app.ui.player.LocalMusicPlayer
import com.olivewave.app.ui.player.PlayingWaveBars
import com.olivewave.app.ui.theme.CadenceRadii
import com.olivewave.app.ui.theme.CadenceSpacing

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AlbumDetailScreen(
    albumTitle: String,
    artistName: String = "",
    browseId: String? = null,
    onBack: () -> Unit,
    onOpenArtist: (name: String, browseId: String?) -> Unit = { _, _ -> },
    onOpenAlbum: (title: String, artist: String, browseId: String?) -> Unit = { _, _, _ -> },
    viewModel: AlbumViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val saveState by viewModel.saveUiState.collectAsStateWithLifecycle()
    val musicPlayer = LocalMusicPlayer.current
    val playbackState by musicPlayer.listPlaybackState.collectAsStateWithLifecycle()
    val haptic = LocalHapticFeedback.current

    // System back / predictive-back gesture is owned by the wrapping
    // PredictiveBackScreen in NavGraph (single handler per screen) — the
    // toolbar button below still pops directly via onBack.
    LaunchedEffect(albumTitle, artistName, browseId) {
        viewModel.loadAlbum(albumTitle, artistName, browseId)
    }

    var selectedTrackMenu by remember { mutableStateOf<PlayableTrack?>(null) }
    var showAlbumMenu by remember { mutableStateOf(false) }
    var downloadRequested by remember(albumTitle, artistName, browseId) { mutableStateOf(false) }
    val listState = rememberLazyListState()

    val showScrolledHeader by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 240
        }
    }

    val albumData = (uiState as? AlbumUiState.Success)?.data
    val canPlay = albumData?.tracks?.isNotEmpty() == true
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        when (val state = uiState) {
            is AlbumUiState.Loading -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    ExpressiveLoadingIndicator(message = "Loading $albumTitle...")
                }
            }
            is AlbumUiState.Error -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                        Text(
                            text = state.message,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(16.dp))
                        Button(onClick = { viewModel.loadAlbum(albumTitle, artistName, browseId) }) {
                            Text(stringResource(R.string.ly_retry))
                        }
                    }
                }
            }
            is AlbumUiState.Success -> {
                val data = state.data
                val isAlbumPlaying = playbackState.isPlaying &&
                    (playbackState.sourceLabel.contains(data.title, ignoreCase = true) || playbackState.current?.album.equals(data.title, ignoreCase = true))

                LazyColumn(
                    state = listState,
                    contentPadding = PaddingValues(
                        start = 20.dp,
                        end = 20.dp,
                        top = statusBarTop + 64.dp,
                        bottom = 32.dp + LocalMiniPlayerScrollClearance.current + safeDrawingBottomPadding(),
                    ),
                    modifier = Modifier
                        .fillMaxSize()
                        .adaptiveContentWidth(maxWidth = 860.dp)
                        .align(Alignment.TopCenter)
                        .safeHorizontalContentPadding(),
                ) {
                    // 1. Centered artwork hero + key metadata + actions.
                    item(key = "album_hero") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = CadenceSpacing.Sm),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(240.dp)
                                    .shadow(16.dp, CadenceRadii.Lg)
                                    .clip(CadenceRadii.Lg)
                                    .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                            ) {
                                ArtworkImage(
                                    name = data.title,
                                    artist = data.artist,
                                    embeddedUrl = data.artworkUrl ?: data.tracks.firstNotNullOfOrNull { it.artworkUrl?.takeIf(String::isNotBlank) },
                                    fallbackIcon = Icons.Rounded.Album,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }

                            Spacer(Modifier.height(CadenceSpacing.Base))

                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(CadenceSpacing.Xs),
                            ) {
                                Text(
                                    text = data.title,
                                    style = MaterialTheme.typography.headlineLarge,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 28.sp,
                                    letterSpacing = (-0.4).sp,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    textAlign = TextAlign.Center,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )

                                // Artist link(s): primary text, one link per artist.
                                val splitArtists = remember(data.artist) {
                                    com.olivewave.app.util.ArtistHelper.splitArtists(data.artist)
                                }
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(CadenceSpacing.Md, Alignment.CenterHorizontally),
                                    verticalArrangement = Arrangement.spacedBy(0.dp),
                                ) {
                                    splitArtists.forEach { artName ->
                                        Text(
                                            text = artName,
                                            style = MaterialTheme.typography.titleLarge,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.Medium,
                                            modifier = Modifier
                                                .clip(CadenceRadii.Sm)
                                                .clickable {
                                                    haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                                                    onOpenArtist(artName, if (splitArtists.size == 1) data.artistBrowseId else null)
                                                }
                                                .padding(horizontal = 4.dp, vertical = 4.dp),
                                        )
                                    }
                                }

                                // Metadata line, built only from fields we have:
                                // genre · year · type, as quiet uppercase mono.
                                val metaText = listOfNotNull(
                                    data.genres.firstOrNull()?.takeIf { it.isNotBlank() },
                                    data.releaseYear,
                                    data.releaseType,
                                ).joinToString(" \u00B7 ").uppercase()

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(CadenceSpacing.Sm),
                                ) {
                                    if (metaText.isNotBlank()) {
                                        Text(
                                            text = metaText,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = FontFamily.Monospace,
                                                fontFeatureSettings = "tnum",
                                                letterSpacing = 0.6.sp,
                                            ),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            textAlign = TextAlign.Center,
                                        )
                                    }
                                    if (isAlbumPlaying) {
                                        PlayingWaveBars(
                                            modifier = Modifier.size(22.dp, 16.dp),
                                            containerColor = Color.Transparent,
                                            waveColor = MaterialTheme.colorScheme.primary,
                                        )
                                    }
                                }
                            }

                            Spacer(Modifier.height(CadenceSpacing.Lg))

                            // Equal-width Play (filled) + Shuffle (tonal) buttons.
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(CadenceSpacing.Md),
                            ) {
                                Button(
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                                        viewModel.playAll()
                                    },
                                    enabled = data.tracks.isNotEmpty(),
                                    shape = CadenceRadii.Default,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary,
                                    ),
                                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp, pressedElevation = 0.dp),
                                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp),
                                ) {
                                    Icon(
                                        if (isAlbumPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                        contentDescription = null,
                                        modifier = Modifier.size(22.dp),
                                    )
                                    Spacer(Modifier.width(CadenceSpacing.Sm))
                                    Text(
                                        text = stringResource(R.string.dl_play_cd),
                                        style = MaterialTheme.typography.labelLarge,
                                    )
                                }

                                FilledTonalButton(
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                                        viewModel.playShuffle()
                                    },
                                    enabled = data.tracks.isNotEmpty(),
                                    shape = CadenceRadii.Default,
                                    colors = ButtonDefaults.filledTonalButtonColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                                        contentColor = MaterialTheme.colorScheme.primary,
                                    ),
                                    elevation = ButtonDefaults.filledTonalButtonElevation(defaultElevation = 0.dp, pressedElevation = 0.dp),
                                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp),
                                ) {
                                    Icon(
                                        Icons.Rounded.Shuffle,
                                        contentDescription = null,
                                        modifier = Modifier.size(20.dp),
                                    )
                                    Spacer(Modifier.width(CadenceSpacing.Sm))
                                    Text(
                                        text = stringResource(R.string.dl_shuffle_cd),
                                        style = MaterialTheme.typography.labelLarge,
                                    )
                                }
                            }

                            Spacer(Modifier.height(CadenceSpacing.Md))

                            // Utility icon: save-to-library (download lives in
                            // the top bar, next to the overflow menu).
                            FilledTonalIconButton(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                                    viewModel.saveToLibrary()
                                },
                                enabled = !saveState.isSaving && !saveState.savedToLibrary && data.tracks.isNotEmpty(),
                                shapes = IconButtonDefaults.shapes(),
                                colors = IconButtonDefaults.filledTonalIconButtonColors(
                                    containerColor = if (saveState.savedToLibrary) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
                                ),
                                modifier = Modifier.size(48.dp),
                            ) {
                                Icon(
                                    if (saveState.savedToLibrary) Icons.Rounded.Check else Icons.Rounded.BookmarkAdd,
                                    contentDescription = if (saveState.savedToLibrary) "Saved to library" else "Save album to library",
                                    modifier = Modifier.size(22.dp),
                                    tint = if (saveState.savedToLibrary) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                )
                            }

                            saveState.saveError?.let { message ->
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = message,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.error,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }

                            Spacer(Modifier.height(CadenceSpacing.Lg))
                        }
                    }

                    // 2. Track Items: one grouped surface, hairline-divided.
                    if (data.tracks.isEmpty()) {
                        item(key = "tracklist_empty") {
                            Text(
                                text = stringResource(R.string.alb_empty),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(vertical = CadenceSpacing.Sm),
                            )
                        }
                    }
                    itemsIndexed(
                        data.tracks,
                        key = { index, track -> "${track.videoId ?: track.title}_$index" },
                        contentType = { _, _ -> "album_track" },
                    ) { index, track ->
                        val isPlayingThis = playbackState.isPlaying &&
                            playbackState.current?.title.equals(track.title, ignoreCase = true) &&
                            (playbackState.current?.artist.isNullOrBlank() || playbackState.current?.artist.equals(track.artist, ignoreCase = true))

                        Column(
                            modifier = Modifier
                                .staggeredEntrance(index)
                                .clip(
                                    RoundedCornerShape(
                                        topStart = if (index == 0) 12.dp else 0.dp,
                                        topEnd = if (index == 0) 12.dp else 0.dp,
                                        bottomStart = if (index == data.tracks.lastIndex) 12.dp else 0.dp,
                                        bottomEnd = if (index == data.tracks.lastIndex) 12.dp else 0.dp,
                                    )
                                )
                                .background(MaterialTheme.colorScheme.surfaceContainerLowest),
                        ) {
                            AlbumTrackRow(
                                index = index,
                                track = track,
                                fallbackArtist = data.artist,
                                isPlaying = isPlayingThis,
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                                    viewModel.playAll(startIndex = index)
                                },
                                onMore = {
                                    haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                                    selectedTrackMenu = track
                                },
                            )
                            if (index != data.tracks.lastIndex) {
                                HorizontalDivider(
                                    thickness = 0.5.dp,
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                                )
                            }
                        }
                    }

                    // Tracklist footer: count and total length, from real fields.
                    val footerText = listOfNotNull(
                        data.trackCountText?.takeIf { it.isNotBlank() },
                        data.durationText?.takeIf { it.isNotBlank() },
                    ).joinToString(" • ")
                    if (footerText.isNotBlank()) {
                        item(key = "tracklist_footer") {
                            Text(
                                text = footerText,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFeatureSettings = "tnum",
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = CadenceSpacing.Sm, start = CadenceSpacing.Xs),
                            )
                        }
                    }

                    // 4. Description / Wiki Card
                    if (!data.description.isNullOrBlank()) {
                        item(key = "album_description") {
                            Card(
                                shape = CadenceRadii.Lg,
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                                modifier = Modifier.fillMaxWidth().padding(top = CadenceSpacing.Md),
                            ) {
                                Column(Modifier.padding(CadenceSpacing.Base)) {
                                    Text(
                                        text = "About this Album",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = data.description,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        lineHeight = MaterialTheme.typography.bodyMedium.lineHeight,
                                    )
                                }
                            }
                        }
                    }

                    // 5. Other Albums by Artist
                    if (data.otherAlbums.isNotEmpty()) {
                        item(key = "other_albums_header") {
                            Text(
                                text = "More by ${data.artist}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(top = CadenceSpacing.Md),
                            )
                        }

                        item(key = "other_albums_row") {
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(CadenceSpacing.Md),
                                contentPadding = PaddingValues(horizontal = 0.dp),
                            ) {
                                items(
                                    data.otherAlbums,
                                    key = { it.browseId.ifBlank { it.title } },
                                    contentType = { "other_album" },
                                ) { otherAlbum ->
                                    AlbumCard(
                                        item = otherAlbum,
                                        artist = data.artist,
                                        onClick = {
                                            onOpenAlbum(otherAlbum.title, data.artist, otherAlbum.browseId)
                                        },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Text-style contextual top bar: back arrow • "Album" / scrolled title • overflow.
        val topBarBg by animateColorAsState(
            targetValue = if (showScrolledHeader) MaterialTheme.colorScheme.background.copy(alpha = 0.98f) else Color.Transparent,
            animationSpec = tween(260),
            label = "topBarBg",
        )

        Surface(
            color = topBarBg,
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .adaptiveContentWidth(maxWidth = 860.dp)
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .heightIn(min = 56.dp)
                    .padding(start = CadenceSpacing.Sm, end = CadenceSpacing.Sm),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier
                        .clip(CadenceRadii.Default)
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                            onBack()
                        }
                        .padding(horizontal = 4.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.pd_back_cd),
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(Modifier.width(2.dp))
                    Text(
                        text = stringResource(R.string.pd_back_cd),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }

                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center,
                ) {
                    HeaderAnimatedVisibility(
                        visible = showScrolledHeader,
                        enter = fadeIn() + scaleIn(initialScale = 0.9f),
                        exit = fadeOut() + scaleOut(targetScale = 0.9f),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(28.dp).clip(CadenceRadii.Sm)) {
                                ArtworkImage(
                                    name = albumData?.title ?: albumTitle,
                                    artist = albumData?.artist ?: artistName,
                                    embeddedUrl = albumData?.artworkUrl,
                                    fallbackIcon = Icons.Rounded.Album,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }
                            Spacer(Modifier.width(CadenceSpacing.Sm))
                            Text(
                                text = albumData?.title ?: albumTitle,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                IconButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                        downloadRequested = true
                        viewModel.downloadAlbum()
                    },
                    enabled = canPlay && !downloadRequested,
                    modifier = Modifier.size(48.dp),
                ) {
                    Icon(
                        if (downloadRequested) Icons.Rounded.Check else Icons.Rounded.Download,
                        contentDescription = stringResource(R.string.pl_download_all),
                        tint = if (canPlay && !downloadRequested) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f),
                        modifier = Modifier.size(24.dp),
                    )
                }

                Box {
                    IconButton(
                        onClick = { showAlbumMenu = true },
                        modifier = Modifier.size(48.dp),
                    ) {
                        Icon(
                            Icons.Rounded.MoreHoriz,
                            contentDescription = stringResource(R.string.dl_options_cd),
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                    DropdownMenu(
                        expanded = showAlbumMenu,
                        onDismissRequest = { showAlbumMenu = false },
                    ) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.dl_play_cd)) },
                            leadingIcon = { Icon(Icons.Rounded.PlayArrow, contentDescription = null) },
                            enabled = canPlay,
                            onClick = {
                                showAlbumMenu = false
                                viewModel.playAll()
                            },
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.dl_shuffle_cd)) },
                            leadingIcon = { Icon(Icons.Rounded.Shuffle, contentDescription = null) },
                            enabled = canPlay,
                            onClick = {
                                showAlbumMenu = false
                                viewModel.playShuffle()
                            },
                        )
                        DropdownMenuItem(
                            text = { Text(if (saveState.savedToLibrary) "Saved to library" else "Save album to library") },
                            leadingIcon = {
                                Icon(
                                    if (saveState.savedToLibrary) Icons.Rounded.Check else Icons.Rounded.BookmarkAdd,
                                    contentDescription = null,
                                )
                            },
                            enabled = canPlay && !saveState.isSaving && !saveState.savedToLibrary,
                            onClick = {
                                showAlbumMenu = false
                                viewModel.saveToLibrary()
                            },
                        )
                    }
                }
            }
        }
    }

    // Context Menu Sheet for Tracks
    selectedTrackMenu?.let { track ->
        val safeArtist = track.artist.takeIf { !com.olivewave.app.util.ArtistHelper.isPlayCountOrStat(it) && it.isNotBlank() } ?: (uiState as? AlbumUiState.Success)?.data?.artist ?: ""
        val safeTrack = if (track.artist != safeArtist && safeArtist.isNotBlank()) track.copy(artist = safeArtist) else track
        TrackContextMenuSheet(
            target = TrackMenuTarget.Track(safeTrack.title, safeTrack.artist, ""),
            capabilities = TrackMenuCapabilities(showDeleteScrobble = false),
            playableTrack = safeTrack,
            playbackSourceLabel = albumTitle,
            onDismiss = { selectedTrackMenu = null },
        )
    }
}

/** Cadence track row: index (or playing bars) • title/artist • duration • overflow. */
@Composable
private fun AlbumTrackRow(
    index: Int,
    track: PlayableTrack,
    fallbackArtist: String,
    isPlaying: Boolean,
    onClick: () -> Unit,
    onMore: () -> Unit,
) {
    val primary = MaterialTheme.colorScheme.primary
    val duration = track.durationMs?.takeIf { it > 0 }
    val artist = track.artist.takeIf {
        it.isNotBlank() && !com.olivewave.app.util.ArtistHelper.isPlayCountOrStat(it)
    } ?: fallbackArtist

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (isPlaying) MaterialTheme.colorScheme.surfaceContainerLow else Color.Transparent)
            .clickable(onClick = onClick)
            .heightIn(min = 56.dp)
            .padding(start = CadenceSpacing.Base, end = 4.dp, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier.width(20.dp),
            contentAlignment = Alignment.Center,
        ) {
            if (isPlaying) {
                PlayingWaveBars(
                    modifier = Modifier.size(20.dp, 16.dp),
                    containerColor = Color.Transparent,
                    waveColor = primary,
                )
            } else {
                Text(
                    text = "${track.trackNumber ?: (index + 1)}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = FontFamily.Monospace,
                        fontFeatureSettings = "tnum",
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        }

        Spacer(Modifier.width(CadenceSpacing.Md))

        Column(Modifier.weight(1f).padding(vertical = 4.dp)) {
            Text(
                text = track.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = if (isPlaying) FontWeight.SemiBold else FontWeight.Medium,
                color = if (isPlaying) primary else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            // Album rows lead with the track length; the artist is already
            // in the hero metadata above.
            Text(
                text = duration?.let { formatTrackDuration(it) } ?: artist,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFeatureSettings = "tnum",
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        IconButton(
            onClick = onMore,
            modifier = Modifier.size(48.dp),
        ) {
            Icon(
                Icons.Rounded.MoreHoriz,
                contentDescription = stringResource(R.string.dl_options_cd),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

private fun formatTrackDuration(durationMs: Long): String {
    val totalSeconds = durationMs / 1000
    return "%d:%02d".format(totalSeconds / 60, totalSeconds % 60)
}

@Composable
private fun AlbumCard(
    item: ArtistAlbumItem,
    onClick: () -> Unit,
    artist: String = "",
) {
    Card(
        onClick = onClick,
        shape = CadenceRadii.Default,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier.width(144.dp),
    ) {
        Column(Modifier.padding(CadenceSpacing.Sm)) {
            Box(
                modifier = Modifier
                    .size(128.dp)
                    .clip(CadenceRadii.Default),
            ) {
                ArtworkImage(
                    name = item.title,
                    artist = com.olivewave.app.util.ArtistHelper.primaryArtist(artist),
                    embeddedUrl = item.artworkUrl,
                    fallbackIcon = Icons.Rounded.Album,
                    modifier = Modifier.fillMaxSize(),
                )
                if (!item.year.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color.Black.copy(alpha = 0.65f),
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(6.dp),
                    ) {
                        Text(
                            text = item.year,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                }
            }

            Spacer(Modifier.height(CadenceSpacing.Sm))

            Text(
                text = item.title,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = item.type ?: "Album",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
    }
}
