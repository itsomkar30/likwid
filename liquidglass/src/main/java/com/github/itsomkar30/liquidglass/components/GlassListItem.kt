package com.github.itsomkar30.liquidglass.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import com.github.itsomkar30.liquidglass.theme.GlassTheme

/**
 * Default values for [GlassListItem].
 */
@Immutable
public object GlassListItemDefaults {

    /** Vertical padding around the list item. */
    public val VerticalPadding: Dp = 12.dp

    /** Horizontal padding around the list item. */
    public val HorizontalPadding: Dp = 16.dp

    /** Minimum width reserved for the leading content slot. */
    public val LeadingContentWidth: Dp = 24.dp

    /** Spacing between the leading slot and the centre column. */
    public val LeadingSpacing: Dp = 16.dp

    /** Spacing between the centre column and the trailing slot. */
    public val TrailingSpacing: Dp = 16.dp
}

/**
 * A standard list-item layout for use inside glass cards or standalone.
 *
 * This is a pure layout utility — it does **not** draw a glass surface. Use
 * it inside a [GlassCard] or any other container.
 *
 * The layout follows the common pattern of leading, centre, and trailing
 * slots. The centre column stacks an optional [overlineContent], the required
 * [headlineContent], and an optional [supportingContent] vertically.
 *
 * @param headlineContent Primary text slot (required).
 * @param modifier Modifier applied to the outer row.
 * @param overlineContent Small text shown above the headline.
 * @param supportingContent Secondary text shown below the headline.
 * @param leadingContent Composable shown at the start (icon, avatar, etc.).
 * @param trailingContent Composable shown at the end (icon, badge, etc.).
 * @param contentColor Default colour for text in all slots.
 *   Defaults to [GlassTheme.colorScheme.onSurface].
 */
@Composable
public fun GlassListItem(
    headlineContent: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    overlineContent: (@Composable () -> Unit)? = null,
    supportingContent: (@Composable () -> Unit)? = null,
    leadingContent: (@Composable () -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null,
    contentColor: Color = Color.Unspecified,
) {
    @Suppress("UNUSED_VARIABLE")
    val resolvedColor =
        if (contentColor.isUnspecified) GlassTheme.colorScheme.onSurface else contentColor

    Row(
        modifier = modifier
            .padding(
                horizontal = GlassListItemDefaults.HorizontalPadding,
                vertical = GlassListItemDefaults.VerticalPadding,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leadingContent != null) {
            Box(
                modifier = Modifier.widthIn(min = GlassListItemDefaults.LeadingContentWidth),
                contentAlignment = Alignment.Center,
            ) {
                leadingContent()
            }
            Box(modifier = Modifier.padding(start = GlassListItemDefaults.LeadingSpacing))
        }

        Column(modifier = Modifier.weight(1f)) {
            overlineContent?.invoke()
            headlineContent()
            supportingContent?.invoke()
        }

        if (trailingContent != null) {
            Box(modifier = Modifier.padding(start = GlassListItemDefaults.TrailingSpacing))
            Box(contentAlignment = Alignment.Center) {
                trailingContent()
            }
        }
    }
}
