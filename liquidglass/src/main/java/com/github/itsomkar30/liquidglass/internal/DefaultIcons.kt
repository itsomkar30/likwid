package com.github.itsomkar30.liquidglass.internal

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

// ============================================================================
// ICONS (drawn on a 24x24 grid so no icon library is required)
// ============================================================================

@Composable
internal fun NavHomeIcon(tint: Color) {
    Canvas(Modifier.size(26.dp)) {
        val s = size.width / 24f
        val path = Path().apply {
            moveTo(3.5f * s, 11f * s); lineTo(12f * s, 4f * s); lineTo(20.5f * s, 11f * s)
            moveTo(6f * s, 9.5f * s); lineTo(6f * s, 19.5f * s); lineTo(10f * s, 19.5f * s)
            lineTo(10f * s, 14f * s); lineTo(14f * s, 14f * s); lineTo(14f * s, 19.5f * s)
            lineTo(18f * s, 19.5f * s); lineTo(18f * s, 9.5f * s)
        }
        drawPath(path, tint, style = Stroke(1.9f * s, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
internal fun NavSearchIcon(tint: Color) {
    Canvas(Modifier.size(26.dp)) {
        val s = size.width / 24f
        val stroke = 1.9f * s
        drawCircle(tint, radius = 6.5f * s, center = Offset(10.5f * s, 10.5f * s), style = Stroke(stroke))
        drawLine(
            tint, Offset(15.4f * s, 15.4f * s), Offset(20f * s, 20f * s),
            strokeWidth = stroke, cap = StrokeCap.Round
        )
    }
}

@Composable
internal fun NavHeartIcon(tint: Color) {
    Canvas(Modifier.size(26.dp)) {
        val s = size.width / 24f
        val path = Path().apply {
            moveTo(12f * s, 20.5f * s)
            cubicTo(4f * s, 15f * s, 3f * s, 11.5f * s, 3f * s, 8.5f * s)
            cubicTo(3f * s, 5.8f * s, 5f * s, 4f * s, 7.3f * s, 4f * s)
            cubicTo(9.3f * s, 4f * s, 11f * s, 5.2f * s, 12f * s, 7.2f * s)
            cubicTo(13f * s, 5.2f * s, 14.7f * s, 4f * s, 16.7f * s, 4f * s)
            cubicTo(19f * s, 4f * s, 21f * s, 5.8f * s, 21f * s, 8.5f * s)
            cubicTo(21f * s, 11.5f * s, 20f * s, 15f * s, 12f * s, 20.5f * s)
            close()
        }
        drawPath(path, tint, style = Stroke(1.9f * s, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
internal fun NavProfileIcon(tint: Color) {
    Canvas(Modifier.size(26.dp)) {
        val s = size.width / 24f
        val stroke = 1.9f * s
        drawCircle(tint, radius = 3.7f * s, center = Offset(12f * s, 8f * s), style = Stroke(stroke))
        val path = Path().apply {
            moveTo(4.8f * s, 20f * s)
            cubicTo(5.5f * s, 15.5f * s, 8.5f * s, 14f * s, 12f * s, 14f * s)
            cubicTo(15.5f * s, 14f * s, 18.5f * s, 15.5f * s, 19.2f * s, 20f * s)
        }
        drawPath(path, tint, style = Stroke(stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}