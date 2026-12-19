package com.olivewave.app.ui.shell

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Shared, stationary geometry for the visible rail and the lens's captured glyph plane. */
@Composable
internal fun NavigationGlyphs(
    items: List<LiquidNavigationItem>,
    selectedIndex: Int,
    captionIndex: Int,
    compact: Boolean,
    neutral: Color,
    active: Color,
    captured: Boolean,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
        items.forEachIndexed { index, item ->
            val selected = selectedIndex == index
            val tint = if (selected) active else neutral
            // State read inside graphicsLayer below, so the glyph grows on the
            // render thread instead of recomposing the rail each frame.
            val iconScale = androidx.compose.animation.core.animateFloatAsState(
                targetValue = if (selected) 1.08f else 1f,
                animationSpec = com.olivewave.app.ui.common.ExpressiveMotion.spatialFast(),
                label = "navGlyphScale",
            )
            val inputModifier = if (captured) {
                // The optical copy must neither receive touches nor duplicate tab semantics.
                Modifier.clearAndSetSemantics { }
            } else {
                Modifier
                    .testTag("liquid_navigation_tab_$index")
                    .then(if (compact) Modifier.semantics { contentDescription = item.label } else Modifier)
                    .selectable(
                        selected = selectedIndex == index,
                        onClick = { onSelect(index) },
                        role = Role.Tab,
                        interactionSource = remember(index) { MutableInteractionSource() },
                        indication = null,
                    )
            }
            // Clear Text itself as well: unmerged semantic queries must not find the hidden copy.
            val textSemantics = if (captured) Modifier.clearAndSetSemantics { } else Modifier
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .then(inputModifier)
                    .padding(horizontal = 4.dp),
                contentAlignment = Alignment.Center,
            ) {
                if (compact) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            item.icon,
                            contentDescription = null,
                            tint = tint,
                            modifier = Modifier.size(24.dp).graphicsLayer {
                                scaleX = iconScale.value
                                scaleY = iconScale.value
                            },
                        )
                        if (captionIndex == index) {
                            Text(
                                text = item.label,
                                modifier = Modifier.weight(1f, fill = false).padding(start = 6.dp).then(textSemantics),
                                color = tint,
                                style = MaterialTheme.typography.labelMedium,
                                // Same weight the rail width was measured with, so the
                                // selected caption never ellipsizes on release.
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 0.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                } else {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            item.icon,
                            contentDescription = null,
                            tint = tint,
                            modifier = Modifier.size(23.dp).graphicsLayer {
                                scaleX = iconScale.value
                                scaleY = iconScale.value
                            },
                        )
                        Spacer(Modifier.height(3.dp))
                        // Caption belongs to the circle: it fades in under the
                        // selected (or held) tab only, so the others read as
                        // plain glyph buttons. The slot is always measured so
                        // glyphs never jump when selection changes; the text
                        // stays in semantics for accessibility.
                        val captionAlpha = androidx.compose.animation.core.animateFloatAsState(
                            targetValue = if (captionIndex == index) 1f else 0f,
                            animationSpec = com.olivewave.app.ui.common.ExpressiveMotion.effectsDefault(),
                            label = "navCaptionAlpha",
                        )
                        Text(
                            text = item.label,
                            modifier = textSemantics.graphicsLayer { alpha = captionAlpha.value },
                            color = tint,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                            letterSpacing = 0.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}
