@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.olivewave.app.ui.player

import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.CheckCircle
import com.olivewave.app.data.playlist.isLikedIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.ui.graphics.luminance
import androidx.compose.foundation.combinedClickable
import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.graphics.drawable.BitmapDrawable
import android.net.Uri
import android.os.Build
import android.os.SystemClock
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.olivewave.app.ui.common.PredictiveBackScreen
import com.olivewave.app.playback.haptics.MusicHapticsConfig
import com.olivewave.app.playback.haptics.MusicHapticsEngineMode
import com.olivewave.app.playback.haptics.MusicHapticsIntensity
import com.olivewave.app.playback.haptics.MusicHapticsMode
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.HorizontalDivider
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.runtime.derivedStateOf
import androidx.compose.ui.graphics.lerp
import kotlin.math.cos
import kotlin.math.sin
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.foundation.interaction.DragInteraction
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import kotlin.math.roundToInt
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import com.olivewave.app.ui.common.adaptiveContentWidth
import com.olivewave.app.ui.common.isTabletOrWideScreen
import com.olivewave.app.ui.theme.LocalMd3NavBar
import com.olivewave.app.ui.theme.CadenceRadii
import com.olivewave.app.ui.theme.CadenceSpacing
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AllInclusive
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.ClearAll
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DragHandle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.FastRewind
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlaylistAdd
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.VolumeMute
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.SmartDisplay
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.automirrored.rounded.ArrowForwardIos
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.zIndex
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.palette.graphics.Palette
import coil.imageLoader
import coil.request.ImageRequest
import coil.request.SuccessResult
import androidx.media3.common.Player
import com.olivewave.app.data.generate.GeneratedTrack
import com.olivewave.app.data.lyrics.LyricsRepository
import com.olivewave.app.data.lyrics.LyricsResult
import com.olivewave.app.data.lyrics.LyricsSyncType
import kotlinx.coroutines.flow.update
import com.olivewave.app.data.playlist.PlaylistRepository
import com.olivewave.app.data.playlist.SavedPlaylist
import com.olivewave.app.data.playlist.LIKED_SONGS_MODE
import com.olivewave.app.playback.MusicPlayer
import com.olivewave.app.playback.MusicPlayerState
import com.olivewave.app.playback.PlaybackChromeState
import com.olivewave.app.playback.formatSampleRateKHz
import com.olivewave.app.playback.withoutProgress
import com.olivewave.app.playback.isSpatialAudioCodec
import com.olivewave.app.playback.qualityBadgeLabel
import com.olivewave.app.playback.SignalPathReport
import com.olivewave.app.playback.PlaybackProgressState
import com.olivewave.app.data.artwork.ArtworkNormalizer
import com.olivewave.app.playback.PlayableTrack
import com.olivewave.app.playback.toGeneratedTrack
import com.olivewave.app.playback.resolve.MetadataLog
import com.olivewave.app.ui.common.ArtworkImage
import com.olivewave.app.ui.common.ArtworkViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import com.olivewave.app.ui.common.ExpressiveInlineLoadingIndicator
import com.olivewave.app.ui.common.ExpressiveMotion
import com.olivewave.app.ui.common.PlaylistCover
import com.olivewave.app.ui.common.TrackContextMenuSheet
import com.olivewave.app.ui.common.TrackMenuCapabilities
import com.olivewave.app.ui.common.TrackMenuTarget
import com.olivewave.app.ui.theme.Backdrop
import com.olivewave.app.ui.theme.rememberLayerBackdrop
import android.graphics.Bitmap
import androidx.compose.animation.core.Animatable
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.core.graphics.scale
import kotlinx.coroutines.isActive
import java.nio.IntBuffer
import kotlin.time.Duration.Companion.seconds
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlin.math.abs


internal var isQueueLockedState by mutableStateOf(false)

/** The bottom popup: "removed / Undo" or "Added to <playlist> / Change". */
private class QueueNotice(val text: String, val action: String, val onAction: () -> Unit)

