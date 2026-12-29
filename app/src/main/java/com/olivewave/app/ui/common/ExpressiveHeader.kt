package com.olivewave.app.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.olivewave.app.ui.theme.Backdrop
import com.olivewave.app.ui.theme.LocalIsDarkTheme
import com.olivewave.app.ui.theme.LocalLiquidGlass
import com.olivewave.app.ui.theme.isLiquidGlassBackdropSupported
import com.olivewave.app.ui.theme.headerLiquidGlass
import com.olivewave.app.ui.theme.GlassEdge
import com.olivewave.app.ui.theme.hideGlassEdgeRim
import com.olivewave.app.ui.theme.liquidGlassSource
import com.olivewave.app.ui.theme.rememberLayerBackdrop

/**
 * [AnimatedVisibility] for callers inside a `Row`: the `RowScope` overload
 * shadows the top-level one and the compiler then rejects the implicit
 * receiver in nested lambdas. Resolving it here, outside any Row scope, gives
 * every header title the plain overload with the caller's enter/exit spec.
 */
@Composable
fun HeaderAnimatedVisibility(
    visible: Boolean,
    enter: androidx.compose.animation.EnterTransition = androidx.compose.animation.fadeIn(),
    exit: androidx.compose.animation.ExitTransition = androidx.compose.animation.fadeOut(),
    content: @Composable androidx.compose.animation.AnimatedVisibilityScope.() -> Unit,
) {
    androidx.compose.animation.AnimatedVisibility(
        visible = visible,
        enter = enter,
        exit = exit,
        label = "headerTitle",
        content = content,
    )
}

/** Cadence app bars are flat: no bottom-corner rounding, no elevation shadow. */
private val HeaderShape = RectangleShape

/**
 * Theme-tinted wash for the glass to blur when no content sits under the
 * header. Over the flat page colour the glass had nothing to refract and
 * read as a black bar.
 */
@Composable
internal fun headerGlassWash(): Brush {
    val scheme = MaterialTheme.colorScheme
    return Brush.horizontalGradient(
        listOf(
            scheme.primary.copy(alpha = 0.20f),
            scheme.tertiary.copy(alpha = 0.08f),
            scheme.secondary.copy(alpha = 0.16f),
        ),
    )
}

/**
 * The unified top container for all major screens.
 * Uses exact pure Kyant liquid glass chrome matching the navigation bar and player bar.
 * Window-inset aware: content pads for the status bar while the glass extends behind it.
 */
