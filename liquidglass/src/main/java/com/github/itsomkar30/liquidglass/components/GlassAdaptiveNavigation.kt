package com.github.itsomkar30.liquidglass.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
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
import com.github.itsomkar30.liquidglass.theme.GlassTheme

/**
 * A navigation destination for [GlassAdaptiveNavigation].
 *
 * Because [icon] is a `@Composable` lambda this class cannot be a `data class`
 * (composable lambdas do not have stable `equals`/`hashCode`). Use the
 * [Immutable] annotation to tell the Compose compiler the values are stable.
 *
 * @param label Human-readable label for the destination.
 * @param icon Composable that draws the destination icon (typically 24 dp).
 */
@Immutable
public class GlassAdaptiveNavItem(
    public val label: String,
    public val icon: @Composable () -> Unit,
)

/**
 * Default values for [GlassAdaptiveNavigation].
 */
@Immutable
public object GlassAdaptiveNavigationDefaults {

    /** Below this width a bottom nav bar is used. */
    public val CompactBreakpoint: Dp = 600.dp

    /** At or above this width a permanent drawer is used. */
    public val MediumBreakpoint: Dp = 1200.dp

    /** Height of the compact bottom nav bar. */
    public val NavBarHeight: Dp = 64.dp

    /** Width of the navigation rail in the medium layout. */
    public val RailWidth: Dp = 80.dp

    /** Width of the permanent drawer in the expanded layout. */
    public val DrawerWidth: Dp = 300.dp
}

/**
 * Adaptive glass navigation that switches layout based on available width.
 *
 * | Width                              | Navigation style            |
 * |------------------------------------|-----------------------------|
 * | < [CompactBreakpoint][GlassAdaptiveNavigationDefaults.CompactBreakpoint] (600 dp)    | Bottom nav bar              |
 * | 600 dp .. < [MediumBreakpoint][GlassAdaptiveNavigationDefaults.MediumBreakpoint]     | Navigation rail (left side) |
 * | >= [MediumBreakpoint][GlassAdaptiveNavigationDefaults.MediumBreakpoint] (1200 dp)    | Permanent side drawer       |
 *
 * The [content] lambda receives [PaddingValues] that account for the space
 * occupied by whichever navigation element is showing, so your content can
 * fill the remaining area correctly.
 *
 * Must be placed inside a
 * [LiquidGlassHost][com.github.itsomkar30.liquidglass.core.LiquidGlassHost].
 *
 * ```
 * GlassAdaptiveNavigation(
 *     items = listOf(
 *         GlassAdaptiveNavItem("Home") { Icon(...) },
 *         GlassAdaptiveNavItem("Search") { Icon(...) },
 *     ),
 *     selectedIndex = selected,
 *     onSelect = { selected = it },
 * ) { padding ->
 *     Box(Modifier.padding(padding)) {
 *         // screen content
 *     }
 * }
 * ```
 *
 * @param items List of navigation destinations.
 * @param selectedIndex Index of the currently selected destination.
 * @param onSelect Called when the user taps a destination.
 * @param modifier Modifier applied to the root container.
 * @param drawerContent Optional extra content to display in the permanent
 *   drawer header (expanded mode only). Rendered in a [Column] above the
 *   navigation items.
 * @param style Visual style of the glass.
 * @param state Liquid-glass state from the nearest host.
 * @param content Main screen content; receives padding that accounts for
 *   the navigation element.
 */
