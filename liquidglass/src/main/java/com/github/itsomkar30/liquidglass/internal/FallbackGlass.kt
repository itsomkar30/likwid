package com.github.itsomkar30.liquidglass.internal

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

// ============================================================================
// Fallback glass for devices below API 33 (no AGSL), or when the caller turns
// the shader off. Same geometry as the shader path, drawn with plain Compose:
// translucent tinted fill, soft shadow, light-catching hairline border.
// No refraction and no blur; the layout and behaviour are identical.
// Every new widget must ship a fallback like this one.
// ============================================================================

internal fun DrawScope.drawFallbackGlass(
    geo: NavBarGeometry,
    l: NavBarLayout,
    s: GlassSettings,
    press: Float
) {
    val tint = s.tint
    // Frosted needs a denser fill to imitate the blur it can't do.
    val barFill = (if (s.frosted) 0.34f else 0.16f) * tint.alpha
    val indFill = (if (s.frosted) 0.30f else 0.20f) * tint.alpha + 0.08f * press

    // ---- bar ----
    val barTopLeft = Offset(geo.barCx - geo.barHalfW, geo.barCy - geo.barHalfH)
    val barSize = Size(geo.barHalfW * 2f, geo.barHalfH * 2f)
    val barCorner = CornerRadius(geo.barRadius)

    if (!l.docked) {
        // soft shadow: a few stacked, growing, faint rounded rects
        val offsetY = 8.dp.toPx()
        for (i in 0 until 5) {
            val grow = i * 3.dp.toPx()
            drawRoundRect(
                color = Color.Black.copy(alpha = 0.045f),
                topLeft = Offset(barTopLeft.x - grow, barTopLeft.y - grow + offsetY),
                size = Size(barSize.width + grow * 2f, barSize.height + grow * 2f),
                cornerRadius = CornerRadius(geo.barRadius + grow)
            )
        }
    }

    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                tint.copy(alpha = barFill * 1.35f),
                tint.copy(alpha = barFill * 0.75f)
            ),
            startY = barTopLeft.y,
            endY = barTopLeft.y + barSize.height
        ),
        topLeft = barTopLeft,
        size = barSize,
        cornerRadius = barCorner
    )
    drawRoundRect(
        brush = rimBrush(barTopLeft, barSize, tint, 0.55f),
        topLeft = barTopLeft,
        size = barSize,
        cornerRadius = barCorner,
        style = Stroke(1.dp.toPx())
    )

    // ---- droplet ----
    val indTopLeft = Offset(geo.indCx - geo.indHalfW, geo.indCy - geo.indHalfH)
    val indSize = Size(geo.indHalfW * 2f, geo.indHalfH * 2f)
    val indCorner = CornerRadius(geo.indHalfH)

    drawRoundRect(
        color = Color.Black.copy(alpha = 0.05f + 0.07f * press),
        topLeft = Offset(indTopLeft.x, indTopLeft.y + (3.dp.toPx() + 3.dp.toPx() * press)),
        size = indSize,
        cornerRadius = indCorner
    )
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                tint.copy(alpha = (indFill * 1.5f).coerceAtMost(1f)),
                tint.copy(alpha = indFill * 0.6f)
            ),
            startY = indTopLeft.y,
            endY = indTopLeft.y + indSize.height
        ),
        topLeft = indTopLeft,
        size = indSize,
        cornerRadius = indCorner
    )
    drawRoundRect(
        brush = rimBrush(indTopLeft, indSize, tint, 0.8f),
        topLeft = indTopLeft,
        size = indSize,
        cornerRadius = indCorner,
        style = Stroke(1.dp.toPx())
    )
}

/** Bright on the lit (top-left) and opposite (bottom-right) edges, faint on the sides. */
internal fun rimBrush(topLeft: Offset, size: Size, tint: Color, peak: Float): Brush =
    Brush.linearGradient(
        colorStops = arrayOf(
            0f to Color.White.copy(alpha = peak),
            0.35f to tint.copy(alpha = 0.10f),
            0.65f to tint.copy(alpha = 0.10f),
            1f to Color.White.copy(alpha = peak * 0.55f)
        ),
        start = topLeft,
        end = Offset(topLeft.x + size.width, topLeft.y + size.height)
    )
