package com.github.itsomkar30.liquidglass.internal

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.sign

/** Sizes resolved once per composition (px). */
internal class NavBarLayout(
    val docked: Boolean,
    val barWpx: Float,
    val barHpx: Float,
    val bottomMarginPx: Float,
    val bottomInsetPx: Int,
    val itemWpx: Float,
)

/** Material options chosen by the caller. */
internal class GlassSettings(
    val frosted: Boolean,
    val blur: Dp,
    val refraction: Float,
    val tint: Color,
)

/** Where the bar and the selection droplet are, in window px. Shared by every renderer. */
internal class NavBarGeometry(
    val barCx: Float,
    val barCy: Float,
    val barHalfW: Float,
    val barHalfH: Float,
    val barRadius: Float,
    val indCx: Float,
    val indCy: Float,
    val indHalfW: Float,
    val indHalfH: Float,
)

internal fun Density.navBarGeometry(
    w: Float,
    h: Float,
    l: NavBarLayout,
    animX: Float,
    targetX: Float,
    press: Float
): NavBarGeometry {
    val rowCy = h - l.bottomInsetPx - l.bottomMarginPx - l.barHpx / 2f

    val barCy: Float
    val barHalfW: Float
    val barHalfH: Float
    val barRadius: Float
    if (l.docked) {
        // extends past the sides and bottom so only the top edge is visible
        val ext = 48.dp.toPx()
        val top = h - l.bottomInsetPx - l.barHpx
        val bottom = h + ext
        barCy = (top + bottom) / 2f
        barHalfW = w / 2f + ext
        barHalfH = (bottom - top) / 2f
        barRadius = 0f
    } else {
        barCy = rowCy
        barHalfW = l.barWpx / 2f
        barHalfH = l.barHpx / 2f
        barRadius = barHalfH
    }
    val barLeft = w / 2f - l.barWpx / 2f

    // Spring lag behind the target stretches the droplet.
    val remaining = targetX - animX
    val maxStretch = 16.dp.toPx()
    val stretch = min(abs(remaining) * 0.30f, maxStretch)
    val dir = sign(remaining)

    val baseHalfW = (l.itemWpx - 8.dp.toPx()) / 2f
    val baseHalfH = (l.barHpx - 10.dp.toPx()) / 2f
    val indHalfW = baseHalfW * (1f + 0.08f * press) + stretch * 0.5f
    val indHalfH = baseHalfH * (1f + 0.20f * press) * (1f - 0.06f * stretch / maxStretch)

    return NavBarGeometry(
        barCx = w / 2f,
        barCy = barCy,
        barHalfW = barHalfW,
        barHalfH = barHalfH,
        barRadius = barRadius,
        indCx = barLeft + animX + dir * stretch * 0.25f,
        indCy = rowCy,
        indHalfW = indHalfW,
        indHalfH = indHalfH,
    )
}
