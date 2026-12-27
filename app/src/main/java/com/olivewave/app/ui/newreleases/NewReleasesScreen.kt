package com.olivewave.app.ui.newreleases

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.NewReleases
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.olivewave.app.R
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.olivewave.app.data.music.YouTubeMusicTrack
import com.olivewave.app.playback.ListPlaybackState
import com.olivewave.app.playback.PlayableTrack
import com.olivewave.app.ui.common.ArtworkImage
import com.olivewave.app.ui.common.ExpressiveGroupTrackRow
import com.olivewave.app.ui.common.ExpressiveHeader
import com.olivewave.app.ui.common.GlassHeaderLayout
import com.olivewave.app.ui.common.ExpressiveInlineLoadingIndicator
import com.olivewave.app.ui.common.GroupGap
import com.olivewave.app.ui.common.GroupPosition
import com.olivewave.app.ui.common.HeaderActionIcon
import com.olivewave.app.ui.common.TrackContextMenuSheet
import com.olivewave.app.ui.common.TrackMenuCapabilities
import com.olivewave.app.ui.common.TrackMenuTarget
import com.olivewave.app.ui.common.adaptiveContentWidth
import com.olivewave.app.ui.common.groupPositionFor
import com.olivewave.app.ui.common.groupShape
import com.olivewave.app.ui.common.rememberAmbientFloat
import com.olivewave.app.ui.common.safeDrawingBottomPadding
import com.olivewave.app.ui.common.safeHorizontalContentPadding
import com.olivewave.app.ui.player.LocalMiniPlayerScrollClearance
import com.olivewave.app.ui.player.LocalMusicPlayer
import com.olivewave.app.ui.player.PlayingWaveBars
import com.olivewave.app.ui.feed.cards.ShelfFeaturedCard
import com.olivewave.app.ui.feed.cards.rememberFeaturedCardWidth

