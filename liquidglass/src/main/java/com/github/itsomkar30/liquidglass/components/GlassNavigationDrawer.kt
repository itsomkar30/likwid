package com.github.itsomkar30.liquidglass.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.isUnspecified
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.github.itsomkar30.liquidglass.core.LiquidGlassState
import com.github.itsomkar30.liquidglass.core.LiquidGlassStyle
import com.github.itsomkar30.liquidglass.core.currentLiquidGlassStyle
import com.github.itsomkar30.liquidglass.core.requireLiquidGlassState
import com.github.itsomkar30.liquidglass.theme.GlassTheme

/**
 * Default values for [GlassNavigationDrawer] and [GlassNavigationDrawerItem].
 */
@Immutable
public object GlassNavigationDrawerDefaults {

    /** Default width of the drawer surface. */
    public val DrawerWidth: Dp = 300.dp

    /** Default corner radius for the drawer surface. */
    public val CornerRadius: Dp = 24.dp

    /** Height of a single drawer menu item. */
    public val ItemHeight: Dp = 56.dp
}

/**
 * An in-composition side navigation drawer with a glass surface.
 *
 * The drawer slides in from the left edge over a dimmed scrim. It must be
 * placed inside a
 * [LiquidGlassHost][com.github.itsomkar30.liquidglass.core.LiquidGlassHost]
 * so the glass effect works correctly.
 *
 * The [content] lambda receives the full screen area; when [drawerOpen] is
 * `true` a scrim + glass surface overlay appears on the left side. The user
 * can tap the scrim or drag the drawer left to dismiss it.
 *
 * ```
 * var open by remember { mutableStateOf(false) }
 *
 * GlassNavigationDrawer(
 *     drawerOpen = open,
 *     onClose = { open = false },
 *     drawerContent = {
 *         GlassNavigationDrawerItem(
 *             label = { BasicText("Home") },
 *             selected = true,
 *             onClick = { /* navigate */ },
 *         )
 *     },
 * ) {
 *     // Main screen content
 * }
 * ```
 *
 * @param drawerContent Content laid out in a [Column] inside the glass drawer.
 * @param modifier Modifier applied to the root container.
 * @param drawerOpen Whether the drawer is open.
 * @param onClose Called when the user dismisses the drawer (scrim tap or drag).
 * @param gesturesEnabled Whether horizontal drag gestures can open/close the
 *   drawer.
 * @param drawerWidth Width of the drawer surface.
 * @param cornerRadius Corner radius of the glass surface.
 * @param scrimColor Colour of the full-screen scrim behind the drawer.
 *   Defaults to [GlassTheme.colorScheme.scrim].
 * @param style Visual style of the glass.
 * @param state Liquid-glass state from the nearest host.
 * @param content Main screen content displayed behind the drawer.
 */
@Composable
public fun GlassNavigationDrawer(
    drawerContent: @Composable ColumnScope.() -> Unit,
    modifier: Modifier = Modifier,
    drawerOpen: Boolean = false,
    onClose: () -> Unit = {},
    gesturesEnabled: Boolean = true,
    drawerWidth: Dp = GlassNavigationDrawerDefaults.DrawerWidth,
    cornerRadius: Dp = GlassNavigationDrawerDefaults.CornerRadius,
    scrimColor: Color = Color.Unspecified,
    style: LiquidGlassStyle = currentLiquidGlassStyle(),
    state: LiquidGlassState = requireLiquidGlassState(),
    content: @Composable () -> Unit,
) {
    val resolvedScrimColor =
        if (scrimColor.isUnspecified) GlassTheme.colorScheme.scrim else scrimColor

    val density = LocalDensity.current
    val drawerWidthPx = with(density) { drawerWidth.toPx() }
    val dismissThresholdPx = drawerWidthPx * 0.4f

    // Keep the overlay in composition while the close animation runs.
    var showOverlay by remember { mutableStateOf(drawerOpen) }
    if (drawerOpen) {
        showOverlay = true
    }

    // Animated fraction: 0 = fully closed, 1 = fully open.
    val openFraction by animateFloatAsState(
        targetValue = if (drawerOpen) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.9f, stiffness = 300f),
        label = "drawerOffset",
        finishedListener = { value ->
            if (value == 0f) {
                showOverlay = false
            }
        },
    )

    // Cumulative drag offset while the user is dragging (negative = closing).
    var dragOffsetPx by remember { mutableFloatStateOf(0f) }

    val draggableState = rememberDraggableState { delta ->
        // Clamp so the drawer doesn't overshoot in either direction.
        dragOffsetPx = (dragOffsetPx + delta).coerceIn(-drawerWidthPx, 0f)
    }

    Box(modifier = modifier.fillMaxSize()) {
        // Base layer: main content always fills the entire screen.
        content()

        if (!showOverlay) return@Box

        // Scrim
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = openFraction }
                .background(resolvedScrimColor)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onClose,
                ),
        )

        // Glass drawer surface
        GlassSurface(
            modifier = Modifier
                .fillMaxHeight()
                .width(drawerWidth)
                .align(Alignment.CenterStart)
                .graphicsLayer {
                    translationX =
                        -drawerWidthPx * (1f - openFraction) + dragOffsetPx
                }
                .then(
                    if (gesturesEnabled) {
                        Modifier.draggable(
                            state = draggableState,
                            orientation = Orientation.Horizontal,
                            onDragStopped = {
                                if (-dragOffsetPx > dismissThresholdPx) {
                                    dragOffsetPx = 0f
                                    onClose()
                                } else {
                                    dragOffsetPx = 0f
                                }
                            },
                        )
                    } else {
                        Modifier
                    },
                )
                // Block clicks from reaching the scrim when tapping the drawer.
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                ),
            cornerRadius = cornerRadius,
            contentAlignment = Alignment.TopStart,
            style = style,
            state = state,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(vertical = 8.dp),
                content = drawerContent,
            )
        }
    }
}

/**
 * A menu item for use inside [GlassNavigationDrawer].
 *
 * Displays an optional [icon], a [label], and an optional [badge] in a
 * horizontal row. Selected items receive a subtle highlight background and
 * full-alpha content; unselected items are drawn at reduced alpha.
 *
 * @param label Primary text slot.
 * @param selected Whether this item represents the current destination.
 * @param onClick Called when the item is tapped.
 * @param modifier Modifier applied to the item row.
 * @param icon Optional leading icon slot (sized at 24 dp).
 * @param badge Optional trailing badge slot.
 * @param contentColor Colour for content in the unselected state.
 *   Defaults to [GlassTheme.colorScheme.onSurface].
 * @param selectedContentColor Colour for content in the selected state.
 *   Defaults to [GlassTheme.colorScheme.onSurface].
 */
@Composable
public fun GlassNavigationDrawerItem(
    label: @Composable () -> Unit,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: (@Composable () -> Unit)? = null,
    badge: (@Composable () -> Unit)? = null,
    contentColor: Color = Color.Unspecified,
    selectedContentColor: Color = Color.Unspecified,
) {
    @Suppress("UNUSED_VARIABLE")
    val resolvedColor =
        if (contentColor.isUnspecified) GlassTheme.colorScheme.onSurface else contentColor
    @Suppress("UNUSED_VARIABLE")
    val resolvedSelectedColor =
        if (selectedContentColor.isUnspecified) GlassTheme.colorScheme.onSurface else selectedContentColor

    val backgroundModifier = if (selected) {
        Modifier.background(
            color = Color.White.copy(alpha = 0.1f),
            shape = RoundedCornerShape(GlassNavigationDrawerDefaults.CornerRadius),
        )
    } else {
        Modifier
    }

    Row(
        modifier = modifier
            .height(GlassNavigationDrawerDefaults.ItemHeight)
            .padding(horizontal = 16.dp)
            .then(backgroundModifier)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            )
            .padding(horizontal = 16.dp)
            .alpha(if (selected) 1f else 0.72f),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (icon != null) {
            Box(
                modifier = Modifier.size(24.dp),
                contentAlignment = Alignment.Center,
            ) {
                icon()
            }
        }

        Box(modifier = Modifier.weight(1f)) {
            label()
        }

        if (badge != null) {
            badge()
        }
    }
}
