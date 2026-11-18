package com.github.itsomkar30.liquidglass.components

import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.isUnspecified
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.itsomkar30.liquidglass.core.LiquidGlassState
import com.github.itsomkar30.liquidglass.core.LiquidGlassStyle
import com.github.itsomkar30.liquidglass.core.currentLiquidGlassStyle
import com.github.itsomkar30.liquidglass.core.requireLiquidGlassState
import com.github.itsomkar30.liquidglass.theme.GlassTheme

/**
 * Default values for [GlassBadge].
 */
@Immutable
public object GlassBadgeDefaults {

    /** Diameter of the small dot badge (no count). */
    public val DotSize: Dp = 8.dp

    /** Height of the count badge. */
    public val CountHeight: Dp = 16.dp

    /** Minimum width of the count badge (keeps single-digit numbers circular). */
    public val CountMinWidth: Dp = 16.dp
}

/**
 * A small glass notification indicator.
 *
 * When [count] is `null` a tiny dot badge is shown — useful for drawing
 * attention without a specific number. When [count] is provided the badge
 * expands to a pill that displays the value.
 *
 * @param modifier Modifier applied to the glass surface.
 * @param count The number to display. `null` renders a dot badge.
 * @param contentColor Colour of the count text.
 *   Defaults to [GlassTheme.colorScheme.onSurface].
 * @param badgeColor Not used for the glass tint (the glass style handles that)
 *   but reserved for future use or overlay colouring.
 * @param style Visual style of the glass.
 * @param state Liquid-glass state from the nearest host.
 */
@Composable
public fun GlassBadge(
    modifier: Modifier = Modifier,
    count: Int? = null,
    contentColor: Color = Color.Unspecified,
    badgeColor: Color = Color.Unspecified,
    style: LiquidGlassStyle = currentLiquidGlassStyle(),
    state: LiquidGlassState = requireLiquidGlassState(),
) {
    if (count == null) {
        // Dot badge — small circle, no text.
        GlassSurface(
            modifier = modifier
                .semantics { contentDescription = "notification" }
                .size(GlassBadgeDefaults.DotSize),
            cornerRadius = Dp.Infinity,
            shadow = false,
            style = style,
            state = state,
        ) { /* empty */ }
    } else {
        val resolvedContentColor =
            if (contentColor.isUnspecified) GlassTheme.colorScheme.onSurface else contentColor
        val displayText = if (count > 999) "999+" else count.toString()

        GlassSurface(
            modifier = modifier
                .semantics { contentDescription = "$count notifications" }
                .defaultMinSize(
                    minWidth = GlassBadgeDefaults.CountMinWidth,
                    minHeight = GlassBadgeDefaults.CountHeight,
                ),
            cornerRadius = Dp.Infinity,
            shadow = false,
            style = style,
            state = state,
        ) {
            BasicText(
                text = displayText,
                modifier = Modifier.padding(horizontal = 4.dp),
                style = GlassTheme.typography.labelSmall.copy(
                    color = resolvedContentColor,
                    fontSize = 10.sp,
                    lineHeight = 12.sp,
                ),
            )
        }
    }
}