@Composable
fun NewReleasesScreen(
    onBack: () -> Unit = {},
    viewModel: NewReleasesViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val musicPlayer = LocalMusicPlayer.current
    val playbackState by musicPlayer.listPlaybackState.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()
    var menuTrack by remember { mutableStateOf<YouTubeMusicTrack?>(null) }

    // System back / predictive-back gesture is owned by the wrapping
    // PredictiveBackScreen in NavGraph (single handler per screen) — the
    // header back button still pops directly via onBack.

    // Infinite scroll trigger: when nearing bottom, load next batch
    val shouldLoadMore by remember(listState, state.tracks.size) {
        derivedStateOf {
            val last = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            val count = state.tracks.size
            count > 0 && last >= count - 4
        }
    }
    LaunchedEffect(shouldLoadMore, state.tracks.size) {
        if (shouldLoadMore && !state.isLoading && !state.isLoadingMore && !state.endReached && state.error == null && !state.isRefreshing && state.tracks.isNotEmpty()) {
            viewModel.loadMore()
        }
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        GlassHeaderLayout(
            Modifier
                .fillMaxSize()
                .adaptiveContentWidth(maxWidth = 860.dp),
            header = { headerModifier, headerBackdrop ->
            ExpressiveHeader(
                modifier = headerModifier,
                backdrop = headerBackdrop,
                title = stringResource(R.string.nr_title),
                // Cadence header: a quiet "Updates" label; the page's H1
                // ("What's New") carries the hierarchy inside the list.
                titleContent = {
                    Text(
                        "Updates",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                },
                onBack = onBack,
                actions = {
                    HeaderActionIcon(Icons.Rounded.Refresh, "Refresh", viewModel::refresh)
                    HeaderActionIcon(Icons.Rounded.Shuffle, "Shuffle all", viewModel::shuffle)
                },
            )
            },
        ) { headerInset ->
        Column(Modifier.fillMaxSize()) {

            Box(Modifier.fillMaxSize().safeHorizontalContentPadding()) {
                Crossfade(
                    targetState = state.isLoading && state.tracks.isEmpty(),
                    animationSpec = tween(300, easing = FastOutSlowInEasing),
                    label = "newReleasesState",
                ) { isLoading ->
                    if (isLoading) {
                        val shimmer = shimmerBrush()
                        LazyColumn(
                            contentPadding = PaddingValues(
                                start = 20.dp,
                                end = 20.dp,
                                top = 16.dp + headerInset,
                                bottom = 24.dp + LocalMiniPlayerScrollClearance.current + safeDrawingBottomPadding(),
                            ),
                            verticalArrangement = Arrangement.spacedBy(0.dp),
                        ) {
                            item(key = "whats_new_header") {
                                Text(
                                    "What's New",
                                    style = MaterialTheme.typography.headlineLarge,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    modifier = Modifier.padding(bottom = 8.dp),
                                )
                            }
                            items(12) { index ->
                                NewReleasesSkeletonRow(
                                    brush = shimmer,
                                    position = when (index) {
                                        0 -> GroupPosition.TOP
                                        11 -> GroupPosition.BOTTOM
                                        else -> GroupPosition.MIDDLE
                                    },
                                )
                            }
                        }
                    } else when {
                        state.error != null && state.tracks.isEmpty() -> {
                            Box(Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                        modifier = Modifier.size(64.dp),
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                Icons.Rounded.NewReleases,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(30.dp),
                                            )
                                        }
                                    }
                                    Spacer(Modifier.height(16.dp))
                                    Text(
                                        stringResource(R.string.nr_load_fail),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        textAlign = TextAlign.Center,
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        state.error.orEmpty(),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center,
                                    )
                                    Spacer(Modifier.height(18.dp))
                                    FilledTonalButton(onClick = viewModel::loadInitial, shape = CircleShape) {
                                        Text(stringResource(R.string.ly_retry))
                                    }
                                }
                            }
                        }

                        state.tracks.isEmpty() -> {
                            Box(Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                        modifier = Modifier.size(64.dp),
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                Icons.Rounded.NewReleases,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(30.dp),
                                            )
                                        }
                                    }
                                    Spacer(Modifier.height(16.dp))
                                    Text(
                                        stringResource(R.string.nr_empty),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        textAlign = TextAlign.Center,
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        stringResource(R.string.nr_empty_hint),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center,
                                    )
                                    Spacer(Modifier.height(18.dp))
                                    FilledTonalButton(onClick = viewModel::refresh, shape = CircleShape) {
                                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Refresh", style = MaterialTheme.typography.labelLarge)
                                    }
                                }
                            }
                        }

                        else -> {
                            // The repository hands tracks newest-first, so the
                            // leading batch reads as "New Releases" and the
                            // rest as "Earlier" without inventing dates.
                            // New.html's Latest Releases carousel leads with the
                            // newest tracks; the grouped list below carries the
                            // rest (the VM exposes tracks, not albums/playlists).
                            val featuredCount = minOf(FEATURED_RELEASES_COUNT, state.tracks.size)
                            val featuredTracks = state.tracks.subList(0, featuredCount)
                            val freshCount = minOf(FRESH_RELEASES_COUNT, state.tracks.size)
                            val freshTracks = state.tracks.subList(featuredCount, freshCount)
                            val earlierTracks = state.tracks.subList(freshCount, state.tracks.size)
                            LazyColumn(
                                state = listState,
                                contentPadding = PaddingValues(
                                    top = 10.dp + headerInset,
                                    bottom = 24.dp + LocalMiniPlayerScrollClearance.current + safeDrawingBottomPadding(),
                                ),
                                verticalArrangement = Arrangement.spacedBy(GroupGap),
                                modifier = Modifier.fillMaxSize(),
                            ) {
                                item(key = "whats_new_header") {
                                    Text(
                                        "What's New",
                                        style = MaterialTheme.typography.headlineLarge,
                                        color = MaterialTheme.colorScheme.onBackground,
                                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 2.dp),
                                    )
                                }

                                item(key = "controls_header") {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 20.dp, vertical = 6.dp),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Button(
                                            onClick = viewModel::playAll,
                                            modifier = Modifier.weight(1f),
                                            shape = CircleShape,
                                        ) {
                                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text(stringResource(R.string.feed_play_all), fontWeight = FontWeight.Bold)
                                        }
                                        FilledTonalButton(
                                            onClick = viewModel::shuffle,
                                            modifier = Modifier.weight(1f),
                                            shape = CircleShape,
                                            colors = androidx.compose.material3.ButtonDefaults.filledTonalButtonColors(
                                                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                                                contentColor = MaterialTheme.colorScheme.primary,
                                            ),
                                        ) {
                                            Icon(Icons.Rounded.Shuffle, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text(stringResource(R.string.feed_shuffle), fontWeight = FontWeight.SemiBold)
                                        }
                                    }
                                }

                                if (featuredTracks.isNotEmpty()) {
                                    item(key = "latest_releases_label") {
                                        NewReleaseSectionLabel("Latest Releases")
                                    }
                                    item(key = "featured_releases") {
                                        LazyRow(
                                            contentPadding = PaddingValues(horizontal = 20.dp),
                                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                                            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                                        ) {
                                            itemsIndexed(
                                                items = featuredTracks,
                                                key = { index, track -> "featured_${track.videoId}:$index" },
                                            ) { index, track ->
                                                ShelfFeaturedCard(
                                                    title = track.title,
                                                    artist = listOfNotNull(
                                                        track.artist.takeIf(String::isNotBlank),
                                                        track.album?.takeIf(String::isNotBlank),
                                                    ).joinToString(" • "),
                                                    artworkUrl = track.artworkUrl,
                                                    caption = null,
                                                    onClick = { viewModel.playTrack(index) },
                                                    onLongClick = { menuTrack = track },
                                                    onPlayClick = { viewModel.playTrack(index) },
                                                    cardWidth = rememberFeaturedCardWidth(),
                                                )
                                            }
                                        }
                                    }
                                }

                                if (freshTracks.isNotEmpty()) {
                                    item(key = "new_releases_label") {
                                        NewReleaseSectionLabel("New Releases")
                                    }
                                }

                                itemsIndexed(
                                    items = freshTracks,
                                    key = { index, track -> "${track.videoId}:$index" },
                                    contentType = { _, _ -> "new_release_track" },
                                ) { index, track ->
                                    NewReleaseTrackRow(
                                        track = track,
                                        position = groupPositionFor(index, freshTracks.size),
                                        isPlaying = isPlayingRelease(track, playbackState),
                                        onClick = { viewModel.playTrack(featuredCount + index) },
                                        onLongClick = { menuTrack = track },
                                        onOpenMenu = { menuTrack = track },
                                    )
                                }

                                if (earlierTracks.isNotEmpty()) {
                                    item(key = "earlier_label") {
                                        NewReleaseSectionLabel("Earlier")
                                    }

                                    itemsIndexed(
                                        items = earlierTracks,
                                        key = { index, track -> "${track.videoId}:${freshCount + index}" },
                                        contentType = { _, _ -> "new_release_track" },
                                    ) { index, track ->
                                        NewReleaseTrackRow(
                                            track = track,
                                            position = groupPositionFor(index, earlierTracks.size),
                                            isPlaying = isPlayingRelease(track, playbackState),
                                            onClick = { viewModel.playTrack(freshCount + index) },
                                            onLongClick = { menuTrack = track },
                                            onOpenMenu = { menuTrack = track },
                                        )
                                    }
                                }

                                if (state.error != null) {
                                    item(key = "load_more_error") {
                                        TextButton(onClick = viewModel::loadMore, modifier = Modifier.fillMaxWidth()) {
                                            Text(stringResource(R.string.nr_more_fail))
                                        }
                                    }
                                }

                                if (state.isLoadingMore) {
                                    item(key = "loading_more_indicator", contentType = "loading") {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(20.dp),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            ExpressiveInlineLoadingIndicator()
                                        }
                                    }
                                }

                                if (state.endReached && !state.isLoadingMore) {
                                    item(key = "end_reached_footer", contentType = "footer") {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(20.dp),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Text(
                                                "You're all caught up",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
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
        }
    }

    menuTrack?.let { track ->
        val trackIndex = state.tracks.indexOfFirst { it.videoId == track.videoId }
        TrackContextMenuSheet(
            target = TrackMenuTarget.Track(track.title, track.artist, ""),
            capabilities = TrackMenuCapabilities(showDeleteScrobble = false),
            playableTrack = PlayableTrack(
                title = track.title,
                artist = track.artist,
                album = track.album,
                artworkUrl = track.artworkUrl,
                videoId = track.videoId.takeIf(String::isNotBlank),
            ),
            playbackSourceLabel = "New Releases",
            onPlayInOliveWave = {
                if (trackIndex >= 0) viewModel.playTrack(trackIndex)
            },
            onDismiss = { menuTrack = null },
        )
    }
}

