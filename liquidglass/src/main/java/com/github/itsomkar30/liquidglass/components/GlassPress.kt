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
import androidx.compose.ui.semantics.Role

/** How much a disabled widget's content is faded. Applied to the content, never the glass. */
internal const val DISABLED_CONTENT_ALPHA = 0.45f

/**
 * Shared press behaviour for tappable glass widgets: the glass grows a little
 * while pressed (springy). Keeping it in one place makes every button feel the
 * same.
 *
 * Disabled widgets fade their CONTENT (see [DISABLED_CONTENT_ALPHA]), not the
 * glass: fading the glass layer forces an offscreen buffer that clips its
 * shadow into a visible rectangle.
 */
@Composable
internal fun Modifier.glassPress(enabled: Boolean, onClick: () -> Unit): Modifier {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val press by animateFloatAsState(
        targetValue = if (pressed) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.8f, stiffness = 350f),
        label = "glassPress"
    )
    return this
        .graphicsLayer {
            val scale = 1f + 0.06f * press
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            interactionSource = interaction,
            indication = null,
            enabled = enabled,
            role = Role.Button,
            onClick = onClick
        )
}
