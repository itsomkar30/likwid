package com.github.itsomkar30.liquidglass.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * Type scale for glass components, mirroring the Material 3 type scale.
 *
 * Styles do **not** include a colour: each component applies the appropriate
 * colour from [GlassColorScheme] itself, so the same typography works across
 * light, dark, and custom colour schemes without modification.
 */
@Immutable
public class GlassTypography(
    public val displayLarge: TextStyle = DefaultDisplayLarge,
    public val displayMedium: TextStyle = DefaultDisplayMedium,
    public val displaySmall: TextStyle = DefaultDisplaySmall,
    public val headlineLarge: TextStyle = DefaultHeadlineLarge,
    public val headlineMedium: TextStyle = DefaultHeadlineMedium,
    public val headlineSmall: TextStyle = DefaultHeadlineSmall,
    public val titleLarge: TextStyle = DefaultTitleLarge,
    public val titleMedium: TextStyle = DefaultTitleMedium,
    public val titleSmall: TextStyle = DefaultTitleSmall,
    public val bodyLarge: TextStyle = DefaultBodyLarge,
    public val bodyMedium: TextStyle = DefaultBodyMedium,
    public val bodySmall: TextStyle = DefaultBodySmall,
    public val labelLarge: TextStyle = DefaultLabelLarge,
    public val labelMedium: TextStyle = DefaultLabelMedium,
    public val labelSmall: TextStyle = DefaultLabelSmall,
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is GlassTypography) return false
        return displayLarge == other.displayLarge && displayMedium == other.displayMedium &&
            displaySmall == other.displaySmall && headlineLarge == other.headlineLarge &&
            headlineMedium == other.headlineMedium && headlineSmall == other.headlineSmall &&
            titleLarge == other.titleLarge && titleMedium == other.titleMedium &&
            titleSmall == other.titleSmall && bodyLarge == other.bodyLarge &&
            bodyMedium == other.bodyMedium && bodySmall == other.bodySmall &&
            labelLarge == other.labelLarge && labelMedium == other.labelMedium &&
            labelSmall == other.labelSmall
    }

    override fun hashCode(): Int {
        var result = displayLarge.hashCode()
        result = 31 * result + displayMedium.hashCode()
        result = 31 * result + displaySmall.hashCode()
        result = 31 * result + headlineLarge.hashCode()
        result = 31 * result + headlineMedium.hashCode()
        result = 31 * result + headlineSmall.hashCode()
        result = 31 * result + titleLarge.hashCode()
        result = 31 * result + titleMedium.hashCode()
        result = 31 * result + titleSmall.hashCode()
        result = 31 * result + bodyLarge.hashCode()
        result = 31 * result + bodyMedium.hashCode()
        result = 31 * result + bodySmall.hashCode()
        result = 31 * result + labelLarge.hashCode()
        result = 31 * result + labelMedium.hashCode()
        result = 31 * result + labelSmall.hashCode()
        return result
    }
}

// ---------------------------------------------------------------------------
// Default styles — Material 3 type scale, platform sans-serif font
// ---------------------------------------------------------------------------
private val Font = FontFamily.SansSerif

internal val DefaultDisplayLarge = TextStyle(
    fontFamily = Font, fontWeight = FontWeight.Normal,
    fontSize = 57.sp, lineHeight = 64.sp, letterSpacing = (-0.25).sp,
)
internal val DefaultDisplayMedium = TextStyle(
    fontFamily = Font, fontWeight = FontWeight.Normal,
    fontSize = 45.sp, lineHeight = 52.sp,
)
internal val DefaultDisplaySmall = TextStyle(
    fontFamily = Font, fontWeight = FontWeight.Normal,
    fontSize = 36.sp, lineHeight = 44.sp,
)
internal val DefaultHeadlineLarge = TextStyle(
    fontFamily = Font, fontWeight = FontWeight.Normal,
    fontSize = 32.sp, lineHeight = 40.sp,
)
internal val DefaultHeadlineMedium = TextStyle(
    fontFamily = Font, fontWeight = FontWeight.Normal,
    fontSize = 28.sp, lineHeight = 36.sp,
)
internal val DefaultHeadlineSmall = TextStyle(
    fontFamily = Font, fontWeight = FontWeight.Normal,
    fontSize = 24.sp, lineHeight = 32.sp,
)
internal val DefaultTitleLarge = TextStyle(
    fontFamily = Font, fontWeight = FontWeight.Normal,
    fontSize = 22.sp, lineHeight = 28.sp,
)
internal val DefaultTitleMedium = TextStyle(
    fontFamily = Font, fontWeight = FontWeight.Medium,
    fontSize = 16.sp, lineHeight = 24.sp, letterSpacing = 0.15.sp,
)
internal val DefaultTitleSmall = TextStyle(
    fontFamily = Font, fontWeight = FontWeight.Medium,
    fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 0.1.sp,
)
internal val DefaultBodyLarge = TextStyle(
    fontFamily = Font, fontWeight = FontWeight.Normal,
    fontSize = 16.sp, lineHeight = 24.sp, letterSpacing = 0.5.sp,
)
internal val DefaultBodyMedium = TextStyle(
    fontFamily = Font, fontWeight = FontWeight.Normal,
    fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 0.25.sp,
)
internal val DefaultBodySmall = TextStyle(
    fontFamily = Font, fontWeight = FontWeight.Normal,
    fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 0.4.sp,
)
internal val DefaultLabelLarge = TextStyle(
    fontFamily = Font, fontWeight = FontWeight.Medium,
    fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 0.1.sp,
)
internal val DefaultLabelMedium = TextStyle(
    fontFamily = Font, fontWeight = FontWeight.Medium,
    fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 0.5.sp,
)
internal val DefaultLabelSmall = TextStyle(
    fontFamily = Font, fontWeight = FontWeight.Medium,
    fontSize = 11.sp, lineHeight = 16.sp, letterSpacing = 0.5.sp,
)

internal val LocalGlassTypography = staticCompositionLocalOf { GlassTypography() }
