package com.github.itsomkar30.liquidglass.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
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

/**
 * Default values for [GlassSegmentedButtonRow] and [GlassSegmentedButton].
 */
@Immutable
public object GlassSegmentedButtonDefaults {

    /** Default height of the segmented button row. */
    public val Height: Dp = 40.dp

    /** Default corner radius (pill shape). */
    public val CornerRadius: Dp = Dp.Infinity
}

/**
 * A segmented-control row that distributes [content] items evenly.
 *
 * A glass indicator slides behind the currently selected segment, similar to
 * an iOS segmented control. Each child should be a [GlassSegmentedButton].
 *
 * Must be inside a
 * [LiquidGlassHost][com.github.itsomkar30.liquidglass.core.LiquidGlassHost].
 *
 * ```
 * var selected by remember { mutableIntStateOf(0) }
 * val options = listOf("Day", "Week", "Month")
 *
 * GlassSegmentedButtonRow(selectedIndex = selected) {
 *     options.forEachIndexed { index, label ->
 *         GlassSegmentedButton(
 *             selected = index == selected,
 *             onClick = { selected = index },
 *             label = { BasicText(label) },
 *         )
 *     }
 * }
 * ```
 *
 * @param selectedIndex Zero-based index of the currently selected segment.
 * @param modifier Modifier applied to the outer glass surface.
 * @param cornerRadius Corner radius of the row surface.
 * @param style Visual style of the glass.
 * @param state Liquid-glass state from the nearest host.
 * @param content Segment composables, typically [GlassSegmentedButton] calls.
 */
@Composable
public fun GlassSegmentedButtonRow(
    selectedIndex: Int,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = GlassSegmentedButtonDefaults.CornerRadius,
    style: LiquidGlassStyle = currentLiquidGlassStyle(),
    state: LiquidGlassState = requireLiquidGlassState(),
    content: @Composable () -> Unit,
) {
    val indicatorColor = Color.White.copy(alpha = 0.15f)

    // Animate indicator position for smooth sliding.
    val animatedIndex by animateFloatAsState(
        targetValue = selectedIndex.toFloat(),
        animationSpec = spring(dampingRatio = 0.8f, stiffness = 350f),
        label = "segmentedIndicator",
    )

    var segmentCount by remember { mutableIntStateOf(1) }

    val indicatorCornerPx = with(LocalDensity.current) {
        (GlassSegmentedButtonDefaults.Height / 2).toPx()
    }

    GlassSurface(
        modifier = modifier
            .fillMaxWidth()
            .height(GlassSegmentedButtonDefaults.Height),
        cornerRadius = cornerRadius,
        style = style,
        state = state,
    ) {
        Layout(
            content = content,
            modifier = Modifier.drawBehind {
                // Draw the sliding selection indicator behind the selected segment.
                val count = segmentCount.coerceAtLeast(1)
                val segmentWidth = size.width / count
                val padding = 3f // inner padding around the indicator
                val indicatorX = animatedIndex * segmentWidth + padding
                val indicatorW = segmentWidth - padding * 2f

                if (indicatorW > 0f) {
                    drawRoundRect(
                        color = indicatorColor,
                        topLeft = Offset(x = indicatorX, y = padding),
                        size = Size(
                            width = indicatorW,
                            height = size.height - padding * 2f,
                        ),
                        cornerRadius = CornerRadius(indicatorCornerPx),
                    )
                }
            },
        ) { measurables, constraints ->
            segmentCount = measurables.size.coerceAtLeast(1)
            val segmentWidth = constraints.maxWidth / segmentCount
            val segmentConstraints = constraints.copy(
                minWidth = segmentWidth,
                maxWidth = segmentWidth,
            )
            val placeables = measurables.map { it.measure(segmentConstraints) }

            layout(constraints.maxWidth, constraints.maxHeight) {
                var xOffset = 0
                placeables.forEach { placeable ->
                    placeable.placeRelative(x = xOffset, y = 0)
                    xOffset += segmentWidth
                }
            }
        }
    }
}

/**
 * A single segment for use inside [GlassSegmentedButtonRow].
 *
 * Renders an optional [icon] beside a [label], centred within the segment's
 * equal-width slot. Selected segments are drawn at full alpha; unselected
 * segments at 0.65 alpha.
 *
 * @param selected Whether this segment is currently active.
 * @param onClick Called when the segment is tapped.
 * @param modifier Modifier applied to the segment container.
 * @param enabled Whether the segment is interactive.
 * @param icon Optional icon composable shown before the label.
 * @param label Text label composable for this segment.
 */
@Composable
public fun GlassSegmentedButton(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: (@Composable () -> Unit)? = null,
    label: @Composable () -> Unit,
) {
    val isSelected = selected

    val contentAlpha = when {
        !enabled -> DISABLED_CONTENT_ALPHA
        selected -> 1f
        else -> 0.65f
    }

    Box(
        modifier = modifier
            .semantics {
                this.selected = isSelected
                this.role = Role.Tab
            }
            .height(GlassSegmentedButtonDefaults.Height)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                enabled = enabled,
                onClick = onClick,
            )
            .alpha(contentAlpha),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (icon != null) {
                icon()
                Spacer(Modifier.width(4.dp))
            }
            label()
        }
    }
}
