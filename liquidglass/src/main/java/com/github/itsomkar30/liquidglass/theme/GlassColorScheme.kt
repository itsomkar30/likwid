package com.github.itsomkar30.liquidglass.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * Color palette for glass components, modelled after Material 3's ColorScheme.
 *
 * [surface] doubles as the glass tint colour: pass it to
 * [LiquidGlassStyle.tint][com.github.itsomkar30.liquidglass.core.LiquidGlassStyle]
 * when you want the whole glass to pick up the scheme. [onSurface] is the
 * default content colour for text and icons drawn on glass.
 *
 * Use the [dark] or [light] factory for a ready-made palette; override
 * individual slots as needed.
 */
@Immutable
public class GlassColorScheme(
    public val primary: Color,
    public val onPrimary: Color,
    public val secondary: Color,
    public val onSecondary: Color,
    public val tertiary: Color,
    public val onTertiary: Color,
    public val surface: Color,
    public val onSurface: Color,
    public val surfaceVariant: Color,
    public val onSurfaceVariant: Color,
    public val error: Color,
    public val onError: Color,
    public val outline: Color,
    public val outlineVariant: Color,
    public val background: Color,
    public val onBackground: Color,
    public val scrim: Color,
    public val inverseSurface: Color,
    public val inverseOnSurface: Color,
) {
    public companion object {

        /** Dark palette optimised for glass over dark, vibrant backgrounds. */
        public fun dark(
            primary: Color = Color(0xFF90CAF9),
            onPrimary: Color = Color.White,
            secondary: Color = Color(0xFFA5D6A7),
            onSecondary: Color = Color.White,
            tertiary: Color = Color(0xFFCE93D8),
            onTertiary: Color = Color.White,
            surface: Color = Color.White,
            onSurface: Color = Color.White,
            surfaceVariant: Color = Color(0xFFE0E0E0),
            onSurfaceVariant: Color = Color(0xFFCACACA),
            error: Color = Color(0xFFEF9A9A),
            onError: Color = Color.White,
            outline: Color = Color.White.copy(alpha = 0.3f),
            outlineVariant: Color = Color.White.copy(alpha = 0.15f),
            background: Color = Color(0xFF121212),
            onBackground: Color = Color.White,
            scrim: Color = Color.Black.copy(alpha = 0.6f),
            inverseSurface: Color = Color(0xFFE0E0E0),
            inverseOnSurface: Color = Color(0xFF303030),
        ): GlassColorScheme = GlassColorScheme(
            primary = primary, onPrimary = onPrimary,
            secondary = secondary, onSecondary = onSecondary,
            tertiary = tertiary, onTertiary = onTertiary,
            surface = surface, onSurface = onSurface,
            surfaceVariant = surfaceVariant, onSurfaceVariant = onSurfaceVariant,
            error = error, onError = onError,
            outline = outline, outlineVariant = outlineVariant,
            background = background, onBackground = onBackground,
            scrim = scrim,
            inverseSurface = inverseSurface, inverseOnSurface = inverseOnSurface,
        )

        /** Light palette for glass over bright backgrounds. */
        public fun light(
            primary: Color = Color(0xFF1565C0),
            onPrimary: Color = Color.White,
            secondary: Color = Color(0xFF2E7D32),
            onSecondary: Color = Color.White,
            tertiary: Color = Color(0xFF7B1FA2),
            onTertiary: Color = Color.White,
            surface: Color = Color.Black,
            onSurface: Color = Color(0xFF1C1B1F),
            surfaceVariant: Color = Color(0xFF303030),
            onSurfaceVariant: Color = Color(0xFF49454F),
            error: Color = Color(0xFFB00020),
            onError: Color = Color.White,
            outline: Color = Color.Black.copy(alpha = 0.2f),
            outlineVariant: Color = Color.Black.copy(alpha = 0.1f),
            background: Color = Color(0xFFFFFBFE),
            onBackground: Color = Color(0xFF1C1B1F),
            scrim: Color = Color.Black.copy(alpha = 0.4f),
            inverseSurface: Color = Color(0xFF313033),
            inverseOnSurface: Color = Color(0xFFF4EFF4),
        ): GlassColorScheme = GlassColorScheme(
            primary = primary, onPrimary = onPrimary,
            secondary = secondary, onSecondary = onSecondary,
            tertiary = tertiary, onTertiary = onTertiary,
            surface = surface, onSurface = onSurface,
            surfaceVariant = surfaceVariant, onSurfaceVariant = onSurfaceVariant,
            error = error, onError = onError,
            outline = outline, outlineVariant = outlineVariant,
            background = background, onBackground = onBackground,
            scrim = scrim,
            inverseSurface = inverseSurface, inverseOnSurface = inverseOnSurface,
        )
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is GlassColorScheme) return false
        return primary == other.primary && onPrimary == other.onPrimary &&
            secondary == other.secondary && onSecondary == other.onSecondary &&
            tertiary == other.tertiary && onTertiary == other.onTertiary &&
            surface == other.surface && onSurface == other.onSurface &&
            surfaceVariant == other.surfaceVariant && onSurfaceVariant == other.onSurfaceVariant &&
            error == other.error && onError == other.onError &&
            outline == other.outline && outlineVariant == other.outlineVariant &&
            background == other.background && onBackground == other.onBackground &&
            scrim == other.scrim && inverseSurface == other.inverseSurface &&
            inverseOnSurface == other.inverseOnSurface
    }

    override fun hashCode(): Int {
        var result = primary.hashCode()
        result = 31 * result + onPrimary.hashCode()
        result = 31 * result + secondary.hashCode()
        result = 31 * result + onSecondary.hashCode()
        result = 31 * result + tertiary.hashCode()
        result = 31 * result + onTertiary.hashCode()
        result = 31 * result + surface.hashCode()
        result = 31 * result + onSurface.hashCode()
        result = 31 * result + surfaceVariant.hashCode()
        result = 31 * result + onSurfaceVariant.hashCode()
        result = 31 * result + error.hashCode()
        result = 31 * result + onError.hashCode()
        result = 31 * result + outline.hashCode()
        result = 31 * result + outlineVariant.hashCode()
        result = 31 * result + background.hashCode()
        result = 31 * result + onBackground.hashCode()
        result = 31 * result + scrim.hashCode()
        result = 31 * result + inverseSurface.hashCode()
        result = 31 * result + inverseOnSurface.hashCode()
        return result
    }
}

internal val LocalGlassColorScheme = staticCompositionLocalOf { GlassColorScheme.dark() }
