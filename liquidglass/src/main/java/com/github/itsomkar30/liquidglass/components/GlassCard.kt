package com.github.itsomkar30.liquidglass.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.github.itsomkar30.liquidglass.core.LiquidGlassState
import com.github.itsomkar30.liquidglass.core.LiquidGlassStyle
import com.github.itsomkar30.liquidglass.core.currentLiquidGlassStyle
import com.github.itsomkar30.liquidglass.core.rememberGlassTouchState
import com.github.itsomkar30.liquidglass.core.requireLiquidGlassState

/**
 * Default values for [GlassCard].
 */
public object GlassCardDefaults {

    /** Default corner radius for a glass card. */
    public val CornerRadius: Dp = 24.dp

    /** Default inner padding applied to card content. */
    public val ContentPadding: Dp = 16.dp
}

/**
 * A glass card container that arranges its [content] in a vertical [Column].
 *
 * This is the non-clickable variant. For a tappable card with a press
 * animation, use the overload that accepts an [onClick] parameter.
 *
 * Must be placed inside a `LiquidGlassHost` (or be given an explicit [state]).
 *
 * @param modifier Modifier applied to the outer glass surface.
 * @param cornerRadius Corner radius of the glass card.
 * @param shadow Whether to draw a soft drop shadow beneath the glass.
 * @param style Visual style of the glass; defaults to the host's style.
 * @param state Liquid-glass state; defaults to the nearest host's state.
 * @param content Content laid out in a [Column] with [GlassCardDefaults.ContentPadding].
 */
@Composable
public fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = GlassCardDefaults.CornerRadius,
    shadow: Boolean = true,
    style: LiquidGlassStyle = currentLiquidGlassStyle(),
    state: LiquidGlassState = requireLiquidGlassState(),
    content: @Composable ColumnScope.() -> Unit,
) {
    GlassSurface(
        modifier = modifier,
        cornerRadius = cornerRadius,
        shadow = shadow,
        style = style,
        state = state,
    ) {
        Column(
            modifier = Modifier.padding(GlassCardDefaults.ContentPadding),
            content = content,
        )
    }
}

/**
 * A clickable glass card container with a spring press animation.
 *
 * Content is arranged in a vertical [Column]. The card grows slightly while
 * pressed and fades its content when [enabled] is `false`.
 *
 * Must be placed inside a `LiquidGlassHost` (or be given an explicit [state]).
 *
 * @param onClick Called when the card is tapped.
 * @param modifier Modifier applied to the outer glass surface.
 * @param enabled Whether the card is interactive. Disabled cards fade their content.
 * @param cornerRadius Corner radius of the glass card.
 * @param shadow Whether to draw a soft drop shadow beneath the glass.
 * @param style Visual style of the glass; defaults to the host's style.
 * @param state Liquid-glass state; defaults to the nearest host's state.
 * @param content Content laid out in a [Column] with [GlassCardDefaults.ContentPadding].
 */
@Composable
public fun GlassCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    cornerRadius: Dp = GlassCardDefaults.CornerRadius,
    shadow: Boolean = true,
    style: LiquidGlassStyle = currentLiquidGlassStyle(),
    state: LiquidGlassState = requireLiquidGlassState(),
    content: @Composable ColumnScope.() -> Unit,
) {
    val touchState = rememberGlassTouchState()
    GlassSurface(
        modifier = modifier.glassPress(enabled, onClick, touchState),
        cornerRadius = cornerRadius,
        shadow = shadow,
        style = style,
        state = state,
        touchState = touchState,
    ) {
        Column(
            modifier = Modifier
                .alpha(if (enabled) 1f else DISABLED_CONTENT_ALPHA)
                .padding(GlassCardDefaults.ContentPadding),
            content = content,
        )
    }
}
