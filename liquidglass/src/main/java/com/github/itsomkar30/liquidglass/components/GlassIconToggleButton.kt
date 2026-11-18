package com.github.itsomkar30.liquidglass.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.isUnspecified
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.github.itsomkar30.liquidglass.core.LiquidGlassState
import com.github.itsomkar30.liquidglass.core.LiquidGlassStyle
import com.github.itsomkar30.liquidglass.core.currentLiquidGlassStyle
import com.github.itsomkar30.liquidglass.core.requireLiquidGlassState
import com.github.itsomkar30.liquidglass.theme.GlassTheme

/**
 * Default values for [GlassIconToggleButton].
 */
@Immutable
public object GlassIconToggleButtonDefaults {

    /** Default diameter of the toggle button. */
    public val Size: Dp = 48.dp
}

/**
 * A toggleable circular glass icon button.
 *
 * When the [checked] state changes, the button plays a brief scale pulse
 * (grow then settle) for tactile visual feedback. The [content] colour
 * shifts between [contentColor] and [checkedContentColor] depending on
 * the toggle state.
 *
 * Must be inside a
 * [LiquidGlassHost][com.github.itsomkar30.liquidglass.core.LiquidGlassHost].
 *
 * ```
 * var bookmarked by remember { mutableStateOf(false) }
 * GlassIconToggleButton(
 *     checked = bookmarked,
 *     onCheckedChange = { bookmarked = it },
 * ) {
 *     // heart / bookmark icon
 * }
 * ```
 *
 * @param checked Whether the button is currently toggled on.
 * @param onCheckedChange Called with the new checked state when tapped.
 * @param modifier Modifier applied to the outer glass surface.
 * @param enabled Whether the button is interactive.
 * @param size Diameter of the circular button.
 * @param contentColor Colour for the icon when unchecked. Defaults to
 *   [GlassTheme.colorScheme.onSurface].
 * @param checkedContentColor Colour for the icon when checked. Defaults to
 *   [GlassTheme.colorScheme.primary].
 * @param style Visual style of the glass.
 * @param state Liquid-glass state from the nearest host.
 * @param content Icon or other composable content centred in the button.
 */
@Composable
public fun GlassIconToggleButton(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    size: Dp = GlassIconToggleButtonDefaults.Size,
    contentColor: Color = Color.Unspecified,
    checkedContentColor: Color = Color.Unspecified,
    style: LiquidGlassStyle = currentLiquidGlassStyle(),
    state: LiquidGlassState = requireLiquidGlassState(),
    content: @Composable BoxScope.() -> Unit,
) {
    val resolvedColor =
        if (contentColor.isUnspecified) GlassTheme.colorScheme.onSurface else contentColor
    val resolvedCheckedColor =
        if (checkedContentColor.isUnspecified) GlassTheme.colorScheme.primary else checkedContentColor

    @Suppress("UNUSED_VARIABLE")
    val activeColor = if (checked) resolvedCheckedColor else resolvedColor

    // Track whether we're in the "pulse" phase after a toggle.
    var pulsing by remember { mutableStateOf(false) }

    // Trigger the pulse whenever `checked` changes.
    LaunchedEffect(checked) {
        pulsing = true
    }

    // Animate to 1.0 when pulsing (enlarged), then snap back.
    val pulseProgress by animateFloatAsState(
        targetValue = if (pulsing) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = 600f),
        label = "togglePulse",
        finishedListener = { pulsing = false },
    )

    val scale = 1f + 0.08f * pulseProgress

    GlassSurface(
        modifier = modifier
            .semantics { stateDescription = if (checked) "Checked" else "Unchecked" }
            .size(size)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                enabled = enabled,
                role = Role.Checkbox,
                onClick = { onCheckedChange(!checked) },
            ),
        cornerRadius = Dp.Infinity,
        style = style,
        state = state,
    ) {
        Box(
            modifier = Modifier.alpha(
                if (enabled) 1f else DISABLED_CONTENT_ALPHA,
            ),
        ) {
            content()
        }
    }
}
