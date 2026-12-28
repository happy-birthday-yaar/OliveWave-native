package com.olivewave.app.ui.feed.cards

import android.animation.ValueAnimator
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest

/**
 * Featured carousel card (ComfortFeed/New): artwork on top with a gradient
 * scrim, an optional badge pill ([caption] when the shelf supplies one) and a
 * play FAB, then title/artist below the artwork inside the card surface.
 * [onPlayClick] is null when the card has nothing directly playable (e.g. a
 * podcast show), in which case no FAB is drawn.
 */
@Composable
fun ShelfFeaturedCard(
    title: String,
    artist: String,
    artworkUrl: String?,
    caption: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
    onMenuClick: (() -> Unit)? = null,
    onPlayClick: (() -> Unit)? = null,
    fallbackIcon: ImageVector = Icons.Rounded.MusicNote,
    cardWidth: Dp = 330.dp,
    isVisible: Boolean = true,
) {
    val context = LocalContext.current
    val inspection = LocalInspectionMode.current
    var started by rememberSaveable(title, artworkUrl) { mutableStateOf(false) }
    var imageReady by remember(artworkUrl) { mutableStateOf(false) }
    val scale = remember(title, artworkUrl) { Animatable(if (started || inspection) 1f else 1.12f) }
    LaunchedEffect(isVisible, imageReady, title, artworkUrl) {
        if (started) {
            scale.snapTo(1f)
        } else if (isVisible && imageReady) {
            started = true
            if (inspection || !ValueAnimator.areAnimatorsEnabled()) scale.snapTo(1f)
            else scale.animateTo(1f, tween(6000, easing = LinearOutSlowInEasing))
        }
    }
    val haptics = LocalHapticFeedback.current
    val featuredShape = RoundedCornerShape(CardTokens.featuredCornerRadius)
    // Mock artwork block is w-64 x h-56: height tracks width at 7/8.
    Column(
        modifier = modifier.width(cardWidth)
            .clip(featuredShape)
            .background(MaterialTheme.colorScheme.surfaceContainerLowest)
            .cardPressable(onClick = onClick, onLongClick = onLongClick)
            .semantics { contentDescription = "Play $title, $artist" },
    ) {
        Box(
            Modifier.fillMaxWidth().height(cardWidth * 0.875f)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh),
        ) {
            Icon(fallbackIcon, null, Modifier.size(64.dp).align(Alignment.Center),
                tint = MaterialTheme.colorScheme.onSurfaceVariant)
            AsyncImage(
                model = remember(artworkUrl, context) {
                    ImageRequest.Builder(context).data(artworkUrl).size(544).crossfade(200).build()
                },
                contentDescription = null, contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize().graphicsLayer {
                    scaleX = scale.value
                    scaleY = scale.value
                },
                onSuccess = { imageReady = true },
            )
            Box(Modifier.fillMaxWidth().fillMaxHeight(0.5f).align(Alignment.BottomCenter)
                .background(Brush.verticalGradient(listOf(Color.Transparent, MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.5f)))))
            if (onMenuClick != null) {
                Box(Modifier.fillMaxWidth().fillMaxHeight(0.34f).align(Alignment.TopCenter)
                    .background(Brush.verticalGradient(listOf(MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.62f), Color.Transparent))))
                IconButton(
                    onClick = onMenuClick,
                    modifier = Modifier.align(Alignment.TopEnd).padding(top = 4.dp, end = 4.dp).size(48.dp),
                ) {
                    Icon(Icons.Rounded.MoreVert, "More options for $title", Modifier.size(23.dp), tint = MaterialTheme.colorScheme.onSurface)
                }
            }
            if (!caption.isNullOrBlank()) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.9f),
                    modifier = Modifier.align(Alignment.TopStart).padding(12.dp),
                ) {
                    Text(
                        caption,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1, overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }
            if (onPlayClick != null) {
                Surface(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onPlayClick()
                    },
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp).size(44.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.PlayArrow, "Play $title", Modifier.size(24.dp))
                    }
                }
            }
        }
        Column(
            Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(artist, style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}
