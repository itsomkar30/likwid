package com.github.itsomkar30.liquidglass.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.github.itsomkar30.liquidglass.core.LiquidGlassState
import com.github.itsomkar30.liquidglass.core.LiquidGlassStyle
import com.github.itsomkar30.liquidglass.core.currentLiquidGlassStyle
import com.github.itsomkar30.liquidglass.core.requireLiquidGlassState
import com.github.itsomkar30.liquidglass.theme.GlassTheme
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Default dimensions for [GlassRangeSlider].
 */
@Immutable
public object GlassRangeSliderDefaults {

    /** Height of the slider track. */
    public val TrackHeight: Dp = 4.dp

    /** Diameter of each draggable thumb. */
    public val ThumbSize: Dp = 20.dp
}

/**
 * A dual-thumb range slider with a glass track and glass thumbs.
 *
 * The user can drag either thumb to adjust the start or end of the
 * selected range. An active-track overlay is drawn between the two
 * thumb positions. When [steps] is greater than zero the slider snaps
 * to evenly-spaced discrete values within the [valueRange].
 *
 * Must be placed inside a
 * [LiquidGlassHost][com.github.itsomkar30.liquidglass.core.LiquidGlassHost].
 *
 * ```
 * var range by remember { mutableStateOf(0.2f..0.8f) }
 * GlassRangeSlider(
 *     value = range,
 *     onValueChange = { range = it },
 * )
 * ```
 *
 * @param value Current selected range within [valueRange].
 * @param onValueChange Called continuously as either thumb is dragged.
 * @param modifier Modifier applied to the outer layout.
 * @param enabled Whether the slider is interactive.
 * @param valueRange Allowed range; defaults to `0f..1f`.
 * @param steps Number of discrete steps. `0` means continuous.
 * @param onValueChangeFinished Called once when a drag gesture ends.
 * @param activeTrackColor Colour of the filled portion between the two thumbs.
 *   Defaults to [GlassTheme.colorScheme.primary].
 * @param style Visual style of the glass.
 * @param state Liquid-glass state from the nearest host.
 */
