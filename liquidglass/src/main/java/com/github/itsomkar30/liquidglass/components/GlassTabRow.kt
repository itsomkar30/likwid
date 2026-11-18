package com.github.itsomkar30.liquidglass.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.isUnspecified
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.github.itsomkar30.liquidglass.core.LiquidGlassState
import com.github.itsomkar30.liquidglass.core.LiquidGlassStyle
import com.github.itsomkar30.liquidglass.core.currentLiquidGlassStyle
import com.github.itsomkar30.liquidglass.core.requireLiquidGlassState
import com.github.itsomkar30.liquidglass.theme.GlassTheme

/**
 * Default values for [GlassTabRow] and [GlassTab].
 */
@Immutable
public object GlassTabDefaults {

    /** Default height of the tab row. */
    public val Height: Dp = 48.dp

    /** Height of the animated selection indicator. */
    public val IndicatorHeight: Dp = 3.dp
}

/**
 * A horizontal tab row with a glass-surface background.
 *
 * Tabs are distributed with equal width across the available space. An
 * animated indicator line slides along the bottom edge to highlight the
 * currently selected tab.
 *
 * Must be inside a
 * [LiquidGlassHost][com.github.itsomkar30.liquidglass.core.LiquidGlassHost].
 *
 * ```
 * var selectedTab by remember { mutableIntStateOf(0) }
 * val titles = listOf("Home", "Search", "Profile")
 *
 * GlassTabRow(selectedTabIndex = selectedTab) {
 *     titles.forEachIndexed { index, title ->
 *         GlassTab(
 *             selected = index == selectedTab,
 *             onClick = { selectedTab = index },
 *             text = { BasicText(title) },
 *         )
 *     }
 * }
 * ```
 *
 * @param selectedTabIndex Zero-based index of the currently selected tab.
 * @param modifier Modifier applied to the outer glass surface.
 * @param cornerRadius Corner radius of the glass surface. Defaults to
 *   [Dp.Infinity] for a pill shape.
 * @param contentColor Colour used for the selection indicator. Defaults to
 *   [GlassTheme.colorScheme.primary].
 * @param style Visual style of the glass.
 * @param state Liquid-glass state from the nearest host.
 * @param tabs Tab composables, typically a series of [GlassTab] calls.
 */
@Composable
public fun GlassTabRow(
    selectedTabIndex: Int,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = Dp.Infinity,
    contentColor: Color = Color.Unspecified,
    style: LiquidGlassStyle = currentLiquidGlassStyle(),
    state: LiquidGlassState = requireLiquidGlassState(),
    tabs: @Composable () -> Unit,
) {
    val indicatorColor =
        if (contentColor.isUnspecified) GlassTheme.colorScheme.primary else contentColor

    val indicatorHeightPx = with(LocalDensity.current) {
        GlassTabDefaults.IndicatorHeight.toPx()
    }
    val indicatorCornerPx = indicatorHeightPx / 2f

    // Animate the indicator position as a float for smooth sliding.
    val animatedIndex by animateFloatAsState(
        targetValue = selectedTabIndex.toFloat(),
        animationSpec = spring(dampingRatio = 0.8f, stiffness = 350f),
        label = "tabIndicator",
    )

    // Track tab count from the custom Layout so the indicator knows how wide
    // each tab slot is. Updated during the measure pass via side-effect-free
    // state write (safe because Layout measure runs on the main thread and
    // the value only changes when the number of children changes).
    var tabCount by remember { mutableIntStateOf(1) }

    GlassSurface(
        modifier = modifier
            .fillMaxWidth()
            .height(GlassTabDefaults.Height),
        cornerRadius = cornerRadius,
        style = style,
        state = state,
    ) {
        // Custom Layout distributes tabs evenly across the full width.
        Layout(
            content = tabs,
            modifier = Modifier
                .drawBehind {
                    // Draw the selection indicator at the bottom of the row.
                    val count = tabCount.coerceAtLeast(1)
                    val tabWidthPx = size.width / count
                    val indicatorPadding = tabWidthPx * 0.15f
                    val indicatorX = animatedIndex * tabWidthPx + indicatorPadding
                    val indicatorW = tabWidthPx - indicatorPadding * 2f

                    if (indicatorW > 0f) {
                        drawRoundRect(
                            color = indicatorColor,
                            topLeft = Offset(
                                x = indicatorX,
                                y = size.height - indicatorHeightPx,
                            ),
                            size = Size(
                                width = indicatorW,
                                height = indicatorHeightPx,
                            ),
                            cornerRadius = CornerRadius(indicatorCornerPx),
                        )
                    }
                },
        ) { measurables, constraints ->
            tabCount = measurables.size.coerceAtLeast(1)
            val tabWidth = constraints.maxWidth / tabCount
            val tabConstraints = constraints.copy(
                minWidth = tabWidth,
                maxWidth = tabWidth,
            )
            val placeables = measurables.map { it.measure(tabConstraints) }

            layout(constraints.maxWidth, constraints.maxHeight) {
                var xOffset = 0
                placeables.forEach { placeable ->
                    placeable.placeRelative(x = xOffset, y = 0)
                    xOffset += tabWidth
                }
            }
        }
    }
}

/**
 * A single tab for use inside [GlassTabRow].
 *
 * Renders an optional [icon] above an optional [text] label, centred within
 * the tab's equal-width slot. Selected tabs are drawn at full alpha;
 * unselected tabs at 0.72 alpha.
 *
 * @param selected Whether this tab is currently active.
 * @param onClick Called when the tab is tapped.
 * @param modifier Modifier applied to the tab container.
 * @param enabled Whether the tab is interactive.
 * @param text Optional text label composable.
 * @param icon Optional icon composable shown above the text.
 * @param contentColor Colour for tab content. Defaults to
 *   [GlassTheme.colorScheme.onSurface].
 */
@Composable
public fun GlassTab(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    text: (@Composable () -> Unit)? = null,
    icon: (@Composable () -> Unit)? = null,
    contentColor: Color = Color.Unspecified,
) {
    @Suppress("UNUSED_VARIABLE")
    val resolvedColor =
        if (contentColor.isUnspecified) GlassTheme.colorScheme.onSurface else contentColor

    val isSelected = selected

    val contentAlpha = when {
        !enabled -> DISABLED_CONTENT_ALPHA
        selected -> 1f
        else -> 0.72f
    }

    Box(
        modifier = modifier
            .semantics {
                this.selected = isSelected
                this.role = Role.Tab
            }
            .height(GlassTabDefaults.Height)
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
            if (icon != null) {
                icon()
                if (text != null) {
                    Spacer(Modifier.height(2.dp))
                }
            }
            text?.invoke()
        }
    }
}
