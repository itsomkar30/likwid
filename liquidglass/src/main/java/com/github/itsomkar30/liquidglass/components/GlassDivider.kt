package com.github.itsomkar30.liquidglass.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.isUnspecified
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.github.itsomkar30.liquidglass.theme.GlassTheme

/**
 * A horizontal divider line.
 *
 * This is a lightweight utility — it does **not** use a glass surface. It
 * simply draws a thin coloured line, defaulting to
 * [GlassTheme.colorScheme.outlineVariant] so it blends naturally with
 * glass widgets.
 *
 * @param modifier Modifier applied to the divider box.
 * @param color Colour of the line. Defaults to
 *   [GlassTheme.colorScheme.outlineVariant].
 * @param thickness Thickness (height) of the line.
 */
@Composable
public fun GlassDivider(
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    thickness: Dp = 1.dp,
) {
    val resolvedColor =
        if (color.isUnspecified) GlassTheme.colorScheme.outlineVariant else color

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(thickness)
            .background(resolvedColor),
    )
}

/**
 * A vertical divider line.
 *
 * The vertical counterpart of [GlassDivider]. It fills the available height
 * and defaults to [GlassTheme.colorScheme.outlineVariant].
 *
 * @param modifier Modifier applied to the divider box.
 * @param color Colour of the line. Defaults to
 *   [GlassTheme.colorScheme.outlineVariant].
 * @param thickness Thickness (width) of the line.
 */
@Composable
public fun GlassVerticalDivider(
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    thickness: Dp = 1.dp,
) {
    val resolvedColor =
        if (color.isUnspecified) GlassTheme.colorScheme.outlineVariant else color

    Box(
        modifier = modifier
            .fillMaxHeight()
            .width(thickness)
            .background(resolvedColor),
    )
}
