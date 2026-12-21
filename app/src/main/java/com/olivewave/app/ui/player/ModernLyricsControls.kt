package com.olivewave.app.ui.player

import com.olivewave.app.R
import androidx.compose.ui.platform.LocalContext
import com.olivewave.app.data.local.SeekbarStyle
import kotlinx.coroutines.delay
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.shape.RoundedCornerShape
import com.olivewave.app.ui.theme.CadenceRadii
import com.olivewave.app.ui.theme.CadenceSpacing
import androidx.compose.material.icons.rounded.Share
import kotlin.math.roundToInt
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.DragInteraction
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForwardIos
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.material3.Slider
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import com.olivewave.app.ui.theme.LocalLiquidGlass
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.olivewave.app.data.lyrics.LyricLine
import com.olivewave.app.playback.MusicPlayer
import com.olivewave.app.playback.MusicPlayerState
import com.olivewave.app.playback.mediaIdKey
import com.olivewave.app.playback.PlaybackProgressState
import com.olivewave.app.ui.common.ExpressiveInlineLoadingIndicator
import com.olivewave.app.ui.common.ExpressiveMotion
import kotlinx.coroutines.flow.StateFlow
import androidx.lifecycle.repeatOnLifecycle

@Composable
internal fun SyncedLyricsProgressHost(
    lines: List<com.olivewave.app.data.lyrics.LyricLine>,
    isOverallRtl: Boolean,
    normalStyle: TextStyle,
    accompanimentStyle: TextStyle,
    progressFlow: StateFlow<PlaybackProgressState>,
    state: MusicPlayerState,
    player: MusicPlayer,
    lyricsOffsetMs: Long = 0L,
    subLines: List<String?>? = null,
    subReveal: () -> Float = { 0f },
    subLineStyle: TextStyle? = null,
    displayMode: LyricsDisplayMode = LyricsDisplayMode.Original,
    lyricsStyle: LyricsStyle = LocalLyricsStyleState.current.style,
    onLongClickLine: ((Int) -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    if (lyricsStyle == LyricsStyle.OLD) {
        com.olivewave.app.ui.player.oldlyrics.OldSyncedLyricsProgressHost(
            lines = lines,
            isOverallRtl = isOverallRtl,
            normalStyle = normalStyle,
            accompanimentStyle = accompanimentStyle,
            progressFlow = progressFlow,
            state = state,
            player = player,
            lyricsOffsetMs = lyricsOffsetMs,
            subLines = subLines,
            subReveal = subReveal,
            subLineStyle = subLineStyle,
            displayMode = displayMode,
            modifier = modifier,
            onLongClickLine = onLongClickLine,
        )
        return
    }
    val stage = remember(lines) { buildLyricsStage(lines) }
    val clock = remember(progressFlow, stage, state.current?.mediaIdKey()) {
        LyricsPlaybackClock(progressFlow.value.positionMs, System.nanoTime())
    }
    val framePositionMs = remember(clock) { mutableLongStateOf(progressFlow.value.positionMs) }
    val offsetState by rememberUpdatedState(lyricsOffsetMs)
    val windowActive = rememberPlayerWindowActive()
    val clockActive = state.isPlaying && !state.isBuffering && windowActive
    val clockActiveState by rememberUpdatedState(clockActive)
    val speedState by rememberUpdatedState(state.speed)
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    LaunchedEffect(clock, progressFlow, lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(androidx.lifecycle.Lifecycle.State.STARTED) {
            progressFlow.collect { sample ->
                val receivedNanos = System.nanoTime()
                clock.setPlayback(clockActiveState, speedState, receivedNanos)
                clock.observe(sample.positionMs, receivedNanos)
                if (!clockActiveState) framePositionMs.longValue = clock.frame(receivedNanos)
            }
        }
    }
    LaunchedEffect(clock, clockActive, state.speed) {
        val nowNanos = System.nanoTime()
        clock.setPlayback(clockActive, state.speed, nowNanos)
        if (!clockActive) {
            framePositionMs.longValue = clock.frame(nowNanos)
            return@LaunchedEffect
        }
        // Draw and graphicsLayer readers share this value; no composition reads a frame tick.
        while (true) {
            withFrameNanos { now -> framePositionMs.longValue = clock.frame(now) }
        }
    }
    val currentPosition: () -> Long = remember(clock) {
        { framePositionMs.longValue + offsetState }
    }
    ModernSyncedLyricsList(
        stage = stage,
        sourceLines = lines,
        isOverallRtl = isOverallRtl,
        normalStyle = normalStyle,
        accompanimentStyle = accompanimentStyle,
        currentPositionMs = currentPosition,
        isPlaying = state.isPlaying && !state.isBuffering,
        onSeek = { lineTimeMs ->
            // Inverse of the highlight shift: tap targets audio time.
            val target = (lineTimeMs - lyricsOffsetMs).coerceAtLeast(0L)
            clock.seek(target, System.nanoTime())
            framePositionMs.longValue = target
            player.seekTo(target)
        },
        subLines = subLines,
        subReveal = subReveal,
        subLineStyle = subLineStyle,
        displayMode = displayMode,
        lyricsStyle = lyricsStyle,
        onLongClickLine = onLongClickLine,
        modifier = modifier,
    )
}

@Composable
internal fun ModernLyricsControls(
    state: MusicPlayerState,
    progressFlow: StateFlow<PlaybackProgressState>,
    player: MusicPlayer,
    seekbarStyle: SeekbarStyle = SeekbarStyle.DEFAULT,
    wavySeekbarEnabled: Boolean = (seekbarStyle == SeekbarStyle.WAVY),
    onToggleFullscreen: (() -> Unit)? = null,
    isFullscreen: Boolean = false,
    lyricsOffsetMs: Long = 0L,
    onOpenLyricsOffset: (() -> Unit)? = null,
    controlsVisible: Boolean = true,
    displayMode: LyricsDisplayMode = LyricsDisplayMode.Original,
    translationLoading: Boolean = false,
    romanizationLoading: Boolean = false,
    translationAvailable: Boolean = false,
    onToggleTranslation: () -> Unit = {},
    onToggleRomanization: () -> Unit = {},
    showFontSlider: Boolean = false,
    onShowFontSliderChange: (Boolean) -> Unit = {},
    onOpenLyricsSource: (() -> Unit)? = null,
    lyricsFontScale: Float = 1f,
    onLyricsFontScaleChange: (Float) -> Unit = {},
    onLyricsFontScalePreview: (Float) -> Unit = {},
    primaryColor: Color = MaterialTheme.colorScheme.primary,
    secondaryColor: Color = MaterialTheme.colorScheme.secondary,
    tertiaryColor: Color = MaterialTheme.colorScheme.tertiary,
    canShareLyrics: Boolean = false,
    onShareLyrics: () -> Unit = {},
    lyricsStyle: LyricsStyle = LocalLyricsStyleState.current.style,
    onLyricsStyleChange: (LyricsStyle) -> Unit = {},
    /** Word/line sync type, shown as metadata in the options sheet. */
    syncLabel: String? = null,
    modifier: Modifier = Modifier,
) {
    val textContext = LocalContext.current

    val playerForeground = LocalPlayerForeground.current
    var sliderPosition by remember(lyricsFontScale) { mutableFloatStateOf(lyricsFontScale) }
    var isDragging by remember { mutableStateOf(false) }
    val currentDisplayScale = if (isDragging) sliderPosition else lyricsFontScale
    val buttonsAlpha by animateFloatAsState(
        targetValue = if (controlsVisible) 1f else 0f,
        animationSpec = tween(150),
        label = "lyricsButtonsAlpha",
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        AnimatedVisibility(
            visible = showFontSlider,
            enter = fadeIn(tween(150)) + expandVertically(tween(200)),
            exit = fadeOut(tween(150)) + shrinkVertically(tween(200)),
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (com.olivewave.app.ui.theme.LocalIsDarkTheme.current) {
                    Color.Black.copy(alpha = 0.35f)
                } else {
                    MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.92f)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = textContext.getString(R.string.player_lyrics_size_value_percent, ((currentDisplayScale * 100).roundToInt()).toString()),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = playerForeground.copy(alpha = 0.90f),
                        )
                        if (currentDisplayScale != 1.0f) {
                            TextButton(
                                onClick = {
                                    sliderPosition = 1.0f
                                    isDragging = false
                                    onLyricsFontScalePreview(1.0f)
                                    onLyricsFontScaleChange(1.0f)
                                },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                                modifier = Modifier.height(26.dp),
                            ) {
                                Text(
                                    textContext.getString(R.string.common_reset),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = "A",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = playerForeground.copy(alpha = 0.70f),
                        )
                        Slider(
                            value = currentDisplayScale,
                            onValueChange = {
                                isDragging = true
                                sliderPosition = it
                                onLyricsFontScalePreview(it)
                            },
                            onValueChangeFinished = {
                                isDragging = false
                                onLyricsFontScaleChange(sliderPosition)
                            },
                            valueRange = 0.7f..1.5f,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            text = "A",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = playerForeground.copy(alpha = 0.95f),
                        )
                    }
                }
            }
        }

        var showLyricsOptions by rememberSaveable { mutableStateOf(false) }
        var showStyleDialog by rememberSaveable { mutableStateOf(false) }

        // One quiet icon row: style, fullscreen, offset, share, options.
        val utilityRow: @Composable () -> Unit = {
            LyricsUtilityRow(
                controlsVisible = controlsVisible,
                alpha = buttonsAlpha,
                isFullscreen = isFullscreen,
                onOpenStyle = { showStyleDialog = true },
                onToggleFullscreen = onToggleFullscreen,
                onOpenOffset = onOpenLyricsOffset,
                canShare = canShareLyrics,
                onShare = onShareLyrics,
                onOpenOptions = { showLyricsOptions = true },
            )
        }

        if (showLyricsOptions) {
            LyricsOptionsMenuDialog(
                onDismiss = { showLyricsOptions = false },
                onOpenLyricsSource = onOpenLyricsSource,
                lyricsStyle = lyricsStyle,
                onLyricsStyleChange = onLyricsStyleChange,
                canShareLyrics = canShareLyrics,
                onShareLyrics = onShareLyrics,
                lyricsFontScale = lyricsFontScale,
                onLyricsFontScaleChange = onLyricsFontScaleChange,
                onLyricsFontScalePreview = onLyricsFontScalePreview,
                displayMode = displayMode,
                translationAvailable = translationAvailable,
                onToggleTranslation = onToggleTranslation,
                onToggleRomanization = onToggleRomanization,
                lyricsOffsetMs = lyricsOffsetMs,
                onOpenLyricsOffset = onOpenLyricsOffset,
                syncLabel = syncLabel,
            )
        }
        if (showStyleDialog) {
            LyricsStyleDialog(
                currentStyle = lyricsStyle,
                onSelectStyle = {
                    onLyricsStyleChange(it)
                    showStyleDialog = false
                },
                onDismiss = { showStyleDialog = false },
            )
        }

        if (isFullscreen) {
            utilityRow()
            return@Column
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

        // Current-gesture value only; null = finger off, show live position.
        // Keyed by track so a previous song's drag can never leak into this
        // one, and nullable so a press without movement seeks nowhere while a
        // gesture that ends without onValueChangeFinished can't pin the bar.
        val lyricsTrackKey = state.current?.let { it.videoId ?: "${it.artist}|${it.title}" }
        val seekInteraction = remember(lyricsTrackKey) { MutableInteractionSource() }
        var isInteracting by remember(lyricsTrackKey) { mutableStateOf(false) }
        LaunchedEffect(seekInteraction, lyricsTrackKey) {
            var dragCount = 0
            var pressCount = 0
            seekInteraction.interactions.collect { interaction ->
                when (interaction) {
                    is DragInteraction.Start -> dragCount++
                    is DragInteraction.Stop, is DragInteraction.Cancel -> dragCount = maxOf(0, dragCount - 1)
                    is PressInteraction.Press -> pressCount++
                    is PressInteraction.Release, is PressInteraction.Cancel -> pressCount = maxOf(0, pressCount - 1)
                }
                isInteracting = dragCount > 0 || pressCount > 0
            }
        }
        var dragValue by remember(lyricsTrackKey) { mutableStateOf<Float?>(null) }
        var lastSeekValue by remember(lyricsTrackKey) { mutableStateOf<Float?>(null) }
        LaunchedEffect(isInteracting, lyricsTrackKey) {
            if (!isInteracting) {
                delay(120L)
                dragValue = null
                lastSeekValue = null
            }
        }
        LaunchedEffect(dragValue, isInteracting, lyricsTrackKey) {
            if (dragValue != null && !isInteracting) {
                delay(250L)
                dragValue = null
                lastSeekValue = null
            }
        }
        // Bar moves per pixel inside the slider; this scope reads only the 1 s labels.
        val progress = rememberThrottledProgress(progressFlow, state.durationMs)
        val totalDurationMs = progress.durationMs.longValue
        val end = totalDurationMs.coerceAtLeast(1).toFloat()
        val shown = dragValue ?: (progress.elapsedSeconds.longValue * 1000L).toFloat()

        PlayerProgressSlider(
            value = { (dragValue ?: progress.fraction.floatValue * totalDurationMs).coerceIn(0f, end) },
            onValueChange = {
                dragValue = it
                lastSeekValue = it
            },
            onValueChangeFinished = {
                // Commit only this gesture's value; no value = no seek.
                val target = (lastSeekValue ?: dragValue)?.toLong()
                dragValue = null
                lastSeekValue = null
                if (target != null) player.seekTo(target)
            },
            valueRange = 0f..end,
            enabled = totalDurationMs > 0,
            modifier = Modifier.fillMaxWidth().onSizeChanged { progress.barWidthPx.intValue = it.width },
            interactionSource = seekInteraction,
            primaryColor = primaryColor,
            tertiaryColor = tertiaryColor,
            seekbarStyle = seekbarStyle,
            wavy = wavySeekbarEnabled,
            isPlaying = state.isPlaying,
            secondaryColor = secondaryColor,
        )

        val currentSecond = shown.toLong() / 1000L
        val remainingSecond = (totalDurationMs - shown.toLong()).coerceAtLeast(0) / 1000L
        val formattedElapsed = remember(currentSecond) { formatTime(currentSecond * 1000L) }
        val formattedRemaining = remember(remainingSecond, totalDurationMs) {
            if (totalDurationMs > 0L) "\u2212${formatTime(remainingSecond * 1000L)}" else "--:--"
        }

        val metadataStyle = MaterialTheme.typography.labelSmall.copy(
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Medium,
            letterSpacing = 0.sp,
            fontFeatureSettings = "tnum",
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                formattedElapsed,
                style = metadataStyle,
                color = playerForeground.copy(alpha = 0.72f),
            )
            Text(
                formattedRemaining,
                style = metadataStyle,
                color = playerForeground.copy(alpha = 0.72f),
            )
        }

        LyricsTransportRow(state = state, player = player)

        utilityRow()
    }
}

