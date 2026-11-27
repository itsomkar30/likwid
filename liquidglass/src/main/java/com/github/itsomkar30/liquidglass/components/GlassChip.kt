package com.github.itsomkar30.liquidglass.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.isUnspecified
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.github.itsomkar30.liquidglass.core.LiquidGlassState
import com.github.itsomkar30.liquidglass.core.LiquidGlassStyle
import com.github.itsomkar30.liquidglass.core.currentLiquidGlassStyle
import com.github.itsomkar30.liquidglass.core.rememberGlassTouchState
import com.github.itsomkar30.liquidglass.core.requireLiquidGlassState
import com.github.itsomkar30.liquidglass.theme.GlassTheme

/**
 * Default values for [GlassChip] and [GlassFilterChip].
 */
@Immutable
public object GlassChipDefaults {

    /** Default chip height. */
    public val Height: Dp = 32.dp

    /** Default content padding inside a chip. */
    public val ContentPadding: PaddingValues = PaddingValues(horizontal = 12.dp, vertical = 6.dp)

    /** Size of the checkmark icon used in [GlassFilterChip]. */
    public val CheckmarkSize: Dp = 16.dp
}

/**
 * A small, pill-shaped glass chip.
 *
 * Chips are compact elements that represent an attribute, action, or filter.
 * They use a fully rounded (pill) shape and spring-animate on press.
 *
 * @param label Text content displayed inside the chip.
 * @param onClick Called when the chip is tapped.
 * @param modifier Modifier applied to the outer glass surface.
 * @param enabled Whether the chip is interactive.
 * @param leadingIcon Optional composable displayed before the label.
 * @param trailingIcon Optional composable displayed after the label.
 * @param contentColor Color for the label text. Defaults to [GlassTheme.colorScheme.onSurface].
 * @param style Visual style of the glass.
 * @param state Liquid-glass state from the nearest host.
 */
@Composable
public fun GlassChip(
    label: @Composable () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    contentColor: Color = Color.Unspecified,
    style: LiquidGlassStyle = currentLiquidGlassStyle(),
    state: LiquidGlassState = requireLiquidGlassState(),
) {
    @Suppress("UNUSED_VARIABLE")
    val resolvedColor =
        if (contentColor.isUnspecified) GlassTheme.colorScheme.onSurface else contentColor

    val touchState = rememberGlassTouchState()
    GlassSurface(
        modifier = modifier
            .height(GlassChipDefaults.Height)
            .glassPress(enabled, onClick, touchState),
        cornerRadius = Dp.Infinity,
        style = style,
        state = state,
        touchState = touchState,
    ) {
        Row(
            modifier = Modifier
                .alpha(if (enabled) 1f else DISABLED_CONTENT_ALPHA)
                .padding(GlassChipDefaults.ContentPadding),
            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            leadingIcon?.invoke()
            label()
            trailingIcon?.invoke()
        }
    }
}

/**
 * A filter chip with a toggleable selected state.
 *
 * When [selected] is `true` a small checkmark is drawn before the label to
 * indicate the active filter. The checkmark is drawn with [Canvas] so no
 * icon assets are required.
 *
 * @param selected Whether this filter chip is currently selected.
 * @param label Text content displayed inside the chip.
 * @param onClick Called when the chip is tapped to toggle selection.
 * @param modifier Modifier applied to the outer glass surface.
 * @param enabled Whether the chip is interactive.
 * @param leadingIcon Optional composable displayed before the label (replaces
 *   the default checkmark when provided, even while selected).
 * @param contentColor Color for the label and checkmark when unselected.
 *   Defaults to [GlassTheme.colorScheme.onSurface].
 * @param selectedContentColor Color for the label and checkmark when selected.
 *   Defaults to [GlassTheme.colorScheme.primary].
 * @param style Visual style of the glass.
 * @param state Liquid-glass state from the nearest host.
 */
@Composable
public fun GlassFilterChip(
    selected: Boolean,
    label: @Composable () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: (@Composable () -> Unit)? = null,
    contentColor: Color = Color.Unspecified,
    selectedContentColor: Color = Color.Unspecified,
    style: LiquidGlassStyle = currentLiquidGlassStyle(),
    state: LiquidGlassState = requireLiquidGlassState(),
) {
    val resolvedContentColor =
        if (contentColor.isUnspecified) GlassTheme.colorScheme.onSurface else contentColor
    val resolvedSelectedColor =
        if (selectedContentColor.isUnspecified) GlassTheme.colorScheme.primary else selectedContentColor
    val activeColor = if (selected) resolvedSelectedColor else resolvedContentColor

    val touchState = rememberGlassTouchState()
    GlassSurface(
        modifier = modifier
            .height(GlassChipDefaults.Height)
            .glassPress(enabled, onClick, touchState),
        cornerRadius = Dp.Infinity,
        style = style,
        state = state,
        touchState = touchState,
    ) {
        Row(
            modifier = Modifier
                .alpha(if (enabled) 1f else DISABLED_CONTENT_ALPHA)
                .padding(GlassChipDefaults.ContentPadding),
            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (leadingIcon != null) {
                leadingIcon()
            } else if (selected) {
                GlassCheckmark(
                    color = activeColor,
                    modifier = Modifier.size(GlassChipDefaults.CheckmarkSize),
                )
            }
            label()
        }
    }
}

/**
 * Draws a simple checkmark path using [Canvas].
 *
 * The mark runs from (25 %, 50 %) to (42 %, 67 %) to (75 %, 33 %) of the
 * canvas, giving a recognisable tick at any size.
 */
@Composable
internal fun GlassCheckmark(
    color: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val strokeWidth = size.minDimension * 0.14f
        val start = Offset(size.width * 0.25f, size.height * 0.50f)
        val mid = Offset(size.width * 0.42f, size.height * 0.67f)
        val end = Offset(size.width * 0.75f, size.height * 0.33f)

        drawLine(
            color = color,
            start = start,
            end = mid,
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = color,
            start = mid,
            end = end,
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round,
        )
    }
}
