package com.github.itsomkar30.liquidglass.core

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset

/**
 * Mutable state holder for touch-local bulge effects on a glass surface.
 *
 * Create one per interactive glass widget with [rememberGlassTouchState] and
 * pass it to both the press handler (`glassPress`) and the glass modifier
 * (`liquidGlass` / `GlassSurface`). The shader reads these values to produce a
 * Gaussian magnification bump at the touch point.
 */
@Stable
public class GlassTouchState internal constructor() {
    /** Animated press amount: 0 (released) to 1 (fully pressed). */
    public var pressAmount: Float by mutableFloatStateOf(0f)

    /** Last known touch position relative to the surface's top-left corner. */
    public var pressOffset: Offset by mutableStateOf(Offset.Zero)
}

/** Creates and remembers a [GlassTouchState] for the current composition. */
@Composable
public fun rememberGlassTouchState(): GlassTouchState = remember { GlassTouchState() }
