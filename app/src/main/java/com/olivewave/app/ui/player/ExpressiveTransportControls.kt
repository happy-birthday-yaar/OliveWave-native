package com.olivewave.app.ui.player

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import com.olivewave.app.ui.theme.LiquidGlassSurface
import com.olivewave.app.ui.theme.LocalLiquidGlass
import com.olivewave.app.ui.theme.LiquidGlassPreset
import com.olivewave.app.ui.theme.liquidGlassChrome
import com.olivewave.app.ui.theme.liquidGlassContainerColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.olivewave.app.R
import com.olivewave.app.data.local.NowPlayingDesign
import com.olivewave.app.playback.MusicPlayer
import com.olivewave.app.playback.MusicPlayerState
import com.olivewave.app.ui.common.ExpressiveMotion
import kotlinx.coroutines.launch

@Composable
internal fun ExpressiveTransportControls(
    design: NowPlayingDesign,
    state: MusicPlayerState,
    player: MusicPlayer,
    isTranslucent: Boolean = false,
) {
    val textContext = LocalContext.current
    val shape: Shape = when (design) {
        NowPlayingDesign.ORBIT -> CircleShape
        NowPlayingDesign.MOSAIC -> RoundedCornerShape(topStart = 32.dp, topEnd = 8.dp, bottomEnd = 32.dp, bottomStart = 8.dp)
        NowPlayingDesign.FOCUS -> RoundedCornerShape(50)
        // Cadence: circular transport.
        else -> CircleShape
    }
    val scope = rememberCoroutineScope()
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    // State read inside graphicsLayer: a 0.94 squish still reads as press, and
    // the render-thread read keeps the transport from recomposing per frame.
    val scale = animateFloatAsState(if (pressed) 0.94f else 1f, ExpressiveMotion.spatialSpring(), label = "transportPress")
    val playPulse = remember { Animatable(1f) }
    val expressiveCorner by animateDpAsState(
        targetValue = when {
            design == NowPlayingDesign.ORBIT -> 50.dp
            state.isPlaying -> 18.dp
            else -> 32.dp
        },
        animationSpec = ExpressiveMotion.spatialSpring(),
        label = "expressivePlayCorner",
    )
    val playShape: Shape = when (design) {
        NowPlayingDesign.ORBIT -> CircleShape
        NowPlayingDesign.MOSAIC -> RoundedCornerShape(
            topStart = expressiveCorner,
            topEnd = 10.dp,
            bottomEnd = expressiveCorner,
            bottomStart = 10.dp,
        )
        // Cadence: the primary play control is a filled circle.
        else -> CircleShape
    }
    val isCadenceClassic = design == NowPlayingDesign.CLASSIC
    val previousInteraction = remember { MutableInteractionSource() }
    val previousPressed by previousInteraction.collectIsPressedAsState()
    val previousScale = animateFloatAsState(if (previousPressed) 0.92f else 1f, ExpressiveMotion.spatialSpring(), label = "previousPress")
    val prevNudge = remember { Animatable(0f) }
    val nextInteraction = remember { MutableInteractionSource() }
    val nextPressed by nextInteraction.collectIsPressedAsState()
    val nextScale = animateFloatAsState(if (nextPressed) 0.92f else 1f, ExpressiveMotion.spatialSpring(), label = "nextPress")
    val nextNudge = remember { Animatable(0f) }
    val scheme = MaterialTheme.colorScheme
    val glass = LocalLiquidGlass.current
    val foreground = LocalPlayerForeground.current
    val solidContainer = LocalPlayerButtonContainer.current
    val solidContent = LocalPlayerButtonContent.current
    val useTranslucent = glass || isTranslucent
    val sideColor = liquidGlassContainerColor(
        if (!useTranslucent && solidContainer != null) solidContainer else foreground.copy(alpha = 0.14f),
    )
    val sideContent = if (!useTranslucent && solidContent != null) solidContent else foreground
    val primaryColor = if (useTranslucent) foreground.copy(alpha = 0.14f) else scheme.primary
    val primaryContent = if (useTranslucent) foreground else scheme.onPrimary
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally), verticalAlignment = Alignment.CenterVertically) {
        CadenceModeButton(
            active = state.shuffleEnabled,
            icon = Icons.Rounded.Shuffle,
            description = if (state.shuffleEnabled) textContext.getString(R.string.player_shuffle_on) else textContext.getString(R.string.player_shuffle_off),
            onClick = player::toggleShuffle,
            activeColor = if (useTranslucent) foreground else scheme.primary,
            inactiveColor = sideContent.copy(alpha = 0.55f),
        )
        LiquidGlassSurface(
            onClick = hapticClick {
                scope.launch {
                    prevNudge.snapTo(-10f)
                    prevNudge.animateTo(0f, ExpressiveMotion.spatialFast())
                }
                player.previous()
            },
            shape = shape,
            color = sideColor,
            contentColor = sideContent,
            glassModifier = Modifier.liquidGlassChrome(shape, glass, LiquidGlassPreset.PlayerControls, interactionSource = previousInteraction),
            interactionSource = previousInteraction,
            modifier = Modifier.size(if (isCadenceClassic) 48.dp else 54.dp).graphicsLayer { scaleX = previousScale.value; scaleY = previousScale.value },
        ) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.SkipPrevious, "Previous", Modifier.size(28.dp).graphicsLayer { translationX = prevNudge.value })
            }
        }
        LiquidGlassSurface(
            onClick = hapticClick {
                scope.launch {
                    playPulse.snapTo(1.07f)
                    playPulse.animateTo(1f, spring(dampingRatio = 0.50f, stiffness = 420f))
                }
                player.togglePlayPause()
            },
            glassModifier = Modifier.liquidGlassChrome(playShape, glass, LiquidGlassPreset.PlayerControls, interactionSource = interaction),
            interactionSource = interaction,
            shape = playShape,
            color = liquidGlassContainerColor(primaryColor),
            contentColor = primaryContent,
            modifier = Modifier.weight(1f, fill = false)
                .widthIn(
                    min = 64.dp,
                    max = when (design) {
                        NowPlayingDesign.ORBIT -> 80.dp
                        NowPlayingDesign.FOCUS -> 112.dp
                        NowPlayingDesign.CLASSIC -> 64.dp
                        else -> 160.dp
                    },
                )
                .height(if (design == NowPlayingDesign.FOCUS || isCadenceClassic) 64.dp else 72.dp)
                .playerLikePauseTarget()
                .graphicsLayer {
                    val s = scale.value * playPulse.value
                    scaleX = s
                    scaleY = s
                },
        ) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                if (state.isBuffering) CircularProgressIndicator(Modifier.size(28.dp), color = primaryContent)
                else AnimatedContent(
                    targetState = state.isPlaying,
                    transitionSpec = { (fadeIn() + scaleIn(initialScale = 0.82f)) togetherWith (fadeOut() + scaleOut(targetScale = 0.82f)) },
                    label = "playPauseIcon",
                ) { isPlaying ->
                    Icon(
                        if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        if (isPlaying) "Pause" else "Play",
                        Modifier.size(36.dp),
                    )
                }
            }
        }
        LiquidGlassSurface(
            onClick = hapticClick {
                scope.launch {
                    nextNudge.snapTo(10f)
                    nextNudge.animateTo(0f, ExpressiveMotion.spatialFast())
                }
                player.next()
            },
            shape = shape,
            color = sideColor,
            contentColor = sideContent,
            glassModifier = Modifier.liquidGlassChrome(shape, glass, LiquidGlassPreset.PlayerControls, interactionSource = nextInteraction),
            interactionSource = nextInteraction,
            modifier = Modifier.size(if (isCadenceClassic) 48.dp else 54.dp).playerLikeNextTarget().graphicsLayer { scaleX = nextScale.value; scaleY = nextScale.value },
        ) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.SkipNext, "Next", Modifier.size(28.dp).graphicsLayer { translationX = nextNudge.value })
            }
        }
        CadenceModeButton(
            active = state.repeatMode != androidx.media3.common.Player.REPEAT_MODE_OFF,
            icon = if (state.repeatMode == androidx.media3.common.Player.REPEAT_MODE_ONE) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
            description = when (state.repeatMode) {
                androidx.media3.common.Player.REPEAT_MODE_ONE -> textContext.getString(R.string.player_repeat_one)
                androidx.media3.common.Player.REPEAT_MODE_ALL -> textContext.getString(R.string.player_repeat_all)
                else -> textContext.getString(R.string.player_repeat_off)
            },
            onClick = player::cycleRepeatMode,
            activeColor = if (useTranslucent) foreground else scheme.primary,
            inactiveColor = sideContent.copy(alpha = 0.55f),
        )
    }
}
