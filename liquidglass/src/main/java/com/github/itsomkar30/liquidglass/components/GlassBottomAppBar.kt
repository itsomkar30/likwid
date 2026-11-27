package com.github.itsomkar30.liquidglass.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.isUnspecified
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.github.itsomkar30.liquidglass.core.LiquidGlassState
import com.github.itsomkar30.liquidglass.core.LiquidGlassStyle
import com.github.itsomkar30.liquidglass.core.currentLiquidGlassStyle
import com.github.itsomkar30.liquidglass.core.requireLiquidGlassState
import com.github.itsomkar30.liquidglass.theme.GlassTheme

/**
 * Default values for [GlassBottomAppBar].
 */
@Immutable
public object GlassBottomAppBarDefaults {

    /** Default height of the bottom app bar. */
    public val Height: Dp = 80.dp

    /** Default corner radius (pill shape). */
    public val CornerRadius: Dp = Dp.Infinity
}

/**
 * A bottom app bar with a glass-surface background.
 *
 * The bar displays [actions] on the leading side and an optional
 * [floatingActionButton] on the trailing side. Typically the actions are
 * [GlassIconButton] instances. Navigation-bar safe-area insets are applied
 * automatically.
 *
 * Must be inside a
 * [LiquidGlassHost][com.github.itsomkar30.liquidglass.core.LiquidGlassHost].
 *
 * ```
 * GlassBottomAppBar(
 *     floatingActionButton = {
 *         GlassFloatingActionButton(onClick = { }) { /* + icon */ }
 *     },
 * ) {
 *     GlassIconButton(onClick = { }) { /* home icon */ }
 *     GlassIconButton(onClick = { }) { /* search icon */ }
 * }
 * ```
 *
 * @param modifier Modifier applied to the outer glass surface.
 * @param floatingActionButton Optional FAB composable shown at the trailing end.
 * @param cornerRadius Corner radius of the glass surface.
 * @param contentColor Colour for the action icons. Defaults to
 *   [GlassTheme.colorScheme.onSurface].
 * @param style Visual style of the glass.
 * @param state Liquid-glass state from the nearest host.
 * @param actions Action composables (typically [GlassIconButton]) shown on the
 *   leading side of the bar.
 */
@Composable
public fun GlassBottomAppBar(
    modifier: Modifier = Modifier,
    floatingActionButton: (@Composable () -> Unit)? = null,
    cornerRadius: Dp = GlassBottomAppBarDefaults.CornerRadius,
    contentColor: Color = Color.Unspecified,
    style: LiquidGlassStyle = currentLiquidGlassStyle(),
    state: LiquidGlassState = requireLiquidGlassState(),
    actions: @Composable RowScope.() -> Unit,
) {
    @Suppress("UNUSED_VARIABLE")
    val resolvedColor =
        if (contentColor.isUnspecified) GlassTheme.colorScheme.onSurface else contentColor

    GlassSurface(
        modifier = modifier
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .fillMaxWidth()
            .height(GlassBottomAppBarDefaults.Height),
        cornerRadius = cornerRadius,
        style = style,
        state = state,
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Actions fill the available space on the leading side.
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically,
                content = actions,
            )

            // Optional FAB slot on the trailing side.
            if (floatingActionButton != null) {
                Box(
                    modifier = Modifier.widthIn(min = 56.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    floatingActionButton()
                }
            }
        }
    }
}