@Composable
private fun LyricsTransportRow(state: MusicPlayerState, player: MusicPlayer) {
    val textContext = LocalContext.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(CadenceSpacing.Xxl, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        QuietTransportIcon(Icons.Rounded.SkipPrevious, textContext.getString(R.string.desc_previous)) { player.previous() }

        val playInteraction = remember { MutableInteractionSource() }
        val playPressed by playInteraction.collectIsPressedAsState()
        val playScale by animateFloatAsState(
            targetValue = if (playPressed) 0.92f else 1f,
            animationSpec = ExpressiveMotion.spatialSpring(),
            label = "lyricsPlayScale",
        )
        IconButton(
            onClick = hapticClick(if (state.isPlaying) HapticFeedbackType.ToggleOff else HapticFeedbackType.ToggleOn) {
                player.togglePlayPause()
            },
            interactionSource = playInteraction,
            modifier = Modifier
                .size(56.dp)
                .graphicsLayer { scaleX = playScale; scaleY = playScale }
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary),
        ) {
            if (state.isBuffering) {
                ExpressiveInlineLoadingIndicator(
                    size = 24.dp,
                    color = MaterialTheme.colorScheme.onPrimary,
                    strokeWidth = 2.5.dp,
                )
            } else {
                CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onPrimary) {
                    AnimatedPlayPauseIcon(state.isPlaying, Modifier.size(26.dp))
                }
            }
        }

        QuietTransportIcon(Icons.Rounded.SkipNext, textContext.getString(R.string.desc_next)) { player.next() }
    }
}

