package com.github.itsomkar30.likwid

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.itsomkar30.liquidglass.components.GlassButton
import com.github.itsomkar30.liquidglass.components.GlassIconButton
import com.github.itsomkar30.liquidglass.components.GlassSurface
import com.github.itsomkar30.liquidglass.components.GlassTopBar
import com.github.itsomkar30.liquidglass.core.LiquidGlassHost
import com.github.itsomkar30.liquidglass.core.LiquidGlassStyle
import com.github.itsomkar30.liquidglass.core.LiquidGlassType

/**
 * Gallery for the glass widgets (GlassTopBar, GlassSurface, GlassButton,
 * GlassIconButton). The background scrolls, so you can watch the glass
 * refract moving content. Sample-only, not part of the SDK.
 */
@Composable
internal fun WidgetsDemo(modifier: Modifier = Modifier) {
    var type by remember { mutableStateOf(LiquidGlassType.Liquid) }
    var useShader by remember { mutableStateOf(true) }
    var taps by remember { mutableIntStateOf(0) }
    val style = remember(type, useShader) { LiquidGlassStyle(type = type, enableShader = useShader) }

    LiquidGlassHost(
        modifier = modifier,
        style = style,
        background = { ScrollingBackground() }
    ) {
        GlassTopBar(
            title = "Liquid Glass",
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 56.dp),   // below the sample's screen-switch chips
            navigationIcon = { Glyph("‹", 26) },
            actions = { Glyph("⋯", 22) }
        )

        Column(
            Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            GlassSurface(Modifier.size(260.dp, 130.dp), cornerRadius = 32.dp) {
                BasicText(
                    "GlassSurface",
                    style = TextStyle(Color.White, 20.sp, FontWeight.SemiBold)
                )
            }
            GlassButton(text = "Tapped $taps", onClick = { taps++ })
            GlassButton(text = "Disabled", onClick = { }, enabled = false)
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                GlassIconButton(onClick = { taps++ }) { Glyph("♥", 20) }
                GlassIconButton(onClick = { taps++ }) { Glyph("★", 20) }
                GlassIconButton(onClick = { taps++ }) { Glyph("＋", 22) }
            }
        }

        Row(
            Modifier
                .align(Alignment.BottomStart)
                .padding(start = 16.dp, bottom = 32.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            LiquidGlassType.entries.forEach {
                FilterChip(selected = type == it, onClick = { type = it }, label = { Text(it.name) })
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
private fun Glyph(text: String, size: Int) {
    BasicText(text, style = TextStyle(Color.White, size.sp, FontWeight.Medium))
}

/** Long, colourful, scrollable content so there is always detail behind the glass. */
@Composable
private fun ScrollingBackground() {
    val colors = listOf(
        Color(0xFFFF8A3D), Color(0xFF7CCFD3), Color(0xFFFF4F9A),
        Color(0xFF7B61FF), Color(0xFFFFE066), Color(0xFF2EC4B6)
    )
    Column(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF0B2A8A), Color(0xFF1B5FB8), Color(0xFF020A38))))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 120.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        repeat(14) { i ->
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(colors[i % colors.size]),
                contentAlignment = Alignment.CenterStart
            ) {
                BasicText(
                    "Card ${i + 1}",
                    modifier = Modifier.padding(start = 20.dp),
                    style = TextStyle(Color.White.copy(alpha = 0.9f), 28.sp, FontWeight.Bold)
                )
            }
        }
    }
}
