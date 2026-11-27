package com.github.itsomkar30.liquidglass.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.isUnspecified
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.github.itsomkar30.liquidglass.core.LiquidGlassState
import com.github.itsomkar30.liquidglass.core.LiquidGlassStyle
import com.github.itsomkar30.liquidglass.core.currentLiquidGlassStyle
import com.github.itsomkar30.liquidglass.core.requireLiquidGlassState
import com.github.itsomkar30.liquidglass.theme.GlassTheme
import kotlin.math.roundToInt

/**
 * Default dimensions for [GlassSlider].
 */
@Immutable
public object GlassSliderDefaults {

    /** Height of the slider track. */
    public val TrackHeight: Dp = 4.dp

    /** Diameter of the draggable thumb. */
    public val ThumbSize: Dp = 20.dp
}

/**
 * A slider with a glass track and a glass thumb.
 *
 * The track is a narrow pill-shaped [GlassSurface]. An active-track overlay is
 * drawn from the left edge up to the current thumb position. The thumb is a
 * circular [GlassSurface] that the user can drag horizontally.
 *
 * When [steps] is greater than zero the slider snaps to evenly-spaced discrete
 * values within the [valueRange].
 *
 * Must be placed inside a `LiquidGlassHost` (or be given an explicit [state]).
 *
 * @param value Current value of the slider in [valueRange].
 * @param onValueChange Called continuously as the user drags.
 * @param modifier Modifier applied to the outer layout.
 * @param enabled Whether the slider is interactive.
 * @param valueRange Allowed range; defaults to `0f..1f`.
 * @param steps Number of discrete steps. `0` means continuous.
 * @param onValueChangeFinished Called once when the drag gesture ends.
 * @param thumbColor Colour hint for the thumb overlay (reserved for future use).
 * @param activeTrackColor Colour of the filled portion of the track.
 *   Defaults to [GlassTheme.colorScheme.primary].
 * @param inactiveTrackColor Colour of the unfilled portion of the track
 *   (drawn behind the glass). Defaults to [Color.Unspecified] (no extra tint).
 * @param style Visual style of the glass.
 * @param state Liquid-glass state from the nearest host.
 */
@Composable
public fun GlassSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    steps: Int = 0,
    onValueChangeFinished: (() -> Unit)? = null,
    thumbColor: Color = Color.Unspecified,
    activeTrackColor: Color = Color.Unspecified,
    inactiveTrackColor: Color = Color.Unspecified,
    style: LiquidGlassStyle = currentLiquidGlassStyle(),
    state: LiquidGlassState = requireLiquidGlassState(),
) {
    val resolvedActiveColor =
        if (activeTrackColor.isUnspecified) GlassTheme.colorScheme.primary else activeTrackColor

    val density = LocalDensity.current
    val thumbSizePx = with(density) { GlassSliderDefaults.ThumbSize.toPx() }

    // Normalised fraction within the value range.
    val rangeMagnitude = valueRange.endInclusive - valueRange.start
    val fraction = if (rangeMagnitude > 0f) {
        ((value - valueRange.start) / rangeMagnitude).coerceIn(0f, 1f)
    } else {
        0f
    }

    // Animate the visual fraction for smooth snapping.
    val animatedFraction by animateFloatAsState(
        targetValue = fraction,
        animationSpec = spring(dampingRatio = 0.9f, stiffness = 600f),
        label = "sliderFraction",
    )

    // Track total width in pixels — updated by onSizeChanged.
    var trackWidthPx by remember { mutableFloatStateOf(0f) }

    val draggableState = rememberDraggableState { delta ->
        if (!enabled) return@rememberDraggableState
        val usableWidth = (trackWidthPx - thumbSizePx).coerceAtLeast(1f)
        val currentPx = fraction * usableWidth
        val newPx = (currentPx + delta).coerceIn(0f, usableWidth)
        val rawFraction = newPx / usableWidth
        val snapped = snapFraction(rawFraction, steps)
        val newValue = valueRange.start + snapped * rangeMagnitude
        onValueChange(newValue.coerceIn(valueRange.start, valueRange.endInclusive))
    }

    // Total height: at least the thumb diameter so it's easy to touch.
    val totalHeight = maxOf(GlassSliderDefaults.ThumbSize, GlassSliderDefaults.TrackHeight)

    Box(
        modifier = modifier
            .semantics {
                contentDescription = "Slider"
                stateDescription = "${(fraction * 100).toInt()} percent"
                progressBarRangeInfo = ProgressBarRangeInfo(fraction, 0f..1f)
            }
            .fillMaxWidth()
            .height(totalHeight)
            .alpha(if (enabled) 1f else DISABLED_CONTENT_ALPHA)
            .onSizeChanged { trackWidthPx = it.width.toFloat() },
        contentAlignment = Alignment.CenterStart,
    ) {
        // Track — narrow glass pill with active-track overlay.
        GlassSurface(
            modifier = Modifier
                .fillMaxWidth()
                .height(GlassSliderDefaults.TrackHeight)
                .drawBehind {
                    // Active (filled) portion.
                    val activeWidth = size.width * animatedFraction
                    val cornerRadiusPx = size.height / 2f
                    drawRoundRect(
                        color = resolvedActiveColor.copy(alpha = 0.6f),
                        topLeft = Offset.Zero,
                        size = Size(activeWidth, size.height),
                        cornerRadius = CornerRadius(cornerRadiusPx, cornerRadiusPx),
                    )
                },
            cornerRadius = Dp.Infinity,
            shadow = false,
            style = style,
            state = state,
        ) { /* track background */ }

        // Thumb — draggable glass circle.
        val usableWidthPx = (trackWidthPx - thumbSizePx).coerceAtLeast(0f)
        val thumbOffsetPx = usableWidthPx * animatedFraction

        GlassSurface(
            modifier = Modifier
                .size(GlassSliderDefaults.ThumbSize)
                .offset { IntOffset(x = thumbOffsetPx.roundToInt(), y = 0) }
                .draggable(
                    state = draggableState,
                    orientation = Orientation.Horizontal,
                    enabled = enabled,
                    onDragStopped = { onValueChangeFinished?.invoke() },
                ),
            cornerRadius = Dp.Infinity,
            shadow = true,
            style = style,
            state = state,
        ) { /* thumb */ }
    }
}

/**
 * Snaps a continuous [fraction] (0..1) to the nearest discrete step.
 *
 * When [steps] is 0 the fraction is returned unchanged (continuous mode).
 * Otherwise the fraction is quantised to `steps + 1` equally-spaced values.
 */
private fun snapFraction(fraction: Float, steps: Int): Float {
    if (steps <= 0) return fraction
    val intervals = steps + 1
    val stepFraction = 1f / intervals
    val snapped = (fraction / stepFraction).roundToInt() * stepFraction
    return snapped.coerceIn(0f, 1f)
}
