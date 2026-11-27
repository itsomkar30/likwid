package com.github.itsomkar30.liquidglass.components

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.isUnspecified
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.itsomkar30.liquidglass.core.LiquidGlassState
import com.github.itsomkar30.liquidglass.core.LiquidGlassStyle
import com.github.itsomkar30.liquidglass.core.currentLiquidGlassStyle
import com.github.itsomkar30.liquidglass.core.requireLiquidGlassState
import com.github.itsomkar30.liquidglass.theme.GlassTheme

/**
 * Default values for [GlassCollapsibleTopBar].
 */
@Immutable
public object GlassCollapsibleTopBarDefaults {

    /** Default height of the bar in its fully expanded state. */
    public val ExpandedHeight: Dp = 180.dp

    /** Default height of the bar in its fully collapsed state. */
    public val CollapsedHeight: Dp = 56.dp
}

/**
 * A glass top bar that smoothly collapses as the user scrolls.
 *
 * In its expanded state the bar is tall with a large, bold title pinned to
 * the bottom-start. As the associated [scrollState] increases, the bar
 * shrinks to [collapsedHeight] and the title transitions to the compact,
 * centred style used by [GlassTopBar].
 *
 * Wire the same [ScrollState] to both this bar and your scrollable content:
 *
 * ```
 * val scrollState = rememberScrollState()
 *
 * Column {
 *     GlassCollapsibleTopBar(
 *         title = "Gallery",
 *         scrollState = scrollState,
 *     )
 *     Column(Modifier.verticalScroll(scrollState)) {
 *         // scrollable content
 *     }
 * }
 * ```
 *
 * Must be placed inside a
 * [LiquidGlassHost][com.github.itsomkar30.liquidglass.core.LiquidGlassHost].
 *
 * @param title Text displayed in the bar.
 * @param scrollState The scroll state of the content below; drives collapse.
 * @param modifier Modifier applied to the outer glass surface.
 * @param navigationIcon Optional leading icon (e.g. back arrow); fades in as
 *   the bar collapses.
 * @param actions Trailing icons, always visible.
 * @param expandedHeight Height of the bar when fully expanded.
 * @param collapsedHeight Height of the bar when fully collapsed.
 * @param contentColor Colour for the title and icons. When [Color.Unspecified],
 *   defaults to [GlassTheme.colorScheme.onSurface].
 * @param style Visual style of the glass.
 * @param state Liquid-glass state from the nearest host.
 */
@Composable
public fun GlassCollapsibleTopBar(
    title: String,
    scrollState: ScrollState,
    modifier: Modifier = Modifier,
    navigationIcon: (@Composable () -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    expandedHeight: Dp = GlassCollapsibleTopBarDefaults.ExpandedHeight,
    collapsedHeight: Dp = GlassCollapsibleTopBarDefaults.CollapsedHeight,
    contentColor: Color = Color.Unspecified,
    style: LiquidGlassStyle = currentLiquidGlassStyle(),
    state: LiquidGlassState = requireLiquidGlassState(),
) {
    val resolvedColor = if (contentColor.isUnspecified) {
        GlassTheme.colorScheme.onSurface
    } else {
        contentColor
    }

    val density = LocalDensity.current
    val collapseRangePx = with(density) { (expandedHeight - collapsedHeight).toPx() }
    val collapseFraction = if (collapseRangePx > 0f) {
        (scrollState.value / collapseRangePx).coerceIn(0f, 1f)
    } else {
        0f
    }

    // Interpolated values -------------------------------------------------
    val currentHeight = expandedHeight + (collapsedHeight - expandedHeight) * collapseFraction
    val expandedFontSizeSp = 28f
    val collapsedFontSizeSp = 17f
    val currentFontSizeSp =
        expandedFontSizeSp + (collapsedFontSizeSp - expandedFontSizeSp) * collapseFraction
    val currentFontWeight = if (collapseFraction < 0.5f) FontWeight.Bold else FontWeight.SemiBold
    val navIconAlpha = collapseFraction

    GlassSurface(
        modifier = modifier
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .fillMaxWidth()
            .height(currentHeight),
        cornerRadius = Dp.Infinity,
        style = style,
        state = state,
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Actions row — always visible, top-end aligned.
            Row(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 8.dp)
                    .widthIn(min = 40.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
                content = actions,
            )

            // Navigation icon — fades in as the bar collapses.
            if (navigationIcon != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = 8.dp)
                        .size(40.dp)
                        .alpha(navIconAlpha),
                    contentAlignment = Alignment.Center,
                ) {
                    navigationIcon()
                }
            }

            // Title — transitions from large bottom-start to small centre.
            val titleAlignment = lerpAlignment(
                startX = 0f,  // start-biased
                endX = 0.5f,  // centred
                startY = 1f,  // bottom-biased
                endY = 0.5f,  // centred
                fraction = collapseFraction,
            )
            BasicText(
                text = title,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = TextStyle(
                    color = resolvedColor,
                    fontSize = currentFontSizeSp.sp,
                    fontWeight = currentFontWeight,
                ),
                modifier = Modifier
                    .align(titleAlignment)
                    .padding(
                        start = 24.dp * (1f - collapseFraction),
                        bottom = 16.dp * (1f - collapseFraction),
                    ),
            )
        }
    }
}

/**
 * Linearly interpolate an [Alignment] between two positions expressed as
 * normalised coordinates (0 = Start/Top, 0.5 = Center, 1 = End/Bottom).
 */
private fun lerpAlignment(
    startX: Float,
    endX: Float,
    startY: Float,
    endY: Float,
    fraction: Float,
): Alignment {
    val x = startX + (endX - startX) * fraction
    val y = startY + (endY - startY) * fraction
    // BiasAlignment: -1 = Start/Top, 0 = Center, 1 = End/Bottom.
    val biasX = x * 2f - 1f
    val biasY = y * 2f - 1f
    return Alignment { size, space, _ ->
        val centerX = (space.width - size.width) / 2
        val centerY = (space.height - size.height) / 2
        val offsetX = (centerX * (1f + biasX)).toInt()
        val offsetY = (centerY * (1f + biasY)).toInt()
        androidx.compose.ui.unit.IntOffset(offsetX, offsetY)
    }
}
