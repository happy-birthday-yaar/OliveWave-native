package com.olivewave.app.ui.feed

import androidx.activity.compose.BackHandler
import com.olivewave.app.playback.toPlayableTrack
import androidx.compose.material.icons.rounded.Download
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForwardIos
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.AllInclusive
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Mic
import com.olivewave.app.data.music.toYouTubeMusicTrack
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.ui.layout.onSizeChanged
import com.olivewave.app.ui.theme.liquidGlassSource
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.runtime.DisposableEffect
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.flow.SharedFlow
import com.olivewave.app.ui.navigation.FEED_TAP_DEBOUNCE_MS
import com.olivewave.app.ui.navigation.FeedTapAction
import com.olivewave.app.ui.navigation.resolveFeedTapAction
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.zIndex
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import com.olivewave.app.R
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.olivewave.app.ui.feed.cards.CardTokens
import com.olivewave.app.ui.feed.cards.CardTextArea
import com.olivewave.app.ui.feed.cards.cardPressable
import com.olivewave.app.ui.feed.cards.rememberSquareCardWidth
import com.olivewave.app.ui.feed.cards.rememberWideCardWidth
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.olivewave.app.data.feed.FeedAlbum
import com.olivewave.app.data.feed.FeedArtist
import com.olivewave.app.data.feed.FeedQuickTile
import com.olivewave.app.util.ArtistHelper
import com.olivewave.app.data.generate.GeneratedTrack
import com.olivewave.app.data.local.HomeSection
import com.olivewave.app.data.local.DEFAULT_SECTION_ORDER
import com.olivewave.app.data.model.RecentTrack
import com.olivewave.app.data.music.YouTubeMusicTrack
import com.olivewave.app.data.music.YouTubePlaylistSummary
import com.olivewave.app.data.music.HomeChip
import com.olivewave.app.data.music.HomeShelf
import com.olivewave.app.data.music.HomeShelfItem
import com.olivewave.app.playback.PlayableTrack
import com.olivewave.app.ui.common.ArtworkImage
import com.olivewave.app.ui.common.ExpressiveHeader
import com.olivewave.app.ui.common.ExpressiveShuffleButton
import com.olivewave.app.ui.common.HeaderActionIcon
import com.olivewave.app.ui.common.rememberSkeletonPulse
import com.olivewave.app.ui.common.skeletonTone
import com.olivewave.app.ui.common.staggeredEntrance
import com.olivewave.app.ui.common.TrackContextMenuSheet
import com.olivewave.app.ui.common.TrackMiniTrayData
import com.olivewave.app.ui.common.TrackMiniTraySheet
import com.olivewave.app.ui.common.WindowSizeClass
import com.olivewave.app.ui.common.rememberWindowSizeClass
import com.olivewave.app.ui.common.TrackMenuCapabilities
import com.olivewave.app.ui.common.TrackMenuTarget
import com.olivewave.app.ui.common.ExpressiveInlineLoadingIndicator
import com.olivewave.app.ui.common.adaptiveContentWidth
import com.olivewave.app.ui.common.safeHorizontalContentPadding
import com.olivewave.app.ui.navigation.ArtistAlbumNavigator
import com.olivewave.app.ui.player.LocalMusicPlayer
import com.olivewave.app.ui.player.PlayingWaveBars
import com.olivewave.app.ui.shell.FloatingNavDefaults
import com.olivewave.app.ui.podcast.PodcastShowRow



internal fun String.displayName(): String =
    split(" ", "-", "_").filter { it.isNotBlank() }.joinToString(" ") {
        it.replaceFirstChar { c -> c.uppercase() }
    }

