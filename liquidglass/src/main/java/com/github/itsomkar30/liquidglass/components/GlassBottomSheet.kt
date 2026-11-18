package com.github.itsomkar30.liquidglass.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.isUnspecified
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.github.itsomkar30.liquidglass.core.LiquidGlassState
import com.github.itsomkar30.liquidglass.core.LiquidGlassStyle
import com.github.itsomkar30.liquidglass.core.currentLiquidGlassStyle
import com.github.itsomkar30.liquidglass.core.requireLiquidGlassState
import com.github.itsomkar30.liquidglass.theme.GlassTheme

/**
 * Default values for [GlassBottomSheet].
 */
@Immutable
public object GlassBottomSheetDefaults {

    /** Default corner radius for the sheet surface. */
    public val CornerRadius: Dp = 32.dp

    /** Default scrim colour behind the sheet. */
    public val ScrimColor: Color = Color.Black.copy(alpha = 0.6f)

    /** Width of the drag handle indicator. */
    public val DragHandleWidth: Dp = 32.dp

    /** Height of the drag handle indicator. */
    public val DragHandleHeight: Dp = 4.dp
}

/**
 * An in-composition bottom sheet overlay with a glass surface.
 *
 * Because the glass effect only works within the same composition tree as
 * [LiquidGlassHost][com.github.itsomkar30.liquidglass.core.LiquidGlassHost],
 * this sheet renders as a fullscreen overlay with a scrim and a
 * bottom-aligned glass surface **inside** the host, rather than in a
 * separate window.
 *
 * The sheet slides up from the bottom of the screen with a spring animation
 * and can be dragged downward to dismiss. A small drag handle is drawn at the
 * top of the sheet.
 *
 * ```
 * var showSheet by remember { mutableStateOf(false) }
 *
 * // Inside LiquidGlassHost content:
 * GlassBottomSheet(
 *     visible = showSheet,
 *     onDismissRequest = { showSheet = false },
 * ) {
 *     BasicText("Sheet content goes here.")
 * }
 * ```
 *
 * @param visible Whether the sheet is shown.
 * @param onDismissRequest Called when the scrim is tapped or the sheet is
 *   dragged past the dismiss threshold.
 * @param modifier Modifier applied to the glass surface.
 * @param cornerRadius Corner radius of the glass surface. Applied to all
 *   corners; the bottom corners are hidden at the screen edge.
 * @param scrimColor Colour of the full-screen scrim behind the sheet.
 * @param style Visual style of the glass.
 * @param state Liquid-glass state from the nearest host.
 * @param content Content laid out in a [Column] inside the glass surface.
 */
@Composable
public fun GlassBottomSheet(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = GlassBottomSheetDefaults.CornerRadius,
    scrimColor: Color = Color.Unspecified,
    style: LiquidGlassStyle = currentLiquidGlassStyle(),
    state: LiquidGlassState = requireLiquidGlassState(),
    content: @Composable ColumnScope.() -> Unit,
) {
    val resolvedScrimColor =
        if (scrimColor.isUnspecified) GlassBottomSheetDefaults.ScrimColor else scrimColor

    val density = LocalDensity.current
    val dismissThresholdPx = with(density) { 100.dp.toPx() }

    // Track whether the overlay should remain in composition while animating out.
    var showOverlay by remember { mutableStateOf(visible) }
    if (visible) {
        showOverlay = true
    }

    // Sheet height in pixels (measured after layout).
    var sheetHeightPx by remember { mutableFloatStateOf(0f) }

    // Cumulative drag offset while the user is dragging.
    var dragOffsetPx by remember { mutableFloatStateOf(0f) }

    val offsetFraction by animateFloatAsState(
        targetValue = if (visible) 0f else 1f,
        animationSpec = spring(dampingRatio = 0.9f, stiffness = 300f),
        label = "sheetOffset",
        finishedListener = { value ->
            if (value == 1f) {
                showOverlay = false
            }
        },
    )

    val scrimAlpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.9f, stiffness = 300f),
        label = "sheetScrim",
    )

    if (!showOverlay) return

    val draggableState = rememberDraggableState { delta ->
        // Only allow dragging downward (positive delta).
        dragOffsetPx = (dragOffsetPx + delta).coerceAtLeast(0f)
    }

    val handleColor = GlassTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.BottomCenter,
    ) {
        // Scrim
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = scrimAlpha }
                .background(resolvedScrimColor)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismissRequest,
                ),
        )

        // Glass sheet surface
        GlassSurface(
            modifier = modifier
                .semantics { paneTitle = "Bottom sheet" }
                .fillMaxWidth()
                .onSizeChanged { sheetHeightPx = it.height.toFloat() }
                .graphicsLayer {
                    translationY = offsetFraction * sheetHeightPx + dragOffsetPx
                }
                .draggable(
                    state = draggableState,
                    orientation = Orientation.Vertical,
                    onDragStopped = {
                        if (dragOffsetPx > dismissThresholdPx) {
                            dragOffsetPx = 0f
                            onDismissRequest()
                        } else {
                            dragOffsetPx = 0f
                        }
                    },
                )
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                ),
            cornerRadius = cornerRadius,
            style = style,
            state = state,
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // Drag handle
                Spacer(Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .width(GlassBottomSheetDefaults.DragHandleWidth)
                        .height(GlassBottomSheetDefaults.DragHandleHeight)
                        .clip(RoundedCornerShape(50))
                        .background(handleColor),
                )
                Spacer(Modifier.height(8.dp))

                // User content
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 16.dp),
                    content = content,
                )
            }
        }
    }
}
