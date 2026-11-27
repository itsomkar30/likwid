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
import androidx.compose.ui.graphics.StrokeCap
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
 * Default dimensions for [GlassCheckbox].
 */
@Immutable
public object GlassCheckboxDefaults {

    /** Side length of the checkbox surface. */
    public val Size: Dp = 24.dp

    /** Corner radius of the checkbox surface. */
    public val CornerRadius: Dp = 4.dp

    /** Width of the checkmark stroke. */
    public val StrokeWidth: Dp = 2.dp
}

/**
 * A checkbox with a glass background and an animated checkmark.
 *
 * The box itself is a [GlassSurface] with a small corner radius. When
 * [checked] is `true` a rounded checkmark is drawn inside. The checkmark
 * fades in using a spring-animated alpha for a smooth transition.
 *
 * Must be placed inside a `LiquidGlassHost` (or be given an explicit [state]).
 *
 * @param checked Whether the checkbox is currently checked.
 * @param onCheckedChange Called when the user toggles the checkbox.
 * @param modifier Modifier applied to the outer glass surface.
 * @param enabled Whether the checkbox is interactive. When `false` the content
 *   fades to [DISABLED_CONTENT_ALPHA].
 * @param contentColor Colour of the checkmark.
 *   Defaults to [GlassTheme.colorScheme.onSurface].
 * @param style Visual style of the glass.
 * @param state Liquid-glass state from the nearest host.
 */
@Composable
public fun GlassCheckbox(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentColor: Color = Color.Unspecified,
    style: LiquidGlassStyle = currentLiquidGlassStyle(),
    state: LiquidGlassState = requireLiquidGlassState(),
) {
    val resolvedColor =
        if (contentColor.isUnspecified) GlassTheme.colorScheme.onSurface else contentColor

    // Animate checkmark visibility.
    val checkAlpha by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.8f, stiffness = 500f),
        label = "checkboxAlpha",
    )

    val strokeWidthPx = with(LocalDensity.current) { GlassCheckboxDefaults.StrokeWidth.toPx() }

    GlassSurface(
        modifier = modifier
            .semantics { stateDescription = if (checked) "Checked" else "Unchecked" }
            .size(GlassCheckboxDefaults.Size)
            .alpha(if (enabled) 1f else DISABLED_CONTENT_ALPHA)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                enabled = enabled,
                role = Role.Checkbox,
                onClick = { onCheckedChange(!checked) },
            ),
        cornerRadius = GlassCheckboxDefaults.CornerRadius,
        shadow = true,
        style = style,
        state = state,
    ) {
        // Draw the checkmark over the glass content.
        if (checkAlpha > 0f) {
            Canvas(
                modifier = Modifier
                    .size(GlassCheckboxDefaults.Size)
                    .alpha(checkAlpha),
            ) {
                val w = size.width
                val h = size.height
                val start = Offset(w * 0.25f, h * 0.50f)
                val mid = Offset(w * 0.42f, h * 0.67f)
                val end = Offset(w * 0.75f, h * 0.33f)

                drawLine(
                    color = resolvedColor,
                    start = start,
                    end = mid,
                    strokeWidth = strokeWidthPx,
                    cap = StrokeCap.Round,
                )
                drawLine(
                    color = resolvedColor,
                    start = mid,
                    end = end,
                    strokeWidth = strokeWidthPx,
                    cap = StrokeCap.Round,
                )
            }
        }
    }
}
