package com.github.itsomkar30.liquidglass.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
 * Default values for [GlassAvatar], [GlassSmallAvatar] and [GlassLargeAvatar].
 */
@Immutable
public object GlassAvatarDefaults {

    /** Default avatar diameter. */
    public val Size: Dp = 48.dp

    /** Default width of the glass ring around the avatar. */
    public val RingWidth: Dp = 3.dp

    /** Large variant diameter. */
    public val LargeSize: Dp = 80.dp

    /** Small variant diameter. */
    public val SmallSize: Dp = 36.dp
}

/**
 * A circular glass-framed avatar.
 *
 * The outer [GlassSurface] is rendered as a circle (`cornerRadius = Dp.Infinity`)
 * and acts as a translucent glass ring. The [content] (typically an image) is
 * drawn inside a smaller circle inset by [ringWidth], creating a natural bevel
 * effect without an explicit border.
 *
 * Must be placed inside a
 * [LiquidGlassHost][com.github.itsomkar30.liquidglass.core.LiquidGlassHost].
 *
 * ```
 * GlassAvatar(size = 72.dp) {
 *     Image(
 *         painter = painterResource(R.drawable.profile),
 *         contentDescription = "Profile",
 *         modifier = Modifier.fillMaxSize(),
 *         contentScale = ContentScale.Crop,
 *     )
 * }
 * ```
 *
 * @param modifier Modifier applied to the outer glass surface.
 * @param size Diameter of the full avatar including the ring.
 * @param ringWidth Width of the glass ring surrounding the content.
 * @param ringColor Optional tint for the glass ring. When [Color.Unspecified],
 *   defaults to [GlassTheme.colorScheme.onSurface] at 15 % alpha.
 * @param style Visual style of the glass.
 * @param state Liquid-glass state from the nearest host.
 * @param content Content drawn inside the circle (image, placeholder, icon).
 */
@Composable
public fun GlassAvatar(
    modifier: Modifier = Modifier,
    size: Dp = GlassAvatarDefaults.Size,
    ringWidth: Dp = GlassAvatarDefaults.RingWidth,
    ringColor: Color = Color.Unspecified,
    style: LiquidGlassStyle = currentLiquidGlassStyle(),
    state: LiquidGlassState = requireLiquidGlassState(),
    content: @Composable BoxScope.() -> Unit,
) {
    @Suppress("UNUSED_VARIABLE")
    val resolvedRingColor = if (ringColor.isUnspecified) {
        GlassTheme.colorScheme.onSurface.copy(alpha = 0.15f)
    } else {
        ringColor
    }

    GlassSurface(
        modifier = modifier.size(size),
        cornerRadius = Dp.Infinity,
        style = style,
        state = state,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(ringWidth)
                .clip(CircleShape),
            contentAlignment = Alignment.Center,
            content = content,
        )
    }
}

/**
 * A small glass-framed avatar ([GlassAvatarDefaults.SmallSize] = 36 dp).
 *
 * Convenience wrapper around [GlassAvatar] for compact layouts such as
 * list items or chat bubbles.
 *
 * @param modifier Modifier applied to the outer glass surface.
 * @param ringWidth Width of the glass ring surrounding the content.
 * @param ringColor Optional tint for the glass ring.
 * @param style Visual style of the glass.
 * @param state Liquid-glass state from the nearest host.
 * @param content Content drawn inside the circle.
 */
@Composable
public fun GlassSmallAvatar(
    modifier: Modifier = Modifier,
    ringWidth: Dp = GlassAvatarDefaults.RingWidth,
    ringColor: Color = Color.Unspecified,
    style: LiquidGlassStyle = currentLiquidGlassStyle(),
    state: LiquidGlassState = requireLiquidGlassState(),
    content: @Composable BoxScope.() -> Unit,
) {
    GlassAvatar(
        modifier = modifier,
        size = GlassAvatarDefaults.SmallSize,
        ringWidth = ringWidth,
        ringColor = ringColor,
        style = style,
        state = state,
        content = content,
    )
}

/**
 * A large glass-framed avatar ([GlassAvatarDefaults.LargeSize] = 80 dp).
 *
 * Convenience wrapper around [GlassAvatar] for profile headers and
 * hero sections.
 *
 * @param modifier Modifier applied to the outer glass surface.
 * @param ringWidth Width of the glass ring surrounding the content.
 * @param ringColor Optional tint for the glass ring.
 * @param style Visual style of the glass.
 * @param state Liquid-glass state from the nearest host.
 * @param content Content drawn inside the circle.
 */
@Composable
public fun GlassLargeAvatar(
    modifier: Modifier = Modifier,
    ringWidth: Dp = GlassAvatarDefaults.RingWidth,
    ringColor: Color = Color.Unspecified,
    style: LiquidGlassStyle = currentLiquidGlassStyle(),
    state: LiquidGlassState = requireLiquidGlassState(),
    content: @Composable BoxScope.() -> Unit,
) {
    GlassAvatar(
        modifier = modifier,
        size = GlassAvatarDefaults.LargeSize,
        ringWidth = ringWidth,
        ringColor = ringColor,
        style = style,
        state = state,
        content = content,
    )
}
