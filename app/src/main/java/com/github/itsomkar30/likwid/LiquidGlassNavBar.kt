package com.github.itsomkar30.likwid

import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.sign

// ============================================================================
// LIQUID GLASS NAV BAR  (AGSL, API 33+)
//
// Two SDF shapes are shaded in one pass:
//   • the bar       – wide pill, refracts the backdrop
//   • the indicator – smaller pill (selected tab), refracts the backdrop AND
//                     the bar's own refraction. It grows into a clear lens
//                     while pressed and stretches while it travels.
// ============================================================================

private const val NAV_SHADER_SRC = """
    uniform shader content;

    uniform float2 resolution;
    uniform float2 barCenter;
    uniform float2 barHalf;
    uniform float2 indCenter;
    uniform float2 indHalf;
    uniform float  px;
    uniform float  press;

    float sdRoundedBox(float2 p, float2 b, float r) {
        float2 q = abs(p) - (b - float2(r));
        return length(max(q, float2(0.0))) + min(max(q.x, q.y), 0.0) - r;
    }

    float2 sdfNormal(float2 p, float2 b, float r) {
        float e = 1.0;
        float dx = sdRoundedBox(p + float2(e, 0.0), b, r) - sdRoundedBox(p - float2(e, 0.0), b, r);
        float dy = sdRoundedBox(p + float2(0.0, e), b, r) - sdRoundedBox(p - float2(0.0, e), b, r);
        float2 g = float2(dx, dy);
        float l = length(g);
        return l > 1e-4 ? g / l : float2(0.0);
    }

    float3 tap(float2 p) {
        float2 safeP = clamp(p, float2(0.5), resolution - float2(0.5));
        return float3(content.eval(safeP).rgb);
    }

    float3 blur5(float2 p, float r) {
        float3 s = tap(p) * 0.50;
        s += tap(p + float2(r, 0.0)) * 0.125;
        s += tap(p - float2(r, 0.0)) * 0.125;
        s += tap(p + float2(0.0, r)) * 0.125;
        s += tap(p - float2(0.0, r)) * 0.125;
        return s;
    }

    // Where this pixel should read the backdrop from (edge refraction).
    float2 refractedPoint(float2 frag, float2 c, float2 hs, float bevel,
                          float strength, float scale,
                          out float lens, out float2 n) {
        float2 p = frag - c;
        float depth = max(-sdRoundedBox(p, hs, hs.y), 0.0);
        float k = 1.0 - smoothstep(0.0, bevel, depth);
        lens = k * k * (3.0 - 2.0 * k);
        n = sdfNormal(p, hs, hs.y);
        return c + p * scale - n * (lens * bevel * strength);
    }

    // Chromatic dispersion + light diffusion.
    float3 glassSample(float2 uv, float2 n, float lens) {
        float chroma = lens * 0.8 * px;
        float3 sep;
        sep.r = tap(uv - n * chroma).r;
        sep.g = tap(uv).g;
        sep.b = tap(uv + n * chroma).b;
        float3 diff = blur5(uv, mix(0.35 * px, 1.15 * px, lens));
        return mix(diff, sep, 0.30 * lens);
    }

    // Directional rim light, secondary cool light, top reflection, bevel band.
    float3 addHighlights(float3 glass, float2 p, float2 hs, float depth,
                         float bevel, float2 n, float amount) {
        float band = (depth - bevel * 0.32) / (bevel * 0.16);
        glass *= 1.0 - 0.035 * exp(-band * band);

        float2 L1 = normalize(float2(-0.65, -0.76));
        float2 L2 = normalize(float2(0.72, 0.68));
        float spec1 = pow(max(dot(n, L1), 0.0), 4.0);
        float spec2 = pow(max(dot(n, L2), 0.0), 6.0);
        float rim = 1.0 - smoothstep(0.0, 2.0 * px, depth);

        glass += float3(1.0, 0.98, 0.94) * rim * (0.07 + 0.24 * spec1) * amount;
        glass += float3(0.48, 0.67, 1.0) * rim * (0.06 * spec2) * amount;

        float tw = max(hs.y * 0.16, px);
        float tp = (p.y + hs.y * 0.70) / tw;
        float topFade = 1.0 - smoothstep(hs.x * 0.62, hs.x, abs(p.x));
        glass += float3(1.0, 0.99, 0.96) * exp(-tp * tp) * topFade * 0.045 * amount;
        return glass;
    }

    half4 main(float2 fragCoord) {
        float2 pb = fragCoord - barCenter;
        float2 pi = fragCoord - indCenter;
        float rb = barHalf.y;
        float ri = indHalf.y;

        float dBar = sdRoundedBox(pb, barHalf, rb);
        float dInd = sdRoundedBox(pi, indHalf, ri);

        if (min(dBar, dInd) > 30.0 * px) return content.eval(fragCoord);

        // Bar drop shadow
        float shadowBar = 1.0 - smoothstep(
            -2.0 * px, 20.0 * px,
            sdRoundedBox(pb - float2(0.0, 8.0 * px), barHalf, rb));
        float3 bg = tap(fragCoord) * (1.0 - 0.22 * shadowBar);

        float covBar = 1.0 - smoothstep(-0.65 * px, 0.65 * px, dBar);
        float covInd = 1.0 - smoothstep(-0.65 * px, 0.65 * px, dInd);

        // ---------------- BAR ----------------
        float2 uvB = fragCoord;
        float3 barGlass = bg;

        if (covBar > 0.001) {
            float bevelB = max(barHalf.y * 0.65, 8.0 * px);
            float lensB = 0.0;
            float2 nB = float2(0.0);
            uvB = refractedPoint(fragCoord, barCenter, barHalf, bevelB, 0.34, 1.0, lensB, nB);

            float3 g = glassSample(uvB, nB, lensB);
            g = mix(g, float3(0.92, 0.965, 1.0), 0.045);
            g = addHighlights(g, pb, barHalf, max(-dBar, 0.0), bevelB, nB, 1.0);
            barGlass = g;
        }

        float3 base = mix(bg, barGlass, covBar);

        // Soft shadow the indicator casts on the bar (stronger while lifted)
        float shadowInd = 1.0 - smoothstep(
            -2.0 * px, 12.0 * px,
            sdRoundedBox(pi - float2(0.0, (3.0 + 4.0 * press) * px), indHalf, ri));
        base *= 1.0 - (0.05 + 0.15 * press) * shadowInd * mix(press, 1.0, covBar);

        float3 result = base;

        // ---------------- INDICATOR ----------------
        if (covInd > 0.001) {
            float bevelI = max(indHalf.y * 0.7, 8.0 * px);
            float lensI = 0.0;
            float2 nI = float2(0.0);
            float scaleI = 0.985 - 0.085 * press;   // magnifies when pressed
            float2 uvI = refractedPoint(fragCoord, indCenter, indHalf, bevelI,
                                        0.30 + 0.22 * press, scaleI, lensI, nI);

            // Look through the bar's own refraction too
            uvI += (uvB - fragCoord) * covBar;

            float3 ind = glassSample(uvI, nI, lensI);
            ind = mix(ind, float3(0.92, 0.965, 1.0), 0.045);
            ind = mix(ind, float3(1.0), 0.13 * (1.0 - press)); // resting: soft bright capsule
            ind = addHighlights(ind, pi, indHalf, max(-dInd, 0.0), bevelI, nI, 0.85 + 0.6 * press);

            result = mix(base, ind, covInd);
        }

        return half4(half3(clamp(result, float3(0.0), float3(1.0))), 1.0);
    }
"""

