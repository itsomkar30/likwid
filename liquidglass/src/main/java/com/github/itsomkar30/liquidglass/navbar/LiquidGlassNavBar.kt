package com.github.itsomkar30.liquidglass.navbar

import android.annotation.SuppressLint
import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.itsomkar30.liquidglass.core.LiquidGlassType
import com.github.itsomkar30.liquidglass.core.rememberSensorLightDir
import com.github.itsomkar30.liquidglass.internal.GlassSettings
import com.github.itsomkar30.liquidglass.internal.NavBarLayout
import com.github.itsomkar30.liquidglass.internal.NavBarShaderRenderer
import com.github.itsomkar30.liquidglass.internal.NavHeartIcon
import com.github.itsomkar30.liquidglass.internal.NavHomeIcon
import com.github.itsomkar30.liquidglass.internal.NavProfileIcon
import com.github.itsomkar30.liquidglass.internal.NavSearchIcon
import com.github.itsomkar30.liquidglass.internal.drawFallbackGlass
import com.github.itsomkar30.liquidglass.internal.navBarGeometry

/** Shape of the bar. */
public enum class LiquidNavBarStyle {
    /** Inset pill floating above the content. */
    Floating,

    /** Full-width bar attached to the bottom edge (sits above the system inset). */
    Docked
}

public object LiquidGlassNavBarDefaults {
    public val LiquidBlur: Dp = 2.dp
    public val FrostedBlur: Dp = 14.dp
    public val BarHeight: Dp = 64.dp
    public val MaxBarWidth: Dp = 380.dp
    public val MaxBlur: Dp = 24.dp

    /** The blur used for [type] when the caller doesn't pass one. */
    public fun blurFor(type: LiquidGlassType): Dp = when (type) {
        LiquidGlassType.Liquid -> LiquidBlur
        LiquidGlassType.Frosted -> FrostedBlur
        LiquidGlassType.Clear -> LiquidBlur
        else -> LiquidBlur
    }
}

/**
 * A tab. [icon] receives the tint to use (full colour when selected, dimmed
 * otherwise) so any composable can be used. See the [ImageVector] / [Painter]
 * factories for the common cases.
 */
@Immutable
public class LiquidNavItem(
    public val label: String,
    public val icon: @Composable (tint: Color) -> Unit
)

public fun LiquidNavItem(label: String, icon: ImageVector, iconSize: Dp = 26.dp): LiquidNavItem =
    LiquidNavItem(label) { tint ->
        Image(
            painter = rememberVectorPainter(icon),
            contentDescription = label,
            modifier = Modifier.size(iconSize),
            colorFilter = ColorFilter.tint(tint)
        )
    }

public fun LiquidNavItem(label: String, icon: Painter, iconSize: Dp = 26.dp): LiquidNavItem =
    LiquidNavItem(label) { tint ->
        Image(
            painter = icon,
            contentDescription = label,
            modifier = Modifier.size(iconSize),
            colorFilter = ColorFilter.tint(tint)
        )
    }

public val DefaultLiquidNavItems: List<LiquidNavItem> = listOf(
    LiquidNavItem("Home") { NavHomeIcon(it) },
    LiquidNavItem("Search") { NavSearchIcon(it) },
    LiquidNavItem("Favorites") { NavHeartIcon(it) },
    LiquidNavItem("Profile") { NavProfileIcon(it) },
)

/**
 * Draws [backdrop] full-screen and floats a liquid glass tab bar above it. The
 * bar refracts / blurs whatever the backdrop shows. Tap a tab, or press and
 * drag the lens across the bar.
 *
 * On API 33+ the glass is an AGSL shader. Below that (or with
 * [enableShader] = false) it falls back to a translucent tinted surface with
 * the same layout and behaviour; blur and refraction are not applied there.
 *
 * @param glassType [LiquidGlassType.Liquid] (clear, refractive) or [LiquidGlassType.Frosted].
 * @param barStyle [LiquidNavBarStyle.Floating] pill or [LiquidNavBarStyle.Docked] full-width bar.
 * @param blur backdrop blur radius under the bar; [Dp.Unspecified] = the glass type's default.
 *             Clamped to [LiquidGlassNavBarDefaults.MaxBlur].
 * @param refraction strength of the lens bending, 0 (flat) .. 2. Ignored by Frosted glass.
 * @param tint colour of the glass; its alpha scales the tint amount.
 * @param contentColor colour of icons and labels.
 * @param showLabels draw the item labels under the icons.
 * @param maxBarWidth width cap for the floating bar (the docked bar is always full width).
 * @param enableShader set false to force the simple fallback even on API 33+
 *                     (e.g. low-end devices, or to compare looks).
 * @param enableSensor when true, the gravity sensor drives the specular highlight
 *                     direction so the glass responds to device tilt.
 */