internal fun relativeTime(context: android.content.Context, uts: String?): String? {
    val epoch = uts?.toLongOrNull() ?: return null
    val now = System.currentTimeMillis() / 1000
    val diff = (now - epoch).coerceAtLeast(0)
    return when {
        diff < 3600 -> context.getString(R.string.feed_ago_min, (diff / 60).coerceAtLeast(1).toInt())
        diff < 86400 -> context.getString(R.string.feed_ago_hour, (diff / 3600).toInt())
        diff < 86400 * 7 -> context.getString(R.string.feed_ago_day, (diff / 86400).toInt())
        diff < 86400 * 30 -> context.getString(R.string.feed_ago_week, (diff / (86400 * 7)).toInt())
        else -> context.getString(R.string.feed_ago_month, (diff / (86400 * 30)).toInt())
    }
}

@Composable
internal fun ExpressiveGreetingHeader(
    greeting: String,
    formattedDate: String,
    modifier: Modifier = Modifier,
) {
    val glow = MaterialTheme.colorScheme.primary
    Column(
        modifier = modifier
            .fillMaxWidth()
            .drawBehind {
                // A single soft lime wash from the top edge: depth without a card.
                drawRect(
                    Brush.radialGradient(
                        colors = listOf(glow.copy(alpha = 0.16f), Color.Transparent),
                        center = Offset(size.width * 0.88f, 0f),
                        radius = size.width.coerceAtLeast(size.height) * 0.95f,
                    ),
                )
            }
            .padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (formattedDate.isNotBlank()) {
            Text(
                text = formattedDate.uppercase(),
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = 11.sp,
                    letterSpacing = 2.sp,
                ),
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.9f),
            )
        }
        Text(
            text = greeting,
            style = MaterialTheme.typography.displaySmall.copy(
                fontSize = 40.sp,
                lineHeight = 44.sp,
                letterSpacing = (-1.6).sp,
            ),
            fontWeight = FontWeight.Black,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
internal fun TasteStrip(
    tags: List<String>,
    launching: String?,
    onTagClick: (String) -> Unit,
    onActionClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        FeedSectionHeader(
            title = stringResource(R.string.feed_your_sound),
            subtitle = stringResource(R.string.feed_your_sound_sub),
            onActionClick = onActionClick,
            onLongClick = onLongClick,
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(top = 12.dp),
        ) {
            items(tags, key = { it }, contentType = { "filter_tag" }) { tag ->
                val isLoading = launching?.equals(tag.displayName(), ignoreCase = true) == true
                val haptics = LocalHapticFeedback.current
                Surface(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onTagClick(tag)
                    },
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.5f),
                    modifier = Modifier,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary),
                        )
                        Text(
                            tag.displayName(),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        if (isLoading) {
                            Icon(
                                Icons.Rounded.Refresh,
                                contentDescription = stringResource(R.string.feed_start_radio_cd),
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun PinnedChipsBar(
    chips: List<HomeChip>,
    selectedChip: HomeChip?,
    onChipClick: (HomeChip?) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (chips.isEmpty()) return
    val haptics = LocalHapticFeedback.current

    LazyRow(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // 1. (All) button chip at index 0
        item(key = "chip_all") {
            FeedChip(
                label = "All",
                selected = selectedChip == null,
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onChipClick(null)
                },
            )
        }

        // 2. The mood / activity chips
        items(chips, key = { it.title }, contentType = { "filter_chip" }) { chip ->
            FeedChip(
                label = chip.title,
                selected = selectedChip == chip || selectedChip?.title.equals(chip.title, ignoreCase = true),
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onChipClick(chip)
                },
            )
        }
    }
}

@Composable
private fun FeedChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val background by androidx.compose.animation.animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.45f),
        label = "chipBg",
    )
    val textColor by androidx.compose.animation.animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.onPrimary
        else MaterialTheme.colorScheme.onSurfaceVariant,
        label = "chipText",
    )
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = background,
        modifier = Modifier.height(40.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxHeight()
                .padding(horizontal = 16.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = textColor,
                maxLines = 1,
            )
        }
    }
}