@Composable
fun ExpressiveHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    /** Optional uppercase brand/section line above the large title (Cadence Home). */
    eyebrow: String? = null,
    onBack: (() -> Unit)? = null,
    containerColor: Color = Color.Unspecified,
    backdrop: Backdrop? = null,
    /** Extra row drawn inside the same glass pane, under the title row
     *  (e.g. Home's chip strip), full width with no side padding. */
    bottomContent: (@Composable ColumnScope.() -> Unit)? = null,
    titleContent: (@Composable () -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val liquidGlass = LocalLiquidGlass.current
    val isGlass = liquidGlass && isLiquidGlassBackdropSupported()
    val isDark = LocalIsDarkTheme.current
    val backgroundColor = MaterialTheme.colorScheme.background
    val isCustomColor = containerColor != Color.Unspecified
    val isTransparent = isCustomColor && containerColor == Color.Transparent

    // Local sibling backdrop so ExpressiveHeader is completely decoupled from
    // parent captures and never triggers HWUI render recursion.
    val headerBackdrop = rememberLayerBackdrop {
        drawRect(backgroundColor)
        drawContent()
    }

    val effectiveBackdrop = backdrop ?: headerBackdrop
    val useGlass = isGlass && !isCustomColor && effectiveBackdrop != null

    val resolvedContainerColor = when {
        isCustomColor -> containerColor
        useGlass -> Color.Transparent
        else -> MaterialTheme.colorScheme.background
    }

    Box(modifier.fillMaxWidth().zIndex(1f)) {
        if (useGlass && backdrop == null && headerBackdrop != null) {
            Box(
                Modifier
                    .matchParentSize()
                    .clip(HeaderShape)
                    .liquidGlassSource(headerBackdrop),
            ) {
                Box(Modifier.fillMaxSize().background(headerGlassWash()))
            }
        }

        Surface(
            shape = if (isTransparent) RectangleShape else HeaderShape,
            color = resolvedContainerColor,
            tonalElevation = 0.dp,
            shadowElevation = 0.dp,
            modifier = Modifier
                .fillMaxWidth()
                // Let the glass side rails paint into the screen, beyond the header bounds.
                .graphicsLayer { clip = false }
                .then(
                    if (useGlass && effectiveBackdrop != null) {
                        Modifier.headerLiquidGlass(
                            backdrop = effectiveBackdrop,
                            shape = HeaderShape,
                        )
                    } else {
                        Modifier
                    }
                )
                .then(
                    if (useGlass && !isTransparent) {
                        Modifier.hideGlassEdgeRim(GlassEdge.Top, backgroundColor)
                    } else {
                        Modifier
                    }
                ),
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(
                        WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
                    )
                    .padding(bottom = if (bottomContent != null) 4.dp else 10.dp),
            ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(top = 2.dp, bottom = if (bottomContent != null) 4.dp else 0.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (onBack != null) {
                        FilledTonalIconButton(
                            onClick = onBack,
                            shapes = IconButtonDefaults.shapes(),
                            colors = IconButtonDefaults.filledTonalIconButtonColors(
                                containerColor = if (useGlass) Color.White.copy(alpha = if (isDark) 0.12f else 0.20f)
                                else MaterialTheme.colorScheme.surfaceContainerHighest,
                                contentColor = if (useGlass) (if (isDark) Color.White else Color.Black)
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                            ),
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                        }
                        Spacer(Modifier.width(12.dp))
                    }

                    Column(Modifier.weight(1f)) {
                        if (!eyebrow.isNullOrBlank()) {
                            Text(
                                eyebrow.uppercase(),
                                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.4.sp),
                                fontWeight = FontWeight.SemiBold,
                                color = if (useGlass) (if (isDark) Color.White.copy(alpha = 0.72f) else Color.Black.copy(alpha = 0.62f))
                                else MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(Modifier.height(1.dp))
                        }
                        if (titleContent != null) {
                            titleContent()
                        } else {
                            Text(
                                title,
                                style = MaterialTheme.typography.headlineLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (useGlass) (if (isDark) Color.White else Color.Black)
                                else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        subtitle?.let {
                            Text(
                                it,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (useGlass) (if (isDark) Color.White.copy(alpha = 0.7f) else Color.Black.copy(alpha = 0.7f))
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                        actions()
                    }
                }
            }
            bottomContent?.invoke(this)
            }
        }
    }
}

/**
 * A trailing action icon for [ExpressiveHeader] styled with glass-compatible translucent tonal styling
 * or solid tonal container styling when Liquid Glass is off.
 */
@Composable
fun HeaderActionIcon(
    icon: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
) {
    val isGlass = LocalLiquidGlass.current && isLiquidGlassBackdropSupported()
    val isDark = LocalIsDarkTheme.current
    FilledTonalIconButton(
        onClick = onClick,
        shapes = IconButtonDefaults.shapes(),
        colors = IconButtonDefaults.filledTonalIconButtonColors(
            containerColor = if (isGlass) Color.White.copy(alpha = if (isDark) 0.12f else 0.20f)
            else MaterialTheme.colorScheme.surface,
            contentColor = if (isGlass) (if (isDark) Color.White else Color.Black)
            else MaterialTheme.colorScheme.primary,
        ),
    ) {
        Icon(icon, contentDescription = contentDescription)
    }
}
