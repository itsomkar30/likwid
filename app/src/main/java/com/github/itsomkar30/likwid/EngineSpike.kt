package com.github.itsomkar30.likwid

import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.itsomkar30.liquidglass.core.LiquidGlassStyle
import com.github.itsomkar30.liquidglass.core.LiquidGlassType
import com.github.itsomkar30.liquidglass.core.liquidGlass
import com.github.itsomkar30.liquidglass.core.liquidGlassSource
import com.github.itsomkar30.liquidglass.core.rememberLiquidGlassState
import kotlin.math.roundToInt

/**
 * Engine spike: three glass surfaces made with Modifier.liquidGlass over one
 * shared source. Drag them around; the glass should refract what is under it
 * live. Sample-only, not part of the SDK.
 */
@Composable
internal fun EngineSpike(modifier: Modifier = Modifier) {
    val glass = rememberLiquidGlassState()
    var type by remember { mutableStateOf(LiquidGlassType.Liquid) }
    var useShader by remember { mutableStateOf(true) }
    val style = remember(type) { LiquidGlassStyle(type = type) }

    Box(modifier.fillMaxSize()) {
        // The content the glass sees. Must come before the glass surfaces.
        Box(Modifier.fillMaxSize().liquidGlassSource(glass)) {
            Backdrop()
        }

        DraggableGlass(
            initial = IntOffset(60, 700),
            width = 240,
            height = 130,
            corner = 32,
            glass = glass, style = style, useShader = useShader
        ) {
            Text("Glass card\ndrag me", color = Color.White, fontSize = 18.sp,
                fontWeight = FontWeight.Medium, textAlign = TextAlign.Center)
        }

        DraggableGlass(
            initial = IntOffset(520, 1500),
            width = 180,
            height = 64,
            corner = -1,   // pill
            glass = glass, style = style, useShader = useShader
        ) {
            Text("Button", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Medium)
        }

        DraggableGlass(
            initial = IntOffset(200, 1150),
            width = 96,
            height = 96,
            corner = -1,   // circle
            glass = glass, style = style, useShader = useShader
        ) {
            Text("●", color = Color.White, fontSize = 22.sp)
        }

        Row(
            Modifier
                .statusBarsPadding()
                .padding(top = 56.dp, start = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            LiquidGlassType.entries.forEach {
                FilterChip(
                    selected = type == it,
                    onClick = { type = it },
                    label = { Text(it.name) }
                )
            }
            FilterChip(
                selected = !useShader,
                onClick = { useShader = !useShader },
                label = { Text("Fallback") }
            )
        }
    }
}

@Composable
private fun DraggableGlass(
    initial: IntOffset,
    width: Int,
    height: Int,
    corner: Int,
    glass: com.github.itsomkar30.liquidglass.core.LiquidGlassState,
    style: LiquidGlassStyle,
    useShader: Boolean,
    content: @Composable () -> Unit
) {
    var offset by remember { mutableStateOf(initial) }
    Box(
        Modifier
            .offset { offset }
            .size(width.dp, height.dp)
            .liquidGlass(
                state = glass,
                cornerRadius = if (corner < 0) androidx.compose.ui.unit.Dp.Infinity else corner.dp,
                style = style,
                enableShader = useShader
            )
            .pointerInput(Unit) {
                detectDragGestures { change, drag ->
                    change.consume()
                    offset += IntOffset(drag.x.roundToInt(), drag.y.roundToInt())
                }
            },
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}
