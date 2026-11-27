package com.github.itsomkar30.liquidglass.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.github.itsomkar30.liquidglass.core.LiquidGlassState
import com.github.itsomkar30.liquidglass.core.LiquidGlassStyle
import com.github.itsomkar30.liquidglass.core.currentLiquidGlassStyle
import com.github.itsomkar30.liquidglass.core.requireLiquidGlassState
import kotlin.math.roundToInt

/**
 * Default dimensions for [GlassSwitch].
 */
@Immutable
public object GlassSwitchDefaults {

    /** Width of the switch track. */
    public val TrackWidth: Dp = 52.dp

    /** Height of the switch track. */
    public val TrackHeight: Dp = 32.dp

    /** Diameter of the switch thumb. */
    public val ThumbSize: Dp = 24.dp
}

/**
 * A toggle switch built from two glass surfaces: a pill-shaped track and a
 * circular thumb that slides between the off (left) and on (right) positions.
 *
 * Both the track and thumb are rendered with [GlassSurface], giving the switch
 * the characteristic liquid-glass look. The thumb position is animated with a
 * spring for a natural, bouncy feel.
 *
 * Must be placed inside a `LiquidGlassHost` (or be given an explicit [state]).
 *
 * @param checked Whether the switch is currently on.
 * @param onCheckedChange Called when the user toggles the switch.
 * @param modifier Modifier applied to the outer track surface.
 * @param enabled Whether the switch is interactive. When `false` the content
 *   fades to [DISABLED_CONTENT_ALPHA].
 * @param style Visual style of the glass.
 * @param state Liquid-glass state from the nearest host.
 */
@Composable
public fun GlassSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    style: LiquidGlassStyle = currentLiquidGlassStyle(),
    state: LiquidGlassState = requireLiquidGlassState(),
) {
    val density = LocalDensity.current

    // Animate from 0f (off) to 1f (on).
    val fraction by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = 400f),
        label = "switchThumb",
    )

    // Thumb offset in pixels: from 4.dp to (TrackWidth - ThumbSize - 4.dp).
    val minOffsetPx = with(density) { 4.dp.toPx() }
    val maxOffsetPx = with(density) {
        (GlassSwitchDefaults.TrackWidth - GlassSwitchDefaults.ThumbSize - 4.dp).toPx()
    }
    val thumbOffsetPx = minOffsetPx + (maxOffsetPx - minOffsetPx) * fraction

    // Subtle size bump when checked: thumb grows from 24.dp to 26.dp.
    val thumbSize = GlassSwitchDefaults.ThumbSize + (2.dp * fraction)

    Box(
        modifier = modifier
            .semantics { stateDescription = if (checked) "On" else "Off" }
            .width(GlassSwitchDefaults.TrackWidth)
            .height(GlassSwitchDefaults.TrackHeight)
            .alpha(if (enabled) 1f else DISABLED_CONTENT_ALPHA),
    ) {
        // Track
        GlassSurface(
            modifier = Modifier
                .width(GlassSwitchDefaults.TrackWidth)
                .height(GlassSwitchDefaults.TrackHeight)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    enabled = enabled,
                    role = Role.Switch,
                    onClick = { onCheckedChange(!checked) },
                ),
            cornerRadius = Dp.Infinity,
            shadow = true,
            style = style,
            state = state,
        ) { /* track background */ }

        // Thumb — positioned on top of the track.
        GlassSurface(
            modifier = Modifier
                .size(thumbSize)
                .align(Alignment.CenterStart)
                .offset { IntOffset(x = thumbOffsetPx.roundToInt(), y = 0) },
            cornerRadius = Dp.Infinity,
            shadow = true,
            style = style,
            state = state,
        ) { /* thumb */ }
    }
}
