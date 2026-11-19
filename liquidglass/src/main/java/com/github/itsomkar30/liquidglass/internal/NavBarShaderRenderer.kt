package com.github.itsomkar30.liquidglass.internal

import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.asComposeRenderEffect
import kotlin.math.min

// ============================================================================
// AGSL glass renderer (API 33+). Never touch this class below API 33; the
// widgets check Build.VERSION first and use FallbackGlass instead.
//
// One AGSL pass shades two SDF shapes over the backdrop:
//   - the bar        (pill, or a full-width docked sheet)
//   - the indicator  (selected-tab droplet; refracts the backdrop AND the
//                     bar's own refraction, stays sharp so it reads as clear
//                     glass rather than a milky capsule)
//
// Lens model follows QWEA0/Liquid-Glass-Android (GlassLensRenderer): bevel
// thickness profile with inverse-power falloff, inward refraction (compressed
// mirror ring at the rim), per-channel dispersion, vibrancy saturation and a
// two-lobe normal-lit rim light. Frosted glass reuses the same surface with
// refraction/dispersion off and a wide blur.
// ============================================================================

private const val NAV_SHADER_SRC = """
    uniform shader content;

    uniform float2 resolution;
    uniform float2 barCenter;
    uniform float2 barHalf;
    uniform float  barRadius;
    uniform float2 indCenter;
    uniform float2 indHalf;
    uniform float  px;           // 1dp in px
    uniform float  press;        // 0..1
    uniform float  indMagnify;   // centre magnification of the droplet
    uniform float3 tintColor;
    uniform float2 lightDir;     // direction the light travels

    // per surface:  lens = (bevel px, refraction px, dispersion, blur px)
    //               mat  = (tint amount, saturation, specular)
    uniform float4 barLens;
    uniform float3 barMat;
    uniform float4 indLens;
    uniform float3 indMat;
    uniform float3 barShadow;    // (alpha, y offset px, reach px); alpha 0 = off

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
    float3 blurDisc(float2 p, float r) {
        if (r < 0.75) return tap(p);
        float rot = fract(52.9829189 * fract(dot(p, float2(0.06711056, 0.00583715)))) * 6.2831853;
        float3 acc = tap(p);
        float wsum = 1.0;
        for (int i = 0; i < 20; i++) {
            float fi = float(i) + 0.5;
            float t = fi / 20.0;
            float rr = sqrt(t) * r;
            float a = fi * 2.39996323 + rot;
            float w = exp(-2.2 * t);
            acc += tap(p + float2(cos(a), sin(a)) * rr) * w;
            wsum += w;
        }
        return acc / wsum;
    }

    // Low-saturation pixels gain more, saturated ones less, highlights protected.
    float3 vibrancy(float3 col, float satFactor) {
        float lum = dot(col, float3(0.2126, 0.7152, 0.0722));
        if (satFactor <= 1.0) return mix(float3(lum), col, satFactor);
        float satNow = max(col.r, max(col.g, col.b)) - min(col.r, min(col.g, col.b));
        float room = 1.0 - smoothstep(0.2, 0.85, satNow);
        float hl = 1.0 - smoothstep(0.75, 0.98, lum);
        float amount = 1.0 + (satFactor - 1.0) * mix(0.3, 1.0, room * hl);
        return clamp(mix(float3(lum), col, amount), float3(0.0), float3(1.0));
    }

    // Shades one glass surface. cov = antialiased coverage, uvOut = where the
    // backdrop was read from (so the droplet can look through the bar's lens).
    float3 glassSurface(float2 frag, float2 c, float2 hs, float r,
                        float4 lens, float3 mat, float pressV, float magnify,
                        float2 extraShift, out float cov, out float2 uvOut) {
        float2 p = frag - c;
        float d = sdRoundedBox(p, hs, r);
        cov = 1.0 - smoothstep(-0.65 * px, 0.65 * px, d);
        uvOut = frag;
        if (cov <= 0.001) return float3(0.0);

        float2 n = sdfNormal(p, hs, r);

        float bevel = max(lens.x, 1.0);
        float t = clamp(-d / bevel, 0.0, 1.0);
        float u = 1.0 + 4.0 * t;
        float slope = (1.0 / (u * u) - 0.04) / 0.96;     // gravity-lens falloff, p = 2

        float refr = lens.y * (1.0 + 0.6 * pressV);
        float2 off = -n * (slope * refr) - p * magnify;
        float disp = lens.z * slope;

        float2 c0 = frag + extraShift + off;
        uvOut = c0;

        float3 col;
        if (disp > 0.003) {
            float2 cR = frag + extraShift + off * (1.0 - disp);
            float2 cB = frag + extraShift + off * (1.0 + disp);
            col = float3(blurDisc(cR, lens.w).r, blurDisc(c0, lens.w).g, blurDisc(cB, lens.w).b);
        } else {
            col = blurDisc(c0, lens.w);
        }

        col = vibrancy(col, mat.y);
        col = mix(col, tintColor, mat.x);

        // Per-pixel adaptive tinting: brighten over dark, dim over light
        float bgLum = dot(col, float3(0.2126, 0.7152, 0.0722));
        float adaptMix = smoothstep(0.35, 0.75, bgLum);
        col = mix(col + float3(0.08), col * float3(0.92), adaptMix);

        // Rim light: two symmetric lobes of dot(N, -L) (facing side + inner-wall
        // reflection), a hairline just inside the edge, wider glow on the lit side.
        float rp = max(px / 3.0, 1.0);
        float facing = dot(n, -lightDir);
        float lobeF = pow(max(facing, 0.0), 3.0);
        float lobeB = pow(max(-facing, 0.0), 3.0);
        float bandW = max(4.0 * rp, min(bevel * 0.45, 6.0 * px));
        float depth = max(-d, 0.0);
        float glowIn = clamp((depth - rp) / (2.0 * rp), 0.0, 1.0);
        float glow = glowIn * pow(clamp(1.0 - (depth - 3.0 * rp) / bandW, 0.0, 1.0), 1.2);
        float hair = clamp(1.0 - abs(d + rp) / (2.0 * rp), 0.0, 1.0);
        float spec = (hair * 0.85 * (lobeF + lobeB) + glow * 0.25 * lobeF)
                     * mat.z * (1.0 - 0.35 * pressV);
        col += float3(spec);

        // Moving specular highlight — tracks device tilt
        float2 specCenter = -lightDir * min(hs.x, hs.y) * 0.35;
        float specDist2 = dot(p - specCenter, p - specCenter);
        float specR = max(hs.x, hs.y) * 0.45;
        float specHighlight = exp(-specDist2 / (specR * specR)) * 0.18 * mat.z;
        col += float3(1.0, 0.98, 0.94) * specHighlight;

        // soft sheen near the top of the glass body
        float tw = max(hs.y * 0.18, px);
        float tp = (p.y + hs.y * 0.62) / tw;
        float topFade = 1.0 - smoothstep(hs.x * 0.55, hs.x, abs(p.x));
        col += float3(1.0, 0.99, 0.96) * exp(-tp * tp) * topFade * 0.05 * mat.z;

        return clamp(col, float3(0.0), float3(1.0));
    }

    half4 main(float2 fragCoord) {
        float2 pb = fragCoord - barCenter;
        float2 pi = fragCoord - indCenter;
        float dBar = sdRoundedBox(pb, barHalf, barRadius);
        float dInd = sdRoundedBox(pi, indHalf, indHalf.y);

        if (min(dBar, dInd) > max(barShadow.z, 12.0 * px) + abs(barShadow.y)) {
            return content.eval(fragCoord);
        }

        // Bar drop shadow
        float shadowBar = 0.0;
        if (barShadow.x > 0.0) {
            shadowBar = 1.0 - smoothstep(
                -2.0 * px, barShadow.z,
                sdRoundedBox(pb - float2(0.0, barShadow.y), barHalf, barRadius));
        }
        float3 bg = tap(fragCoord) * (1.0 - barShadow.x * shadowBar);

        // ---------------- BAR ----------------
        float covB;
        float2 uvB;
        float3 barGlass = glassSurface(fragCoord, barCenter, barHalf, barRadius,
                                       barLens, barMat, 0.0, 0.0, float2(0.0), covB, uvB);
        float3 base = mix(bg, barGlass, covB);

        // Soft shadow the droplet casts on the bar (stronger while lifted)
        float shadowInd = 1.0 - smoothstep(
            -2.0 * px, 12.0 * px,
            sdRoundedBox(pi - float2(0.0, (3.0 + 4.0 * press) * px), indHalf, indHalf.y));
        base *= 1.0 - (0.03 + 0.12 * press) * shadowInd * mix(press, 1.0, covB);

        // ---------------- INDICATOR ----------------
        float covI;
        float2 uvI;
        float3 ind = glassSurface(fragCoord, indCenter, indHalf, indHalf.y,
                                  indLens, indMat, press, indMagnify,
                                  (uvB - fragCoord) * covB, covI, uvI);

        float3 result = mix(base, ind, covI);
        return half4(half3(clamp(result, float3(0.0), float3(1.0))), 1.0);
    }
"""

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
internal class NavBarShaderRenderer {

