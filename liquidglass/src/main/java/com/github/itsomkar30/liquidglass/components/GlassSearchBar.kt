package com.github.itsomkar30.liquidglass.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.github.itsomkar30.liquidglass.core.LiquidGlassState
import com.github.itsomkar30.liquidglass.core.LiquidGlassStyle
import com.github.itsomkar30.liquidglass.core.currentLiquidGlassStyle
import com.github.itsomkar30.liquidglass.core.requireLiquidGlassState
import com.github.itsomkar30.liquidglass.theme.GlassTheme

/**
 * Default values for [GlassSearchBar].
 */
@Immutable
public object GlassSearchBarDefaults {

    /** Default height of the search bar. */
    public val Height: Dp = 56.dp

    /** Default corner radius — [Dp.Infinity] produces a pill shape. */
    public val CornerRadius: Dp = Dp.Infinity

    /** Size of the leading / trailing icon slot. */
    public val IconSize: Dp = 24.dp
}

/**
 * A search bar with a pill-shaped glass background.
 *
 * Contains a [BasicTextField] with optional leading and trailing icon slots.
 * When [query] is empty, [placeholder] text is shown. The [onSearch] callback
 * fires when the user presses the search IME action on the keyboard.
 *
 * This is a simple, non-expanding search bar — it does not manage an
 * expanded/collapsed state. Place it inside a `LiquidGlassHost` (or give it
 * an explicit [state]).
 *
 * ```
 * var query by remember { mutableStateOf("") }
 * GlassSearchBar(
 *     query = query,
 *     onQueryChange = { query = it },
 *     placeholder = "Search...",
 *     onSearch = { performSearch(query) },
 * )
 * ```
 *
 * @param query Current query text.
 * @param onQueryChange Called when the user types.
 * @param modifier Modifier applied to the outer glass surface.
 * @param placeholder Hint text shown when [query] is empty.
 * @param onSearch Called when the keyboard search action is pressed.
 * @param active Whether the search bar is currently focused/active.
 *   Reserved for future styling; does not affect interaction today.
 * @param leadingIcon Optional composable drawn before the text field.
 * @param trailingIcon Optional composable drawn after the text field.
 * @param enabled Whether the search bar is interactive.
 * @param contentColor Colour for typed text.
 *   Defaults to [GlassTheme.colorScheme.onSurface].
 * @param placeholderColor Colour for the placeholder.
 *   Defaults to [GlassTheme.colorScheme.onSurfaceVariant].
 * @param cornerRadius Corner radius of the glass shape.
 * @param style Visual style of the glass.
 * @param state Liquid-glass state from the nearest host.
 */
@Composable
public fun GlassSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    onSearch: (() -> Unit)? = null,
    active: Boolean = false,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    enabled: Boolean = true,
    contentColor: Color = Color.Unspecified,
    placeholderColor: Color = Color.Unspecified,
    cornerRadius: Dp = GlassSearchBarDefaults.CornerRadius,
    style: LiquidGlassStyle = currentLiquidGlassStyle(),
    state: LiquidGlassState = requireLiquidGlassState(),
) {
    val resolvedContentColor =
        if (contentColor.isUnspecified) GlassTheme.colorScheme.onSurface else contentColor
    val resolvedPlaceholderColor =
        if (placeholderColor.isUnspecified) GlassTheme.colorScheme.onSurfaceVariant else placeholderColor
    val resolvedCursorColor = GlassTheme.colorScheme.primary

    val textStyle = GlassTheme.typography.bodyLarge.copy(color = resolvedContentColor)

    GlassSurface(
        modifier = modifier.height(GlassSearchBarDefaults.Height),
        cornerRadius = cornerRadius,
        style = style,
        state = state,
    ) {
        Row(
            modifier = Modifier
                .alpha(if (enabled) 1f else DISABLED_CONTENT_ALPHA)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (leadingIcon != null) {
                Box(
                    modifier = Modifier.size(GlassSearchBarDefaults.IconSize),
                    contentAlignment = Alignment.Center,
                ) {
                    leadingIcon()
                }
                Spacer(Modifier.width(12.dp))
            }

            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                modifier = Modifier.weight(1f),
                enabled = enabled,
                textStyle = textStyle,
                singleLine = true,
                cursorBrush = SolidColor(resolvedCursorColor),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(
                    onSearch = if (onSearch != null) {
                        { onSearch() }
                    } else {
                        null
                    },
                ),
                decorationBox = { innerTextField ->
                    Box {
                        if (query.isEmpty() && placeholder.isNotEmpty()) {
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
                Spacer(Modifier.width(12.dp))
                Box(
                    modifier = Modifier.size(GlassSearchBarDefaults.IconSize),
                    contentAlignment = Alignment.Center,
                ) {
                    trailingIcon()
                }
            }
        }
    }
}