@SuppressLint("NewApi") // the shader renderer is only created when SDK_INT >= 33
@Composable
public fun LiquidGlassNavBarHost(
    items: List<LiquidNavItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    glassType: LiquidGlassType = LiquidGlassType.Liquid,
    barStyle: LiquidNavBarStyle = LiquidNavBarStyle.Floating,
    blur: Dp = Dp.Unspecified,
    refraction: Float = 1f,
    tint: Color = Color.White,
    contentColor: Color = Color.White,
    showLabels: Boolean = true,
    barHeight: Dp = LiquidGlassNavBarDefaults.BarHeight,
    maxBarWidth: Dp = LiquidGlassNavBarDefaults.MaxBarWidth,
    enableShader: Boolean = true,
    enableSensor: Boolean = true,
    backdrop: @Composable () -> Unit
) {
    require(items.isNotEmpty()) { "LiquidGlassNavBarHost needs at least one item" }

    // Sensor-driven light direction for specular highlights
    val sensorDir by if (enableSensor) rememberSensorLightDir() else remember {
        mutableStateOf(com.github.itsomkar30.liquidglass.core.DEFAULT_LIGHT_DIR)
    }

    val renderer: NavBarShaderRenderer? = remember(enableShader) {
        if (enableShader && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            NavBarShaderRenderer()
        } else {
            null
        }
    }
    val currentOnSelect by rememberUpdatedState(onSelect)

    val docked = barStyle == LiquidNavBarStyle.Docked
    val blurDp = (if (blur == Dp.Unspecified) LiquidGlassNavBarDefaults.blurFor(glassType) else blur)
        .coerceIn(0.dp, LiquidGlassNavBarDefaults.MaxBlur)
    val settings = remember(glassType, blurDp, refraction, tint) {
        GlassSettings(
            frosted = glassType == LiquidGlassType.Frosted,
            blur = blurDp,
            refraction = refraction,
            tint = tint
        )
    }

    BoxWithConstraints(modifier.fillMaxSize()) {
        val density = LocalDensity.current

        val barH = barHeight
        val bottomMargin = if (docked) 0.dp else 18.dp
        val barW = if (docked) maxWidth else minOf(maxWidth - 32.dp, maxBarWidth)

        val barWpx = with(density) { barW.toPx() }
        val barHpx = with(density) { barH.toPx() }
        val bottomMarginPx = with(density) { bottomMargin.toPx() }
        val bottomInsetPx = WindowInsets.navigationBars.getBottom(density)

        val itemWpx = barWpx / items.size
        val minX = itemWpx / 2f
        val maxX = barWpx - itemWpx / 2f
        val layout = NavBarLayout(docked, barWpx, barHpx, bottomMarginPx, bottomInsetPx, itemWpx)

        // ---- interaction state (x is in bar-local pixels) ----
        var dragX by remember { mutableStateOf<Float?>(null) }
        var pressed by remember { mutableStateOf(false) }

        val restX = itemWpx * (selectedIndex.coerceIn(0, items.lastIndex) + 0.5f)
        val targetX = dragX ?: restX

        // Spring-follow: the lag behind the target is what stretches the droplet.
        val animX by animateFloatAsState(
            targetValue = targetX,
            animationSpec = spring(dampingRatio = 0.72f, stiffness = 420f),
            label = "indicatorX"
        )
        val press by animateFloatAsState(
            targetValue = if (pressed) 1f else 0f,
            animationSpec = spring(dampingRatio = 0.8f, stiffness = 350f),
            label = "indicatorPress"
        )

        val activeIndex = ((dragX ?: restX) / itemWpx).toInt().coerceIn(0, items.lastIndex)

        // ================= LAYER 1: BACKDROP (+ glass shader on API 33+) =================
        Box(
            Modifier
                .fillMaxSize()
                .then(
                    if (renderer != null) {
                        Modifier.graphicsLayer {
                            val geo = navBarGeometry(size.width, size.height, layout, animX, targetX, press)
                            renderer.update(this, size.width, size.height, geo, layout, press, settings, sensorDir.x, sensorDir.y)
                        }
                    } else {
                        Modifier
                    }
                )
        ) {
            backdrop()
        }

        // ================= LAYER 1b: FALLBACK GLASS (below API 33) =================
        if (renderer == null) {
            Box(
                Modifier
                    .fillMaxSize()
                    .drawBehind {
                        val geo = navBarGeometry(size.width, size.height, layout, animX, targetX, press)
                        drawFallbackGlass(geo, layout, settings, press)
                    }
            )
        }

        // ================= LAYER 2: ICONS, LABELS, GESTURES =================
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = bottomMargin)
                .size(barW, barH)
                .pointerInput(itemWpx, items.size) {
                    awaitEachGesture {
                        val down = awaitFirstDown()
                        pressed = true
                        dragX = down.position.x.coerceIn(minX, maxX)

                        val released = drag(down.id) { change ->
                            dragX = change.position.x.coerceIn(minX, maxX)
                            change.consume()
                        }

                        val finalX = dragX ?: minX
                        val index = (finalX / itemWpx).toInt().coerceIn(0, items.lastIndex)
                        if (released) currentOnSelect(index)

                        dragX = null
                        pressed = false
                    }
                }
        ) {
            Row(Modifier.fillMaxSize()) {
                items.forEachIndexed { index, item ->
                    val tabColor by animateColorAsState(
                        targetValue = if (index == activeIndex) contentColor
                        else contentColor.copy(alpha = contentColor.alpha * 0.72f),
                        label = "tabTint"
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            item.icon(tabColor)
                            if (showLabels) {
                                Spacer(Modifier.height(2.dp))
                                BasicText(
                                    text = item.label,
                                    style = TextStyle(
                                        color = tabColor,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
