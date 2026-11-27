package com.github.itsomkar30.liquidglass.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.itsomkar30.liquidglass.core.LiquidGlassState
import com.github.itsomkar30.liquidglass.core.LiquidGlassStyle
import com.github.itsomkar30.liquidglass.core.currentLiquidGlassStyle
import com.github.itsomkar30.liquidglass.core.requireLiquidGlassState

/**
 * A floating glass title bar: optional leading icon, centered [title], and
 * trailing [actions]. Sits below the status bar; put it at the top of a
 * `LiquidGlassHost` with `Modifier.align(Alignment.TopCenter)`.
 *
 * Keep [actions] to one or two icons so the title stays centered.
 *
 * @param navigationIcon e.g. a back button; any composable, shown in a 40dp slot.
 * @param actions icons on the right.
 */
@Composable
public fun GlassTopBar(
    title: String,
    modifier: Modifier = Modifier,
    navigationIcon: (@Composable () -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    contentColor: Color = Color.White,
    style: LiquidGlassStyle = currentLiquidGlassStyle(),
    state: LiquidGlassState = requireLiquidGlassState()
) {
    GlassSurface(
        modifier = modifier
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .fillMaxWidth()
            .height(56.dp),
        cornerRadius = Dp.Infinity,
        style = style,
        state = state
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Fixed-size slot so the title stays centered with or without an icon.
            Box(Modifier.size(40.dp), contentAlignment = Alignment.Center) {
                navigationIcon?.invoke()
            }
            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                BasicText(
                    text = title,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = TextStyle(
                        color = contentColor,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                )
            }
            Row(
                modifier = Modifier.widthIn(min = 40.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
                content = actions
            )
        }
    }
}
