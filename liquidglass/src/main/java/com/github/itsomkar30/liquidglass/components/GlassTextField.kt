package com.github.itsomkar30.liquidglass.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.isUnspecified
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.github.itsomkar30.liquidglass.core.LiquidGlassState
import com.github.itsomkar30.liquidglass.core.LiquidGlassStyle
import com.github.itsomkar30.liquidglass.core.currentLiquidGlassStyle
import com.github.itsomkar30.liquidglass.core.requireLiquidGlassState
import com.github.itsomkar30.liquidglass.theme.GlassTheme

/**
 * Default values for [GlassTextField].
 */
@Immutable
public object GlassTextFieldDefaults {

    /** Default corner radius — [Dp.Infinity] produces a pill shape. */
    public val CornerRadius: Dp = Dp.Infinity

    /** Default padding inside the glass surface. */
    public val ContentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 12.dp)

    /** Size of the leading / trailing icon slot. */
    public val IconSize: Dp = 24.dp
}

/**
 * A text input field with a pill-shaped glass background.
 *
 * Wraps [BasicTextField] inside a [GlassSurface] and adds optional leading and
 * trailing icon slots. When [value] is empty, [placeholder] text is shown in
 * [placeholderColor].
 *
 * Must be placed inside a `LiquidGlassHost` (or be given an explicit [state]).
 *
 * ```
 * var text by remember { mutableStateOf("") }
 * GlassTextField(
 *     value = text,
 *     onValueChange = { text = it },
 *     placeholder = "Search...",
 * )
 * ```
 *
 * @param value Current text value.
 * @param onValueChange Called when the user types.
 * @param modifier Modifier applied to the outer glass surface.
 * @param placeholder Hint text shown when [value] is empty.
 * @param leadingIcon Optional composable drawn before the text field.
 * @param trailingIcon Optional composable drawn after the text field.
 * @param enabled Whether the field is interactive.
 * @param readOnly Whether the field is read-only (focusable but not editable).
 * @param singleLine Restrict input to a single line.
 * @param maxLines Maximum number of visible lines.
 * @param keyboardOptions Software-keyboard options (e.g. input type).
 * @param keyboardActions IME action callbacks.
 * @param contentColor Colour for typed text.
 *   Defaults to [GlassTheme.colorScheme.onSurface].
 * @param placeholderColor Colour for the placeholder.
 *   Defaults to [GlassTheme.colorScheme.onSurfaceVariant].
 * @param cursorColor Colour for the text cursor.
 *   Defaults to [GlassTheme.colorScheme.primary].
 * @param cornerRadius Corner radius of the glass shape.
 * @param style Visual style of the glass.
 * @param state Liquid-glass state from the nearest host.
 */
@Composable
public fun GlassTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    singleLine: Boolean = true,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    contentColor: Color = Color.Unspecified,
    placeholderColor: Color = Color.Unspecified,
    cursorColor: Color = Color.Unspecified,
    cornerRadius: Dp = GlassTextFieldDefaults.CornerRadius,
    style: LiquidGlassStyle = currentLiquidGlassStyle(),
    state: LiquidGlassState = requireLiquidGlassState(),
) {
    val resolvedContentColor =
        if (contentColor.isUnspecified) GlassTheme.colorScheme.onSurface else contentColor
    val resolvedPlaceholderColor =
        if (placeholderColor.isUnspecified) GlassTheme.colorScheme.onSurfaceVariant else placeholderColor
    val resolvedCursorColor =
        if (cursorColor.isUnspecified) GlassTheme.colorScheme.primary else cursorColor

    val textStyle = GlassTheme.typography.bodyLarge.copy(color = resolvedContentColor)

    GlassSurface(
        modifier = modifier,
        cornerRadius = cornerRadius,
        style = style,
        state = state,
    ) {
        Row(
            modifier = Modifier
                .alpha(if (enabled) 1f else DISABLED_CONTENT_ALPHA)
                .padding(GlassTextFieldDefaults.ContentPadding),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (leadingIcon != null) {
                Box(
                    modifier = Modifier.size(GlassTextFieldDefaults.IconSize),
                    contentAlignment = Alignment.Center,
                ) {
                    leadingIcon()
                }
                Spacer(Modifier.width(8.dp))
            }

            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.weight(1f),
                enabled = enabled,
                readOnly = readOnly,
                textStyle = textStyle,
                keyboardOptions = keyboardOptions,
                keyboardActions = keyboardActions,
                singleLine = singleLine,
                maxLines = maxLines,
                cursorBrush = SolidColor(resolvedCursorColor),
                decorationBox = { innerTextField ->
                    Box {
                        if (value.isEmpty() && placeholder.isNotEmpty()) {
                            BasicText(
                                text = placeholder,
                                style = textStyle.copy(color = resolvedPlaceholderColor),
                            )
                        }
                        innerTextField()
                    }
                },
            )

            if (trailingIcon != null) {
                Spacer(Modifier.width(8.dp))
                Box(
                    modifier = Modifier.size(GlassTextFieldDefaults.IconSize),
                    contentAlignment = Alignment.Center,
                ) {
                    trailingIcon()
                }
            }
        }
    }
}
