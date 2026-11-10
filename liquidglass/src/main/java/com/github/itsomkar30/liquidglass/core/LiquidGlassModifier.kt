package com.github.itsomkar30.liquidglass.core

import android.annotation.SuppressLint
import android.os.Build
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.GlobalPositionAwareModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.node.requireGraphicsContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.github.itsomkar30.liquidglass.internal.GlassSurfaceRenderer
import com.github.itsomkar30.liquidglass.internal.drawGlassSurfaceFallback
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Turns any composable into a glass surface: it blurs and refracts whatever
 * [liquidGlassSource] content is behind it, then draws its own content on top.
 *
 * On API 33+ this is an AGSL shader. Below that (or with [enableShader] =
 * false) it falls back to a translucent tinted surface with the same shape.
 *
 * @param state the same state passed to [liquidGlassSource].
 * @param cornerRadius corner radius; [Dp.Infinity] makes a pill / circle.
 * @param style look of the glass, see [LiquidGlassStyle].
 * @param shadow draw a soft drop shadow around the surface.
 * @param enableShader set false to force the simple fallback look.
 */
public fun Modifier.liquidGlass(
    state: LiquidGlassState,
    cornerRadius: Dp = Dp.Infinity,
    style: LiquidGlassStyle = LiquidGlassStyle(),
    shadow: Boolean = true,
    enableShader: Boolean = true,
): Modifier = this then LiquidGlassElement(state, cornerRadius, style, shadow, enableShader)

/** Space around the surface inside its layer: room for the blur reach and the shadow. */
private val SURFACE_MARGIN = 32.dp

internal data class LiquidGlassElement(
    val state: LiquidGlassState,
    val cornerRadius: Dp,
    val style: LiquidGlassStyle,
    val shadow: Boolean,
    val enableShader: Boolean,
) : ModifierNodeElement<LiquidGlassNode>() {
    override fun create() = LiquidGlassNode(state, cornerRadius, style, shadow, enableShader)
    override fun update(node: LiquidGlassNode) {
        node.update(state, cornerRadius, style, shadow, enableShader)
    }
}

internal class LiquidGlassNode(
    private var state: LiquidGlassState,
    private var cornerRadius: Dp,
    private var style: LiquidGlassStyle,
    private var shadow: Boolean,
    private var enableShader: Boolean,
) : Modifier.Node(), DrawModifierNode, GlobalPositionAwareModifierNode {

    private var layer: GraphicsLayer? = null
    private var renderer: GlassSurfaceRenderer? = null
    private var coordinates: LayoutCoordinates? = null
    private var lastPosition = Offset.Unspecified

    override fun onAttach() {
        layer = requireGraphicsContext().createGraphicsLayer()
        updateRenderer()
    }

    override fun onDetach() {
        layer?.let { requireGraphicsContext().releaseGraphicsLayer(it) }
        layer = null
        renderer = null
        coordinates = null
    }

    fun update(
        state: LiquidGlassState,
        cornerRadius: Dp,
        style: LiquidGlassStyle,
        shadow: Boolean,
        enableShader: Boolean,
    ) {
        this.state = state
        this.cornerRadius = cornerRadius
        this.style = style
        this.shadow = shadow
        this.enableShader = enableShader
        updateRenderer()
        invalidateDraw()
    }

    private fun updateRenderer() {
        renderer = if (enableShader && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            renderer ?: GlassSurfaceRenderer()
        } else {
            null
        }
    }

    override fun onGloballyPositioned(coordinates: LayoutCoordinates) {
        this.coordinates = coordinates
        // What we show depends on where we are relative to the source.
        val position = coordinates.positionInRoot()
        if (position != lastPosition) {
            lastPosition = position
            invalidateDraw()
        }
    }

    @SuppressLint("NewApi") // `renderer` is only non-null when SDK_INT >= 33 (see updateRenderer)
    override fun ContentDrawScope.draw() {
        val w = size.width
        val h = size.height
        val radius = if (cornerRadius == Dp.Infinity) {
            min(w, h) / 2f
        } else {
            cornerRadius.toPx().coerceAtMost(min(w, h) / 2f)
        }

        val src = state.sourceCoordinates
        val me = coordinates
        val glassLayer = layer
        val r = renderer
        if (r == null || glassLayer == null || src == null || me == null ||
            !src.isAttached || !me.isAttached
        ) {
            drawGlassSurfaceFallback(radius, style, shadow)
            drawContent()
            return
        }

        // Where our top-left corner sits inside the source content.
        val origin = src.localPositionOf(me, Offset.Zero)
        val m = SURFACE_MARGIN.toPx().roundToInt()
        val layerSize = IntSize(w.roundToInt() + 2 * m, h.roundToInt() + 2 * m)

        // Replay the source into our own layer, shifted so we sit at (m, m)...
        glassLayer.record(layerSize) {
            translate(m - origin.x, m - origin.y) {
                drawLayer(state.layer)
            }
        }
        // ...then let the shader blur / bend it and carve out our shape.
        glassLayer.renderEffect = r.effect(
            layerW = layerSize.width.toFloat(),
            layerH = layerSize.height.toFloat(),
            w = w,
            h = h,
            margin = m.toFloat(),
            radius = radius,
            density = density,
            style = style,
            shadow = shadow
        )
        translate(-m.toFloat(), -m.toFloat()) {
            drawLayer(glassLayer)
        }

        // The widget's own content (text, icons) stays sharp on top of the glass.
        drawContent()
    }
}
