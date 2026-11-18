package com.github.itsomkar30.liquidglass.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.github.itsomkar30.liquidglass.core.LiquidGlassState
import com.github.itsomkar30.liquidglass.core.LiquidGlassStyle
import com.github.itsomkar30.liquidglass.core.currentLiquidGlassStyle
import com.github.itsomkar30.liquidglass.core.requireLiquidGlassState
import kotlin.math.abs

/**
 * Default values for [GlassCarousel] and [GlassCarouselItem].
 */
@Immutable
public object GlassCarouselDefaults {

    /** Default horizontal spacing between carousel items. */
    public val ItemSpacing: Dp = 16.dp

    /** Default content padding around the scrollable row. */
    public val ContentPadding: PaddingValues = PaddingValues(horizontal = 24.dp)

    /** Minimum scale applied to items at the edge of the viewport. */
    public const val MinScale: Float = 0.92f

    /** Minimum alpha applied to items at the edge of the viewport. */
    public const val MinAlpha: Float = 0.7f

    /** Default corner radius for each carousel card. */
    public val CornerRadius: Dp = 24.dp
}

/**
 * A horizontal scrolling glass carousel with scale and alpha effects.
 *
 * Items near the centre of the viewport are displayed at full size and
 * opacity, while items farther from the centre smoothly shrink and fade.
 * Place [GlassCarouselItem] instances inside the [content] lambda to get
 * per-item glass surfaces with automatic viewport-based animation.
 *
 * Must be placed inside a
 * [LiquidGlassHost][com.github.itsomkar30.liquidglass.core.LiquidGlassHost].
 *
 * ```
 * GlassCarousel {
 *     images.forEach { url ->
 *         GlassCarouselItem(
 *             modifier = Modifier.width(260.dp).height(180.dp),
 *         ) {
 *             AsyncImage(model = url, contentDescription = null)
 *         }
 *     }
 * }
 * ```
 *
 * @param modifier Modifier applied to the outer container.
 * @param itemSpacing Horizontal space between adjacent items.
 * @param contentPadding Padding around the scrollable row; use horizontal
 *   padding to let items peek in from the edges.
 * @param style Visual style of the glass.
 * @param state Liquid-glass state from the nearest host.
 * @param content Composable slot for [GlassCarouselItem] children.
 */
@Composable
public fun GlassCarousel(
    modifier: Modifier = Modifier,
    itemSpacing: Dp = GlassCarouselDefaults.ItemSpacing,
    contentPadding: PaddingValues = GlassCarouselDefaults.ContentPadding,
    style: LiquidGlassStyle = currentLiquidGlassStyle(),
    state: LiquidGlassState = requireLiquidGlassState(),
    content: @Composable () -> Unit,
) {
    // style and state are consumed by GlassCarouselItem children via
    // CompositionLocals, not by the container directly.
    @Suppress("UNUSED_PARAMETER")
    style.hashCode(); state.hashCode()

    var viewportWidth by remember { mutableFloatStateOf(0f) }
    var viewportX by remember { mutableFloatStateOf(0f) }
    val scrollState = rememberScrollState()

    Box(
        modifier = modifier.onGloballyPositioned { coords ->
            viewportWidth = coords.size.width.toFloat()
            viewportX = coords.positionInWindow().x
        },
    ) {
        Row(
            modifier = Modifier
                .horizontalScroll(scrollState)
                .padding(contentPadding),
            horizontalArrangement = Arrangement.spacedBy(itemSpacing),
        ) {
            content()
        }
    }
}

/**
 * A single glass card for use inside [GlassCarousel].
 *
 * Each item tracks its position within the viewport and applies a smooth
 * scale and alpha effect: items near the centre are drawn at full size
 * (1.0) and opacity (1.0), while items near the edges scale down to
 * [GlassCarouselDefaults.MinScale] and fade to [GlassCarouselDefaults.MinAlpha].
 *
 * Can also be placed independently inside any horizontal scroll container
 * for manual carousel layouts.
 *
 * @param modifier Modifier applied to the glass surface. Provide explicit
 *   width and height to control the card dimensions.
 * @param cornerRadius Corner radius of the glass card.
 * @param style Visual style of the glass.
 * @param state Liquid-glass state from the nearest host.
 * @param content Content drawn inside the glass card.
 */
@Composable
public fun GlassCarouselItem(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = GlassCarouselDefaults.CornerRadius,
    style: LiquidGlassStyle = currentLiquidGlassStyle(),
    state: LiquidGlassState = requireLiquidGlassState(),
    content: @Composable BoxScope.() -> Unit,
) {
    var centerX by remember { mutableFloatStateOf(0f) }
    var parentWidth by remember { mutableFloatStateOf(1f) }
    var parentStartX by remember { mutableFloatStateOf(0f) }

    GlassSurface(
        modifier = modifier
            .onGloballyPositioned { coords ->
                val windowPos = coords.positionInWindow()
                val itemWidth = coords.size.width.toFloat()
                centerX = windowPos.x + itemWidth / 2f

                // Walk up to the grandparent (the Box wrapping the Row) to
                // find the viewport bounds.
                coords.parentLayoutCoordinates
                    ?.parentLayoutCoordinates
                    ?.let { viewport ->
                        parentWidth = viewport.size.width.toFloat().coerceAtLeast(1f)
                        parentStartX = viewport.positionInWindow().x
                    }
            }
            .graphicsLayer {
                val viewportCenter = parentStartX + parentWidth / 2f
                val halfViewport = (parentWidth / 2f).coerceAtLeast(1f)
                val dist = (abs(centerX - viewportCenter) / halfViewport).coerceIn(0f, 1f)
                val s = 1f - (1f - GlassCarouselDefaults.MinScale) * dist
                val a = 1f - (1f - GlassCarouselDefaults.MinAlpha) * dist
                scaleX = s
                scaleY = s
                alpha = a
            },
        cornerRadius = cornerRadius,
        style = style,
        state = state,
        content = content,
    )
}
