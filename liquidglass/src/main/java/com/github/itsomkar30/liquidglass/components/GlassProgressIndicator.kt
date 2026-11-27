package com.github.itsomkar30.liquidglass.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.isUnspecified
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.github.itsomkar30.liquidglass.core.LiquidGlassState
import com.github.itsomkar30.liquidglass.core.LiquidGlassStyle
import com.github.itsomkar30.liquidglass.core.currentLiquidGlassStyle
import com.github.itsomkar30.liquidglass.core.requireLiquidGlassState
import com.github.itsomkar30.liquidglass.theme.GlassTheme

// ---------------------------------------------------------------------------
// Linear progress indicator
// ---------------------------------------------------------------------------

/**
 * Default dimensions for the linear progress indicators.
 */
@Immutable
public object GlassProgressDefaults {

    /** Height of the linear progress track and indicator. */
    public val TrackHeight: Dp = 4.dp

    /** Height of the linear progress indicator bar (same as track). */
    public val IndicatorHeight: Dp = 4.dp
}

/**
 * A determinate linear progress indicator with a glass track.
 *
 * The track is a pill-shaped [GlassSurface] and the filled portion is drawn as
 * a coloured overlay whose width is proportional to [progress].
 *
 * Must be placed inside a `LiquidGlassHost` (or be given an explicit [state]).
 *
 * @param progress Current progress in `0f..1f`.
 * @param modifier Modifier applied to the track surface.
 * @param trackColor Unused tint parameter reserved for future overlay colouring.
 * @param indicatorColor Colour of the filled bar.
 *   Defaults to [GlassTheme.colorScheme.primary].
 * @param cornerRadius Corner radius of the track pill. Defaults to [Dp.Infinity].
 * @param style Visual style of the glass.
 * @param state Liquid-glass state from the nearest host.
 */
@Composable
public fun GlassLinearProgressIndicator(
    progress: Float,
    modifier: Modifier = Modifier,
    trackColor: Color = Color.Unspecified,
    indicatorColor: Color = Color.Unspecified,
    cornerRadius: Dp = Dp.Infinity,
    style: LiquidGlassStyle = currentLiquidGlassStyle(),
    state: LiquidGlassState = requireLiquidGlassState(),
) {
    val resolvedIndicatorColor =
        if (indicatorColor.isUnspecified) GlassTheme.colorScheme.primary else indicatorColor

    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = spring(dampingRatio = 0.9f, stiffness = 600f),
        label = "linearProgress",
    )

    GlassSurface(
        modifier = modifier
            .semantics {
                progressBarRangeInfo = ProgressBarRangeInfo(progress.coerceIn(0f, 1f), 0f..1f)
            }
            .fillMaxWidth()
            .height(GlassProgressDefaults.TrackHeight)
            .drawBehind {
                val barWidth = size.width * animatedProgress
                val cr = size.height / 2f
                drawRoundRect(
                    color = resolvedIndicatorColor,
                    topLeft = Offset.Zero,
                    size = Size(barWidth, size.height),
                    cornerRadius = CornerRadius(cr, cr),
                )
            },
        cornerRadius = cornerRadius,
        shadow = false,
        style = style,
        state = state,
    ) { /* track background */ }
}

/**
 * An indeterminate linear progress indicator with a glass track.
 *
 * A short bar (30 % of the track width) slides continuously from left to right
 * using an infinite transition.
 *
 * @param modifier Modifier applied to the track surface.
 * @param trackColor Reserved for future overlay colouring.
 * @param indicatorColor Colour of the sliding bar.
 *   Defaults to [GlassTheme.colorScheme.primary].
 * @param cornerRadius Corner radius of the track pill. Defaults to [Dp.Infinity].
 * @param style Visual style of the glass.
 * @param state Liquid-glass state from the nearest host.
 */
@Composable
public fun GlassLinearProgressIndicator(
    modifier: Modifier = Modifier,
    trackColor: Color = Color.Unspecified,
    indicatorColor: Color = Color.Unspecified,
    cornerRadius: Dp = Dp.Infinity,
    style: LiquidGlassStyle = currentLiquidGlassStyle(),
    state: LiquidGlassState = requireLiquidGlassState(),
) {
    val resolvedIndicatorColor =
        if (indicatorColor.isUnspecified) GlassTheme.colorScheme.primary else indicatorColor

    val infiniteTransition = rememberInfiniteTransition(label = "linearIndeterminate")
    val offset by infiniteTransition.animateFloat(
        initialValue = -0.3f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500),
            repeatMode = RepeatMode.Restart,
        ),
        label = "linearIndeterminateOffset",
    )

    GlassSurface(
        modifier = modifier
            .semantics { progressBarRangeInfo = ProgressBarRangeInfo.Indeterminate }
            .fillMaxWidth()
            .height(GlassProgressDefaults.TrackHeight)
            .drawBehind {
                val barWidthFraction = 0.3f
                val barWidth = size.width * barWidthFraction
                val startX = offset * size.width
                val cr = size.height / 2f
                drawRoundRect(
                    color = resolvedIndicatorColor,
                    topLeft = Offset(startX, 0f),
                    size = Size(barWidth, size.height),
                    cornerRadius = CornerRadius(cr, cr),
                )
            },
        cornerRadius = cornerRadius,
        shadow = false,
        style = style,
        state = state,
    ) { /* track background */ }
}