@Composable
internal fun QuickTilesGrid(
    tiles: List<FeedQuickTile>,
    onTileClick: (FeedQuickTile) -> Unit,
) {
    val rowState = androidx.compose.foundation.lazy.rememberLazyListState()
    androidx.compose.foundation.lazy.LazyRow(
        state = rowState,
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        flingBehavior = androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior(
            rowState,
            snapPosition = androidx.compose.foundation.gestures.snapping.SnapPosition.Start,
        ),
    ) {
        itemsIndexed(
            items = tiles,
            key = { _, tile -> "tile_${tile.title}_${tile.collection}" },
            contentType = { _, _ -> "quick_tile" },
        ) { index, tile ->
            QuickTileCard(
                tile = tile,
                modifier = Modifier.staggeredEntrance(index),
                onClick = { onTileClick(tile) },
            )
        }
    }
}

@Composable
internal fun QuickTilesLoadingSkeleton() {
    val pulse = rememberSkeletonPulse()
    val placeholderColor = MaterialTheme.colorScheme.surfaceContainerHighest
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        userScrollEnabled = false,
    ) {
        items(3) {
            Column(Modifier.width(152.dp)) {
                Box(Modifier.fillMaxWidth().aspectRatio(1f).skeletonTone(pulse, RoundedCornerShape(16.dp), placeholderColor))
                Spacer(Modifier.height(10.dp))
                Box(Modifier.width(96.dp).height(14.dp).skeletonTone(pulse, RoundedCornerShape(4.dp), placeholderColor))
                Spacer(Modifier.height(6.dp))
                Box(Modifier.width(64.dp).height(11.dp).skeletonTone(pulse, RoundedCornerShape(4.dp), placeholderColor))
            }
        }
    }
}

/**
 * Artwork-first quick tile (Apple Music shelf feel): no container box, the
 * artwork is the tile and the two text lines sit quietly under it.
 */
