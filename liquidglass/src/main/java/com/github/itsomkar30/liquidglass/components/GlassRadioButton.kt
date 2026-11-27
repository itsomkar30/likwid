package com.github.itsomkar30.liquidglass.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.isUnspecified
import androidx.compose.ui.platform.LocalDensity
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
 * Default dimensions for [GlassRadioButton].
 */
@Immutable
public object GlassRadioButtonDefaults {

    /** Diameter of the outer radio circle. */
    public val Size: Dp = 24.dp

    /** Diameter of the inner selection dot. */
    public val DotSize: Dp = 10.dp
}

/**
 * A radio button with a circular glass surface and an animated inner dot.
 *
 * The outer circle is a [GlassSurface] with infinite corner radius. When
 * [selected] is `true` a filled dot scales in from the centre using a
 * spring animation.
 *
 * Must be placed inside a `LiquidGlassHost` (or be given an explicit [state]).
 *
 * @param selected Whether the radio button is currently selected.
 * @param onClick Called when the user taps the radio button.
 * @param modifier Modifier applied to the outer glass surface.
 * @param enabled Whether the radio button is interactive. When `false` the
 *   content fades to [DISABLED_CONTENT_ALPHA].
 * @param contentColor Colour of the inner dot.
 *   Defaults to [GlassTheme.colorScheme.onSurface].
 * @param style Visual style of the glass.
 * @param state Liquid-glass state from the nearest host.
 */
@Composable
public fun GlassRadioButton(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentColor: Color = Color.Unspecified,
    style: LiquidGlassStyle = currentLiquidGlassStyle(),
    state: LiquidGlassState = requireLiquidGlassState(),
) {
    val resolvedColor =
        if (contentColor.isUnspecified) GlassTheme.colorScheme.onSurface else contentColor

    // Animate from 0 (unselected) to 1 (selected).
    val dotScale by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 500f),
        label = "radioDot",
    )

    val dotRadiusPx = with(LocalDensity.current) {
        GlassRadioButtonDefaults.DotSize.toPx() / 2f
    }

    GlassSurface(
        modifier = modifier
            .semantics { stateDescription = if (selected) "Selected" else "Not selected" }
            .size(GlassRadioButtonDefaults.Size)
            .alpha(if (enabled) 1f else DISABLED_CONTENT_ALPHA)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                enabled = enabled,
                role = Role.RadioButton,
                onClick = onClick,
            ),
        cornerRadius = Dp.Infinity,
        shadow = true,
        style = style,
        state = state,
    ) {
        if (dotScale > 0f) {
            Canvas(modifier = Modifier.size(GlassRadioButtonDefaults.Size)) {
                drawCircle(
                    color = resolvedColor,
                    radius = dotRadiusPx * dotScale,
                    center = Offset(size.width / 2f, size.height / 2f),
                )
            }
        }
    }
}