// ---------------------------------------------------------------------------
// Circular progress indicator
// ---------------------------------------------------------------------------

/**
 * Default dimensions for the circular progress indicators.
 */
@Immutable
public object GlassCircularProgressDefaults {

    /** Default diameter of the circular indicator. */
    public val Size: Dp = 40.dp

    /** Default stroke width of the arcs. */
    public val StrokeWidth: Dp = 4.dp
}

/**
 * A determinate circular progress indicator.
 *
 * Draws two arcs inside a [Canvas]: a full-circle track and a foreground
 * arc whose sweep is proportional to [progress]. These are plain canvas
 * drawings and do **not** use [GlassSurface], so no glass backdrop is applied.
 * Colours come from [GlassTheme] by default.
 *
 * @param progress Current progress in `0f..1f`.
 * @param modifier Modifier applied to the canvas.
 * @param color Colour of the progress arc.
 *   Defaults to [GlassTheme.colorScheme.primary].
 * @param strokeWidth Width of both the track and indicator arcs.
 * @param trackColor Colour of the background track arc.
 *   Defaults to [GlassTheme.colorScheme.onSurface] at 20 % opacity.
 */
@Composable
public fun GlassCircularProgressIndicator(
    progress: Float,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    strokeWidth: Dp = GlassCircularProgressDefaults.StrokeWidth,
    trackColor: Color = Color.Unspecified,
) {
    val resolvedColor =
        if (color.isUnspecified) GlassTheme.colorScheme.primary else color
    val resolvedTrackColor =
        if (trackColor.isUnspecified) GlassTheme.colorScheme.onSurface.copy(alpha = 0.2f) else trackColor

    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = spring(dampingRatio = 0.9f, stiffness = 600f),
        label = "circularProgress",
    )

    Canvas(
        modifier = modifier
            .semantics {
                progressBarRangeInfo = ProgressBarRangeInfo(progress.coerceIn(0f, 1f), 0f..1f)
            }
            .size(GlassCircularProgressDefaults.Size),
    ) {
        val strokePx = strokeWidth.toPx()
        val arcSize = Size(size.width - strokePx, size.height - strokePx)
        val topLeft = Offset(strokePx / 2f, strokePx / 2f)

        // Track arc (full circle).
        drawArc(
            color = resolvedTrackColor,
            startAngle = 0f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokePx, cap = StrokeCap.Round),
        )

        // Indicator arc.
        drawArc(
            color = resolvedColor,
            startAngle = -90f,
            sweepAngle = animatedProgress * 360f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokePx, cap = StrokeCap.Round),
        )
    }
}

/**
 * An indeterminate circular progress indicator.
 *
 * Continuously rotates the indicator arc while oscillating its sweep angle,
 * creating a "tail-chasing" effect similar to common loading spinners.
 *
 * @param modifier Modifier applied to the canvas.
 * @param color Colour of the progress arc.
 *   Defaults to [GlassTheme.colorScheme.primary].
 * @param strokeWidth Width of the indicator arc.
 */
@Composable
public fun GlassCircularProgressIndicator(
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    strokeWidth: Dp = GlassCircularProgressDefaults.StrokeWidth,
) {
    val resolvedColor =
        if (color.isUnspecified) GlassTheme.colorScheme.primary else color

    val infiniteTransition = rememberInfiniteTransition(label = "circularIndeterminate")

    // Continuous rotation.
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200),
            repeatMode = RepeatMode.Restart,
        ),
        label = "circularRotation",
    )

    // Oscillating sweep angle.
    val sweep by infiniteTransition.animateFloat(
        initialValue = 30f,
        targetValue = 300f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 800),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "circularSweep",
    )

    Canvas(
        modifier = modifier
            .semantics { progressBarRangeInfo = ProgressBarRangeInfo.Indeterminate }
            .size(GlassCircularProgressDefaults.Size),
    ) {
        val strokePx = strokeWidth.toPx()
        val arcSize = Size(size.width - strokePx, size.height - strokePx)
        val topLeft = Offset(strokePx / 2f, strokePx / 2f)

        drawArc(
            color = resolvedColor,
            startAngle = rotation - 90f,
            sweepAngle = sweep,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokePx, cap = StrokeCap.Round),
        )
    }
}
