package com.github.itsomkar30.liquidglass.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.isUnspecified
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.itsomkar30.liquidglass.core.LiquidGlassState
import com.github.itsomkar30.liquidglass.core.LiquidGlassStyle
import com.github.itsomkar30.liquidglass.core.currentLiquidGlassStyle
import com.github.itsomkar30.liquidglass.core.rememberGlassTouchState
import com.github.itsomkar30.liquidglass.core.requireLiquidGlassState
import com.github.itsomkar30.liquidglass.theme.GlassTheme

/**
 * Default values for [GlassInputChip].
 */
@Immutable
public object GlassInputChipDefaults {

    /** Default chip height. */
    public val Height: Dp = 32.dp
}

/**
 * An input chip with an optional trailing dismiss icon.
 *
 * Input chips represent a piece of user input — such as a selected contact,
 * filter or tag — and can be dismissed by tapping the trailing close icon.
 * The chip uses a pill shape and spring-animates on press.
 *
 * Must be inside a
 * [LiquidGlassHost][com.github.itsomkar30.liquidglass.core.LiquidGlassHost].
 *
 * ```
 * GlassInputChip(
 *     label = { BasicText("Design") },
 *     onClick = { /* select */ },
 *     onDismiss = { /* remove tag */ },
 * )
 * ```
 *
 * @param label Text content displayed inside the chip.
 * @param onClick Called when the chip body is tapped.
 * @param onDismiss Optional callback for the trailing dismiss icon. When
 *   `null` no dismiss icon is shown.
 * @param modifier Modifier applied to the outer glass surface.
 * @param enabled Whether the chip is interactive.
 * @param leadingIcon Optional composable displayed before the label.
 * @param avatar Optional avatar composable displayed before the label.
 *   Takes priority over [leadingIcon] when both are provided.
 * @param contentColor Colour for the label and dismiss icon.
 *   Defaults to [GlassTheme.colorScheme.onSurface].
 * @param style Visual style of the glass.
 * @param state Liquid-glass state from the nearest host.
 */
@Composable
public fun GlassInputChip(
    label: @Composable () -> Unit,
    onClick: () -> Unit,
    onDismiss: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: (@Composable () -> Unit)? = null,
    avatar: (@Composable () -> Unit)? = null,
    contentColor: Color = Color.Unspecified,
    style: LiquidGlassStyle = currentLiquidGlassStyle(),
    state: LiquidGlassState = requireLiquidGlassState(),
) {
    val resolvedColor =
        if (contentColor.isUnspecified) GlassTheme.colorScheme.onSurface else contentColor

    // Leading slot present means tighter start padding.
    val hasLeadingVisual = avatar != null || leadingIcon != null
    val startPadding = if (hasLeadingVisual) 4.dp else 12.dp
    val endPadding = if (onDismiss != null) 8.dp else 12.dp

    val touchState = rememberGlassTouchState()
    GlassSurface(
        modifier = modifier
            .height(GlassInputChipDefaults.Height)
            .glassPress(enabled, onClick, touchState),
        cornerRadius = Dp.Infinity,
        style = style,
        state = state,
        touchState = touchState,
    ) {
        Row(
            modifier = Modifier
                .alpha(if (enabled) 1f else DISABLED_CONTENT_ALPHA)
                .padding(start = startPadding, end = endPadding),
            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Leading visual: avatar takes precedence over leadingIcon.
            if (avatar != null) {
                Box(
                    modifier = Modifier.size(18.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    avatar()
                }
            } else if (leadingIcon != null) {
                Box(
                    modifier = Modifier.size(18.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    leadingIcon()
                }
            }

            label()

            // Trailing dismiss icon.
            if (onDismiss != null) {
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            enabled = enabled,
                            role = Role.Button,
                            onClick = onDismiss,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    BasicText(
                        text = "\u2715",
                        style = TextStyle(
                            color = resolvedColor,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                    )
                }
            }
        }
    }
}