/** Compact 40 dp queue-mode toggle: tonal fill when active, surface when idle. */
@Composable
private fun QueueModeButton(
    icon: ImageVector,
    description: String,
    active: Boolean,
    onClick: () -> Unit,
) {
    Box(
        Modifier
            .size(40.dp)
            .clip(CadenceRadii.Default)
            .background(
                if (active) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.surface,
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = description,
            tint = if (active) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp),
        )
    }
}

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
internal fun QueuePanel(
    state: MusicPlayerState,
    player: MusicPlayer,
    bottomPadding: androidx.compose.ui.unit.Dp = 0.dp,
    modifier: Modifier = Modifier,
    autoplaySimilarEnabled: Boolean = true,
    onAutoplaySimilarChange: (Boolean) -> Unit = {},
) {
    val isQueueLocked = isQueueLockedState
    val listState = rememberLazyListState()
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    var draggingKey by remember { mutableStateOf<String?>(null) }
    var draggingIndex by remember { mutableIntStateOf(-1) }
    var dragOffsetY by remember { mutableFloatStateOf(0f) }
    var dragStartOffsetY by remember { mutableFloatStateOf(0f) }
    var menuIndex by remember { mutableStateOf<Int?>(null) }
    var showClearQueueDialog by remember { mutableStateOf(false) }
    var edgeScrollJob by remember { mutableStateOf<kotlinx.coroutines.Job?>(null) }
    fun cancelEdgeScroll() {
        edgeScrollJob?.cancel()
        edgeScrollJob = null
    }
    DisposableEffect(Unit) {
        onDispose { cancelEdgeScroll() }
    }

    // Stable keys so animateItem() can animate moves instead of treating
    // every shifted row as a new item. Duplicates get occurrence suffixes.
    val queueKeys = remember(state.queue) {
        val counts = mutableMapOf<String, Int>()
        state.queue.map { item ->
            val base = item.videoId ?: item.playbackUrl
                ?: "${item.artist}|${item.title}|${item.album}"
            val n = counts.getOrDefault(base, 0)
            counts[base] = n + 1
            "$base#$n"
        }
    }
    val currentQueue by rememberUpdatedState(state.queue)
    val displayNumbers = remember(state.queue, state.shuffleEnabled) { player.queueDisplayNumbers() }
    val currentQueueKeys by rememberUpdatedState(queueKeys)
    fun moveDraggedItem() {
        val key = draggingKey ?: return
        val source = currentQueueKeys.indexOf(key)
        val visible = listState.layoutInfo.visibleItemsInfo
        val draggedInfo = visible.firstOrNull { it.key == key } ?: return
        // Wait for both composition and layout to acknowledge the last move; otherwise
        // another pointer/scroll callback can move the neighbor now at the old index.
        if (source !in currentQueue.indices || source != draggingIndex || draggedInfo.index != source) return
        val center = dragStartOffsetY + dragOffsetY + draggedInfo.size / 2f
        val target = visible.firstOrNull { info ->
            info.index != source && info.index in currentQueue.indices &&
                center >= info.offset && center <= info.offset + info.size &&
                (if (info.index > source) center > info.offset + info.size / 2f
                else center < info.offset + info.size / 2f)
        } ?: return
        // Keep the viewport fixed when the first visible song changes index.
        listState.requestScrollToItem(listState.firstVisibleItemIndex, listState.firstVisibleItemScrollOffset)
        draggingIndex = target.index
        player.moveQueueItem(source, target.index)
        runCatching { haptics.performHapticFeedback(HapticFeedbackType.SegmentFrequentTick) }
    }
    // Abort a stale drag if the queue itself changes underneath us
    // (track ended, clear-upcoming, fresh playQueue, …).
    LaunchedEffect(queueKeys) {
        val key = draggingKey ?: return@LaunchedEffect
        if (key !in queueKeys) {
            cancelEdgeScroll()
            draggingKey = null
            dragOffsetY = 0f
        } else {
            // A rejected move would otherwise leave the move guard waiting on an index that never arrives.
            draggingIndex = queueKeys.indexOf(key)
        }
    }
    // Follow the now-playing song in long queues: auto-scroll on every track
    // change (and on first open), unless the user is dragging or has manually
    // scrolled within the last few seconds.
    var userScrollHoldUntil by remember { mutableLongStateOf(0L) }
    LaunchedEffect(listState.isScrollInProgress) {
        if (listState.isScrollInProgress) userScrollHoldUntil = System.currentTimeMillis() + 3_000L
    }
    LaunchedEffect(state.currentIndex, state.queue.size) {
        if (draggingKey != null || state.queue.isEmpty()) return@LaunchedEffect
        if (System.currentTimeMillis() < userScrollHoldUntil) return@LaunchedEffect
        val target = state.currentIndex.coerceIn(0, state.queue.size - 1)
        runCatching { listState.animateScrollToItem(target) }
    }

    var notice by remember { mutableStateOf<QueueNotice?>(null) }
    var noticeJob by remember { mutableStateOf<kotlinx.coroutines.Job?>(null) }
    fun showNotice(next: QueueNotice) {
        notice = next
        noticeJob?.cancel()
        noticeJob = scope.launch {
            delay(3000L)
            notice = null
        }
    }
    val playerViewModel = LocalPlayerViewModel.current
    val addToPlaylist = LocalAddToPlaylist.current
    // Swipe right: straight into the quick playlist once there is one, else the picker.
    fun quickAdd(track: PlayableTrack) {
        val viewModel = playerViewModel ?: return addToPlaylist(track)
        scope.launch {
            // The write runs in the view model; only the popup is tied to this screen.
            val result = viewModel.quickAddToPlaylist(track).await() ?: return@launch addToPlaylist(track)
            haptics.performHapticFeedback(HapticFeedbackType.Confirm)
            showNotice(
                QueueNotice(
                    text = if (result.added) "Added to ${result.title}" else "Already in ${result.title}",
                    action = "Change",
                ) {
                    viewModel.beginQuickPlaylistChange(result)
                    addToPlaylist(track)
                },
            )
        }
    }

    Box(modifier = modifier) {
        Column(Modifier.fillMaxSize()) {
        // Sheet grabber: the panel reads as a draggable surface even when the
        // sheet itself owns the drag gesture.
        Box(
            Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 2.dp),
            contentAlignment = Alignment.Center,
        ) {
            Spacer(
                Modifier
                    .width(40.dp)
                    .height(4.dp)
                    .clip(CadenceRadii.Full)
                    .background(MaterialTheme.colorScheme.outlineVariant),
            )
        }
        Row(
            Modifier.fillMaxWidth().padding(start = 8.dp, end = 4.dp, top = 4.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    "Up next",
                    // Cadence heading-md: 20 sp semibold.
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                if (state.queue.isNotEmpty()) {
                    Text(
                        QueueStatsFormatter.formatQueueStats(state.queue),
                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (state.isEndlessQueue) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AllInclusive,
                            contentDescription = "Unlimited queue",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                            modifier = Modifier.size(13.dp),
                        )
                        Text(
                            "Unlimited",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                        )
                    }
                }
            }
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            ) {
                Row(Modifier.padding(horizontal = 2.dp)) {
                    IconToggleButton(
                        checked = isQueueLocked,
                        onCheckedChange = {
                            haptics.performHapticFeedback(HapticFeedbackType.ContextClick)
                            isQueueLockedState = it
                        },
                        colors = IconButtonDefaults.iconToggleButtonColors(
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            checkedContentColor = MaterialTheme.colorScheme.primary,
                        ),
                        modifier = Modifier.size(48.dp),
                    ) {
                        Icon(
                            imageVector = if (isQueueLocked) Icons.Rounded.Lock else Icons.Rounded.LockOpen,
                            contentDescription = if (isQueueLocked) "Unlock queue" else "Lock queue",
                            modifier = Modifier.size(21.dp),
                        )
                    }
                }
            }

        }
        // Compact now-playing line: the queue stays anchored to what is on.
        state.current?.let { current ->
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                PlayerArtwork(current, Modifier.size(28.dp), 8.dp)
                Column(Modifier.weight(1f).padding(horizontal = 10.dp)) {
                    Text(
                        current.title,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        current.artist,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        // Queue modes, straight from the player state. "Clear" keeps the
        // confirm dialog rather than dropping the queue on one tap.
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(CadenceSpacing.Sm),
        ) {
            QueueModeButton(
                icon = Icons.Rounded.Shuffle,
                description = stringResource(
                    if (state.shuffleEnabled) com.olivewave.app.R.string.player_shuffle_on
                    else com.olivewave.app.R.string.player_shuffle_off,
                ),
                active = state.shuffleEnabled,
                onClick = hapticClick { player.toggleShuffle() },
            )
            QueueModeButton(
                icon = if (state.repeatMode == Player.REPEAT_MODE_ONE) Icons.Rounded.RepeatOne
                else Icons.Rounded.Repeat,
                description = stringResource(
                    when (state.repeatMode) {
                        Player.REPEAT_MODE_ONE -> com.olivewave.app.R.string.player_repeat_one
                        Player.REPEAT_MODE_ALL -> com.olivewave.app.R.string.player_repeat_all
                        else -> com.olivewave.app.R.string.player_repeat_off
                    },
                ),
                active = state.repeatMode != Player.REPEAT_MODE_OFF,
                onClick = hapticClick { player.cycleRepeatMode() },
            )
            Spacer(Modifier.weight(1f))
            TextButton(
                onClick = hapticClick { showClearQueueDialog = true },
                enabled = state.queue.size > 1 && !isQueueLocked,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
            ) {
                Text("Clear", style = MaterialTheme.typography.labelMedium)
            }
        }

        // Section label: what follows, and where the queue came from.
        Row(
            Modifier.fillMaxWidth().padding(start = 8.dp, end = 8.dp, top = 8.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                "Playing Next",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.width(12.dp))
            if (state.sourceLabel.isNotBlank()) {
                Text(
                    "From ${state.sourceLabel}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.End,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)),
            contentPadding = PaddingValues(bottom = bottomPadding),
        ) {
            itemsIndexed(
                state.queue,
                key = { index, _ -> queueKeys.getOrNull(index) ?: index.toString() },
                contentType = { _, _ -> "queue_item" },
            ) { index, item ->
                val currentIndex by rememberUpdatedState(index)
                val isCurrent = index == state.currentIndex
                val stableKey = queueKeys.getOrNull(index) ?: index.toString()
                val isDragging = stableKey == draggingKey
                val dragTranslationY by remember(stableKey) {
                    derivedStateOf {
                        if (stableKey == draggingKey) {
                            dragStartOffsetY + dragOffsetY - (listState.layoutInfo.visibleItemsInfo
                                .firstOrNull { it.key == stableKey }?.offset ?: dragStartOffsetY.toInt())
                        } else 0f
                    }
                }
                val rowOffsetY = remember(stableKey) { Animatable(0f) }
                fun finishDrag() {
                    cancelEdgeScroll()
                    val offset = dragTranslationY
                    scope.launch(start = kotlinx.coroutines.CoroutineStart.UNDISPATCHED) {
                        rowOffsetY.snapTo(offset)
                        draggingKey = null
                        dragOffsetY = 0f
                        rowOffsetY.animateTo(0f, ExpressiveMotion.effectsDefault())
                    }
                }
                // Divided rows on the canvas; the playing row alone gets a
                // 12 dp rounded highlight instead of a card fill.
                val itemShape = if (isCurrent) CadenceRadii.Default else RoundedCornerShape(0.dp)

                val dismissState = androidx.compose.material3.rememberSwipeToDismissBoxState(
                    confirmValueChange = { dismissValue ->
                        val resolvedIndex = currentQueueKeys.indexOf(stableKey).takeIf { it >= 0 } ?: currentIndex
                        val swipedTrack = currentQueue.getOrNull(resolvedIndex)
                        when {
                            swipedTrack == null -> false
                            dismissValue == androidx.compose.material3.SwipeToDismissBoxValue.EndToStart -> {
                                player.removeQueueItem(resolvedIndex)
                                showNotice(QueueNotice("\"${swipedTrack.title}\" removed", "Undo") {
                                    player.insertQueueItem(resolvedIndex, swipedTrack)
                                    haptics.performHapticFeedback(HapticFeedbackType.Confirm)
                                })
                                haptics.performHapticFeedback(HapticFeedbackType.ToggleOff)
                                true
                            }
                            dismissValue == androidx.compose.material3.SwipeToDismissBoxValue.StartToEnd -> {
                                quickAdd(swipedTrack)
                                false // the row springs back: the queue itself is unchanged
                            }
                            else -> false
                        }
                    }
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .zIndex(if (isDragging || rowOffsetY.value != 0f) 10f else 0f)
                        .animateItem(
                            fadeInSpec = null,
                            fadeOutSpec = null,
                            placementSpec = if (isDragging) null else ExpressiveMotion.effectsDefault(),
                        )
                        .graphicsLayer {
                            // Compensate the new layout origin immediately, without an animation frame of lag.
                            translationY = if (isDragging) dragTranslationY else rowOffsetY.value
                            shadowElevation = if (isDragging) 18f else 0f
                            alpha = if (isDragging) 0.96f else 1f
                        },
                ) {
                    androidx.compose.material3.SwipeToDismissBox(
                        state = dismissState,
                        enableDismissFromStartToEnd = draggingKey == null,
                        enableDismissFromEndToStart = !isQueueLocked && draggingKey == null,
                        modifier = Modifier.fillMaxWidth(),
                        backgroundContent = {
                            if (dismissState.dismissDirection == androidx.compose.material3.SwipeToDismissBoxValue.StartToEnd) {
                                Box(
                                    Modifier
                                        .fillMaxSize()
                                        .clip(itemShape)
                                        .background(MaterialTheme.colorScheme.primaryContainer)
                                        .padding(horizontal = 24.dp),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    Icon(
                                        Icons.Rounded.PlaylistAdd,
                                        contentDescription = "Add to playlist",
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    )
                                }
                            }
                            if (dismissState.dismissDirection == androidx.compose.material3.SwipeToDismissBoxValue.EndToStart) {
                                Box(
                                    Modifier
                                        .fillMaxSize()
                                        .clip(itemShape)
                                        .background(MaterialTheme.colorScheme.errorContainer)
                                        .padding(horizontal = 24.dp),
                                    contentAlignment = Alignment.CenterEnd
                                ) {
                                    Icon(
                                        Icons.Rounded.DeleteOutline,
                                        contentDescription = stringResource(com.olivewave.app.R.string.player_delete_cd),
                                        tint = MaterialTheme.colorScheme.onErrorContainer,
                                    )
                                }
                            }
                        },
                        content = {
                            Surface(
                                onClick = { player.seekToQueueItem(currentQueueKeys.indexOf(stableKey).takeIf { it >= 0 } ?: currentIndex) },
                                shape = itemShape,
                                // Cadence rows sit on the canvas: only the playing
                                // track is lifted, by a 12 % primary wash.
                                color = if (isCurrent) MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                                else Color.Transparent,
                                contentColor = if (isCurrent) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column {
                                Row(
                                    Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 64.dp)
                                        .padding(start = 8.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Box(Modifier.width(30.dp), contentAlignment = Alignment.Center) {
                                        if (isCurrent) {
                                            PlayingWaveBars(
                                                waveColor = MaterialTheme.colorScheme.primary,
                                                containerColor = Color.Transparent,
                                            )
                                        } else {
                                            Text(
                                                "${displayNumbers.getOrElse(index) { index + 1 }}",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Medium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                                                textAlign = TextAlign.Center,
                                            )
                                        }
                                    }
                                    PlayerArtwork(item, Modifier.size(48.dp), 8.dp)
                                    Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                                        Text(
                                            item.title,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            // Cadence label-lg.
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.SemiBold,
                                        )
                                        Spacer(Modifier.height(2.dp))
                                        Text(
                                            item.artist,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    item.durationMs?.takeIf { it > 0L }?.let { duration ->
                                        Text(
                                            formatTime(duration),
                                            // Cadence metadata-sm: mono, tabular, right-aligned.
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = FontFamily.Monospace,
                                                fontFeatureSettings = "tnum",
                                            ),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                                            modifier = Modifier.padding(start = 4.dp),
                                        )
                                    }
                                    IconButton(
                                        onClick = { menuIndex = currentQueueKeys.indexOf(stableKey).takeIf { it >= 0 } ?: currentIndex },
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Icon(
                                            Icons.Rounded.MoreVert,
                                            contentDescription = stringResource(com.olivewave.app.R.string.player_menu_cd),
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                    if (!isQueueLocked) {
                                        Icon(
                                            Icons.Rounded.DragHandle,
                                            stringResource(com.olivewave.app.R.string.queue_drag_hint),
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = if (isDragging) 1f else 0.6f),
                                            modifier = Modifier
                                                .padding(start = 2.dp)
                                                .size(48.dp)
                                                .clip(CadenceRadii.Default)
                                                .background(
                                                    if (isDragging) MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
                                                    else Color.Transparent,
                                                )
                                                // Pointer area is the full 48 dp; the icon is inset inside it.
                                                .pointerInput(stableKey) {
                                                    detectDragGestures(
                                                        onDragStart = {
                                                            val info = listState.layoutInfo.visibleItemsInfo
                                                                .firstOrNull { it.key == stableKey } ?: return@detectDragGestures
                                                            draggingKey = stableKey
                                                            draggingIndex = info.index
                                                            dragStartOffsetY = info.offset + rowOffsetY.value
                                                            dragOffsetY = 0f
                                                            cancelEdgeScroll()
                                                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                                        },
                                                        onDragEnd = { finishDrag() },
                                                        onDragCancel = { finishDrag() },
                                                        onDrag = { change, dragAmount ->
                                                            change.consume()
                                                            if (draggingKey != stableKey) return@detectDragGestures
                                                            dragOffsetY += dragAmount.y
                                                            moveDraggedItem()
                                                            val layoutInfo = listState.layoutInfo
                                                            val draggedInfo = layoutInfo.visibleItemsInfo.firstOrNull { it.key == stableKey }
                                                                ?: return@detectDragGestures
                                                            val draggedCenter = dragStartOffsetY + dragOffsetY + draggedInfo.size / 2f

                                                            val viewportStart = runCatching { layoutInfo.viewportStartOffset }.getOrDefault(0)
                                                            val viewportEnd = runCatching { layoutInfo.viewportEndOffset }.getOrDefault(0)
                                                            if (viewportEnd <= viewportStart) {
                                                                cancelEdgeScroll()
                                                                return@detectDragGestures
                                                            }
                                                            val edgeZone = 180
                                                            val direction = when {
                                                                draggedCenter < viewportStart + edgeZone -> -1f
                                                                draggedCenter > viewportEnd - edgeZone -> 1f
                                                                else -> 0f
                                                            }
                                                            if (direction == 0f) {
                                                                cancelEdgeScroll()
                                                            } else if (edgeScrollJob?.isActive != true) {
                                                                edgeScrollJob = scope.launch {
                                                                    while (isActive) {
                                                                        androidx.compose.runtime.withFrameNanos { }
                                                                        val scrolled = listState.scrollBy(direction * 10f)
                                                                        moveDraggedItem()
                                                                        if (scrolled == 0f) break
                                                                    }
                                                                }
                                                            }
                                                        },
                                                    )
                                                }
                                                .padding(12.dp),
                                        )
                                    }
                                }
                                if (index < state.queue.lastIndex) {
                                    HorizontalDivider(
                                        thickness = 0.5.dp,
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                                        modifier = Modifier.padding(start = CadenceSpacing.Base),
                                    )
                                }
                                }
                            }
                        }
                    )
                }
            }
            // Cadence Up Next: the existing radio-continuation setting lives here too.
            item(key = "queue_autoplay", contentType = "autoplay") {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp)
                        .padding(top = CadenceSpacing.Lg, bottom = CadenceSpacing.Sm),
                    verticalArrangement = Arrangement.spacedBy(CadenceSpacing.Sm),
                ) {
                    Text(
                        "Autoplay",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Surface(
                        shape = CadenceRadii.Lg,
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            Modifier.padding(horizontal = CadenceSpacing.Base, vertical = CadenceSpacing.Md),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(CadenceSpacing.Md),
                        ) {
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    stringResource(com.olivewave.app.R.string.set_autoplay_similar_songs),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    stringResource(
                                        if (autoplaySimilarEnabled) com.olivewave.app.R.string.set_radio_on_sub
                                        else com.olivewave.app.R.string.set_radio_off_sub,
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Switch(
                                checked = autoplaySimilarEnabled,
                                onCheckedChange = {
                                    haptics.performHapticFeedback(HapticFeedbackType.ContextClick)
                                    onAutoplaySimilarChange(it)
                                },
                            )
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(12.dp)) }
        }
    }

    AnimatedVisibility(
        visible = notice != null,
        enter = slideInVertically { it } + fadeIn(),
        exit = slideOutVertically { it } + fadeOut(),
        modifier = Modifier
            .align(Alignment.BottomCenter)
            .padding(bottom = 16.dp + bottomPadding)
            .padding(horizontal = 20.dp),
    ) {
        val shown = notice
        if (shown != null) {
            Surface(
                shape = CadenceRadii.Lg,
                color = MaterialTheme.colorScheme.inverseSurface.copy(alpha = 0.95f),
                contentColor = MaterialTheme.colorScheme.inverseOnSurface,
                tonalElevation = 0.dp,
                shadowElevation = 0.dp,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = shown.text,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f).padding(end = 8.dp),
                    )
                    TextButton(
                        onClick = {
                            notice = null
                            noticeJob?.cancel()
                            shown.onAction()
                        },
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = MaterialTheme.colorScheme.inversePrimary
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    ) {
                        Text(
                            text = shown.action,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }
}

    if (showClearQueueDialog) {
        AlertDialog(
            onDismissRequest = { showClearQueueDialog = false },
            title = { Text(stringResource(com.olivewave.app.R.string.queue_clear_title)) },
            text = { Text(stringResource(com.olivewave.app.R.string.queue_clear_message)) },
            confirmButton = {
                TextButton(onClick = {
                    showClearQueueDialog = false
                    if (!isQueueLockedState) player.clearQueueKeepCurrent()
                }) {
                    Text(stringResource(com.olivewave.app.R.string.common_delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearQueueDialog = false }) {
                    Text(stringResource(com.olivewave.app.R.string.common_cancel))
                }
            },
        )
    }

    menuIndex?.let { index ->
        val itemTrack = state.queue.getOrNull(index)
        if (itemTrack != null) {
            com.olivewave.app.ui.common.TrackContextMenuSheet(
                target = com.olivewave.app.ui.common.TrackMenuTarget.Track(itemTrack.title, itemTrack.artist, itemTrack.album ?: ""),
                capabilities = com.olivewave.app.ui.common.TrackMenuCapabilities(),
                playableTrack = itemTrack,
                onDismiss = { menuIndex = null },
                onRemoveFromQueue = if (isQueueLocked) null else ({ player.removeQueueItem(index) })
            )
        } else {
            menuIndex = null
        }
    }
}
