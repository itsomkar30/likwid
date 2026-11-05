package com.github.itsomkar30.likwid

import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.itsomkar30.likwid.ui.theme.LikwidTheme
import kotlin.math.roundToInt
import androidx.compose.runtime.mutableIntStateOf

// ============================================================================
// LIQUID GLASS AGSL SHADER
// Requires Android API 33+
//
// Features:
// 1. Rounded rectangle SDF
// 2. Edge-based optical refraction
// 3. Subtle chromatic dispersion
// 4. Optical magnification
// 5. Directional specular reflections
// 6. Internal bevel shading
// 7. Natural ambient drop shadow
// 8. Touch-responsive illumination
// 9. Transparent glass material
// ============================================================================

private const val SHADER_SRC = """
    uniform shader content;

    uniform float2 resolution;
    uniform float2 center;
    uniform float2 halfSize;
    uniform float2 touchOffset;

    uniform float press;
    uniform float px;

    // ------------------------------------------------------------------------
    // Rounded rectangle signed distance field
    // ------------------------------------------------------------------------

    float sdRoundedBox(float2 p, float2 b, float r) {

        float2 q = abs(p) - (b - float2(r));

        return length(max(q, float2(0.0))) +
               min(max(q.x, q.y), 0.0) - r;
    }

    // ------------------------------------------------------------------------
    // Surface normal from SDF gradient
    // ------------------------------------------------------------------------

    float2 sdfNormal(float2 p, float2 b, float r) {

        float e = 1.0;

        float dx =
            sdRoundedBox(p + float2(e, 0.0), b, r) -
            sdRoundedBox(p - float2(e, 0.0), b, r);

        float dy =
            sdRoundedBox(p + float2(0.0, e), b, r) -
            sdRoundedBox(p - float2(0.0, e), b, r);

        float2 g = float2(dx, dy);

        float l = length(g);

        return l > 1e-4 ? g / l : float2(0.0);
    }

    // ------------------------------------------------------------------------
    // Safe backdrop sampling
    // ------------------------------------------------------------------------

    float3 tap(float2 p) {

        float2 safeP = clamp(
            p,
            float2(0.5),
            resolution - float2(0.5)
        );

        return float3(content.eval(safeP).rgb);
    }

    // ------------------------------------------------------------------------
    // Small optical diffusion
    // ------------------------------------------------------------------------

    float3 blur5(float2 p, float r) {

        float3 result = tap(p) * 0.50;

        result += tap(p + float2(r, 0.0)) * 0.125;
        result += tap(p - float2(r, 0.0)) * 0.125;
        result += tap(p + float2(0.0, r)) * 0.125;
        result += tap(p - float2(0.0, r)) * 0.125;

        return result;
    }

    // =========================================================================
    // MAIN FRAGMENT SHADER
    // =========================================================================

    half4 main(float2 fragCoord) {

        // Position relative to glass centre.
        float2 p = fragCoord - center;

        float radius = halfSize.y;

        float d = sdRoundedBox(
            p,
            halfSize,
            radius
        );

        // --------------------------------------------------------------------
        // 1. NATURAL DROP SHADOW
        // --------------------------------------------------------------------

        float shadowD = sdRoundedBox(
            p - float2(0.0, 7.0 * px),
            halfSize,
            radius
        );

        float shadow = 1.0 - smoothstep(
            -2.0 * px,
            17.0 * px,
            shadowD
        );

        float3 bg = tap(fragCoord);

        bg *= 1.0 - 0.20 * shadow;

        // Preserve original backdrop outside the glass area.
        if (d > 28.0 * px) {
            return content.eval(fragCoord);
        }

        // --------------------------------------------------------------------
        // 2. ANTI-ALIASED GLASS BOUNDARY
        // --------------------------------------------------------------------

        float coverage = 1.0 - smoothstep(
            -0.65 * px,
             0.65 * px,
             d
        );

        if (coverage <= 0.001) {
            return half4(half3(bg), 1.0);
        }

        // Distance from inner edge.
        float depth = max(-d, 0.0);

        // Optical bevel width.
        float bevel = max(
            halfSize.y * 0.65,
            8.0 * px
        );

        // 1 at glass rim, 0 towards the centre.
        float k = 1.0 - smoothstep(
            0.0,
            bevel,
            depth
        );

        float lens = k * k * (3.0 - 2.0 * k);

        // Surface normal.
        float2 n = sdfNormal(
            p,
            halfSize,
            radius
        );

        // --------------------------------------------------------------------
        // 3. OPTICAL EDGE REFRACTION
        // --------------------------------------------------------------------

        float displacement = lens * bevel * 0.34;

        // Slight magnification and edge distortion.
        float2 uv =
            center +
            p * (1.0 + 0.012 * lens) -
            n * displacement;

        // Subtle chromatic dispersion.
        float chromatic = lens * 0.55 * px;

        float3 separated;

        separated.r = tap(
            uv - n * chromatic
        ).r;

        separated.g = tap(uv).g;

        separated.b = tap(
            uv + n * chromatic
        ).b;

        // --------------------------------------------------------------------
        // 4. LIGHT DIFFUSION
        // --------------------------------------------------------------------

        float blurRadius = mix(
            0.35 * px,
            1.15 * px,
            lens
        );

        float3 diffused = blur5(
            uv,
            blurRadius
        );

        // Transparent centre, stronger refraction near edges.
        float3 refracted = mix(
            diffused,
            separated,
            0.20 * lens
        );

        // --------------------------------------------------------------------
        // 5. GLASS MATERIAL
        // --------------------------------------------------------------------

        float3 glass = mix(
            refracted,
            float3(0.92, 0.965, 1.0),
            0.045
        );

        // Internal curved bevel shading.
        float innerBand = exp(
            -pow(
                (depth - bevel * 0.32) /
                (bevel * 0.16),
                2.0
            )
        );

        glass *= 1.0 - 0.035 * innerBand;

        // --------------------------------------------------------------------
        // 6. PRIMARY DIRECTIONAL REFLECTION
        // --------------------------------------------------------------------

        float2 lightDir = normalize(
            float2(-0.65, -0.76)
        );

        float facing = max(
            dot(n, lightDir),
            0.0
        );

        float specular = pow(
            facing,
            4.0
        );

        // Secondary light source.
        float2 secondaryLight = normalize(
            float2(0.72, 0.68)
        );

        float secondaryFacing = max(
            dot(n, secondaryLight),
            0.0
        );

        float secondarySpecular = pow(
            secondaryFacing,
            6.0
        );

        // Thin reflective glass rim.
        float rim = 1.0 - smoothstep(
            0.0,
            2.0 * px,
            depth
        );

        // Warm white primary reflection.
        glass +=
            float3(1.0, 0.98, 0.94) *
            rim *
            (0.045 + 0.19 * specular);

        // Cool blue secondary reflection.
        glass +=
            float3(0.48, 0.67, 1.0) *
            rim *
            (0.045 * secondarySpecular);

        // --------------------------------------------------------------------
        // 7. TOP SURFACE REFLECTION
        // --------------------------------------------------------------------

        float topWidth = max(
            halfSize.y * 0.16,
            px
        );

        float topReflection = exp(
            -pow(
                (p.y + halfSize.y * 0.70) /
                topWidth,
                2.0
            )
        );

        float topFade = 1.0 - smoothstep(
            halfSize.x * 0.62,
            halfSize.x,
            abs(p.x)
        );

        glass +=
            float3(1.0, 0.99, 0.96) *
            topReflection *
            topFade *
            0.045;

        // --------------------------------------------------------------------
        // 8. TOUCH RESPONSIVE LIGHTING
        // --------------------------------------------------------------------

        float2 touchDelta = p - touchOffset;

        float touchRadius = halfSize.y * 1.35;

        float touchGlow = exp(
            -dot(touchDelta, touchDelta) /
            (touchRadius * touchRadius)
        ) * press;

        glass +=
            float3(0.18, 0.32, 0.48) *
            touchGlow *
            0.20;

        // --------------------------------------------------------------------
        // 9. FINAL COMPOSITION
        // --------------------------------------------------------------------

        float3 finalColor = mix(
            bg,
            glass,
            coverage
        );

        return half4(
            half3(
                clamp(
                    finalColor,
                    float3(0.0),
                    float3(1.0)
                )
            ),
            1.0
        );
    }
"""