@Composable
internal fun QuickTileCard(
    tile: FeedQuickTile,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val isYtLikedTile = tile.collection == "yt_liked" || tile.playlistId == "yt_liked"
    val isLocalLikedTile = tile.isLiked && !isYtLikedTile
    val isLikedTile = isYtLikedTile || isLocalLikedTile
    val isMixTile = tile.collection == "mix" || tile.collection == "discover_mix" || tile.title.contains("Discover Mix", ignoreCase = true)
    val isMyMixTile = tile.collection == "my_mix" || tile.title.equals("My Mix", ignoreCase = true)
    val isDiscoverTile = tile.collection == "radio" || tile.title.equals("Discover", ignoreCase = true)

    val accent = when {
        isLikedTile -> MaterialTheme.colorScheme.primary
        isMixTile -> MaterialTheme.colorScheme.secondary
        isDiscoverTile -> MaterialTheme.colorScheme.tertiary
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val tileShape = RoundedCornerShape(16.dp)

    Column(
        modifier = modifier
            .width(152.dp)
            .cardPressable(onClick = onClick),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(tileShape)
                .background(
                    Brush.linearGradient(
                        listOf(
                            MaterialTheme.colorScheme.surfaceContainerHigh,
                            MaterialTheme.colorScheme.surfaceContainer,
                        ),
                    ),
                )
                .drawBehind {
                    drawRect(
                        Brush.radialGradient(
                            listOf(accent.copy(alpha = 0.22f), Color.Transparent),
                            center = Offset(size.width * 0.8f, size.height * 0.15f),
                            radius = size.minDimension,
                        ),
                    )
                },
            contentAlignment = Alignment.Center,
        ) {
            when {
                isYtLikedTile -> Icon(Icons.Rounded.ThumbUp, null, tint = accent, modifier = Modifier.size(38.dp))
                isLocalLikedTile -> Icon(Icons.Rounded.Favorite, null, tint = accent, modifier = Modifier.size(38.dp))
                isMixTile -> Icon(Icons.Rounded.AutoAwesome, null, tint = accent, modifier = Modifier.size(38.dp))
                isMyMixTile -> Icon(Icons.Rounded.AllInclusive, null, tint = accent, modifier = Modifier.size(38.dp))
                isDiscoverTile -> Icon(Icons.Rounded.Explore, null, tint = accent, modifier = Modifier.size(38.dp))
                else -> ArtworkImage(
                    name = tile.title,
                    artist = tile.subtitle ?: "",
                    embeddedUrl = tile.artworkUrl,
                    fallbackIcon = Icons.Rounded.Album,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            Box(
                Modifier.matchParentSize().border(
                    0.5.dp,
                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
                    tileShape,
                ),
            )
        }

        Spacer(Modifier.height(10.dp))
        Text(
            text = tile.title,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize = 14.sp,
                lineHeight = 18.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = (-0.1).sp,
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            color = MaterialTheme.colorScheme.onSurface,
        )
        val finalSubtitle = tile.subtitle ?: if (tile.actionVideoId != null) "Track" else "Playlist"
        if (finalSubtitle.isNotEmpty()) {
            Text(
                text = finalSubtitle,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 12.sp,
                    lineHeight = 15.sp,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
                modifier = Modifier.padding(top = 1.dp),
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun QuickPicksRows(
    tracks: List<YouTubeMusicTrack>,
    currentPlayingVideoId: String?,
    isPlaying: Boolean,
    onTrackClick: (Int) -> Unit,
    onMenuClick: (YouTubeMusicTrack) -> Unit,
    onLongClick: (YouTubeMusicTrack, Int) -> Unit = { _, _ -> },
) {
    val sizeClass = rememberWindowSizeClass()
    val widthFraction = when (sizeClass) {
        WindowSizeClass.COMPACT -> 0.92f
        WindowSizeClass.MEDIUM -> 0.48f
        WindowSizeClass.EXPANDED -> 0.32f
    }
    val columns = remember(tracks) { tracks.chunked(3) }
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(top = 12.dp),
    ) {
        itemsIndexed(columns) { columnIndex, column ->
            Column(
                modifier = Modifier
                    .fillParentMaxWidth(widthFraction)
                    .staggeredEntrance(columnIndex),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                column.forEachIndexed { rowIndex, track ->
                    val overallIndex = columnIndex * 3 + rowIndex
                    val isCurrent = track.videoId.isNotBlank() && track.videoId == currentPlayingVideoId
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (isCurrent) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                        else Color.Transparent,
                        border = null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .cardPressable(
                                onClick = { onTrackClick(overallIndex) },
                                onLongClick = { onLongClick(track, overallIndex) },
                            ),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(modifier = Modifier.size(64.dp)) {
                                ArtworkImage(
                                    name = track.title,
                                    artist = ArtistHelper.primaryArtist(track.artist),
                                    embeddedUrl = track.artworkUrl,
                                    fallbackIcon = Icons.Rounded.MusicNote,
                                    modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(CardTokens.coverCornerRadius)),
                                )
                                if (isCurrent && isPlaying) {
                                    PlayingWaveBars(
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .padding(2.dp)
                                            .size(24.dp, 18.dp),
                                    )
                                }
                            }
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    track.title,
                                    style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp),
                                    fontWeight = FontWeight.SemiBold,
                                    // One line keeps every row the same height; a long
                                    // title wrapping to two made its row taller than the rest.
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    color = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(start = 2.dp),
                                )
                                Text(
                                    ArtistHelper.primaryArtist(track.artist),
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(start = 2.dp),
                                )
                            }
                            IconButton(
                                onClick = { onMenuClick(track) },
                                // 48dp keeps the menu's touch target accessible; the
                                // glyph stays 20dp so the row still reads as a row.
                                modifier = Modifier.size(48.dp),
                            ) {
                                Icon(
                                    Icons.Rounded.MoreVert,
                                    contentDescription = stringResource(R.string.feed_more_cd, track.title),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