@Composable
public fun GlassRangeSlider(
    value: ClosedFloatingPointRange<Float>,
    onValueChange: (ClosedFloatingPointRange<Float>) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    steps: Int = 0,
    onValueChangeFinished: (() -> Unit)? = null,
    activeTrackColor: Color = Color.Unspecified,
    style: LiquidGlassStyle = currentLiquidGlassStyle(),
    state: LiquidGlassState = requireLiquidGlassState(),
) {
    val resolvedActiveColor =
        if (activeTrackColor.isUnspecified) GlassTheme.colorScheme.primary else activeTrackColor

    val density = LocalDensity.current
    val thumbSizePx = with(density) { GlassRangeSliderDefaults.ThumbSize.toPx() }

    val rangeMagnitude = valueRange.endInclusive - valueRange.start

    // Normalised fractions for start and end thumbs.
    val startFraction = if (rangeMagnitude > 0f) {
        ((value.start - valueRange.start) / rangeMagnitude).coerceIn(0f, 1f)
    } else {
        0f
    }
    val endFraction = if (rangeMagnitude > 0f) {
        ((value.endInclusive - valueRange.start) / rangeMagnitude).coerceIn(0f, 1f)
    } else {
        0f
    }

    // Animate both fractions for smooth snapping.
    val animatedStartFraction by animateFloatAsState(
        targetValue = startFraction,
        animationSpec = spring(dampingRatio = 0.9f, stiffness = 600f),
        label = "rangeStart",
    )
    val animatedEndFraction by animateFloatAsState(
        targetValue = endFraction,
        animationSpec = spring(dampingRatio = 0.9f, stiffness = 600f),
        label = "rangeEnd",
    )

    // Track width in pixels.
    var trackWidthPx by remember { mutableFloatStateOf(0f) }

    // Which thumb is currently being dragged: 0 = start, 1 = end, -1 = none.
    var activeDragThumb by remember { mutableIntStateOf(-1) }

    val totalHeight = maxOf(GlassRangeSliderDefaults.ThumbSize, GlassRangeSliderDefaults.TrackHeight)

    Box(
        modifier = modifier
            .semantics { contentDescription = "Range slider" }
            .fillMaxWidth()
            .height(totalHeight)
            .alpha(if (enabled) 1f else DISABLED_CONTENT_ALPHA)
            .onSizeChanged { trackWidthPx = it.width.toFloat() }
            .pointerInput(enabled) {
                if (!enabled) return@pointerInput
                detectDragGestures(
                    onDragStart = { offset ->
                        // Determine which thumb is closest to the touch point.
                        val usable = (trackWidthPx - thumbSizePx).coerceAtLeast(1f)
                        val startPx = startFraction * usable + thumbSizePx / 2f
                        val endPx = endFraction * usable + thumbSizePx / 2f
                        val distToStart = abs(offset.x - startPx)
                        val distToEnd = abs(offset.x - endPx)
                        activeDragThumb = if (distToStart <= distToEnd) 0 else 1
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        val usable = (trackWidthPx - thumbSizePx).coerceAtLeast(1f)
                        val deltaFraction = dragAmount.x / usable

                        if (activeDragThumb == 0) {
                            // Dragging start thumb.
                            val newRaw = (startFraction + deltaFraction).coerceIn(0f, endFraction)
                            val snapped = snapRangeFraction(newRaw, steps)
                                .coerceAtMost(endFraction)
                            val newValue = valueRange.start + snapped * rangeMagnitude
                            onValueChange(
                                newValue.coerceIn(valueRange.start, value.endInclusive)..value.endInclusive,
                            )
                        } else {
                            // Dragging end thumb.
                            val newRaw = (endFraction + deltaFraction).coerceIn(startFraction, 1f)
                            val snapped = snapRangeFraction(newRaw, steps)
                                .coerceAtLeast(startFraction)
                            val newValue = valueRange.start + snapped * rangeMagnitude
                            onValueChange(
                                value.start..newValue.coerceIn(value.start, valueRange.endInclusive),
                            )
                        }
                    },
                    onDragEnd = {
                        activeDragThumb = -1
                        onValueChangeFinished?.invoke()
                    },
                    onDragCancel = {
                        activeDragThumb = -1
                    },
                )
            },
        contentAlignment = Alignment.CenterStart,
    ) {
        // Track — narrow glass pill with active-track overlay between thumbs.
        GlassSurface(
            modifier = Modifier
                .fillMaxWidth()
                .height(GlassRangeSliderDefaults.TrackHeight)
                .drawBehind {
                    // Active (filled) portion between the two thumbs.
                    val startX = size.width * animatedStartFraction
                    val endX = size.width * animatedEndFraction
                    val cornerRadiusPx = size.height / 2f
                    if (endX > startX) {
                        drawRoundRect(
                            color = resolvedActiveColor.copy(alpha = 0.6f),
                            topLeft = Offset(x = startX, y = 0f),
                            size = Size(width = endX - startX, height = size.height),
                            cornerRadius = CornerRadius(cornerRadiusPx, cornerRadiusPx),
                        )
                    }
                },
            cornerRadius = Dp.Infinity,
            shadow = false,
            style = style,
            state = state,
        ) { /* track background */ }

        // Start thumb.
        val usableWidthPx = (trackWidthPx - thumbSizePx).coerceAtLeast(0f)
        val startThumbOffsetPx = usableWidthPx * animatedStartFraction

        GlassSurface(
            modifier = Modifier
                .size(GlassRangeSliderDefaults.ThumbSize)
                .offset { IntOffset(x = startThumbOffsetPx.roundToInt(), y = 0) },
            cornerRadius = Dp.Infinity,
            shadow = true,
            style = style,
            state = state,
        ) { /* start thumb */ }

        // End thumb.
        val endThumbOffsetPx = usableWidthPx * animatedEndFraction

        GlassSurface(
            modifier = Modifier
                .size(GlassRangeSliderDefaults.ThumbSize)
                .offset { IntOffset(x = endThumbOffsetPx.roundToInt(), y = 0) },
            cornerRadius = Dp.Infinity,
            shadow = true,
            style = style,
            state = state,
        ) { /* end thumb */ }
    }
}

/**
 * Snaps a continuous [fraction] (0..1) to the nearest discrete step.
 *
 * When [steps] is 0 the fraction is returned unchanged (continuous mode).
 * Otherwise the fraction is quantised to `steps + 1` equally-spaced values.
 */
private fun snapRangeFraction(fraction: Float, steps: Int): Float {
    if (steps <= 0) return fraction
    val intervals = steps + 1
    val stepFraction = 1f / intervals
    val snapped = (fraction / stepFraction).roundToInt() * stepFraction
    return snapped.coerceIn(0f, 1f)
}
