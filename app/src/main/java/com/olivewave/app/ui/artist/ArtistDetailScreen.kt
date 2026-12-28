package com.olivewave.app.ui.artist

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
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SmartDisplay
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.olivewave.app.data.canvas.CanvasSource
import com.olivewave.app.ui.common.HeaderAnimatedVisibility
import com.olivewave.app.ui.common.EdgeToEdgeDialogWindow
import com.olivewave.app.ui.player.CanvasArtworkPlayer
import com.olivewave.app.ui.player.CanvasContentMode
import com.olivewave.app.ui.player.CanvasVideoPlayer
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.zIndex
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.olivewave.app.R
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.olivewave.app.data.model.ArtistAlbumItem
import com.olivewave.app.data.model.ArtistPageData
import com.olivewave.app.data.model.ArtistSummaryItem
import com.olivewave.app.playback.PlayableTrack
import com.olivewave.app.ui.common.ArtworkImage
import com.olivewave.app.ui.common.ExpressiveGroupTrackRow
import com.olivewave.app.ui.common.ExpressiveLoadingIndicator
import com.olivewave.app.ui.common.groupPositionFor
import com.olivewave.app.ui.common.TrackContextMenuSheet
import com.olivewave.app.ui.common.TrackMenuCapabilities
import com.olivewave.app.ui.common.TrackMenuTarget
import com.olivewave.app.ui.common.safeDrawingBottomPadding
import com.olivewave.app.ui.common.adaptiveContentWidth
import com.olivewave.app.ui.genres.GenreExplorer
import com.olivewave.app.ui.player.LocalMiniPlayerScrollClearance
import com.olivewave.app.ui.player.LocalMusicPlayer
import com.olivewave.app.ui.player.PlayingWaveBars
import com.olivewave.app.ui.theme.CadenceRadii
import com.olivewave.app.ui.theme.CadenceSpacing

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ArtistDetailScreen(
    artistName: String,
    browseId: String? = null,
    onBack: () -> Unit,
    onOpenAlbum: (title: String, artist: String, browseId: String?) -> Unit = { _, _, _ -> },
    onOpenArtist: (name: String, browseId: String?) -> Unit = { _, _ -> },
    viewModel: ArtistViewModel = hiltViewModel(),
    genreBridge: ArtistDetailGenreBridge = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val artistCanvas by viewModel.artistCanvas.collectAsStateWithLifecycle()
    val musicPlayer = LocalMusicPlayer.current
    val playbackState by musicPlayer.listPlaybackState.collectAsStateWithLifecycle()
    val haptic = LocalHapticFeedback.current

    // System back / predictive-back gesture is owned by the wrapping
    // PredictiveBackScreen in NavGraph (single handler per screen) — the
    // toolbar button below still pops directly via onBack.

    LaunchedEffect(artistName, browseId) {
        viewModel.loadArtist(artistName, browseId)
    }

    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val knownSignals by viewModel.knownSignals.collectAsStateWithLifecycle()
    var selectedTrackMenu by remember { mutableStateOf<PlayableTrack?>(null) }
    var showAllSongs by rememberSaveable { mutableStateOf(false) }
    var songSortOption by rememberSaveable { mutableStateOf(ArtistSongSortOption.MOST_PLAYED) }
    var sortMenuExpanded by remember { mutableStateOf(false) }
    var overflowMenuExpanded by remember { mutableStateOf(false) }
    var showHeaderVideo by rememberSaveable(artistName, settings.canvasEnabled) { mutableStateOf(settings.canvasEnabled) }
    var showFullscreenMotion by rememberSaveable { mutableStateOf(false) }
    val listState = rememberLazyListState()

    val showScrolledHeader by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 240
        }
    }

    val artistData = (uiState as? ArtistUiState.Success)?.data
    val isAppleMotion = artistCanvas?.source == CanvasSource.APPLE
    // The hero is a square circular portrait, so the tall motion clip fits it.
    val motionVideoUrl = if (isAppleMotion) artistCanvas?.motionUrlFor(containerAspect = 1f) else null
    val hasVideoAnimation = isAppleMotion && showHeaderVideo && !motionVideoUrl.isNullOrBlank()
    val activeArtistCanvas = remember(artistCanvas, motionVideoUrl, isAppleMotion) {
        if (isAppleMotion) {
            artistCanvas?.let { canvas -> canvas.copy(url = motionVideoUrl ?: canvas.url) }
        } else null
    }
    val artworkCandidates = remember(artistData) {
        if (artistData != null) {
            listOfNotNull(artistData.artworkUrl, artistData.bannerUrl, artistData.fallbackArtworkUrl)
                .filter(com.olivewave.app.data.artwork.ArtworkNormalizer::isRealImage).distinct()
        } else emptyList()
    }
    var artworkIndex by remember(artistData) { mutableStateOf(0) }

    val topSongs = artistData?.topSongs.orEmpty()
    val sortedSongs = remember(topSongs, songSortOption, knownSignals) {
        when (songSortOption) {
            ArtistSongSortOption.MOST_PLAYED -> topSongs
            ArtistSongSortOption.RECENT -> topSongs.reversed()
            ArtistSongSortOption.KNOWN -> topSongs.sortedByDescending { track ->
                val title = track.title.trim().lowercase()
                val key = "${title}|${track.artist.trim().lowercase()}"
                val isLiked = viewModel.trackLikeController.isLiked(track, knownSignals.likedKeys)
                val isDownloaded = title in knownSignals.downloadedTitlesAndIds || key in knownSignals.downloadedTitlesAndIds
                val isPlayed = title in knownSignals.playedTitlesAndIds || key in knownSignals.playedTitlesAndIds || (track.videoId != null && track.videoId in knownSignals.playedTitlesAndIds)
                var score = 0
                if (isLiked) score += 100
                if (isDownloaded) score += 50
                if (isPlayed) score += 25
                score
            }
        }
    }
    val initialDisplayLimit = 10
    val visibleSongs = remember(sortedSongs, showAllSongs) {
        if (showAllSongs || sortedSongs.size <= initialDisplayLimit) {
            sortedSongs
        } else {
            sortedSongs.take(initialDisplayLimit)
        }
    }
    val artistArtwork = artworkCandidates.getOrNull(artworkIndex)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        when (val state = uiState) {
            is ArtistUiState.Loading -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    ExpressiveLoadingIndicator(message = "Loading $artistName...")
                }
            }
            is ArtistUiState.Error -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                        Text(
                            text = state.message,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(16.dp))
                        Button(onClick = { viewModel.loadArtist(artistName, browseId) }) {
                            Text(stringResource(R.string.ly_retry))
                        }
                    }
                }
            }
            is ArtistUiState.Success -> {
                val data = state.data
                val isArtistPlaying = playbackState.isPlaying &&
                    (playbackState.sourceLabel == data.name || playbackState.current?.artist.equals(data.name, ignoreCase = true))
                // Newest album in the discography list drives the wide "Latest release" card.
                val latestRelease = data.albums.maxByOrNull { it.year?.toIntOrNull() ?: 0 } ?: data.albums.firstOrNull()

                LazyColumn(
                    state = listState,
                    contentPadding = PaddingValues(
                        start = 0.dp,
                        end = 0.dp,
                        top = 0.dp,
                        bottom = 24.dp + LocalMiniPlayerScrollClearance.current + safeDrawingBottomPadding(),
                    ),
                    verticalArrangement = Arrangement.spacedBy(CadenceSpacing.Base),
                    modifier = Modifier
                        .fillMaxSize()
                        .align(Alignment.TopCenter),
                ) {
                    // 1. Artist Hero: 4:3 artwork card with scrim, overlaid
                    // identity, and the primary play action.
                    item(key = "artist_hero") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .adaptiveContentWidth(maxWidth = 860.dp)
                                .padding(top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 56.dp)
                                .padding(horizontal = CadenceSpacing.Base),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(4f / 3f)
                                    .clip(CadenceRadii.Lg)
                                    .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                                    .then(
                                        if (hasVideoAnimation) {
                                            Modifier.clickable {
                                                haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                                                showFullscreenMotion = true
                                            }
                                        } else Modifier
                                    ),
                            ) {
                                if (artistArtwork != null) {
                                    AsyncImage(
                                        model = artistArtwork,
                                        contentDescription = data.name,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize(),
                                        onError = { artworkIndex++ },
                                    )
                                } else {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.fillMaxSize(),
                                    ) {
                                        Icon(
                                            Icons.Rounded.Person,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(64.dp),
                                        )
                                    }
                                }

                                // Apple Music Artist Motion animated looping video,
                                // masked into the hero card.
                                if (hasVideoAnimation && activeArtistCanvas != null) {
                                    CanvasArtworkPlayer(
                                        canvas = activeArtistCanvas,
                                        isPlaying = true,
                                        contentMode = CanvasContentMode.CROP,
                                        alignPortraitTop = false,
                                        bottomFade = 0f,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .clipToBounds(),
                                    )
                                }

                                // Bottom scrim keeps overlaid identity legible.
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                colors = listOf(
                                                    Color.Transparent,
                                                    MaterialTheme.colorScheme.scrim.copy(alpha = 0.55f),
                                                    MaterialTheme.colorScheme.scrim.copy(alpha = 0.92f),
                                                ),
                                            ),
                                        ),
                                )

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .align(Alignment.BottomCenter)
                                        .padding(CadenceSpacing.Base),
                                    verticalAlignment = Alignment.Bottom,
                                    horizontalArrangement = Arrangement.spacedBy(CadenceSpacing.Md),
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        val overline = data.tags.take(2)
                                            .joinToString(" \u00B7 ")
                                            .uppercase()
                                        if (overline.isNotBlank()) {
                                            Text(
                                                text = overline,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontFamily = FontFamily.Monospace,
                                                    fontFeatureSettings = "tnum",
                                                    letterSpacing = 0.6.sp,
                                                ),
                                                color = Color.White.copy(alpha = 0.8f),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Spacer(Modifier.height(CadenceSpacing.Xs))
                                        }

                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = com.olivewave.app.util.ArtistHelper.primaryArtist(data.name),
                                                style = MaterialTheme.typography.headlineLarge,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 28.sp,
                                                letterSpacing = (-0.4).sp,
                                                color = Color.White,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f, fill = false),
                                            )
                                            Spacer(Modifier.width(CadenceSpacing.Sm))
                                            Icon(
                                                Icons.Rounded.Verified,
                                                contentDescription = stringResource(R.string.art_verified_cd),
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(22.dp),
                                            )
                                        }

                                        val stats = data.subscribers ?: data.monthlyListeners
                                        if (!stats.isNullOrBlank()) {
                                            Spacer(Modifier.height(2.dp))
                                            Text(
                                                text = stats,
                                                style = MaterialTheme.typography.labelMedium.copy(
                                                    fontFeatureSettings = "tnum",
                                                ),
                                                color = Color.White.copy(alpha = 0.82f),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }

                                        if (isArtistPlaying) {
                                            Spacer(Modifier.height(CadenceSpacing.Sm))
                                            Surface(
                                                shape = CadenceRadii.Full,
                                                color = Color.White.copy(alpha = 0.16f),
                                            ) {
                                                PlayingWaveBars(
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                                    containerColor = Color.Transparent,
                                                    waveColor = MaterialTheme.colorScheme.primary,
                                                )
                                            }
                                        }
                                    }

                                    Surface(
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                                            viewModel.playAll()
                                        },
                                        enabled = data.topSongs.isNotEmpty(),
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary,
                                        shadowElevation = 6.dp,
                                        modifier = Modifier.size(48.dp),
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                if (isArtistPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                                contentDescription = stringResource(R.string.art_play_cd),
                                                tint = MaterialTheme.colorScheme.onPrimary,
                                                modifier = Modifier.size(26.dp),
                                            )
                                        }
                                    }
                                }
                            }

                            if (data.tags.isNotEmpty()) {
                                Spacer(Modifier.height(CadenceSpacing.Md))
                                FlowRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    data.tags.take(6).forEach { tag ->
                                        Surface(
                                            onClick = { genreBridge.genreExplorer.explore(tag) },
                                            shape = CadenceRadii.Full,
                                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                            modifier = Modifier.height(32.dp),
                                        ) {
                                            Box(
                                                contentAlignment = Alignment.Center,
                                                modifier = Modifier.padding(horizontal = 12.dp),
                                            ) {
                                                Text(
                                                    text = tag,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Medium,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            Spacer(Modifier.height(CadenceSpacing.Md))

                            // Action row: Shuffle / Radio buttons mapped to the
                            // existing actions (Play lives on the hero card).
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(CadenceSpacing.Sm),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                FilledTonalButton(
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                                        viewModel.playShuffle()
                                    },
                                    enabled = data.topSongs.isNotEmpty(),
                                    shape = CadenceRadii.Default,
                                    colors = ButtonDefaults.filledTonalButtonColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                                        contentColor = MaterialTheme.colorScheme.primary,
                                    ),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp),
                                ) {
                                    Icon(
                                        Icons.Rounded.Shuffle,
                                        contentDescription = stringResource(R.string.art_shuffle_cd),
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = "Shuffle",
                                        style = MaterialTheme.typography.labelLarge,
                                        maxLines = 1,
                                    )
                                }

                                FilledTonalButton(
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                                        viewModel.startArtistMix()
                                    },
                                    enabled = data.topSongs.isNotEmpty(),
                                    shape = CadenceRadii.Default,
                                    colors = ButtonDefaults.filledTonalButtonColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                                        contentColor = MaterialTheme.colorScheme.primary,
                                    ),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp),
                                ) {
                                    Icon(
                                        Icons.Rounded.Radio,
                                        contentDescription = stringResource(R.string.art_radio_cd),
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = "Radio",
                                        style = MaterialTheme.typography.labelLarge,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }

                    // 2. Latest release: newest album as one wide grouped card.
                    latestRelease?.let { latest ->
                        item(key = "latest_release") {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .adaptiveContentWidth(maxWidth = 860.dp)
                                    .padding(horizontal = CadenceSpacing.Base),
                            ) {
                                Text(
                                    text = "Latest Release",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Spacer(Modifier.height(CadenceSpacing.Md))
                                Surface(
                                    onClick = {
                                        onOpenAlbum(
                                            latest.title,
                                            com.olivewave.app.util.ArtistHelper.primaryArtist(data.name),
                                            latest.browseId,
                                        )
                                    },
                                    shape = CadenceRadii.Default,
                                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(CadenceSpacing.Base),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(80.dp)
                                                .clip(CadenceRadii.Default)
                                                .background(MaterialTheme.colorScheme.surfaceContainerLow),
                                        ) {
                                            ArtworkImage(
                                                name = latest.title,
                                                artist = com.olivewave.app.util.ArtistHelper.primaryArtist(data.name),
                                                embeddedUrl = latest.artworkUrl,
                                                fallbackIcon = Icons.Rounded.Album,
                                                modifier = Modifier.fillMaxSize(),
                                            )
                                        }
                                        Spacer(Modifier.width(CadenceSpacing.Base))
                                        Column(modifier = Modifier.weight(1f)) {
                                            val typeLabel = when (latest.type) {
                                                "Single" -> stringResource(R.string.art_type_single)
                                                "EP" -> stringResource(R.string.art_type_ep)
                                                else -> stringResource(R.string.art_type_album)
                                            }
                                            val yearText = latest.year?.takeIf { it.isNotBlank() }
                                            Text(
                                                text = (yearText ?: typeLabel).uppercase(),
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontFamily = FontFamily.Monospace,
                                                    fontFeatureSettings = "tnum",
                                                    letterSpacing = 0.6.sp,
                                                ),
                                                color = MaterialTheme.colorScheme.primary,
                                                maxLines = 1,
                                            )
                                            Spacer(Modifier.height(2.dp))
                                            Text(
                                                text = latest.title,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            if (yearText != null) {
                                                Spacer(Modifier.height(2.dp))
                                                Text(
                                                    text = typeLabel,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                            }
                                        }
                                        Icon(
                                            Icons.Rounded.ChevronRight,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(22.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 3. Top Songs Section Header
                    if (data.topSongs.isNotEmpty()) {
                        item(key = "top_songs_header") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .adaptiveContentWidth(maxWidth = 860.dp)
                                    .padding(horizontal = CadenceSpacing.Base, vertical = CadenceSpacing.Xs),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "Top songs",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(CadenceSpacing.Sm),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Box {
                                        Surface(
                                            onClick = { sortMenuExpanded = true },
                                            shape = CadenceRadii.Full,
                                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                            tonalElevation = 2.dp,
                                            modifier = Modifier.height(32.dp),
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            ) {
                                                Icon(
                                                    Icons.AutoMirrored.Rounded.Sort,
                                                    contentDescription = "Sort songs",
                                                    modifier = Modifier.size(16.dp),
                                                    tint = MaterialTheme.colorScheme.primary,
                                                )
                                                Text(
                                                    text = when (songSortOption) {
                                                        ArtistSongSortOption.MOST_PLAYED -> "Most played"
                                                        ArtistSongSortOption.RECENT -> "Recent"
                                                        ArtistSongSortOption.KNOWN -> "Known"
                                                    },
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                )
                                                Icon(
                                                    Icons.Rounded.ExpandMore,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(14.dp),
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                )
                                            }
                                        }
                                        DropdownMenu(
                                            expanded = sortMenuExpanded,
                                            onDismissRequest = { sortMenuExpanded = false },
                                            shape = CadenceRadii.Lg,
                                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                        ) {
                                            DropdownMenuItem(
                                                text = { Text("Most played", fontWeight = if (songSortOption == ArtistSongSortOption.MOST_PLAYED) FontWeight.Bold else FontWeight.Normal) },
                                                onClick = {
                                                    songSortOption = ArtistSongSortOption.MOST_PLAYED
                                                    sortMenuExpanded = false
                                                },
                                            )
                                            DropdownMenuItem(
                                                text = { Text("Recent", fontWeight = if (songSortOption == ArtistSongSortOption.RECENT) FontWeight.Bold else FontWeight.Normal) },
                                                onClick = {
                                                    songSortOption = ArtistSongSortOption.RECENT
                                                    sortMenuExpanded = false
                                                },
                                            )
                                            DropdownMenuItem(
                                                text = { Text("Songs that I know", fontWeight = if (songSortOption == ArtistSongSortOption.KNOWN) FontWeight.Bold else FontWeight.Normal) },
                                                onClick = {
                                                    songSortOption = ArtistSongSortOption.KNOWN
                                                    sortMenuExpanded = false
                                                },
                                            )
                                        }
                                    }

                                    // Show-all toggle, presented as the design's
                                    // "See all" header link.
                                    if (sortedSongs.size > initialDisplayLimit) {
                                        Text(
                                            text = if (showAllSongs) stringResource(R.string.art_show_less_songs) else "See all",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier
                                                .clip(CadenceRadii.Full)
                                                .clickable {
                                                    haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                                                    showAllSongs = !showAllSongs
                                                }
                                                .padding(horizontal = 4.dp, vertical = 8.dp),
                                        )
                                    }
                                }
                            }
                        }

                        // Top Songs: one grouped card with hairline dividers.
                        item(key = "top_songs_list") {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .adaptiveContentWidth(maxWidth = 860.dp)
                                    .padding(horizontal = CadenceSpacing.Base)
                                    .clip(CadenceRadii.Default)
                                    .background(MaterialTheme.colorScheme.surfaceContainerLowest),
                            ) {
                                visibleSongs.forEachIndexed { index, track ->
                                    val isPlayingThis = playbackState.isPlaying &&
                                        playbackState.current?.title.equals(track.title, ignoreCase = true) &&
                                        playbackState.current?.artist.equals(track.artist, ignoreCase = true)

                                    ArtistTopSongRow(
                                        track = track,
                                        subtitle = trackSubtitle(track, data),
                                        isPlaying = isPlayingThis,
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                                            val fullIndex = data.topSongs.indexOf(track).takeIf { it >= 0 } ?: index
                                            viewModel.playAll(startIndex = fullIndex)
                                        },
                                        onMore = {
                                            haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                                            selectedTrackMenu = track
                                        },
                                    )
                                    if (index != visibleSongs.lastIndex) {
                                        HorizontalDivider(
                                            thickness = 0.5.dp,
                                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 4. Albums Carousel
                    if (data.albums.isNotEmpty()) {
                        item(key = "albums_header") {
                            Text(
                                text = stringResource(R.string.art_albums),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .adaptiveContentWidth(maxWidth = 860.dp)
                                    .padding(start = CadenceSpacing.Base, end = CadenceSpacing.Base, top = CadenceSpacing.Md),
                            )
                        }

                        items(
                            items = data.albums.chunked(2),
                            key = { chunk -> chunk.joinToString("|") { it.browseId.ifBlank { it.title } } },
                            contentType = { "artist_album_row" },
                        ) { chunk ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .adaptiveContentWidth(maxWidth = 860.dp)
                                    .padding(horizontal = CadenceSpacing.Base),
                                horizontalArrangement = Arrangement.spacedBy(CadenceSpacing.Md),
                            ) {
                                chunk.forEach { album ->
                                    ArtistAlbumCard(
                                        item = album,
                                        artist = data.name,
                                        onClick = {
                                            onOpenAlbum(album.title, com.olivewave.app.util.ArtistHelper.primaryArtist(data.name), album.browseId)
                                        },
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                                // Keep a trailing album aligned with the first column.
                                if (chunk.size == 1) {
                                    Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }

                    // 5. Singles & EPs Carousel
                    if (data.singles.isNotEmpty()) {
                        item(key = "singles_header") {
                            Text(
                                text = "Singles & EPs",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .adaptiveContentWidth(maxWidth = 860.dp)
                                    .padding(start = CadenceSpacing.Base, end = CadenceSpacing.Base, top = CadenceSpacing.Md),
                            )
                        }

                        item(key = "singles_row") {
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(CadenceSpacing.Md),
                                contentPadding = PaddingValues(horizontal = CadenceSpacing.Base),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .adaptiveContentWidth(maxWidth = 860.dp),
                            ) {
                                items(
                                    data.singles,
                                    key = { it.browseId.ifBlank { it.title } },
                                    contentType = { "artist_single" },
                                ) { single ->
                                    ArtistAlbumCard(
                                        item = single,
                                        artist = data.name,
                                        onClick = {
                                            onOpenAlbum(single.title, com.olivewave.app.util.ArtistHelper.primaryArtist(data.name), single.browseId)
                                        },
                                        modifier = Modifier.width(144.dp),
                                    )
                                }
                            }
                        }
                    }

                    // 6. Similar Artists Carousel
                    if (data.similarArtists.isNotEmpty()) {
                        item(key = "similar_artists_header") {
                            Text(
                                text = "Similar artists",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .adaptiveContentWidth(maxWidth = 860.dp)
                                    .padding(start = CadenceSpacing.Base, end = CadenceSpacing.Base, top = CadenceSpacing.Md),
                            )
                        }

                        item(key = "similar_artists_row") {
                            val individualArtists = remember(data.similarArtists) {
                                data.similarArtists.flatMap { item ->
                                    val split = com.olivewave.app.util.ArtistHelper.splitArtists(item.name)
                                    if (split.size <= 1) listOf(item)
                                    else split.map { singleName ->
                                        item.copy(name = singleName, browseId = "")
                                    }
                                }.distinctBy { it.name.lowercase().trim() }
                            }
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(CadenceSpacing.Md),
                                contentPadding = PaddingValues(horizontal = CadenceSpacing.Base),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .adaptiveContentWidth(maxWidth = 860.dp),
                            ) {
                                items(
                                    individualArtists,
                                    key = { it.browseId.ifBlank { it.name } },
                                    contentType = { "similar_artist" },
                                ) { artist ->
                                    SimilarArtistCard(
                                        artist = artist,
                                        onClick = {
                                            onOpenArtist(com.olivewave.app.util.ArtistHelper.primaryArtist(artist.name), artist.browseId)
                                        },
                                    )
                                }
                            }
                        }
                    }

                    // 7. Bio card (16dp radius)
                    if (!data.bio.isNullOrBlank()) {
                        item(key = "artist_bio") {
                            var isBioExpanded by remember { mutableStateOf(false) }
                            Card(
                                shape = CadenceRadii.Default,
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .adaptiveContentWidth(maxWidth = 860.dp)
                                    .padding(horizontal = CadenceSpacing.Base),
                            ) {
                                Column(Modifier.padding(CadenceSpacing.Base)) {
                                    Text(
                                        text = stringResource(R.string.art_about),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = data.bio,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        lineHeight = MaterialTheme.typography.bodyMedium.lineHeight,
                                        maxLines = if (isBioExpanded) Int.MAX_VALUE else 4,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    if (data.bio.length > 120) {
                                        Spacer(Modifier.height(6.dp))
                                        Text(
                                            text = if (isBioExpanded) stringResource(R.string.details_show_less) else stringResource(R.string.art_read_more),
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier
                                                .clip(CadenceRadii.Sm)
                                                .clickable {
                                                    isBioExpanded = !isBioExpanded
                                                }
                                                .padding(vertical = 2.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        val topBarBg by animateColorAsState(
            targetValue = if (showScrolledHeader) MaterialTheme.colorScheme.background.copy(alpha = 0.98f) else Color.Transparent,
            animationSpec = tween(260),
            label = "topBarBg",
        )

        // Text-style contextual top bar: back arrow, "Artist" label (which
        // swaps to the scroll-driven artist title), and an overflow menu that
        // keeps the canvas/motion toggles and quick play available.
        Surface(
            color = topBarBg,
            modifier = Modifier
                .fillMaxWidth()
                .zIndex(10f)
                .align(Alignment.TopCenter),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .adaptiveContentWidth(maxWidth = 860.dp)
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .heightIn(min = 56.dp)
                    .padding(horizontal = CadenceSpacing.Sm),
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
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = CadenceSpacing.Sm),
                    contentAlignment = Alignment.Center,
                ) {
                    HeaderAnimatedVisibility(
                        visible = showScrolledHeader,
                        enter = fadeIn() + scaleIn(initialScale = 0.9f),
                        exit = fadeOut() + scaleOut(targetScale = 0.9f),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(32.dp).clip(CircleShape)) {
                                if (artistArtwork != null) {
                                    AsyncImage(
                                        model = artistArtwork,
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                } else {
                                    Surface(
                                        color = MaterialTheme.colorScheme.surfaceContainerHighest,
                                        modifier = Modifier.fillMaxSize(),
                                    ) {
                                        Icon(Icons.Rounded.Person, contentDescription = null, modifier = Modifier.padding(4.dp))
                                    }
                                }
                            }
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = com.olivewave.app.util.ArtistHelper.primaryArtist(artistData?.name ?: artistName),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                Box {
                    IconButton(
                        onClick = { overflowMenuExpanded = true },
                        modifier = Modifier.size(48.dp),
                    ) {
                        Icon(
                            Icons.Rounded.MoreHoriz,
                            contentDescription = "Artist options",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                    DropdownMenu(
                        expanded = overflowMenuExpanded,
                        onDismissRequest = { overflowMenuExpanded = false },
                        shape = CadenceRadii.Lg,
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    ) {
                        DropdownMenuItem(
                            text = { Text("Play top songs") },
                            leadingIcon = { Icon(Icons.Rounded.PlayArrow, contentDescription = null) },
                            enabled = artistData?.topSongs?.isNotEmpty() == true,
                            onClick = {
                                overflowMenuExpanded = false
                                haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                                viewModel.playAll()
                            },
                        )
                        if (isAppleMotion && !motionVideoUrl.isNullOrBlank()) {
                            DropdownMenuItem(
                                text = { Text(if (showHeaderVideo) "Show photo" else "Show motion video") },
                                leadingIcon = {
                                    Icon(
                                        if (showHeaderVideo) Icons.Rounded.Image else Icons.Rounded.SmartDisplay,
                                        contentDescription = null,
                                    )
                                },
                                onClick = {
                                    overflowMenuExpanded = false
                                    haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                                    showHeaderVideo = !showHeaderVideo
                                },
                            )
                            if (hasVideoAnimation) {
                                DropdownMenuItem(
                                    text = { Text("Expand motion") },
                                    leadingIcon = { Icon(Icons.Rounded.Fullscreen, contentDescription = null) },
                                    onClick = {
                                        overflowMenuExpanded = false
                                        haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                                        showFullscreenMotion = true
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Immersive Fullscreen Artist Motion View
    val screenConfig = androidx.compose.ui.platform.LocalConfiguration.current
    val fullscreenMotionUrl = if (isAppleMotion) {
        artistCanvas?.motionUrlFor(
            containerAspect = screenConfig.screenWidthDp.toFloat() / screenConfig.screenHeightDp.coerceAtLeast(1),
        )
    } else null
    if (showFullscreenMotion && !fullscreenMotionUrl.isNullOrBlank()) {
        val artistDisplayName = artistData?.name ?: artistName
        val isCurrentlyPlaying = playbackState.isPlaying &&
            (playbackState.sourceLabel == artistDisplayName || playbackState.current?.artist.equals(artistDisplayName, ignoreCase = true))

        Dialog(
            onDismissRequest = { showFullscreenMotion = false },
            properties = DialogProperties(
                usePlatformDefaultWidth = false,
                decorFitsSystemWindows = false,
            ),
        ) {
            EdgeToEdgeDialogWindow()
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black),
            ) {
                CanvasVideoPlayer(
                    videoUrl = fullscreenMotionUrl,
                    isPlaying = true,
                    enableScrim = false,
                    modifier = Modifier.fillMaxSize(),
                )

                // Top Bar with Back icon and "Artist Motion" badge
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 8.dp,
                            start = 16.dp,
                            end = 16.dp,
                        ),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    FilledTonalIconButton(
                        onClick = { showFullscreenMotion = false },
                        shape = CircleShape,
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = Color.Black.copy(alpha = 0.5f),
                        ),
                        modifier = Modifier.size(44.dp),
                    ) {
                        Icon(
                            Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp),
                        )
                    }

                    Surface(
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.45f),
                    ) {
                        Text(
                            "Artist Motion",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White.copy(alpha = 0.9f),
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        )
                    }
                }

                // Bottom Vignette Scrim & Controls (Artist Info, Play/Shuffle)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.6f),
                                    Color.Black.copy(alpha = 0.92f),
                                ),
                            ),
                        )
                        .padding(bottom = safeDrawingBottomPadding()),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 24.dp, end = 24.dp, bottom = 28.dp, top = 40.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom,
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(end = 16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = com.olivewave.app.util.ArtistHelper.primaryArtist(artistDisplayName),
                                        style = MaterialTheme.typography.headlineMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Icon(
                                        Icons.Rounded.Verified,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(22.dp),
                                    )
                                }
                                val stats = artistData?.subscribers ?: artistData?.monthlyListeners
                                if (!stats.isNullOrBlank()) {
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = stats,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color.White.copy(alpha = 0.75f),
                                    )
                                }
                            }

                            val hasTopSongs = artistData?.topSongs?.isNotEmpty() == true
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                FilledTonalIconButton(
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                                        viewModel.playShuffle()
                                    },
                                    enabled = hasTopSongs,
                                    shape = CircleShape,
                                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                                        containerColor = Color.White.copy(alpha = 0.2f),
                                    ),
                                    modifier = Modifier.size(48.dp),
                                ) {
                                    Icon(
                                        Icons.Rounded.Shuffle,
                                        contentDescription = stringResource(R.string.art_shuffle_cd),
                                        tint = Color.White,
                                        modifier = Modifier.size(22.dp),
                                    )
                                }

                                Surface(
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.ContextClick)
                                        viewModel.playAll()
                                    },
                                    enabled = hasTopSongs,
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary,
                                    shadowElevation = 8.dp,
                                    modifier = Modifier.size(56.dp),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            if (isCurrentlyPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                            contentDescription = stringResource(R.string.art_play_cd),
                                            tint = MaterialTheme.colorScheme.onPrimary,
                                            modifier = Modifier.size(30.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Context Menu Sheet for Tracks
    selectedTrackMenu?.let { track ->
        TrackContextMenuSheet(
            target = TrackMenuTarget.Track(track.title, track.artist, ""),
            capabilities = TrackMenuCapabilities(showDeleteScrobble = false),
            playableTrack = track,
            playbackSourceLabel = artistName,
            onDismiss = { selectedTrackMenu = null },
        )
    }
}

private enum class ArtistSongSortOption {
    MOST_PLAYED,
    RECENT,
    KNOWN,
}

/**
 * Secondary line for a top-song row: album and/or play count when the source
 * put one in the artist field, otherwise the track's primary artist.
 */
private fun trackSubtitle(track: PlayableTrack, data: ArtistPageData): String {
    val playCount = track.artist.takeIf { com.olivewave.app.util.ArtistHelper.isPlayCountOrStat(it) }
    val parts = listOfNotNull(
        track.album?.takeIf { it.isNotBlank() },
        playCount,
    )
    if (parts.isNotEmpty()) return parts.joinToString(" \u2022 ")
    return com.olivewave.app.util.ArtistHelper.primaryArtist(track.artist)
        .ifBlank { com.olivewave.app.util.ArtistHelper.primaryArtist(data.name) }
}

/** `m:ss` for the mono tabular duration slot, or null when unknown. */
private fun formatTrackDuration(durationMs: Long?): String? {
    val ms = durationMs ?: return null
    if (ms <= 0L) return null
    val totalSeconds = ms / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "$minutes:${seconds.toString().padStart(2, '0')}"
}

@Composable
private fun ArtistAlbumCard(
    item: ArtistAlbumItem,
    onClick: () -> Unit,
    artist: String = "",
    modifier: Modifier = Modifier,
) {
    Card(
        onClick = onClick,
        shape = CadenceRadii.Default,
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = modifier,
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(CadenceRadii.Default)
                    .background(MaterialTheme.colorScheme.surfaceContainerLow),
            ) {
                ArtworkImage(
                    name = item.title,
                    artist = com.olivewave.app.util.ArtistHelper.primaryArtist(artist),
                    embeddedUrl = item.artworkUrl,
                    fallbackIcon = Icons.Rounded.Album,
                    modifier = Modifier.fillMaxSize(),
                )
            }

            Spacer(Modifier.height(CadenceSpacing.Sm))

            Text(
                text = item.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = item.year?.takeIf { it.isNotBlank() } ?: when (item.type) {
                    "Single" -> stringResource(R.string.art_type_single)
                    "EP" -> stringResource(R.string.art_type_ep)
                    else -> stringResource(R.string.art_type_album)
                },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun ArtistTopSongRow(
    track: PlayableTrack,
    subtitle: String,
    isPlaying: Boolean,
    onClick: () -> Unit,
    onMore: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                if (isPlaying) MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                else Color.Transparent,
            )
            .clickable(onClick = onClick)
            .heightIn(min = 64.dp)
            .padding(start = CadenceSpacing.Base, end = 4.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CadenceRadii.Sm),
            contentAlignment = Alignment.Center,
        ) {
            ArtworkImage(
                name = track.title,
                artist = com.olivewave.app.util.ArtistHelper.primaryArtist(track.artist),
                embeddedUrl = track.artworkUrl,
                fallbackIcon = Icons.Rounded.MusicNote,
                modifier = Modifier.fillMaxSize(),
            )
            if (isPlaying) {
                PlayingWaveBars(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(2.dp)
                        .size(24.dp, 18.dp),
                )
            }
        }

        Spacer(Modifier.width(CadenceSpacing.Md))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = track.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = if (isPlaying) FontWeight.SemiBold else FontWeight.Medium,
                color = if (isPlaying) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Spacer(Modifier.width(CadenceSpacing.Sm))

        val duration = formatTrackDuration(track.durationMs)
        if (duration != null) {
            Text(
                text = duration,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = FontFamily.Monospace,
                    fontFeatureSettings = "tnum",
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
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

@Composable
private fun SimilarArtistCard(
    artist: ArtistSummaryItem,
    onClick: () -> Unit,
) {
    Card(
        onClick = onClick,
        shape = CadenceRadii.Default,
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier.width(96.dp),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(CircleShape),
            ) {
                if (!artist.artworkUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = artist.artworkUrl,
                        contentDescription = com.olivewave.app.util.ArtistHelper.primaryArtist(artist.name),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerHighest,
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Person, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }

            Spacer(Modifier.height(CadenceSpacing.Sm))

            Text(
                text = com.olivewave.app.util.ArtistHelper.primaryArtist(artist.name),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@dagger.hilt.android.lifecycle.HiltViewModel
class ArtistDetailGenreBridge @javax.inject.Inject constructor(
    val genreExplorer: GenreExplorer,
) : androidx.lifecycle.ViewModel()

/**
 * Motion clip whose shape best fits a container of [containerAspect]
 * (width / height): the tall (portrait) asset for portrait boxes such as
 * the phone header or fullscreen portrait, the wide one for landscape boxes.
 * Using the wide clip in a tall header forced a heavy crop.
 */
private fun com.olivewave.app.data.canvas.CanvasArtwork.motionUrlFor(containerAspect: Float): String? {
    val candidates = if (containerAspect >= 1.2f) {
        listOf(wideUrl, tallUrl, url)
    } else {
        listOf(tallUrl, url, wideUrl)
    }
    return candidates.firstOrNull { !it.isNullOrBlank() }
}
