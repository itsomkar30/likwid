package com.github.itsomkar30.liquidglass.internal

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.github.itsomkar30.liquidglass.core.LiquidGlassStyle
import com.github.itsomkar30.liquidglass.core.LiquidGlassType

/**
 * Fallback for one glass surface (API < 33, shader disabled, or the source
 * isn't ready yet): translucent tinted fill, soft shadow, lit border.
 * No refraction and no blur; shape and layout are identical.
 */
internal fun DrawScope.drawGlassSurfaceFallback(
    radius: Float,
    style: LiquidGlassStyle,
    shadow: Boolean
) {
    val tint = style.tint
    val fill = when (style.type) {
        LiquidGlassType.Frosted -> 0.34f
        LiquidGlassType.Clear -> 0.12f
        LiquidGlassType.Liquid -> 0.16f
    } * tint.alpha
    val corner = CornerRadius(radius)

    if (shadow) {
        val offsetY = 8.dp.toPx()
        for (i in 0 until 5) {
            val grow = i * 3.dp.toPx()
            drawRoundRect(
                color = Color.Black.copy(alpha = 0.045f),
                topLeft = Offset(-grow, -grow + offsetY),
                size = Size(size.width + grow * 2f, size.height + grow * 2f),
                cornerRadius = CornerRadius(radius + grow)
            )
        }
    }

    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(tint.copy(alpha = fill * 1.35f), tint.copy(alpha = fill * 0.75f)),
            startY = 0f,
            endY = size.height
        ),
        cornerRadius = corner
    )
    drawRoundRect(
        brush = rimBrush(Offset.Zero, size, tint, 0.55f),
        cornerRadius = corner,
        style = Stroke(1.dp.toPx())
    )
}