@Composable
private fun QuietTransportIcon(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.86f else 1f,
        animationSpec = ExpressiveMotion.spatialSpring(),
        label = "lyricsTransportScale",
    )
    IconButton(
        onClick = hapticClick(action = onClick),
        interactionSource = interaction,
        modifier = Modifier
            .size(48.dp)
            .graphicsLayer { scaleX = scale; scaleY = scale },
    ) {
        Icon(
            icon,
            contentDescription,
            Modifier.size(28.dp),
            tint = LocalPlayerForeground.current,
        )
    }
}

/** Stitch utility bar: quiet icon buttons, evenly spread, fading with the controls. */
@Composable
private fun LyricsUtilityRow(
    controlsVisible: Boolean,
    alpha: Float,
    isFullscreen: Boolean,
    onOpenStyle: () -> Unit,
    onToggleFullscreen: (() -> Unit)?,
    onOpenOffset: (() -> Unit)?,
    canShare: Boolean,
    onShare: () -> Unit,
    onOpenOptions: () -> Unit,
) {
    val textContext = LocalContext.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer { this.alpha = alpha },
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        QuietLyricsIcon(
            Icons.Rounded.Palette,
            textContext.getString(R.string.common_lyrics_style),
            controlsVisible,
            onOpenStyle,
        )
        if (onToggleFullscreen != null) {
            QuietLyricsIcon(
                if (isFullscreen) Icons.Rounded.FullscreenExit else Icons.Rounded.Fullscreen,
                textContext.getString(if (isFullscreen) R.string.player_exit_fullscreen_lyrics else R.string.player_fullscreen_lyrics),
                controlsVisible,
                onToggleFullscreen,
            )
        }
        if (onOpenOffset != null) {
            QuietLyricsIcon(
                Icons.Rounded.Timer,
                textContext.getString(R.string.player_sync_offset),
                controlsVisible,
                onOpenOffset,
            )
        }
        if (canShare) {
            QuietLyricsIcon(
                Icons.Rounded.Share,
                textContext.getString(R.string.lyshare_title),
                controlsVisible,
                onShare,
            )
        }
        QuietLyricsIcon(
            Icons.Rounded.MoreVert,
            textContext.getString(R.string.player_lyrics_options),
            controlsVisible,
            onOpenOptions,
        )
    }
}

