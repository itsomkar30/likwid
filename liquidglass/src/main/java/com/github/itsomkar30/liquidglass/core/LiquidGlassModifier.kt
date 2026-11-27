package com.github.itsomkar30.liquidglass.core

import android.annotation.SuppressLint
import android.os.Build
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.GlobalPositionAwareModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.ObserverModifierNode
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.node.observeReads
import androidx.compose.ui.node.requireGraphicsContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.github.itsomkar30.liquidglass.internal.GlassSurfaceRenderer
import com.github.itsomkar30.liquidglass.internal.drawGlassSurfaceFallback
import com.github.itsomkar30.liquidglass.internal.rimBrush
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Turns any composable into a glass surface: it blurs and refracts whatever
 * [liquidGlassSource] content is behind it, then draws its own content on top.
 *
 * On API 33+ this is an AGSL shader. On API 31-32 a GPU blur fallback is used
 * (real blur, no refraction). Below API 31 (or with
 * [LiquidGlassStyle.enableShader] = false) it falls back to a translucent
 * tinted surface with the same shape.
 *
 * @param state the same state passed to [liquidGlassSource].
 * @param cornerRadius corner radius; [Dp.Infinity] makes a pill / circle.
 * @param style look of the glass, see [LiquidGlassStyle].
 * @param shadow draw a soft drop shadow around the surface.
 * @param touchState optional touch state for the press-local bulge effect.
 *                   Pass a [GlassTouchState] created with [rememberGlassTouchState]
 *                   and shared with the press handler.
 */
public fun Modifier.liquidGlass(
    state: LiquidGlassState,
    cornerRadius: Dp = Dp.Infinity,
    style: LiquidGlassStyle = LiquidGlassStyle(),
    shadow: Boolean = true,
    touchState: GlassTouchState? = null,
): Modifier = this then LiquidGlassElement(state, cornerRadius, style, shadow, touchState)

/**
 * Shadow offset (8 dp) + shadow reach (20 dp) = maximum shadow extent.
 * When shadow is off the margin only needs to cover blur + a small safety band.
 */
private val SHADOW_MARGIN = 28.dp
private val SAFETY = 4.dp

internal data class LiquidGlassElement(
    val state: LiquidGlassState,
    val cornerRadius: Dp,
    val style: LiquidGlassStyle,
    val shadow: Boolean,
    val touchState: GlassTouchState?,
) : ModifierNodeElement<LiquidGlassNode>() {
    override fun create() = LiquidGlassNode(state, cornerRadius, style, shadow, touchState)
    override fun update(node: LiquidGlassNode) {
        node.update(state, cornerRadius, style, shadow, touchState)
    }
}