@Composable
private fun NewReleasesSkeletonRow(
    brush: () -> Brush,
    position: GroupPosition,
    modifier: Modifier = Modifier,
) {
    Card(
        shape = groupShape(position, outerRadius = 12.dp, innerRadius = 0.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .drawBehind { drawRect(brush()) },
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.65f)
                        .height(14.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .drawBehind { drawRect(brush()) },
                )
                Spacer(Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.42f)
                        .height(11.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .drawBehind { drawRect(brush()) },
                )
            }
        }
    }
}

@Composable
private fun shimmerBrush(): () -> Brush {
    val shimmerColors = listOf(
        MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.5f),
        MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.9f),
        MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.5f),
    )
    val translateAnim = rememberAmbientFloat(
        initialValue = 0f,
        targetValue = 1200f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "shimmerAnim",
    )
    // Brush is built in the draw phase so the skeleton repaints without recomposing the list each frame.
    return {
        val t = translateAnim.value
        Brush.linearGradient(
            colors = shimmerColors,
            start = Offset(t - 300f, t - 300f),
            end = Offset(t, t),
        )
    }
}

/** How many of the newest releases lead the "New Releases" group before "Earlier". */
private const val FRESH_RELEASES_COUNT = 10

/** How many newest tracks lead the Latest Releases featured carousel. */
private const val FEATURED_RELEASES_COUNT = 3

