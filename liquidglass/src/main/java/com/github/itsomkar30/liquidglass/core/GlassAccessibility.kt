package com.github.itsomkar30.liquidglass.core

import android.animation.ValueAnimator
import android.content.Context
import android.os.PowerManager
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

@Immutable
public class GlassAccessibilityState(
    public val highContrast: Boolean,
    public val reduceMotion: Boolean,
    public val powerSave: Boolean,
) {
    public val shouldDisableShader: Boolean get() = highContrast
    public val shouldDisableAnimations: Boolean get() = reduceMotion
    public val shouldReduceEffects: Boolean get() = powerSave
}

@Composable
public fun rememberGlassAccessibility(): GlassAccessibilityState {
    val context = LocalContext.current
    return remember {
        GlassAccessibilityState(
            highContrast = try {
                Settings.Secure.getInt(context.contentResolver, "high_text_contrast_enabled", 0) == 1
            } catch (_: Exception) { false },
            reduceMotion = !ValueAnimator.areAnimatorsEnabled(),
            powerSave = try {
                (context.getSystemService(Context.POWER_SERVICE) as? PowerManager)?.isPowerSaveMode == true
            } catch (_: Exception) { false },
        )
    }
}
