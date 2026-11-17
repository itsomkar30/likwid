package com.github.itsomkar30.liquidglass.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
 * Default values for [GlassSnackbar].
 */
@Immutable
public object GlassSnackbarDefaults {

    /** Horizontal padding inside the snackbar. */
    public val HorizontalPadding: Dp = 16.dp

    /** Vertical padding inside the snackbar. */
    public val VerticalPadding: Dp = 12.dp

    /** Spacing between the message text and action/dismiss slots. */
    public val ActionSpacing: Dp = 8.dp
}

/**
 * A glass snackbar notification.
 *
 * Displays a [message] inside a pill-shaped glass surface with optional
 * [action] and [dismissAction] slots on the trailing side. Use it at the
 * bottom of a screen to show brief feedback.
 *
 * ```
 * GlassSnackbar(
 *     message = "Item archived",
 *     action = {
 *         GlassButton(text = "Undo", onClick = { /* undo */ })
 *     },
 * )
 * ```
 *
 * @param message Text shown in the snackbar.
 * @param modifier Modifier applied to the outer glass surface.
 * @param action Optional composable displayed after the message (e.g. an
 *   "Undo" button).
 * @param dismissAction Optional composable displayed after [action] (e.g. a
 *   close icon).
 * @param cornerRadius Corner radius of the glass shape.
 *   Defaults to [Dp.Infinity] for a pill shape.
 * @param contentColor Colour for the message text.
 *   Defaults to [GlassTheme.colorScheme.onSurface].
 * @param style Visual style of the glass.
 * @param state Liquid-glass state from the nearest host.
 */
@Composable
public fun GlassSnackbar(
    message: String,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null,
    dismissAction: (@Composable () -> Unit)? = null,
    cornerRadius: Dp = Dp.Infinity,
    contentColor: Color = Color.Unspecified,
    style: LiquidGlassStyle = currentLiquidGlassStyle(),
    state: LiquidGlassState = requireLiquidGlassState(),
) {
    val resolvedColor =
        if (contentColor.isUnspecified) GlassTheme.colorScheme.onSurface else contentColor

    GlassSurface(
        modifier = modifier,
        cornerRadius = cornerRadius,
        style = style,
        state = state,
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = GlassSnackbarDefaults.HorizontalPadding,
                vertical = GlassSnackbarDefaults.VerticalPadding,
            ),
            horizontalArrangement = Arrangement.spacedBy(GlassSnackbarDefaults.ActionSpacing),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BasicText(
                text = message,
                modifier = Modifier.weight(1f, fill = false),
                style = GlassTheme.typography.bodyMedium.copy(color = resolvedColor),
            )
            action?.invoke()
            dismissAction?.invoke()
        }
    }
}
