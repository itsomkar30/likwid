package com.github.itsomkar30.liquidglass.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicText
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
import com.github.itsomkar30.liquidglass.core.rememberGlassTouchState
import com.github.itsomkar30.liquidglass.core.requireLiquidGlassState
import com.github.itsomkar30.liquidglass.theme.GlassTheme

/**
 * Default values for glass floating-action-button variants.
 */
@Immutable
public object GlassFabDefaults {

    /** Default size for [GlassFloatingActionButton]. */
    public val FabSize: Dp = 56.dp

    /** Default corner radius for [GlassFloatingActionButton]. */
    public val FabCornerRadius: Dp = 16.dp

    /** Default size for [GlassSmallFloatingActionButton]. */
    public val SmallFabSize: Dp = 40.dp

    /** Default corner radius for [GlassSmallFloatingActionButton]. */
    public val SmallFabCornerRadius: Dp = 12.dp

    /** Default size for [GlassLargeFloatingActionButton]. */
    public val LargeFabSize: Dp = 96.dp

    /** Default corner radius for [GlassLargeFloatingActionButton]. */
    public val LargeFabCornerRadius: Dp = 28.dp

    /** Height of the [GlassExtendedFloatingActionButton]. */
    public val ExtendedFabHeight: Dp = 56.dp
}

/**
 * A standard-sized glass floating action button.
 *
 * Displays any [content] centred inside a glass surface. The button grows
 * slightly while pressed via a spring animation.
 *
 * @param onClick Called when the FAB is tapped.
 * @param modifier Modifier applied to the outer glass surface.
 * @param cornerRadius Corner radius of the glass shape.
 * @param size Overall width and height of the FAB.
 * @param style Visual style of the glass.
 * @param state Liquid-glass state from the nearest host.
 * @param content Icon or other composable content centred in the FAB.
 */
@Composable
public fun GlassFloatingActionButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = GlassFabDefaults.FabCornerRadius,
    size: Dp = GlassFabDefaults.FabSize,
    style: LiquidGlassStyle = currentLiquidGlassStyle(),
    state: LiquidGlassState = requireLiquidGlassState(),
    content: @Composable BoxScope.() -> Unit,
) {
    val touchState = rememberGlassTouchState()
    GlassSurface(
        modifier = modifier
            .size(size)
            .glassPress(enabled = true, onClick = onClick, touchState = touchState),
        cornerRadius = cornerRadius,
        style = style,
        state = state,
        touchState = touchState,
        content = content,
    )
}

/**
 * A small glass floating action button.
 *
 * Identical to [GlassFloatingActionButton] but with a smaller default
 * [size] and [cornerRadius], intended for secondary or supplementary actions.
 *
 * @param onClick Called when the FAB is tapped.
 * @param modifier Modifier applied to the outer glass surface.
 * @param size Overall width and height of the FAB.
 * @param cornerRadius Corner radius of the glass shape.
 * @param style Visual style of the glass.
 * @param state Liquid-glass state from the nearest host.
 * @param content Icon or other composable content centred in the FAB.
 */
@Composable
public fun GlassSmallFloatingActionButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = GlassFabDefaults.SmallFabSize,
    cornerRadius: Dp = GlassFabDefaults.SmallFabCornerRadius,
    style: LiquidGlassStyle = currentLiquidGlassStyle(),
    state: LiquidGlassState = requireLiquidGlassState(),
    content: @Composable BoxScope.() -> Unit,
) {
    val touchState = rememberGlassTouchState()
    GlassSurface(
        modifier = modifier
            .size(size)
            .glassPress(enabled = true, onClick = onClick, touchState = touchState),
        cornerRadius = cornerRadius,
        style = style,
        state = state,
        touchState = touchState,
        content = content,
    )
}

/**
 * A large glass floating action button.
 *
 * Identical to [GlassFloatingActionButton] but with a larger default
 * [size] and [cornerRadius], intended for primary hero actions.
 *
 * @param onClick Called when the FAB is tapped.
 * @param modifier Modifier applied to the outer glass surface.
 * @param cornerRadius Corner radius of the glass shape.
 * @param size Overall width and height of the FAB.
 * @param style Visual style of the glass.
 * @param state Liquid-glass state from the nearest host.
 * @param content Icon or other composable content centred in the FAB.
 */
@Composable
public fun GlassLargeFloatingActionButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = GlassFabDefaults.LargeFabCornerRadius,
    size: Dp = GlassFabDefaults.LargeFabSize,
    style: LiquidGlassStyle = currentLiquidGlassStyle(),
    state: LiquidGlassState = requireLiquidGlassState(),
    content: @Composable BoxScope.() -> Unit,
) {
    val touchState = rememberGlassTouchState()
    GlassSurface(
        modifier = modifier
            .size(size)
            .glassPress(enabled = true, onClick = onClick, touchState = touchState),
        cornerRadius = cornerRadius,
        style = style,
        state = state,
        touchState = touchState,
        content = content,
    )
}

/**
 * An extended glass floating action button with a text label and optional icon.
 *
 * The button uses a pill shape ([Dp.Infinity] corner radius) and lays out
 * the [icon] and [text] in a horizontal row with consistent spacing.
 *
 * @param onClick Called when the FAB is tapped.
 * @param text The text label displayed in the FAB.
 * @param modifier Modifier applied to the outer glass surface.
 * @param icon Optional composable displayed before the text label.
 * @param contentColor Color for the text label.
 *   Defaults to [GlassTheme.colorScheme.onSurface].
 * @param style Visual style of the glass.
 * @param state Liquid-glass state from the nearest host.
 */
@Composable
public fun GlassExtendedFloatingActionButton(
    onClick: () -> Unit,
    text: String,
    modifier: Modifier = Modifier,
    icon: (@Composable () -> Unit)? = null,
    contentColor: Color = Color.Unspecified,
    style: LiquidGlassStyle = currentLiquidGlassStyle(),
    state: LiquidGlassState = requireLiquidGlassState(),
) {
    val resolvedColor =
        if (contentColor.isUnspecified) GlassTheme.colorScheme.onSurface else contentColor

    val touchState = rememberGlassTouchState()
    GlassSurface(
        modifier = modifier
            .height(GlassFabDefaults.ExtendedFabHeight)
            .glassPress(enabled = true, onClick = onClick, touchState = touchState),
        cornerRadius = Dp.Infinity,
        style = style,
        state = state,
        touchState = touchState,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            icon?.invoke()
            BasicText(
                text = text,
                style = GlassTheme.typography.labelLarge.copy(color = resolvedColor),
            )
        }
    }
}