// ============================================================================
// PUBLIC API
// ============================================================================

data class LiquidNavItem(
    val label: String,
    val icon: @Composable (tint: Color) -> Unit
)

val DefaultLiquidNavItems = listOf(
    LiquidNavItem("Home") { NavHomeIcon(it) },
    LiquidNavItem("Search") { NavSearchIcon(it) },
    LiquidNavItem("Favorites") { NavHeartIcon(it) },
    LiquidNavItem("Profile") { NavProfileIcon(it) },
)

/**
 * Draws [backdrop] full-screen and floats an iOS-style liquid glass tab bar
 * above it. The bar refracts whatever the backdrop is showing.
 * Tap a tab, or press and drag the lens across the bar.
 */
@Composable
fun LiquidGlassNavBarHost(
    items: List<LiquidNavItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    maxBarWidth: Dp = 380.dp,
    backdrop: @Composable () -> Unit
) {
    val shader = remember { RuntimeShader(NAV_SHADER_SRC) }
    val currentOnSelect by rememberUpdatedState(onSelect)

    BoxWithConstraints(modifier.fillMaxSize()) {
        val density = LocalDensity.current

        val barH = 64.dp
        val bottomMargin = 18.dp
        val barW = minOf(maxWidth - 32.dp, maxBarWidth)

        val barWpx = with(density) { barW.toPx() }
        val barHpx = with(density) { barH.toPx() }
        val bottomMarginPx = with(density) { bottomMargin.toPx() }
        val bottomInsetPx = WindowInsets.navigationBars.getBottom(density)

        val itemWpx = barWpx / items.size
        val minX = itemWpx / 2f
        val maxX = barWpx - itemWpx / 2f

        // ---- interaction state (x is in bar-local pixels) ----
        var dragX by remember { mutableStateOf<Float?>(null) }
        var pressed by remember { mutableStateOf(false) }

        val restX = itemWpx * (selectedIndex + 0.5f)
        val targetX = dragX ?: restX

        // Spring-follow: the lag behind the target is what stretches the blob.
        val animX by animateFloatAsState(
            targetValue = targetX,
            animationSpec = spring(dampingRatio = 0.72f, stiffness = 420f),
            label = "indicatorX"
        )
        val press by animateFloatAsState(
            targetValue = if (pressed) 1f else 0f,
            animationSpec = spring(dampingRatio = 0.8f, stiffness = 350f),
            label = "indicatorPress"
        )

        val activeIndex = ((dragX ?: restX) / itemWpx).toInt().coerceIn(0, items.lastIndex)

        // ================= LAYER 1: BACKDROP + GLASS SHADER =================
        Box(
            Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val cx = size.width / 2f
                    val cy = size.height - bottomInsetPx - bottomMarginPx - barHpx / 2f
                    val barLeft = cx - barWpx / 2f

                    val remaining = targetX - animX
                    val maxStretch = 16.dp.toPx()
                    val stretch = min(abs(remaining) * 0.30f, maxStretch)
                    val dir = sign(remaining)

                    val baseHalfW = (itemWpx - 8.dp.toPx()) / 2f
                    val baseHalfH = (barHpx - 10.dp.toPx()) / 2f
                    val indHalfW = baseHalfW * (1f + 0.08f * press) + stretch * 0.5f
                    val indHalfH = baseHalfH * (1f + 0.20f * press) *
                            (1f - 0.06f * stretch / maxStretch)
                    val indCx = barLeft + animX + dir * stretch * 0.25f

                    shader.setFloatUniform("resolution", size.width, size.height)
                    shader.setFloatUniform("barCenter", cx, cy)
                    shader.setFloatUniform("barHalf", barWpx / 2f, barHpx / 2f)
                    shader.setFloatUniform("indCenter", indCx, cy)
                    shader.setFloatUniform("indHalf", indHalfW, indHalfH)
                    shader.setFloatUniform("px", 1.dp.toPx())
                    shader.setFloatUniform("press", press)

                    renderEffect = RenderEffect
                        .createRuntimeShaderEffect(shader, "content")
                        .asComposeRenderEffect()
                }
        ) {
            backdrop()
        }

        // ================= LAYER 2: ICONS, LABELS, GESTURES =================
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = bottomMargin)
                .size(barW, barH)
                .pointerInput(itemWpx, items.size) {
                    awaitEachGesture {
                        val down = awaitFirstDown()
                        pressed = true
                        dragX = down.position.x.coerceIn(minX, maxX)

                        val released = drag(down.id) { change ->
                            dragX = change.position.x.coerceIn(minX, maxX)
                            change.consume()
                        }

                        val finalX = dragX ?: minX
                        val index = (finalX / itemWpx).toInt().coerceIn(0, items.lastIndex)
                        if (released) currentOnSelect(index)

                        dragX = null
                        pressed = false
                    }
                }
        ) {
            Row(Modifier.fillMaxSize()) {
                items.forEachIndexed { index, item ->
                    val tint by animateColorAsState(
                        targetValue = if (index == activeIndex) Color.White
                        else Color.White.copy(alpha = 0.72f),
                        label = "tabTint"
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            item.icon(tint)
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = item.label,
                                color = tint,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }
    }
}

// ============================================================================
// ICONS (drawn on a 24x24 grid so no icon library is required)
// ============================================================================

@Composable
private fun NavHomeIcon(tint: Color) {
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
private fun NavSearchIcon(tint: Color) {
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
private fun NavHeartIcon(tint: Color) {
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
private fun NavProfileIcon(tint: Color) {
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