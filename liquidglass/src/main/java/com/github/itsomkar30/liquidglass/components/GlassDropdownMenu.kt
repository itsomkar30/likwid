package com.github.itsomkar30.liquidglass.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.isUnspecified
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.github.itsomkar30.liquidglass.core.LiquidGlassState
import com.github.itsomkar30.liquidglass.core.LiquidGlassStyle
import com.github.itsomkar30.liquidglass.core.currentLiquidGlassStyle
import com.github.itsomkar30.liquidglass.core.requireLiquidGlassState
import com.github.itsomkar30.liquidglass.theme.GlassTheme

/**
 * Default values for [GlassDropdownMenu] and [GlassDropdownMenuItem].
 */
@Immutable
public object GlassDropdownMenuDefaults {

    /** Default corner radius for the menu surface. */
    public val CornerRadius: Dp = 16.dp

    /** Minimum width of the dropdown menu. */
    public val MinWidth: Dp = 112.dp

    /** Maximum width of the dropdown menu. */
    public val MaxWidth: Dp = 280.dp

    /** Height of a single menu item row. */
    public val ItemHeight: Dp = 48.dp
}

/**
 * An in-composition dropdown menu with a glass surface.
 *
 * Because the glass effect only works within the same composition tree as
 * [LiquidGlassHost][com.github.itsomkar30.liquidglass.core.LiquidGlassHost],
 * this menu renders inline rather than in a separate popup window. Position it
 * relative to its anchor using a [Box] with the desired alignment.
 *
 * The menu animates in with scale + fade when [expanded] becomes `true` and
 * animates out symmetrically. The caller is responsible for dismissal logic
 * (e.g. calling [onDismissRequest] when clicking outside the menu).
 *
 * ```
 * var expanded by remember { mutableStateOf(false) }
 *
 * Box {
 *     GlassIconButton(onClick = { expanded = true }) { Icon(...) }
 *
 *     GlassDropdownMenu(
 *         expanded = expanded,
 *         onDismissRequest = { expanded = false },
 *     ) {
 *         GlassDropdownMenuItem(
 *             text = { BasicText("Edit") },
 *             onClick = { expanded = false },
 *         )
 *     }
 * }
 * ```
 *
 * @param expanded Whether the menu is visible.
 * @param onDismissRequest Called when the menu should be dismissed.
 * @param modifier Modifier applied to the glass surface.
 * @param cornerRadius Corner radius of the menu surface.
 * @param style Visual style of the glass.
 * @param state Liquid-glass state from the nearest host.
 * @param content Menu items laid out in a vertical [Column].
 */
@Composable
public fun GlassDropdownMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = GlassDropdownMenuDefaults.CornerRadius,
    style: LiquidGlassStyle = currentLiquidGlassStyle(),
    state: LiquidGlassState = requireLiquidGlassState(),
    content: @Composable ColumnScope.() -> Unit,
) {
    // Keep the menu in composition while the close animation runs.
    var showMenu by remember { mutableStateOf(expanded) }
    if (expanded) {
        showMenu = true
    }

    val alpha by animateFloatAsState(
        targetValue = if (expanded) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.9f, stiffness = 300f),
        label = "menuAlpha",
        finishedListener = { value ->
            if (value == 0f) {
                showMenu = false
            }
        },
    )

    val scale by animateFloatAsState(
        targetValue = if (expanded) 1f else 0.9f,
        animationSpec = spring(dampingRatio = 0.9f, stiffness = 300f),
        label = "menuScale",
    )

    if (!showMenu) return

    GlassSurface(
        modifier = modifier
            .widthIn(
                min = GlassDropdownMenuDefaults.MinWidth,
                max = GlassDropdownMenuDefaults.MaxWidth,
            )
            .graphicsLayer {
                this.alpha = alpha
                scaleX = scale
                scaleY = scale
                // Scale from top-start for a natural appearance.
                transformOrigin = TransformOrigin(0f, 0f)
            }
            // Block clicks from passing through to content behind the menu.
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {},
            ),
        cornerRadius = cornerRadius,
        contentAlignment = Alignment.TopStart,
        style = style,
        state = state,
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp),
            content = content,
        )
    }
}

/**
 * A single item for [GlassDropdownMenu].
 *
 * Lays out an optional [leadingIcon], [text], and optional [trailingIcon] in
 * a horizontal row. Tapping the item calls [onClick].
 *
 * @param text Primary text slot.
 * @param onClick Called when the item is tapped. Typically also calls
 *   `onDismissRequest` on the parent menu.
 * @param modifier Modifier applied to the item row.
 * @param enabled Whether the item is interactive.
 * @param leadingIcon Optional icon slot at the start of the row.
 * @param trailingIcon Optional icon slot at the end of the row.
 * @param contentColor Colour for item content. Defaults to
 *   [GlassTheme.colorScheme.onSurface].
 */
@Composable
public fun GlassDropdownMenuItem(
    text: @Composable () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    contentColor: Color = Color.Unspecified,
) {
    @Suppress("UNUSED_VARIABLE")
    val resolvedColor =
        if (contentColor.isUnspecified) GlassTheme.colorScheme.onSurface else contentColor

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(GlassDropdownMenuDefaults.ItemHeight)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                enabled = enabled,
                onClick = onClick,
            )
            .padding(horizontal = 12.dp)
            .alpha(if (enabled) 1f else DISABLED_CONTENT_ALPHA),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (leadingIcon != null) {
            Box(
                modifier = Modifier.size(24.dp),
                contentAlignment = Alignment.Center,
            ) {
                leadingIcon()
            }
        }

        Box(modifier = Modifier.weight(1f)) {
            text()
        }

        if (trailingIcon != null) {
            Box(
                modifier = Modifier.size(24.dp),
                contentAlignment = Alignment.Center,
            ) {
                trailingIcon()
            }
        }
    }
}
