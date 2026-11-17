package com.github.itsomkar30.likwid

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.itsomkar30.liquidglass.navbar.DefaultLiquidNavItems
import com.github.itsomkar30.liquidglass.navbar.LiquidGlassNavBarDefaults
import com.github.itsomkar30.liquidglass.navbar.LiquidGlassNavBarHost
import com.github.itsomkar30.liquidglass.core.LiquidGlassType
import com.github.itsomkar30.liquidglass.navbar.LiquidNavBarStyle
import com.github.itsomkar30.likwid.ui.theme.LikwidTheme
import kotlin.math.roundToInt

// Sample app for the :liquidglass SDK. Nothing here is part of the SDK.

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            LikwidTheme {
                var selected by remember { mutableIntStateOf(0) }
                var glassType by remember { mutableStateOf(LiquidGlassType.Liquid) }
                var barStyle by remember { mutableStateOf(LiquidNavBarStyle.Floating) }
                // null = the glass type's default blur
                var blurDp by remember { mutableStateOf<Float?>(null) }
                var useShader by remember { mutableStateOf(true) }
                // 0 = nav bar, 1 = engine, 2 = widgets, 3 = component gallery
                var mode by remember { mutableIntStateOf(3) }

                Box(Modifier.fillMaxSize()) {
                    when (mode) {
                        0 -> {
                            LiquidGlassNavBarHost(
                                items = DefaultLiquidNavItems,
                                selectedIndex = selected,
                                onSelect = { selected = it },
                                glassType = glassType,
                                barStyle = barStyle,
                                blur = blurDp?.dp ?: Dp.Unspecified,
                                enableShader = useShader
                            ) {
                                Backdrop()
                            }

                            NavBarPlayground(
                                glassType = glassType,
                                onGlassType = { glassType = it; blurDp = null },
                                barStyle = barStyle,
                                onBarStyle = { barStyle = it },
                                useShader = useShader,
                                onUseShader = { useShader = it },
                                blurDp = blurDp ?: LiquidGlassNavBarDefaults.blurFor(glassType).value,
                                onBlur = { blurDp = it },
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .padding(top = 56.dp)
                            )
                        }
                        1 -> EngineSpike()
                        2 -> WidgetsDemo()
                        3 -> ComponentGallery()
                    }

                    // Screen switch, always on top
                    Row(
                        Modifier
                            .align(Alignment.TopStart)
                            .statusBarsPadding()
                            .padding(start = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChip(selected = mode == 0, onClick = { mode = 0 }, label = { Text("NavBar") })
                        FilterChip(selected = mode == 1, onClick = { mode = 1 }, label = { Text("Engine") })
                        FilterChip(selected = mode == 2, onClick = { mode = 2 }, label = { Text("Widgets") })
                        FilterChip(selected = mode == 3, onClick = { mode = 3 }, label = { Text("Gallery") })
                    }
                }
            }
        }
    }
}

// ============================================================================
// PLAYGROUND: live switches for the nav bar's public options
// ============================================================================

@Composable
private fun NavBarPlayground(
    glassType: LiquidGlassType,
    onGlassType: (LiquidGlassType) -> Unit,
    barStyle: LiquidNavBarStyle,
    onBarStyle: (LiquidNavBarStyle) -> Unit,
    useShader: Boolean,
    onUseShader: (Boolean) -> Unit,
    blurDp: Float,
    onBlur: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            LiquidGlassType.entries.forEach {
                FilterChip(
                    selected = glassType == it,
                    onClick = { onGlassType(it) },
                    label = { Text(it.name) }
                )
            }
            Spacer(Modifier.width(8.dp))
            LiquidNavBarStyle.entries.forEach {
                FilterChip(
                    selected = barStyle == it,
                    onClick = { onBarStyle(it) },
                    label = { Text(it.name) }
                )
            }
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Off = the simple look used on devices below API 33
            FilterChip(
                selected = !useShader,
                onClick = { onUseShader(!useShader) },
                label = { Text("Fallback") }
            )
            Text(
                "Blur ${blurDp.roundToInt()}dp",
                color = Color.White,
                fontSize = 13.sp,
                modifier = Modifier.width(72.dp)
            )
            Slider(
                value = blurDp,
                onValueChange = onBlur,
                valueRange = 0f..LiquidGlassNavBarDefaults.MaxBlur.value
            )
        }
    }
}

// ============================================================================
// BACKDROP
// Colourful content so the glass has something to refract.
// ============================================================================

@Composable
internal fun Backdrop() {
    Box(Modifier.fillMaxSize()) {
        Canvas(Modifier.fillMaxSize()) {
            val half = size.width / 2f

            drawRect(
                brush = Brush.verticalGradient(
                    listOf(Color(0xFF7CCFD3), Color(0xFF1B5FB8), Color(0xFF0B2A8A))
                ),
                size = Size(half, size.height)
            )
            drawRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(Color(0xFF020A38), Color(0xFF04206B), Color(0xFF0B86D0)),
                    startX = half,
                    endX = size.width
                ),
                topLeft = Offset(half, 0f),
                size = Size(half, size.height)
            )

            val stripeGap = 26.dp.toPx()
            var y = 0f
            while (y < size.height) {
                drawRect(
                    color = Color.White.copy(alpha = 0.035f),
                    topLeft = Offset(0f, y),
                    size = Size(size.width, 1.dp.toPx())
                )
                y += stripeGap
            }

            drawCircle(Color(0xFFFF8A3D), 34.dp.toPx(), Offset(size.width * 0.22f, size.height * 0.30f))
            drawCircle(Color(0xFFFF4F9A), 26.dp.toPx(), Offset(size.width * 0.80f, size.height * 0.68f))
            drawCircle(Color(0xFFFFE066), 20.dp.toPx(), Offset(size.width * 0.62f, size.height * 0.22f))
        }

        Text(
            text = "LIQUID\nGLASS",
            modifier = Modifier.align(Alignment.Center),
            color = Color.White.copy(alpha = 0.22f),
            fontSize = 72.sp,
            lineHeight = 76.sp,
            fontWeight = FontWeight.Black,
            textAlign = TextAlign.Center
        )
    }
}
