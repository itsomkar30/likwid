package com.github.itsomkar30.liquidglass.core

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.GlobalPositionAwareModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.unit.toIntSize

/**
 * Connects the content that glass should see ([liquidGlassSource]) with the
 * glass surfaces drawn over it ([liquidGlass]). Create one per screen with
 * [rememberLiquidGlassState] and pass it to both.
 */
@Stable
public class LiquidGlassState internal constructor(
    /** The source content, recorded once per frame and replayed into every glass surface. */
    internal val layer: GraphicsLayer
) {
    internal var sourceCoordinates by mutableStateOf<LayoutCoordinates?>(null)

    /** Light direction for specular highlights; updated by the gravity sensor in [LiquidGlassHost]. */
    internal var lightDir by mutableStateOf(DEFAULT_LIGHT_DIR)
}

@Composable
public fun rememberLiquidGlassState(): LiquidGlassState {
    val layer = rememberGraphicsLayer()
    return remember(layer) { LiquidGlassState(layer) }
}

/**
 * Marks the content glass surfaces should refract and blur (your screen
 * background). It must be drawn BEFORE (earlier in z-order than) the surfaces
 * using [liquidGlass] with the same [state], e.g. as an earlier sibling.
 */
public fun Modifier.liquidGlassSource(state: LiquidGlassState): Modifier =
    this then LiquidGlassSourceElement(state)

internal data class LiquidGlassSourceElement(
    val state: LiquidGlassState
) : ModifierNodeElement<LiquidGlassSourceNode>() {
    override fun create() = LiquidGlassSourceNode(state)
    override fun update(node: LiquidGlassSourceNode) {
        node.state = state
    }
}

internal class LiquidGlassSourceNode(
    var state: LiquidGlassState
) : Modifier.Node(), DrawModifierNode, GlobalPositionAwareModifierNode {

    override fun ContentDrawScope.draw() {
        // IMPORTANT: this is the DrawScope.record(size) overload, not the
        // GraphicsLayer.record(density, ...) member. Only this one routes
        // drawContent() into the layer's canvas instead of the screen's.
        state.layer.record(size.toIntSize()) {
            this@draw.drawContent()
        }
        drawLayer(state.layer)
    }

    override fun onGloballyPositioned(coordinates: LayoutCoordinates) {
        state.sourceCoordinates = coordinates
    }

    override fun onDetach() {
        state.sourceCoordinates = null
    }
}
