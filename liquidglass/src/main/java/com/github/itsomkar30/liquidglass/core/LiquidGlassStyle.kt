package com.github.itsomkar30.liquidglass.core

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Material the glass is made of. Shared by every widget and by [liquidGlass]. */
public enum class LiquidGlassType {
    /** Clear glass: edge refraction, dispersion, rim light (iOS 26 style). */
    Liquid,

    /** Frosted glass: wide blur and a milky tint, no refraction. */
    Frosted,

    /** Ultra-clear glass: minimal blur, vibrant colour, bright rim, subtle dim layer. */
    Clear,
}

public object LiquidGlassDefaults {
    public val LiquidBlur: Dp = 2.dp
    public val FrostedBlur: Dp = 14.dp
    public val ClearBlur: Dp = 1.dp
    public val MaxBlur: Dp = 24.dp

    /** The blur used for [type] when the caller doesn't pass one. */
    public fun blurFor(type: LiquidGlassType): Dp = when (type) {
        LiquidGlassType.Liquid -> LiquidBlur
        LiquidGlassType.Frosted -> FrostedBlur
        LiquidGlassType.Clear -> ClearBlur
    }
}

/**
 * Look of one glass surface. Every glass widget takes one of these, so the
 * whole app can share a single look.
 *
 * @param type [LiquidGlassType.Liquid], [LiquidGlassType.Frosted] or [LiquidGlassType.Clear].
 * @param blur blur radius under the glass; [Dp.Unspecified] = the type's default.
 *             Clamped to [LiquidGlassDefaults.MaxBlur].
 * @param refraction lens bending strength, 0 (flat) .. 2. Ignored by Frosted glass.
 * @param tint colour of the glass; its alpha scales the tint amount.
 * @param enableShader false forces the simple fallback look even on API 33+
 *                     (low-end devices, or to compare looks).
 * @param bevelWidth custom bevel width; [Dp.Unspecified] = computed from glass type.
 * @param dispersion custom chromatic dispersion; [Float.NaN] = computed from refraction.
 */
@Immutable
public class LiquidGlassStyle(
    public val type: LiquidGlassType = LiquidGlassType.Liquid,
    public val blur: Dp = Dp.Unspecified,
    public val refraction: Float = 1f,
    public val tint: Color = Color.White,
    public val enableShader: Boolean = true,
    public val bevelWidth: Dp = Dp.Unspecified,
    public val dispersion: Float = Float.NaN,
) {
    /** Blur actually used: the default for [type] if unspecified, clamped to the max. */
    internal val resolvedBlur: Dp
        get() = (if (blur == Dp.Unspecified) LiquidGlassDefaults.blurFor(type) else blur)
            .coerceIn(0.dp, LiquidGlassDefaults.MaxBlur)

    override fun equals(other: Any?): Boolean =
        other is LiquidGlassStyle && type == other.type && blur == other.blur &&
            refraction == other.refraction && tint == other.tint &&
            enableShader == other.enableShader &&
            bevelWidth == other.bevelWidth &&
            dispersion.toBits() == other.dispersion.toBits()

    override fun hashCode(): Int {
        var result = type.hashCode()
        result = 31 * result + blur.hashCode()
        result = 31 * result + refraction.hashCode()
        result = 31 * result + tint.hashCode()
        result = 31 * result + enableShader.hashCode()
        result = 31 * result + bevelWidth.hashCode()
        result = 31 * result + dispersion.toBits().hashCode()
        return result
    }
}