// ============================================================================
// CONFIGURATION
// ============================================================================

private val ButtonWidth = 220.dp
private val ButtonHeight = 72.dp

// ============================================================================
// MAIN ACTIVITY
// ============================================================================

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            LikwidTheme {
                var selected by remember { mutableIntStateOf(0) }

                LiquidGlassNavBarHost(
                    items = DefaultLiquidNavItems,
                    selectedIndex = selected,
                    onSelect = { selected = it }
                ) {
                    Backdrop()   // your existing colorful backdrop
                }
            }
        }
    }
}

// ============================================================================
// LIQUID GLASS DEMO
// ============================================================================

@Composable
private fun LiquidGlassDemo() {

    val shader = remember {
        RuntimeShader(SHADER_SRC)
    }

    // Button drag position relative to screen centre.
    var offset by remember {
        mutableStateOf(Offset.Zero)
    }

    // Pointer position relative to button centre.
    var touchOffset by remember {
        mutableStateOf(Offset.Zero)
    }

    var pressed by remember {
        mutableStateOf(false)
    }

    // Subtle physical press animation.
    val scale by animateFloatAsState(
        targetValue = if (pressed) 1.045f else 1f,
        animationSpec = spring(
            dampingRatio = 0.55f,
            stiffness = 300f
        ),
        label = "pressScale"
    )

    // Animate the internal light response.
    val pressProgress by animateFloatAsState(
        targetValue = if (pressed) 1f else 0f,
        animationSpec = spring(
            dampingRatio = 0.8f,
            stiffness = 350f
        ),
        label = "pressProgress"
    )

    Box(
        modifier = Modifier.fillMaxSize()
    ) {

        // ====================================================================
        // LAYER 1: BACKDROP + LIQUID GLASS SHADER
        // ====================================================================

        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {

                    // Shader resolution.
                    shader.setFloatUniform(
                        "resolution",
                        size.width,
                        size.height
                    )

                    // Glass position.
                    shader.setFloatUniform(
                        "center",
                        size.width / 2f + offset.x,
                        size.height / 2f + offset.y
                    )

                    // Glass dimensions.
                    shader.setFloatUniform(
                        "halfSize",
                        ButtonWidth.toPx() / 2f * scale,
                        ButtonHeight.toPx() / 2f * scale
                    )

                    // Pixel density.
                    shader.setFloatUniform(
                        "px",
                        1.dp.toPx()
                    )

                    // Finger position relative to glass centre.
                    shader.setFloatUniform(
                        "touchOffset",
                        touchOffset.x,
                        touchOffset.y
                    )

                    // Interactive illumination.
                    shader.setFloatUniform(
                        "press",
                        pressProgress
                    )

                    // Apply AGSL to the backdrop.
                    renderEffect = RenderEffect
                        .createRuntimeShaderEffect(
                            shader,
                            "content"
                        )
                        .asComposeRenderEffect()
                }
        ) {
            Backdrop()
        }

        // ====================================================================
        // LAYER 2: BUTTON LABEL + INTERACTION
        // Kept outside the shader so text remains sharp.
        // ====================================================================

        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .offset {
                    IntOffset(
                        offset.x.roundToInt(),
                        offset.y.roundToInt()
                    )
                }
                .size(
                    ButtonWidth,
                    ButtonHeight
                )
                .pointerInput(Unit) {

                    val localCenter = Offset(
                        size.width / 2f,
                        size.height / 2f
                    )

                    awaitEachGesture {

                        val down = awaitFirstDown()

                        touchOffset =
                            down.position - localCenter

                        pressed = true

                        try {

                            drag(down.id) { change ->

                                offset += change.positionChange()

                                touchOffset =
                                    change.position - localCenter

                                change.consume()
                            }

                        } finally {
                            pressed = false
                        }
                    }
                }
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                },
            contentAlignment = Alignment.Center
        ) {

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                ScribbleIcon(
                    Modifier.size(28.dp)
                )

                Text(
                    text = "  Button",
                    color = Color.White,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

// ============================================================================
// BACKDROP
// Colorful background to demonstrate optical refraction.
// ============================================================================

@Composable
private fun Backdrop() {

    Box(
        modifier = Modifier.fillMaxSize()
    ) {

        Canvas(
            modifier = Modifier.fillMaxSize()
        ) {

            val half = size.width / 2f

            // ----------------------------------------------------------------
            // LEFT SIDE: TEAL TO DEEP BLUE
            // ----------------------------------------------------------------

            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF7CCFD3),
                        Color(0xFF1B5FB8),
                        Color(0xFF0B2A8A)
                    )
                ),
                size = Size(
                    half,
                    size.height
                )
            )

            // ----------------------------------------------------------------
            // RIGHT SIDE: DARK NAVY TO BLUE GLOW
            // ----------------------------------------------------------------

            drawRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color(0xFF020A38),
                        Color(0xFF04206B),
                        Color(0xFF0B86D0)
                    ),
                    startX = half,
                    endX = size.width
                ),
                topLeft = Offset(
                    half,
                    0f
                ),
                size = Size(
                    half,
                    size.height
                )
            )

            // ----------------------------------------------------------------
            // SUBTLE HORIZONTAL LIGHT STRIPES
            // ----------------------------------------------------------------

            val stripeGap = 26.dp.toPx()

            var y = 0f

            while (y < size.height) {

                drawRect(
                    color = Color.White.copy(
                        alpha = 0.035f
                    ),
                    topLeft = Offset(
                        0f,
                        y
                    ),
                    size = Size(
                        size.width,
                        1.dp.toPx()
                    )
                )

                y += stripeGap
            }

            // ----------------------------------------------------------------
            // COLOURFUL OBJECTS FOR REFRACTION VISIBILITY
            // ----------------------------------------------------------------

            drawCircle(
                color = Color(0xFFFF8A3D),
                radius = 34.dp.toPx(),
                center = Offset(
                    size.width * 0.22f,
                    size.height * 0.30f
                )
            )

            drawCircle(
                color = Color(0xFFFF4F9A),
                radius = 26.dp.toPx(),
                center = Offset(
                    size.width * 0.80f,
                    size.height * 0.68f
                )
            )

            drawCircle(
                color = Color(0xFFFFE066),
                radius = 20.dp.toPx(),
                center = Offset(
                    size.width * 0.62f,
                    size.height * 0.22f
                )
            )
        }

        // Background typography.
        Text(
            text = "LIQUID\nGLASS",
            modifier = Modifier.align(
                Alignment.Center
            ),
            color = Color.White.copy(
                alpha = 0.22f
            ),
            fontSize = 72.sp,
            lineHeight = 76.sp,
            fontWeight = FontWeight.Black,
            textAlign = TextAlign.Center
        )
    }
}

// ============================================================================
// SCRIBBLE ICON
// ============================================================================

@Composable
private fun ScribbleIcon(
    modifier: Modifier = Modifier
) {

    Canvas(modifier) {

        val w = size.width
        val h = size.height

        val path = Path().apply {

            moveTo(
                w * 0.10f,
                h * 0.82f
            )

            cubicTo(
                w * 0.24f,
                h * 0.55f,
                w * 0.30f,
                h * 0.25f,
                w * 0.46f,
                h * 0.10f
            )

            moveTo(
                w * 0.30f,
                h * 0.88f
            )

            cubicTo(
                w * 0.42f,
                h * 0.70f,
                w * 0.52f,
                h * 0.35f,
                w * 0.66f,
                h * 0.38f
            )

            cubicTo(
                w * 0.78f,
                h * 0.42f,
                w * 0.72f,
                h * 0.78f,
                w * 0.92f,
                h * 0.80f
            )
        }

        drawPath(
            path = path,
            color = Color.White,
            style = Stroke(
                width = w * 0.13f,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )
    }
}
