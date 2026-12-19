package com.olivewave.app.ui.common

import android.provider.Settings
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

/** Lowest pulse value; also the static tone when motion is reduced or ambient animations pause. */
private const val SKELETON_TONE_MIN = 0.45f

/**
 * Shared shimmer pulse for loading skeletons. Holds the static low tone while
 * [LocalAmbientAnimationsActive] is false or the system animator scale is 0.
 */
@Composable
fun rememberSkeletonPulse(): State<Float> {
    val context = LocalContext.current
    val reduceMotion = remember(context) {
        runCatching {
            Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
        }.getOrDefault(false)
    }
    if (!LocalAmbientAnimationsActive.current || reduceMotion) {
        return remember { mutableFloatStateOf(SKELETON_TONE_MIN) }
    }
    // State, not value: read in drawBehind so the pulse repaints without recomposing rows.
    return rememberAmbientFloat(
        initialValue = SKELETON_TONE_MIN,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(animation = tween(900), repeatMode = RepeatMode.Reverse),
        label = "skeletonPulse",
    )
}

/** Placeholder block that breathes with [rememberSkeletonPulse] inside drawBehind. */
@Composable
fun Modifier.skeletonTone(
    pulse: State<Float>,
    shape: Shape,
    tone: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
): Modifier = this
    .clip(shape)
    .drawBehind { drawRect(tone.copy(alpha = 0.7f * pulse.value + 0.3f)) }

@Composable
private fun SkeletonTrackRows(
    pulse: State<Float>,
    tone: Color,
    count: Int,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        repeat(count) { index ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(Modifier.size(48.dp).skeletonTone(pulse, RoundedCornerShape(12.dp), tone))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(
                        Modifier.fillMaxWidth(if (index % 2 == 0) 0.72f else 0.58f)
                            .height(13.dp)
                            .skeletonTone(pulse, RoundedCornerShape(5.dp), tone),
                    )
                    Box(
                        Modifier.fillMaxWidth(0.42f)
                            .height(11.dp)
                            .skeletonTone(pulse, RoundedCornerShape(5.dp), tone),
                    )
                }
            }
        }
    }
}

/** Artwork + two-line track rows, for list bodies that are still loading. */
@Composable
fun TrackRowsSkeleton(count: Int = 5, modifier: Modifier = Modifier) {
    SkeletonTrackRows(
        pulse = rememberSkeletonPulse(),
        tone = MaterialTheme.colorScheme.surfaceContainerHigh,
        count = count,
        modifier = modifier,
    )
}

/** Cover, title, actions and track rows shaped like a playlist detail page. */
@Composable
fun DetailSkeleton(modifier: Modifier = Modifier) {
    val pulse = rememberSkeletonPulse()
    val coverTone = MaterialTheme.colorScheme.surfaceContainerHighest
    val tone = MaterialTheme.colorScheme.surfaceContainerHigh
    Column(modifier.fillMaxSize()) {
        Box(
            Modifier.fillMaxWidth()
                .height(280.dp)
                .skeletonTone(pulse, RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp), coverTone),
        )
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(Modifier.fillMaxWidth(0.62f).height(26.dp).skeletonTone(pulse, RoundedCornerShape(8.dp), tone))
            Box(Modifier.fillMaxWidth(0.4f).height(14.dp).skeletonTone(pulse, RoundedCornerShape(6.dp), tone))
            Row(Modifier.padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(Modifier.size(50.dp).skeletonTone(pulse, CircleShape, tone))
                Box(Modifier.width(150.dp).height(50.dp).skeletonTone(pulse, CircleShape, tone))
            }
        }
        SkeletonTrackRows(
            pulse = pulse,
            tone = tone,
            count = 6,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
        )
    }
}
