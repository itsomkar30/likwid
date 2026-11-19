package com.github.itsomkar30.liquidglass.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import com.github.itsomkar30.liquidglass.core.GlassTouchState

/** How much a disabled widget's content is faded. Applied to the content, never the glass. */
internal const val DISABLED_CONTENT_ALPHA = 0.45f

/**
 * Shared press behaviour for tappable glass widgets: the glass grows a little
 * while pressed (springy). Keeping it in one place makes every button feel the
 * same.
 *
 * When a [touchState] is provided the modifier also tracks the press position
 * so the AGSL shader can produce a localised Gaussian bulge at the touch point.
 *
 * Disabled widgets fade their CONTENT (see [DISABLED_CONTENT_ALPHA]), not the
 * glass: fading the glass layer forces an offscreen buffer that clips its
 * shadow into a visible rectangle.
 */
@Composable
internal fun Modifier.glassPress(
    enabled: Boolean,
    onClick: () -> Unit,
    touchState: GlassTouchState? = null,
): Modifier {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val press by animateFloatAsState(
        targetValue = if (pressed) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.8f, stiffness = 350f),
        label = "glassPress"
    )
    // Push the animated press amount to the shared state so the shader reads it.
    touchState?.pressAmount = press

    return this
        .graphicsLayer {
            val scale = 1f + 0.06f * press
            scaleX = scale
            scaleY = scale
        }
        .then(
            if (touchState != null) {
                // Track pointer position on the Initial pass without consuming,
                // so the clickable handler below still fires normally.
                Modifier.pointerInput(Unit) {
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent(PointerEventPass.Initial)
                            event.changes.firstOrNull()?.let { change ->
                                if (change.pressed) touchState.pressOffset = change.position
                            }
                        }
                    }
                }
            } else {
                Modifier
            }
        )
        .clickable(
            interactionSource = interaction,
            indication = null,
            enabled = enabled,
            role = Role.Button,
            onClick = onClick
        )
}