@Composable
private fun QuietLyricsIcon(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.86f else 1f,
        animationSpec = ExpressiveMotion.spatialSpring(),
        label = "lyricsUtilityScale",
    )
    val tint = if (LocalLiquidGlass.current) {
        LocalPlayerForeground.current.copy(alpha = 0.72f)
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    IconButton(
        onClick = hapticClick(action = onClick),
        enabled = enabled,
        interactionSource = interaction,
        modifier = Modifier
            .size(48.dp)
            .graphicsLayer { scaleX = scale; scaleY = scale },
    ) {
        Icon(icon, contentDescription, Modifier.size(22.dp), tint = tint)
    }
}

@Composable
internal fun LyricsOptionsMenuDialog(
    onDismiss: () -> Unit,
    onOpenLyricsSource: (() -> Unit)?,
    canShareLyrics: Boolean,
    onShareLyrics: () -> Unit,
    lyricsFontScale: Float,
    onLyricsFontScaleChange: (Float) -> Unit,
    onLyricsFontScalePreview: (Float) -> Unit,
    displayMode: LyricsDisplayMode,
    translationAvailable: Boolean,
    onToggleTranslation: () -> Unit,
    onToggleRomanization: () -> Unit,
    lyricsOffsetMs: Long,
    onOpenLyricsOffset: (() -> Unit)?,
    lyricsStyle: LyricsStyle = LocalLyricsStyleState.current.style,
    onLyricsStyleChange: (LyricsStyle) -> Unit = LocalLyricsStyleState.current.onStyleChange ?: {},
    syncLabel: String? = null,
) {
    val textContext = LocalContext.current

    val onOpenLyricsSource = onOpenLyricsSource?.let { hapticClick(action = it) }
    val onShareLyrics = hapticClick(action = onShareLyrics)
    val onToggleTranslation = hapticClick(
        if (displayMode == LyricsDisplayMode.Translated) HapticFeedbackType.ToggleOff else HapticFeedbackType.ToggleOn,
        onToggleTranslation,
    )
    val onToggleRomanization = hapticClick(
        if (displayMode == LyricsDisplayMode.Romanized) HapticFeedbackType.ToggleOff else HapticFeedbackType.ToggleOn,
        onToggleRomanization,
    )
    val onOpenLyricsOffset = onOpenLyricsOffset?.let { hapticClick(action = it) }
    androidx.compose.ui.window.Dialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            shape = CadenceRadii.Xxl,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            tonalElevation = 0.dp,
            modifier = Modifier
                .fillMaxWidth(0.88f)
                .padding(vertical = 16.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(32.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Lyrics,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 14.dp),
                    ) {
                        Text(
                            text = textContext.getString(R.string.player_lyrics_options),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        if (syncLabel != null) {
                            Text(
                                text = syncLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(36.dp),
                    ) {
                        Icon(
                            Icons.Rounded.Close,
                            contentDescription = textContext.getString(R.string.common_close),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }

                // Provider and Share sit side by side as one connected pair.
                val actions = listOfNotNull(
                    onOpenLyricsSource?.let { Triple(Icons.Rounded.Lyrics, textContext.getString(R.string.details_provider), it) },
                    if (canShareLyrics) Triple(Icons.Rounded.Share, textContext.getString(R.string.lyshare_title), onShareLyrics) else null,
                )
                if (actions.isNotEmpty()) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        actions.forEachIndexed { index, (icon, label, action) ->
                            LyricsOptionsPill(
                                selected = false,
                                shape = connectedShape(index, actions.size),
                                onClick = {
                                    onDismiss()
                                    action()
                                },
                                modifier = Modifier.weight(1f),
                            ) {
                                Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    label,
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false),
                                )
                            }
                        }
                    }
                }

                var localScale by remember(lyricsFontScale) { mutableFloatStateOf(lyricsFontScale) }
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(textContext.getString(R.string.player_text_size), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                        Text(
                            "${(localScale * 100).roundToInt()}%",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = 16.dp),
                        )
                        if (localScale != 1.0f) {
                            TextButton(
                                onClick = {
                                    localScale = 1.0f
                                    onLyricsFontScalePreview(1.0f)
                                    onLyricsFontScaleChange(1.0f)
                                },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                                modifier = Modifier.height(32.dp),
                            ) {
                                Text(textContext.getString(R.string.common_reset), style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text("A", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Slider(
                            value = localScale,
                            onValueChange = {
                                localScale = it
                                onLyricsFontScalePreview(it)
                            },
                            onValueChangeFinished = {
                                onLyricsFontScaleChange(localScale)
                            },
                            valueRange = 0.7f..1.5f,
                            modifier = Modifier.weight(1f),
                        )
                        Text("A", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    }
                }

                val alignment = LocalLyricsAlignment.current
                val onCenteredChange = alignment.onCenteredChange
                if (onCenteredChange != null) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(textContext.getString(R.string.player_alignment), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            listOf(false to textContext.getString(R.string.video_quality_auto), true to textContext.getString(R.string.player_center)).forEachIndexed { index, (centered, label) ->
                                val selected = alignment.centered == centered
                                LyricsOptionsPill(
                                    selected = selected,
                                    shape = connectedShape(index, 2),
                                    onClick = hapticClick { onCenteredChange(centered) },
                                    modifier = Modifier.weight(1f),
                                ) {
                                    if (selected) {
                                        Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(8.dp))
                                    }
                                    Text(label, style = MaterialTheme.typography.titleSmall)
                                }
                            }
                        }
                    }
                }

                var showStyleDialog by rememberSaveable { mutableStateOf(false) }

                LyricsOptionsRow(
                    Icons.Rounded.Palette,
                    textContext.getString(R.string.common_lyrics_style),
                    onClick = { showStyleDialog = true },
                ) {
                    Text(
                        lyricsStyle.displayName,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.width(8.dp))
                    Icon(
                        Icons.AutoMirrored.Rounded.ArrowForwardIos,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(14.dp),
                    )
                }

                if (showStyleDialog) {
                    LyricsStyleDialog(
                        currentStyle = lyricsStyle,
                        onSelectStyle = { selectedStyle ->
                            onLyricsStyleChange(selectedStyle)
                            showStyleDialog = false
                        },
                        onDismiss = { showStyleDialog = false },
                    )
                }

                if (translationAvailable) {
                    LyricsOptionsRow(Icons.Rounded.Translate, textContext.getString(R.string.ly_translate_cd), onToggleTranslation) {
                        androidx.compose.material3.Switch(
                            checked = displayMode == LyricsDisplayMode.Translated,
                            onCheckedChange = { onToggleTranslation() },
                        )
                    }
                    LyricsOptionsRow(Icons.Rounded.Language, textContext.getString(R.string.ly_romanize_cd), onToggleRomanization) {
                        androidx.compose.material3.Switch(
                            checked = displayMode == LyricsDisplayMode.Romanized,
                            onCheckedChange = { onToggleRomanization() },
                        )
                    }
                }

                if (onOpenLyricsOffset != null) {
                    LyricsOptionsRow(
                        Icons.Rounded.Timer,
                        textContext.getString(R.string.player_sync_offset),
                        onClick = {
                            onDismiss()
                            onOpenLyricsOffset()
                        },
                    ) {
                        Text(
                            "$lyricsOffsetMs ms",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.width(8.dp))
                        Icon(
                            Icons.AutoMirrored.Rounded.ArrowForwardIos,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(14.dp),
                        )
                    }
                }

                androidx.compose.material3.Button(
                    onClick = onDismiss,
                    shape = CircleShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(38.dp),
                ) {
                    Text(textContext.getString(R.string.common_done), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

/** Outer corners fully round, inner corners tight: one connected button group. */
private fun connectedShape(index: Int, count: Int): RoundedCornerShape {
    val outer = 24.dp
    val inner = 6.dp
    return RoundedCornerShape(
        topStart = if (index == 0) outer else inner,
        bottomStart = if (index == 0) outer else inner,
        topEnd = if (index == count - 1) outer else inner,
        bottomEnd = if (index == count - 1) outer else inner,
    )
}

@Composable
private fun LyricsOptionsPill(
    selected: Boolean,
    shape: RoundedCornerShape,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = shape,
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHighest,
        contentColor = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
        modifier = modifier.height(38.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            content = content,
        )
    }
}

@Composable
private fun LyricsOptionsRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    trailing: @Composable () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(22.dp))
        Text(
            label,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp),
        )
        trailing()
    }
}

