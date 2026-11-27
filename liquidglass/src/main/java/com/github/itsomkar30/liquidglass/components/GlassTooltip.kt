package com.github.itsomkar30.liquidglass.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.github.itsomkar30.liquidglass.core.LiquidGlassState
import com.github.itsomkar30.liquidglass.core.LiquidGlassStyle
import com.github.itsomkar30.liquidglass.core.currentLiquidGlassStyle
import com.github.itsomkar30.liquidglass.core.requireLiquidGlassState
import kotlinx.coroutines.delay

/**
 * Default values for [GlassTooltip].
 */
@Immutable
public object GlassTooltipDefaults {

    /** Default corner radius for the tooltip surface. */
    public val CornerRadius: Dp = 8.dp

    /** Duration in milliseconds before the tooltip auto-dismisses. */
    public const val ShowDuration: Long = 2000L
}

/**
 * An informational popup that appears when the user long-presses the [content] anchor.
 *
 * The tooltip is rendered as a small [GlassSurface] positioned above the
 * anchor. It fades in with an animated alpha and auto-dismisses after
 * [GlassTooltipDefaults.ShowDuration] milliseconds.
 *
 * Must be placed inside a
 * [LiquidGlassHost][com.github.itsomkar30.liquidglass.core.LiquidGlassHost].
 *
 * ```
 * GlassTooltip(
 *     tooltip = { BasicText("Bookmark this page") },
 * ) {
 *     GlassIconButton(onClick = { }) { /* bookmark icon */ }
 * }
 * ```
 *
 * @param tooltip Composable content displayed inside the tooltip bubble.
 * @param modifier Modifier applied to the outer container.
 * @param cornerRadius Corner radius of the tooltip glass surface.
 * @param style Visual style of the glass.
 * @param state Liquid-glass state from the nearest host.
 * @param content The anchor composable. Long-press to show the tooltip.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
public fun GlassTooltip(
    tooltip: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = GlassTooltipDefaults.CornerRadius,
    style: LiquidGlassStyle = currentLiquidGlassStyle(),
    state: LiquidGlassState = requireLiquidGlassState(),
    content: @Composable () -> Unit,
) {
    var showTooltip by remember { mutableStateOf(false) }

    // Auto-dismiss the tooltip after the configured duration.
    LaunchedEffect(showTooltip) {
        if (showTooltip) {
            delay(GlassTooltipDefaults.ShowDuration)
            showTooltip = false
        }
    }

    // Animated fade for smooth appearance and disappearance.
    val tooltipAlpha by animateFloatAsState(
        targetValue = if (showTooltip) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.9f, stiffness = 400f),
        label = "tooltipAlpha",
    )

    Box(
        modifier = modifier,
        contentAlignment = Alignment.BottomCenter,
    ) {
        // Tooltip bubble, positioned above the anchor.
        if (tooltipAlpha > 0f) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(bottom = 4.dp)
                    .alpha(tooltipAlpha),
            ) {
                GlassSurface(
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                    cornerRadius = cornerRadius,
                    shadow = true,
                    style = style,
                    state = state,
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    ) {
                        tooltip()
                    }
                }
            }
        }

        // Anchor: always visible. Long-press triggers the tooltip.
        Box(
            modifier = Modifier.combinedClickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onLongClick = { showTooltip = true },
                onClick = {},
            ),
        ) {
            content()
        }
    }
}
