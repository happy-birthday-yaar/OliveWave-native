package com.olivewave.app.ui.theme

import androidx.compose.animation.core.SpringSpec
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp
import com.olivewave.app.ui.common.ExpressiveMotion

/** Central 4dp-step spacing scale for the rebranded screens. */
object OliveSpacing {
    val Xs = 4.dp
    val Sm = 8.dp
    val Md = 12.dp
    val Lg = 16.dp
    val Xl = 20.dp
    val Xxl = 24.dp
}

/** Corner shapes shared across home, settings and shell. */
object OliveRadii {
    val Small = RoundedCornerShape(10.dp)
    val Card = RoundedCornerShape(16.dp)
    val Group = RoundedCornerShape(24.dp)
    val Pill = RoundedCornerShape(100.dp)
}

/** Repeated opacity levels; keep material alpha values in one place. */
object OliveOpacities {
    const val Highlight = 0.25f
    const val Disabled = 0.5f
    const val Secondary = 0.75f
    const val Muted = 0.6f
    const val Decorative = 0.12f
    const val Subtle = 0.38f
}

/** Spring aliases; values live in [ExpressiveMotion] so motion stays consistent app-wide. */
object OliveMotion {
    fun <T> spatialFast(): SpringSpec<T> = ExpressiveMotion.spatialFast<T>()
    fun <T> spatialDefault(): SpringSpec<T> = ExpressiveMotion.spatialDefault<T>()
    fun <T> spatialSlow(): SpringSpec<T> = ExpressiveMotion.spatialSlow<T>()
    fun <T> effectsFast(): SpringSpec<T> = ExpressiveMotion.effectsFast<T>()
    fun <T> effectsDefault(): SpringSpec<T> = ExpressiveMotion.effectsDefault<T>()
    fun <T> effectsSlow(): SpringSpec<T> = ExpressiveMotion.effectsSlow<T>()
}
