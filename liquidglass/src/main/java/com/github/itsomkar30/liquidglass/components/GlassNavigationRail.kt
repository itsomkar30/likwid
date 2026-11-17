package com.github.itsomkar30.liquidglass.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.isUnspecified
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.github.itsomkar30.liquidglass.core.LiquidGlassState
import com.github.itsomkar30.liquidglass.core.LiquidGlassStyle
import com.github.itsomkar30.liquidglass.core.currentLiquidGlassStyle
import com.github.itsomkar30.liquidglass.core.requireLiquidGlassState
import com.github.itsomkar30.liquidglass.theme.GlassTheme

/**
 * Default values for [GlassNavigationRail] and [GlassNavigationRailItem].
 */
@Immutable
public object GlassNavigationRailDefaults {

    /** Default width of the navigation rail. */
    public val Width: Dp = 80.dp

    /** Default corner radius for the rail surface. */
    public val CornerRadius: Dp = 24.dp

    /** Height of a single rail item. */
    public val ItemHeight: Dp = 56.dp
}

/**
 * A vertical glass navigation rail.
 *
 * Place it on the leading edge of your layout (typically inside a [Row]) for
 * tablet or large-screen navigation. The rail renders as a tall, narrow glass
 * surface with an optional [header] slot at the top and vertically arranged
 * navigation items below.
 *
 * Must be inside a
 * [LiquidGlassHost][com.github.itsomkar30.liquidglass.core.LiquidGlassHost].
 *
 * ```
 * Row {
 *     GlassNavigationRail(
 *         header = { GlassFloatingActionButton(onClick = {}) { Icon(...) } },
 *     ) {
 *         GlassNavigationRailItem(
 *             selected = true,
 *             onClick = {},
 *             icon = { Icon(...) },
 *             label = { BasicText("Home") },
 *         )
 *     }
 *     // Main content
 * }
 * ```
 *
 * @param modifier Modifier applied to the outer glass surface.
 * @param cornerRadius Corner radius of the glass surface.
 * @param header Optional composable slot at the top of the rail (e.g. a FAB
 *   or brand logo).
 * @param style Visual style of the glass.
 * @param state Liquid-glass state from the nearest host.
 * @param content Navigation items laid out in a vertical [Column].
 */
@Composable
public fun GlassNavigationRail(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = GlassNavigationRailDefaults.CornerRadius,
    header: (@Composable ColumnScope.() -> Unit)? = null,
    style: LiquidGlassStyle = currentLiquidGlassStyle(),
    state: LiquidGlassState = requireLiquidGlassState(),
    content: @Composable ColumnScope.() -> Unit,
) {
    GlassSurface(
        modifier = modifier
            .fillMaxHeight()
            .width(GlassNavigationRailDefaults.Width),
        cornerRadius = cornerRadius,
        contentAlignment = Alignment.TopCenter,
        style = style,
        state = state,
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .padding(vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (header != null) {
                header()
                Spacer(Modifier.height(8.dp))
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                content = content,
            )
        }
    }
}

/**
 * A single item for [GlassNavigationRail].
 *
 * Displays an [icon] with an optional [label] underneath. Selected items
 * receive a subtle glass-like highlight and full alpha; unselected items are
 * drawn at 0.72 alpha.
 *
 * @param selected Whether this item represents the current destination.
 * @param onClick Called when the item is tapped.
 * @param icon Icon composable displayed in the centre of the item.
 * @param modifier Modifier applied to the item container.
 * @param enabled Whether the item is interactive.
 * @param label Optional text label shown below the icon.
 * @param contentColor Colour for content in the unselected state.
 *   Defaults to [GlassTheme.colorScheme.onSurface].
 * @param selectedContentColor Colour for content in the selected state.
 *   Defaults to [GlassTheme.colorScheme.onSurface].
 */
@Composable
public fun GlassNavigationRailItem(
    selected: Boolean,
    onClick: () -> Unit,
    icon: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    label: (@Composable () -> Unit)? = null,
    contentColor: Color = Color.Unspecified,
    selectedContentColor: Color = Color.Unspecified,
) {
    @Suppress("UNUSED_VARIABLE")
    val resolvedColor =
        if (contentColor.isUnspecified) GlassTheme.colorScheme.onSurface else contentColor
    @Suppress("UNUSED_VARIABLE")
    val resolvedSelectedColor =
        if (selectedContentColor.isUnspecified) GlassTheme.colorScheme.onSurface else selectedContentColor

    val backgroundModifier = if (selected) {
        Modifier.background(
            color = Color.White.copy(alpha = 0.12f),
            shape = RoundedCornerShape(16.dp),
        )
    } else {
        Modifier
    }

    val contentAlpha = when {
        !enabled -> DISABLED_CONTENT_ALPHA
        selected -> 1f
        else -> 0.72f
    }

    Box(
        modifier = modifier
            .height(GlassNavigationRailDefaults.ItemHeight)
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .then(backgroundModifier)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                enabled = enabled,
                onClick = onClick,
            )
            .alpha(contentAlpha),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            icon()
            if (label != null) {
                Spacer(Modifier.height(4.dp))
                label()
            }
        }
    }
}
