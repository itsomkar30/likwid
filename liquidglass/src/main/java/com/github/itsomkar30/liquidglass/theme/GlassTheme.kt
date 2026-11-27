package com.github.itsomkar30.liquidglass.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable

/**
 * Central theming engine for all glass components.
 *
 * Wrapping your content in the [GlassTheme] composable provides consistent
 * [colorScheme], [typography] and [shapes] to every glass widget inside.
 * Access the current values with [GlassTheme.colorScheme],
 * [GlassTheme.typography] and [GlassTheme.shapes].
 *
 * ```
 * GlassTheme(colorScheme = GlassColorScheme.dark()) {
 *     LiquidGlassHost(
 *         background = { MyBackground() },
 *         style = LiquidGlassStyle(tint = GlassTheme.colorScheme.surface),
 *     ) {
 *         GlassTopBar(title = "Home")
 *         GlassCard { Text("Hello glass") }
 *     }
 * }
 * ```
 *
 * Nest [GlassTheme] calls to override values for a subtree without affecting
 * the rest of the app.
 */
public object GlassTheme {

    /** The current [GlassColorScheme] provided by the nearest [GlassTheme]. */
    public val colorScheme: GlassColorScheme
        @Composable @ReadOnlyComposable get() = LocalGlassColorScheme.current

    /** The current [GlassTypography] provided by the nearest [GlassTheme]. */
    public val typography: GlassTypography
        @Composable @ReadOnlyComposable get() = LocalGlassTypography.current

    /** The current [GlassShapes] provided by the nearest [GlassTheme]. */
    public val shapes: GlassShapes
        @Composable @ReadOnlyComposable get() = LocalGlassShapes.current
}

/**
 * Sets [colorScheme], [typography] and [shapes] for every glass widget inside
 * [content]. Parameters default to the current values so you only need to
 * supply the ones you want to change.
 *
 * @param darkTheme convenience toggle: when `true` (the default), [GlassColorScheme.dark]
 *                  is used unless you override [colorScheme] explicitly.
 */
@Composable
public fun GlassTheme(
    darkTheme: Boolean = true,
    colorScheme: GlassColorScheme = if (darkTheme) GlassColorScheme.dark() else GlassColorScheme.light(),
    typography: GlassTypography = GlassTheme.typography,
    shapes: GlassShapes = GlassTheme.shapes,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalGlassColorScheme provides colorScheme,
        LocalGlassTypography provides typography,
        LocalGlassShapes provides shapes,
        content = content,
    )
}