private fun isPlayingRelease(track: YouTubeMusicTrack, state: ListPlaybackState): Boolean =
    state.isPlaying &&
        (state.current?.videoId == track.videoId ||
            (state.current?.title.equals(track.title, ignoreCase = true) &&
                state.current?.artist.equals(track.artist, ignoreCase = true)))

@Composable
private fun NewReleaseSectionLabel(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.headlineSmall,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 12.dp),
    )
}

@Composable
private fun NewReleaseTrackRow(
    track: YouTubeMusicTrack,
    position: GroupPosition,
    isPlaying: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onOpenMenu: () -> Unit,
) {
    val subtitle = listOfNotNull(
        track.artist.takeIf(String::isNotBlank),
        track.album?.takeIf(String::isNotBlank),
    ).joinToString(" \u2022 ").ifBlank { "New release" }

    ExpressiveGroupTrackRow(
        title = track.title,
        subtitle = subtitle,
        position = position,
        isPlaying = isPlaying,
        onClick = onClick,
        onLongClick = onLongClick,
        modifier = Modifier.padding(horizontal = 20.dp),
        leading = {
            Box(
                modifier = Modifier
                    // 48dp thumbnail, 12dp small radius.
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp)),
            ) {
                ArtworkImage(
                    name = track.title,
                    artist = track.artist,
                    embeddedUrl = track.artworkUrl,
                    fallbackIcon = Icons.Rounded.NewReleases,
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
        },
        trailing = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                track.durationSeconds?.let { duration ->
                    Text(
                        text = "%d:%02d".format(duration / 60, duration % 60),
                        // Cadence metadata uses tabular mono figures.
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(
                    onClick = onOpenMenu,
                    modifier = Modifier.size(36.dp),
                ) {
                    Icon(
                        Icons.Rounded.MoreVert,
                        contentDescription = stringResource(R.string.fpd_track_options_cd),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        },
    )
}
