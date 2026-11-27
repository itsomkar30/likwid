package com.github.itsomkar30.liquidglass.internal

import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.unit.Dp
import com.github.itsomkar30.liquidglass.core.LiquidGlassStyle
import com.github.itsomkar30.liquidglass.core.LiquidGlassType
import kotlin.math.min

// ============================================================================
// Single-surface AGSL glass (API 33+): the engine behind Modifier.liquidGlass.
// Same lens model as the nav bar shader (bevel profile with gravity-lens
// falloff, inward refraction, dispersion, vibrancy, two-lobe rim light), but
// one shape per surface. The input `content` is the recorded source content,
// already positioned so this surface sits at `center` inside the layer.
// Output is premultiplied: the glass (with soft shadow) is composited over the
// sharp source drawn underneath.
// ============================================================================

private const val GLASS_SURFACE_SRC = """
    uniform shader content;

    uniform float2 resolution;   // layer size, px
    uniform float2 center;       // shape centre in the layer, px
    uniform float2 halfSize;
    uniform float  radius;
    uniform float  px;           // 1dp in px
    uniform float4 lens;         // bevel, refraction, dispersion, blur (px)
    uniform float3 mat;          // tint amount, saturation, specular
    uniform float3 tintColor;
    uniform float2 lightDir;
    uniform float3 shadowCfg;    // alpha, y offset px, reach px; alpha 0 = off
    uniform float  blurTaps;     // 4..20: fewer taps = faster, set by blur size
    uniform float2 touchPos;     // touch position relative to shape centre, px
    uniform float  touchPress;   // 0..1 animated press amount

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
        return l > 1e-4 ? g / l : float2(0.0, -1.0);
    }

    float3 tap(float2 p) {
        float2 safeP = clamp(p, float2(0.5), resolution - float2(0.5));
        return float3(content.eval(safeP).rgb);
    }

    // Gaussian-weighted spiral disc blur; per-pixel rotation hides banding.
    // blurTaps controls how many samples to take (4-20); fewer = faster.
    float3 blurDisc(float2 p, float r) {
        if (r < 0.75) return tap(p);
        float rot = fract(52.9829189 * fract(dot(p, float2(0.06711056, 0.00583715)))) * 6.2831853;
        float3 acc = tap(p);
        float wsum = 1.0;
        for (int i = 0; i < 20; i++) {
            float fi = float(i) + 0.5;
            if (fi >= blurTaps) break;
            float t = fi / blurTaps;
            float rr = sqrt(t) * r;
            float a = fi * 2.39996323 + rot;
            float w = exp(-2.2 * t);
            acc += tap(p + float2(cos(a), sin(a)) * rr) * w;
            wsum += w;
        }
        return acc / wsum;
    }

    float3 vibrancy(float3 col, float satFactor) {
        float lum = dot(col, float3(0.2126, 0.7152, 0.0722));
        if (satFactor <= 1.0) return mix(float3(lum), col, satFactor);
        float satNow = max(col.r, max(col.g, col.b)) - min(col.r, min(col.g, col.b));
        float room = 1.0 - smoothstep(0.2, 0.85, satNow);
        float hl = 1.0 - smoothstep(0.75, 0.98, lum);
        float amount = 1.0 + (satFactor - 1.0) * mix(0.3, 1.0, room * hl);
        return clamp(mix(float3(lum), col, amount), float3(0.0), float3(1.0));
    }

    half4 main(float2 coord) {
        float2 p = coord - center;
        float d = sdRoundedBox(p, halfSize, radius);
        float cov = 1.0 - smoothstep(-0.65 * px, 0.65 * px, d);

        float shadow = 0.0;
        if (shadowCfg.x > 0.0) {
            shadow = (1.0 - smoothstep(-2.0 * px, shadowCfg.z,
                      sdRoundedBox(p - float2(0.0, shadowCfg.y), halfSize, radius))) * shadowCfg.x;
        }
        if (cov <= 0.001) {
            return half4(0.0, 0.0, 0.0, half(shadow));
        }

        float2 n = sdfNormal(p, halfSize, radius);

        float bevel = max(lens.x, 1.0);
        float t = clamp(-d / bevel, 0.0, 1.0);
        float u = 1.0 + 4.0 * t;
        float slope = (1.0 / (u * u) - 0.04) / 0.96;     // gravity-lens falloff, p = 2

        // inward refraction: the rim shows a compressed mirror of the interior
        float2 off = -n * (slope * lens.y);
        float disp = lens.z * slope;

        // Touch-local bulge: Gaussian bump at the press point creates local
        // magnification, pulling pixels toward the touch.
        float2 delta = p - touchPos;
        float touchDist2 = dot(delta, delta);
        float bulgeR = max(halfSize.x, halfSize.y) * 0.7;
        float bulge = touchPress * exp(-touchDist2 / max(bulgeR * bulgeR, 1.0));
        off += -delta * bulge * 0.5;
        // Also magnify toward centre (zoom effect)
        off += -p * bulge * 0.06;

        float2 c0 = coord + off;

        float3 col;
        if (disp > 0.003) {
            col = float3(blurDisc(coord + off * (1.0 - disp), lens.w).r,
                         blurDisc(c0, lens.w).g,
                         blurDisc(coord + off * (1.0 + disp), lens.w).b);
        } else {
            col = blurDisc(c0, lens.w);
        }

        col = vibrancy(col, mat.y);
        col = mix(col, tintColor, mat.x);

        // Per-pixel adaptive tinting: brighten glass over dark backgrounds,
        // dim over light. Smooth transition avoids harsh flipping.
        float bgLum = dot(col, float3(0.2126, 0.7152, 0.0722));
        float adaptMix = smoothstep(0.35, 0.75, bgLum);
        col = mix(col + float3(0.08), col * float3(0.92), adaptMix);

        // Bright glow at the touch point so the bulge is visually obvious
        col += float3(1.0, 0.97, 0.90) * bulge * 0.18;

        // Rim light: two symmetric lobes of dot(N, -L), hairline just inside
        // the edge, wider glow on the lit side so the sensor-driven light
        // direction change is clearly visible.
        float rp = max(px / 3.0, 1.0);
        float facing = dot(n, -lightDir);
        float lobeF = pow(max(facing, 0.0), 3.0);
        float lobeB = pow(max(-facing, 0.0), 3.0);
        float bandW = max(4.0 * rp, min(bevel * 0.45, 6.0 * px));
        float depth = max(-d, 0.0);
        float glowIn = clamp((depth - rp) / (2.0 * rp), 0.0, 1.0);
        float glow = glowIn * pow(clamp(1.0 - (depth - 3.0 * rp) / bandW, 0.0, 1.0), 1.2);
        float hair = clamp(1.0 - abs(d + rp) / (2.0 * rp), 0.0, 1.0);
        col += float3((hair * 0.85 * (lobeF + lobeB) + glow * 0.25 * lobeF) * mat.z);

        // Moving specular highlight — a bright patch that tracks device tilt
        // so the effect is unmistakable when rotating the phone.
        float2 specCenter = -lightDir * min(halfSize.x, halfSize.y) * 0.35;
        float specDist2 = dot(p - specCenter, p - specCenter);
        float specR = max(halfSize.x, halfSize.y) * 0.45;
        float specHighlight = exp(-specDist2 / (specR * specR)) * 0.18 * mat.z;
        col += float3(1.0, 0.98, 0.94) * specHighlight;

        // soft sheen near the top of the glass body
        float tw = max(halfSize.y * 0.18, px);
        float tp = (p.y + halfSize.y * 0.62) / tw;
        float topFade = 1.0 - smoothstep(halfSize.x * 0.55, halfSize.x, abs(p.x));
        col += float3(1.0, 0.99, 0.96) * exp(-tp * tp) * topFade * 0.05 * mat.z;

        col = clamp(col, float3(0.0), float3(1.0));
        return half4(half3(col * cov), half(cov + (1.0 - cov) * shadow));
    }
"""

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
internal class GlassSurfaceRenderer {

