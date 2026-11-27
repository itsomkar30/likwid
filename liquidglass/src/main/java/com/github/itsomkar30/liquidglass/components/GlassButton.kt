package com.github.itsomkar30.liquidglass.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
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

public object GlassButtonDefaults {
    public val ContentPadding: PaddingValues = PaddingValues(horizontal = 24.dp, vertical = 12.dp)
    public val IconButtonSize: Dp = 48.dp
}

/**
 * A pill-shaped glass button with any content (text, icon, or both).
 * Grows slightly while pressed; fades when [enabled] is false.
 */
@Composable
public fun GlassButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentPadding: PaddingValues = GlassButtonDefaults.ContentPadding,
    style: LiquidGlassStyle = currentLiquidGlassStyle(),
    state: LiquidGlassState = requireLiquidGlassState(),
    content: @Composable RowScope.() -> Unit
) {
    val touchState = rememberGlassTouchState()
    GlassSurface(
        modifier = modifier.glassPress(enabled, onClick, touchState),
        cornerRadius = Dp.Infinity,
        style = style,
        state = state,
        touchState = touchState,
    ) {
        Row(
            modifier = Modifier
                .alpha(if (enabled) 1f else DISABLED_CONTENT_ALPHA)
                .padding(contentPadding),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
            content = content
        )
    }
}

/** A [GlassButton] with a text label. */
@Composable
public fun GlassButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentColor: Color = Color.White,
    contentPadding: PaddingValues = GlassButtonDefaults.ContentPadding,
    style: LiquidGlassStyle = currentLiquidGlassStyle(),
    state: LiquidGlassState = requireLiquidGlassState()
) {
    GlassButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        contentPadding = contentPadding,
        style = style,
        state = state
    ) {
        BasicText(
            text = text,
            style = TextStyle(color = contentColor, fontSize = 16.sp, fontWeight = FontWeight.Medium)
        )
    }
}

/** A round glass button for a single icon (or any centered content). */
@Composable
public fun GlassIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    size: Dp = GlassButtonDefaults.IconButtonSize,
    style: LiquidGlassStyle = currentLiquidGlassStyle(),
    state: LiquidGlassState = requireLiquidGlassState(),
    content: @Composable BoxScope.() -> Unit
) {
    val touchState = rememberGlassTouchState()
    GlassSurface(
        modifier = modifier.size(size).glassPress(enabled, onClick, touchState),
        cornerRadius = Dp.Infinity,
        style = style,
        state = state,
        touchState = touchState,
    ) {
        Box(Modifier.alpha(if (enabled) 1f else DISABLED_CONTENT_ALPHA)) {
            content()
        }
    }
}