internal class LiquidGlassNode(
    private var state: LiquidGlassState,
    private var cornerRadius: Dp,
    private var style: LiquidGlassStyle,
    private var shadow: Boolean,
    private var touchState: GlassTouchState?,
) : Modifier.Node(), DrawModifierNode, GlobalPositionAwareModifierNode, ObserverModifierNode {

    private var layer: GraphicsLayer? = null
    private var renderer: GlassSurfaceRenderer? = null
    private var coordinates: LayoutCoordinates? = null
    private var lastPosition = Offset.Unspecified

    override fun onAttach() {
        layer = requireGraphicsContext().createGraphicsLayer()
        updateRenderer()
        // Start observing lightDir and touchState so draw is invalidated
        // when the sensor updates or the user touches the glass.
        observeReads { readObservedState() }
    }

    /** Called by ObserverModifierNode when any observed state changes. */
    override fun onObservedReadsChanged() {
        invalidateDraw()
        // Re-register observation for the next change
        observeReads { readObservedState() }
    }

    /** Touch every snapshot state the draw depends on so ObserverModifierNode tracks them. */
    private fun readObservedState() {
        state.lightDir
        touchState?.pressAmount
        touchState?.pressOffset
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
        touchState: GlassTouchState?,
    ) {
        this.state = state
        this.cornerRadius = cornerRadius
        this.style = style
        this.shadow = shadow
        this.touchState = touchState
        updateRenderer()
        invalidateDraw()
    }

    private fun updateRenderer() {
        renderer = if (style.enableShader && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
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

        // Read touch state (triggers redraw when changed via snapshot observation)
        val tp = touchState?.pressAmount ?: 0f
        // Default to surface centre so the bulge is visible even if pointer
        // tracking hasn't fired yet (Offset.Zero would put it at top-left).
        val rawOff = touchState?.pressOffset ?: Offset.Zero
        val to = if (rawOff == Offset.Zero) Offset(w / 2f, h / 2f) else rawOff
        // Read sensor-driven light direction
        val ld = state.lightDir

        if (r != null && glassLayer != null && src != null && me != null &&
            src.isAttached && me.isAttached
        ) {
            // === TIER 1: Full AGSL shader (API 33+) ===
            drawShaderGlass(r, glassLayer, src, me, w, h, radius, ld, tp, to)
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            style.enableShader &&
            glassLayer != null && src != null && me != null &&
            src.isAttached && me.isAttached
        ) {
            // === TIER 2: RenderEffect GPU blur fallback (API 31-32) ===
            drawBlurFallback(glassLayer, src, me, w, h, radius)
        } else {
            // === TIER 3: Plain translucent fallback (API < 31) ===
            drawGlassSurfaceFallback(radius, style, shadow)
        }

        // The widget's own content (text, icons) stays sharp on top of the glass.
        drawContent()
    }

    @SuppressLint("NewApi")
    private fun ContentDrawScope.drawShaderGlass(
        r: GlassSurfaceRenderer,
        glassLayer: GraphicsLayer,
        src: LayoutCoordinates,
        me: LayoutCoordinates,
        w: Float,
        h: Float,
        radius: Float,
        lightDir: Offset,
        touchPress: Float,
        touchOffset: Offset,
    ) {
        // Where our top-left corner sits inside the source content.
        val origin = src.localPositionOf(me, Offset.Zero)
        // Dynamic margin: shadow-on surfaces need full reach, shadow-off
        // surfaces (tracks, bars) only need blur radius — much smaller layer.
        val blurMargin = style.resolvedBlur.toPx()
        val shadowMargin = if (shadow) SHADOW_MARGIN.toPx() else 0f
        val m = (maxOf(blurMargin, shadowMargin) + SAFETY.toPx()).roundToInt().coerceAtLeast(4)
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
            shadow = shadow,
            lightDirX = lightDir.x,
            lightDirY = lightDir.y,
            touchPress = touchPress,
            touchOffsetX = touchOffset.x,
            touchOffsetY = touchOffset.y,
        )
        translate(-m.toFloat(), -m.toFloat()) {
            drawLayer(glassLayer)
        }
    }

    /**
     * API 31-32 fallback: real GPU blur via [android.graphics.RenderEffect.createBlurEffect],
     * clipped to the glass shape. No refraction or rim light, but the backdrop
     * is genuinely blurred rather than just tinted.
     */
    @SuppressLint("NewApi")
    private fun ContentDrawScope.drawBlurFallback(
        glassLayer: GraphicsLayer,
        src: LayoutCoordinates,
        me: LayoutCoordinates,
        w: Float,
        h: Float,
        radius: Float,
    ) {
        val tint = style.tint
        val fill = (if (style.type == LiquidGlassType.Frosted) 0.20f else 0.10f) * tint.alpha

        // 1. Soft shadow (same stacked-rect approach as the plain fallback)
        if (shadow) {
            val offsetY = 8.dp.toPx()
            for (i in 0 until 5) {
                val grow = i * 3.dp.toPx()
                drawRoundRect(
                    color = Color.Black.copy(alpha = 0.045f),
                    topLeft = Offset(-grow, -grow + offsetY),
                    size = Size(w + grow * 2f, h + grow * 2f),
                    cornerRadius = CornerRadius(radius + grow)
                )
            }
        }

        // 2. Record source content into the layer (glass-sized)
        val origin = src.localPositionOf(me, Offset.Zero)
        val layerSize = IntSize(w.roundToInt().coerceAtLeast(1), h.roundToInt().coerceAtLeast(1))
        glassLayer.record(layerSize) {
            translate(-origin.x, -origin.y) {
                drawLayer(state.layer)
            }
        }

        // 3. Apply hardware-accelerated Gaussian blur
        val blurPx = style.resolvedBlur.toPx().coerceAtLeast(1f)
        glassLayer.renderEffect = android.graphics.RenderEffect
            .createBlurEffect(blurPx, blurPx, android.graphics.Shader.TileMode.CLAMP)
            .asComposeRenderEffect()

        // 4. Draw blurred content clipped to the glass rounded-rect
        val path = Path().apply {
            addRoundRect(RoundRect(0f, 0f, w, h, radius, radius))
        }
        drawContext.canvas.save()
        drawContext.canvas.clipPath(path)
        drawLayer(glassLayer)
        drawContext.canvas.restore()

        // 5. Tinted overlay
        drawRoundRect(
            color = tint.copy(alpha = fill),
            cornerRadius = CornerRadius(radius)
        )

        // 6. Rim highlight border
        drawRoundRect(
            brush = rimBrush(Offset.Zero, Size(w, h), tint, 0.45f),
            cornerRadius = CornerRadius(radius),
            style = Stroke(1.dp.toPx())
        )
    }
}
