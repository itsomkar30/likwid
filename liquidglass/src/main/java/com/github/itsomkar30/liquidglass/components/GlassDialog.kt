package com.github.itsomkar30.liquidglass.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.isUnspecified
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.github.itsomkar30.liquidglass.core.LiquidGlassState
import com.github.itsomkar30.liquidglass.core.LiquidGlassStyle
import com.github.itsomkar30.liquidglass.core.currentLiquidGlassStyle
import com.github.itsomkar30.liquidglass.core.requireLiquidGlassState
import com.github.itsomkar30.liquidglass.theme.GlassTheme

/**
 * Default values for [GlassDialog] and [GlassAlertDialog].
 */
@Immutable
public object GlassDialogDefaults {

    /** Default corner radius for a dialog surface. */
    public val CornerRadius: Dp = 28.dp

    /** Default inner padding for dialog content. */
    public val ContentPadding: Dp = 24.dp

    /** Minimum width for an alert dialog. */
    public val MinWidth: Dp = 280.dp

    /** Maximum width for an alert dialog. */
    public val MaxWidth: Dp = 360.dp
}

/**
 * An in-composition modal overlay with a glass surface.
 *
 * Because the glass effect only works within the same composition tree as
 * [LiquidGlassHost][com.github.itsomkar30.liquidglass.core.LiquidGlassHost],
 * this dialog renders as a fullscreen overlay with a scrim and a centered
 * glass surface **inside** the host, rather than in a separate window.
 *
 * The overlay animates in with scale + fade and animates out symmetrically.
 * Tapping the scrim calls [onDismissRequest].
 *
 * ```
 * var showDialog by remember { mutableStateOf(false) }
 *
 * // Inside LiquidGlassHost content:
 * GlassDialog(
 *     visible = showDialog,
 *     onDismissRequest = { showDialog = false },
 * ) {
 *     BasicText("Hello from a glass dialog!")
 * }
 * ```
 *
 * @param visible Whether the dialog is shown.
 * @param onDismissRequest Called when the scrim is tapped.
 * @param modifier Modifier applied to the glass surface.
 * @param cornerRadius Corner radius of the glass surface.
 * @param scrimColor Colour of the full-screen scrim behind the dialog.
 *   Defaults to [GlassTheme.colorScheme.scrim].
 * @param style Visual style of the glass.
 * @param state Liquid-glass state from the nearest host.
 * @param content Content laid out in a [Column] inside the glass surface.
 */
@Composable
public fun GlassDialog(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = GlassDialogDefaults.CornerRadius,
    scrimColor: Color = Color.Unspecified,
    style: LiquidGlassStyle = currentLiquidGlassStyle(),
    state: LiquidGlassState = requireLiquidGlassState(),
    content: @Composable ColumnScope.() -> Unit,
) {
    val resolvedScrimColor =
        if (scrimColor.isUnspecified) GlassTheme.colorScheme.scrim else scrimColor

    // Track whether the overlay should remain in composition while animating out.
    var showOverlay by remember { mutableStateOf(visible) }
    if (visible) {
        showOverlay = true
    }

    val targetAlpha = if (visible) 1f else 0f
    val alpha by animateFloatAsState(
        targetValue = targetAlpha,
        animationSpec = spring(dampingRatio = 0.9f, stiffness = 300f),
        label = "dialogAlpha",
        finishedListener = { value ->
            if (value == 0f) {
                showOverlay = false
            }
        },
    )

    val scale by animateFloatAsState(
        targetValue = if (visible) 1f else 0.9f,
        animationSpec = spring(dampingRatio = 0.9f, stiffness = 300f),
        label = "dialogScale",
    )

    if (!showOverlay) return

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        // Scrim
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { this.alpha = alpha }
                .background(resolvedScrimColor)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismissRequest,
                ),
        )

        // Glass dialog surface
        GlassSurface(
            modifier = modifier
                .semantics { paneTitle = "Dialog" }
                .graphicsLayer {
                    this.alpha = alpha
                    scaleX = scale
                    scaleY = scale
                }
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                ),
            cornerRadius = cornerRadius,
            style = style,
            state = state,
        ) {
            Column(
                modifier = Modifier.padding(GlassDialogDefaults.ContentPadding),
                content = content,
            )
        }
    }
}

/**
 * A pre-structured alert dialog with title, body text, and action buttons.
 *
 * Uses [GlassDialog] internally. The layout follows a standard pattern:
 * title, body text, and a trailing row of buttons. Place this composable
 * inside a `LiquidGlassHost` content lambda.
 *
 * ```
 * GlassAlertDialog(
 *     visible = showAlert,
 *     onDismissRequest = { showAlert = false },
 *     title = { BasicText("Delete item?") },
 *     text = { BasicText("This action cannot be undone.") },
 *     confirmButton = {
 *         GlassButton(text = "Delete", onClick = { delete(); showAlert = false })
 *     },
 *     dismissButton = {
 *         GlassButton(text = "Cancel", onClick = { showAlert = false })
 *     },
 * )
 * ```
 *
 * @param visible Whether the dialog is shown.
 * @param onDismissRequest Called when the scrim is tapped.
 * @param title Composable for the dialog title (typically [BasicText] with
 *   [GlassTheme.typography.headlineSmall]).
 * @param text Composable for the body content (typically [BasicText] with
 *   [GlassTheme.typography.bodyMedium]).
 * @param confirmButton Primary action button, placed at the end of the
 *   button row.
 * @param dismissButton Optional secondary action button, placed before
 *   [confirmButton].
 * @param modifier Modifier applied to the glass surface.
 * @param cornerRadius Corner radius of the glass surface.
 * @param contentColor Colour for title and body text.
 *   Defaults to [GlassTheme.colorScheme.onSurface].
 * @param style Visual style of the glass.
 * @param state Liquid-glass state from the nearest host.
 */
@Composable
public fun GlassAlertDialog(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    title: @Composable () -> Unit,
    text: @Composable () -> Unit,
    confirmButton: @Composable () -> Unit,
    dismissButton: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = GlassDialogDefaults.CornerRadius,
    contentColor: Color = Color.Unspecified,
    style: LiquidGlassStyle = currentLiquidGlassStyle(),
    state: LiquidGlassState = requireLiquidGlassState(),
) {
    GlassDialog(
        visible = visible,
        onDismissRequest = onDismissRequest,
        modifier = modifier.widthIn(
            min = GlassDialogDefaults.MinWidth,
            max = GlassDialogDefaults.MaxWidth,
        ),
        cornerRadius = cornerRadius,
        style = style,
        state = state,
    ) {
        title()
        Spacer(Modifier.height(16.dp))
        text()
        Spacer(Modifier.height(24.dp))
        Row(
            modifier = Modifier.align(Alignment.End),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            dismissButton?.invoke()
            confirmButton()
        }
    }
}
