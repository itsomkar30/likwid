package com.github.itsomkar30.liquidglass.core

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier

/** The glass state shared by the glass widgets inside a [LiquidGlassHost]. */
internal val LocalLiquidGlassState = compositionLocalOf<LiquidGlassState?> { null }

/** The default look for glass widgets inside a [LiquidGlassHost]. */
internal val LocalLiquidGlassStyle = compositionLocalOf { LiquidGlassStyle() }

/** The state of the enclosing [LiquidGlassHost], or a clear error if there is none. */
@Composable
internal fun requireLiquidGlassState(): LiquidGlassState =
    LocalLiquidGlassState.current
        ?: error(
            "Glass widgets must be placed inside LiquidGlassHost { ... } " +
                "(or be given an explicit `state`)."
        )

/** The default style set by the enclosing [LiquidGlassHost]. */
@Composable
internal fun currentLiquidGlassStyle(): LiquidGlassStyle = LocalLiquidGlassStyle.current

/**
 * The easiest way to use glass widgets. Draws [background] (the content the
 * glass sees), then [content] on top of it. Glass widgets placed in [content]
 * find the state and the default [style] on their own.
 *
 * ```
 * LiquidGlassHost(background = { MyScreen() }) {
 *     GlassTopBar(title = "Home", modifier = Modifier.align(Alignment.TopCenter))
 *     GlassButton("Play", onClick = { }, modifier = Modifier.align(Alignment.Center))
 * }
 * ```
 *
 * @param background what the glass refracts and blurs (your screen content).
 * @param style default look for every glass widget inside; a widget can override it.
 * @param state share this state if you also need to use [liquidGlass] yourself.
 * @param enableSensor when true, the gravity sensor drives the specular highlight
 *                     direction so the glass responds to device tilt. Set false to
 *                     save battery or when the effect is not desired.
 */
@Composable
public fun LiquidGlassHost(
    background: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    style: LiquidGlassStyle = LiquidGlassStyle(),
    state: LiquidGlassState = rememberLiquidGlassState(),
    enableSensor: Boolean = true,
    content: @Composable BoxScope.() -> Unit
) {
    // Drive the glass highlight from the gravity sensor
    if (enableSensor) {
        val sensorDir by rememberSensorLightDir()
        state.lightDir = sensorDir
    }

    CompositionLocalProvider(
        LocalLiquidGlassState provides state,
        LocalLiquidGlassStyle provides style
    ) {
        Box(modifier.fillMaxSize()) {
            // Must come first: glass surfaces draw after (above) the source.
            Box(Modifier.fillMaxSize().liquidGlassSource(state)) {
                background()
            }
            content()
        }
    }
}
