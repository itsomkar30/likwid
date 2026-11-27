package com.github.itsomkar30.liquidglass.core

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.view.Surface
import android.view.WindowManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalContext
import kotlin.math.sqrt

/** Default light direction: 30 degrees from top-left, matching the iOS reference look. */
internal val DEFAULT_LIGHT_DIR: Offset = Offset(0.866f, 0.5f)

/**
 * Returns a live 2D light-direction vector driven by the device gravity sensor
 * (falls back to accelerometer if gravity sensor is unavailable).
 * When no sensor is available the value stays at [DEFAULT_LIGHT_DIR].
 */
@Suppress("DEPRECATION") // defaultDisplay fallback for API < 30
@Composable
internal fun rememberSensorLightDir(): State<Offset> {
    val context = LocalContext.current
    val lightDir = remember { mutableStateOf(DEFAULT_LIGHT_DIR) }

    DisposableEffect(context) {
        val sm = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        // Prefer TYPE_GRAVITY; fall back to TYPE_ACCELEROMETER on devices that lack it
        val sensor = sm?.getDefaultSensor(Sensor.TYPE_GRAVITY)
            ?: sm?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        if (sm == null || sensor == null) return@DisposableEffect onDispose { }

        val wm = context.getSystemService(Context.WINDOW_SERVICE) as? WindowManager

        // Low-pass filter state — fast enough to feel live
        var fx = 0f
        var fy = 0f
        val alpha = 0.35f

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val gx = event.values[0]
                val gy = event.values[1]

                // Compensate for screen rotation
                val rotation = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    context.display?.rotation ?: wm?.defaultDisplay?.rotation
                } else {
                    wm?.defaultDisplay?.rotation
                } ?: Surface.ROTATION_0

                val (rx, ry) = when (rotation) {
                    Surface.ROTATION_90  ->  gy to -gx
                    Surface.ROTATION_180 -> -gx to -gy
                    Surface.ROTATION_270 -> -gy to  gx
                    else                 ->  gx to  gy
                }

                // Smooth sensor data
                fx += alpha * (rx - fx)
                fy += alpha * (ry - fy)

                val len = sqrt(fx * fx + fy * fy)
                if (len > 0.3f) {
                    // Map gravity to light direction (light opposes tilt)
                    val lx = -fx / len
                    val ly =  fy / len
                    val nl = sqrt(lx * lx + ly * ly)
                    lightDir.value =
                        if (nl > 0f) Offset(lx / nl, ly / nl) else DEFAULT_LIGHT_DIR
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) { /* unused */ }
        }

        sm.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_GAME)
        onDispose { sm.unregisterListener(listener) }
    }

    return lightDir
}
