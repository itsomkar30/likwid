package com.github.itsomkar30.liquidglass.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.github.itsomkar30.liquidglass.core.GlassTouchState
import com.github.itsomkar30.liquidglass.core.LiquidGlassState
import com.github.itsomkar30.liquidglass.core.LiquidGlassStyle
import com.github.itsomkar30.liquidglass.core.currentLiquidGlassStyle
import com.github.itsomkar30.liquidglass.core.liquidGlass
import com.github.itsomkar30.liquidglass.core.requireLiquidGlassState

/**
 * A glass container: the base every other glass widget is built on. Use it
 * directly for cards, panels or any custom glass shape.
 *
 * Must be placed inside a `LiquidGlassHost` (or be given an explicit [state]).
 *
 * @param cornerRadius corner size; [Dp.Infinity] makes a pill / circle.
 * @param contentAlignment where [content] sits inside the surface.
 * @param shadow draw a soft drop shadow.
 * @param style look of the glass; defaults to the host's style.
 * @param touchState optional touch state for a press-local bulge in the shader.
 */
@Composable
public fun GlassSurface(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    contentAlignment: Alignment = Alignment.Center,
    shadow: Boolean = true,
    style: LiquidGlassStyle = currentLiquidGlassStyle(),
    state: LiquidGlassState = requireLiquidGlassState(),
    touchState: GlassTouchState? = null,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier.liquidGlass(state, cornerRadius, style, shadow, touchState),
        contentAlignment = contentAlignment,
        content = content
    )
}