@Composable
public fun GlassAdaptiveNavigation(
    items: List<GlassAdaptiveNavItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    drawerContent: (@Composable ColumnScope.() -> Unit)? = null,
    style: LiquidGlassStyle = currentLiquidGlassStyle(),
    state: LiquidGlassState = requireLiquidGlassState(),
    content: @Composable (PaddingValues) -> Unit,
) {
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val availableWidth = maxWidth

        when {
            // ---- Compact: bottom nav bar ----
            availableWidth < GlassAdaptiveNavigationDefaults.CompactBreakpoint -> {
                Box(Modifier.fillMaxSize()) {
                    content(
                        PaddingValues(bottom = GlassAdaptiveNavigationDefaults.NavBarHeight),
                    )

                    CompactBottomNav(
                        items = items,
                        selectedIndex = selectedIndex,
                        onSelect = onSelect,
                        style = style,
                        state = state,
                        modifier = Modifier.align(Alignment.BottomCenter),
                    )
                }
            }

            // ---- Medium: navigation rail ----
            availableWidth < GlassAdaptiveNavigationDefaults.MediumBreakpoint -> {
                Row(Modifier.fillMaxSize()) {
                    GlassNavigationRail(
                        style = style,
                        state = state,
                    ) {
                        items.forEachIndexed { index, item ->
                            GlassNavigationRailItem(
                                selected = index == selectedIndex,
                                onClick = { onSelect(index) },
                                icon = item.icon,
                                label = {
                                    BasicText(
                                        text = item.label,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        style = TextStyle(
                                            color = GlassTheme.colorScheme.onSurface,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Medium,
                                        ),
                                    )
                                },
                            )
                        }
                    }

                    Box(Modifier.weight(1f).fillMaxHeight()) {
                        content(PaddingValues())
                    }
                }
            }

            // ---- Expanded: permanent side drawer ----
            else -> {
                Row(Modifier.fillMaxSize()) {
                    PermanentDrawerNav(
                        items = items,
                        selectedIndex = selectedIndex,
                        onSelect = onSelect,
                        drawerContent = drawerContent,
                        style = style,
                        state = state,
                    )

                    Box(Modifier.weight(1f).fillMaxHeight()) {
                        content(PaddingValues())
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Compact bottom nav (private)
// ---------------------------------------------------------------------------

/**
 * A glass pill at the bottom of the screen containing navigation items in a
 * horizontal row.
 */
@Composable
private fun CompactBottomNav(
    items: List<GlassAdaptiveNavItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    style: LiquidGlassStyle,
    state: LiquidGlassState,
    modifier: Modifier = Modifier,
) {
    GlassSurface(
        modifier = modifier
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .widthIn(max = 420.dp)
            .fillMaxWidth()
            .height(GlassAdaptiveNavigationDefaults.NavBarHeight),
        cornerRadius = Dp.Infinity,
        style = style,
        state = state,
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items.forEachIndexed { index, item ->
                val selected = index == selectedIndex
                val itemAlpha = if (selected) 1f else 0.65f

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .alpha(itemAlpha)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { onSelect(index) },
                        ),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Box(
                        modifier = Modifier.size(24.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        item.icon()
                    }
                    Spacer(Modifier.height(4.dp))
                    BasicText(
                        text = item.label,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = TextStyle(
                            color = GlassTheme.colorScheme.onSurface,
                            fontSize = 11.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                        ),
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Permanent drawer (private)
// ---------------------------------------------------------------------------

/**
 * A permanent glass side panel showing navigation items as labelled rows,
 * with an optional [drawerContent] header above them.
 */
@Composable
private fun PermanentDrawerNav(
    items: List<GlassAdaptiveNavItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    drawerContent: (@Composable ColumnScope.() -> Unit)?,
    style: LiquidGlassStyle,
    state: LiquidGlassState,
    modifier: Modifier = Modifier,
) {
    GlassSurface(
        modifier = modifier
            .fillMaxHeight()
            .width(GlassAdaptiveNavigationDefaults.DrawerWidth),
        cornerRadius = GlassNavigationDrawerDefaults.CornerRadius,
        contentAlignment = Alignment.TopStart,
        style = style,
        state = state,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            if (drawerContent != null) {
                drawerContent()
                Spacer(Modifier.height(8.dp))
            }

            items.forEachIndexed { index, item ->
                val selected = index == selectedIndex

                val backgroundModifier = if (selected) {
                    Modifier.background(
                        color = Color.White.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(16.dp),
                    )
                } else {
                    Modifier
                }

                Row(
                    modifier = Modifier
                        .height(56.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .then(backgroundModifier)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { onSelect(index) },
                        )
                        .padding(horizontal = 16.dp)
                        .alpha(if (selected) 1f else 0.72f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier.size(24.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        item.icon()
                    }
                    BasicText(
                        text = item.label,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = TextStyle(
                            color = GlassTheme.colorScheme.onSurface,
                            fontSize = 14.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                        ),
                    )
                }
            }
        }
    }
}