    private val shader = RuntimeShader(NAV_SHADER_SRC)

    /** Writes all uniforms and installs the render effect on [scope]'s layer. */
    fun update(
        scope: GraphicsLayerScope,
        w: Float,
        h: Float,
        geo: NavBarGeometry,
        l: NavBarLayout,
        press: Float,
        s: GlassSettings,
        lightDirX: Float = 0.866f,
        lightDirY: Float = 0.5f,
    ) {
        val dp = scope.density
        val frosted = s.frosted
        val refractK = if (frosted) 0f else s.refraction.coerceIn(0f, 2f)
        val tintAlpha = s.tint.alpha

        // Bevel/refraction are capped by the short side (the reference library
        // does the same) so small shapes aren't all rim.
        val refPx = 110f * dp
        fun capBevel(px: Float, short: Float) = min(px, short * 0.3f).coerceAtLeast(2f)
        fun capRefract(px: Float, short: Float) =
            min(px, 0.7f * short * min(1f, short / refPx))

        val barBevel = capBevel((if (frosted) 10f else 16f) * dp, l.barHpx)
        val barRefract = capRefract(22f * dp * refractK, l.barHpx)
        val barDisp = if (frosted) 0f else 0.10f * refractK.coerceAtMost(1f)
        val barBlur = s.blur.value * dp
        val barTint = (if (frosted) 0.20f else 0.10f) * tintAlpha
        val barSat = if (frosted) 1.5f else 1.4f
        val barSpec = if (frosted) 0.55f else 1f

        val indShort = geo.indHalfH * 2f
        val indBevel = capBevel((12f + 4f * press) * dp, indShort)
        val indRefract = capRefract((8f + 6f * press) * dp * refractK, indShort)
        val indDisp = if (frosted) 0f else (0.07f + 0.04f * press) * refractK.coerceAtMost(1f)
        // Liquid droplet stays sharp (clear glass); frosted gets a lighter blur
        val indBlur = if (frosted) barBlur * 0.5f else 0f
        val indTint = if (frosted) 0.22f * (1f - 0.35f * press) * tintAlpha
        else 0.05f * (1f - 0.5f * press) * tintAlpha
        val indSat = if (frosted) 1.3f else 1.15f
        val indSpec = if (frosted) 0.6f else 1f

        shader.setFloatUniform("resolution", w, h)
        shader.setFloatUniform("barCenter", geo.barCx, geo.barCy)
        shader.setFloatUniform("barHalf", geo.barHalfW, geo.barHalfH)
        shader.setFloatUniform("barRadius", geo.barRadius)
        shader.setFloatUniform("indCenter", geo.indCx, geo.indCy)
        shader.setFloatUniform("indHalf", geo.indHalfW, geo.indHalfH)
        shader.setFloatUniform("px", dp)
        shader.setFloatUniform("press", press)
        shader.setFloatUniform("indMagnify", 0.01f + 0.085f * press)
        shader.setFloatUniform("tintColor", s.tint.red, s.tint.green, s.tint.blue)
        shader.setFloatUniform("lightDir", lightDirX, lightDirY)
        shader.setFloatUniform("barLens", barBevel, barRefract, barDisp, barBlur)
        shader.setFloatUniform("barMat", barTint, barSat, barSpec)
        shader.setFloatUniform("indLens", indBevel, indRefract, indDisp, indBlur)
        shader.setFloatUniform("indMat", indTint, indSat, indSpec)
        if (l.docked) {
            shader.setFloatUniform("barShadow", 0.14f, -3f * dp, 14f * dp)
        } else {
            shader.setFloatUniform("barShadow", 0.22f, 8f * dp, 20f * dp)
        }

        scope.renderEffect = RenderEffect
            .createRuntimeShaderEffect(shader, "content")
            .asComposeRenderEffect()
    }
}