    private val shader = RuntimeShader(GLASS_SURFACE_SRC)

    /**
     * @param layerW/layerH size of the layer the effect is applied to (surface + margin), px
     * @param w/h size of the glass surface itself, px
     * @param margin px between the layer edge and the surface edge
     * @param lightDirX/lightDirY unit vector for the specular light direction (sensor-driven)
     * @param touchPress 0..1 animated press amount for the touch-local bulge effect
     * @param touchOffsetX/touchOffsetY touch position relative to surface top-left, px
     */
    fun effect(
        layerW: Float,
        layerH: Float,
        w: Float,
        h: Float,
        margin: Float,
        radius: Float,
        density: Float,
        style: LiquidGlassStyle,
        shadow: Boolean,
        lightDirX: Float = 0.866f,
        lightDirY: Float = 0.5f,
        touchPress: Float = 0f,
        touchOffsetX: Float = 0f,
        touchOffsetY: Float = 0f,
    ): androidx.compose.ui.graphics.RenderEffect {
        val dp = density
        val isClear = style.type == LiquidGlassType.Clear
        val frosted = style.type == LiquidGlassType.Frosted
        val k = if (frosted) 0f else style.refraction.coerceIn(0f, 2f)
        val short = min(w, h)

        // Bevel/refraction are capped by the short side so small shapes aren't all rim.
        val bevelBase = if (style.bevelWidth != Dp.Unspecified) {
            style.bevelWidth.value * dp
        } else {
            (if (frosted) 10f else 16f) * dp
        }
        val bevel = min(bevelBase, short * 0.3f).coerceAtLeast(2f)
        val refPx = 110f * dp
        val refract = min(22f * dp * k, 0.7f * short * min(1f, short / refPx))
        val disp = if (!style.dispersion.isNaN()) {
            style.dispersion
        } else {
            if (frosted) 0f else 0.10f * k.coerceAtMost(1f)
        }
        val blurPx = style.resolvedBlur.value * dp
        val tintAmount = when {
            frosted -> 0.20f * style.tint.alpha
            isClear -> 0.05f * style.tint.alpha + 0.08f  // fixed dim layer
            else -> 0.10f * style.tint.alpha
        }
        val sat = when { frosted -> 1.5f; isClear -> 1.6f; else -> 1.4f }
        val spec = when { frosted -> 0.55f; isClear -> 1.2f; else -> 1f }

        // Adaptive tap count: small blur needs fewer texture lookups.
        // Liquid default ≈ 5px → 8 taps; Frosted ≈ 35px → 20 taps.
        val taps = when {
            blurPx < 1f  -> 4f
            blurPx < 10f -> 8f
            blurPx < 25f -> 14f
            else         -> 20f
        }

        shader.setFloatUniform("blurTaps", taps)
        shader.setFloatUniform("resolution", layerW, layerH)
        shader.setFloatUniform("center", margin + w / 2f, margin + h / 2f)
        shader.setFloatUniform("halfSize", w / 2f, h / 2f)
        shader.setFloatUniform("radius", radius)
        shader.setFloatUniform("px", dp)
        shader.setFloatUniform("lens", bevel, refract, disp, blurPx)
        shader.setFloatUniform("mat", tintAmount, sat, spec)
        shader.setFloatUniform("tintColor", style.tint.red, style.tint.green, style.tint.blue)
        shader.setFloatUniform("lightDir", lightDirX, lightDirY)
        shader.setFloatUniform(
            "shadowCfg",
            if (shadow) 0.22f else 0f,
            8f * dp,
            20f * dp
        )
        // Touch position is relative to shape centre in the shader
        shader.setFloatUniform("touchPos", touchOffsetX - w / 2f, touchOffsetY - h / 2f)
        shader.setFloatUniform("touchPress", touchPress)

        return RenderEffect.createRuntimeShaderEffect(shader, "content").asComposeRenderEffect()
    }
}
