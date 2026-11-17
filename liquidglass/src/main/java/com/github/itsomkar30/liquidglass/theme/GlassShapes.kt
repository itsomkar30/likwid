package com.github.itsomkar30.liquidglass.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Corner-radius scale for glass components.
 *
 * | Level        | Default  | Typical use                     |
 * |--------------|----------|---------------------------------|
 * | [extraSmall] | 4 dp     | Badges, tiny indicators         |
 * | [small]      | 8 dp     | Chips, text fields              |
 * | [medium]     | 16 dp    | Cards, menus, search bars       |
 * | [large]      | 24 dp    | Dialogs, drawers                |
 * | [extraLarge] | 32 dp    | Bottom sheets                   |
 * | [full]       | Infinity | Pills, circular buttons, FABs   |
 */
@Immutable
public class GlassShapes(
    public val extraSmall: Dp = 4.dp,
    public val small: Dp = 8.dp,
    public val medium: Dp = 16.dp,
    public val large: Dp = 24.dp,
    public val extraLarge: Dp = 32.dp,
    public val full: Dp = Dp.Infinity,
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is GlassShapes) return false
        return extraSmall == other.extraSmall && small == other.small &&
            medium == other.medium && large == other.large &&
            extraLarge == other.extraLarge && full == other.full
    }

    override fun hashCode(): Int {
        var result = extraSmall.hashCode()
        result = 31 * result + small.hashCode()
        result = 31 * result + medium.hashCode()
        result = 31 * result + large.hashCode()
        result = 31 * result + extraLarge.hashCode()
        result = 31 * result + full.hashCode()
        return result
    }
}

internal val LocalGlassShapes = staticCompositionLocalOf { GlassShapes() }
