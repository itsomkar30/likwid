@file:Suppress("FunctionName")

package com.github.itsomkar30.likwid

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.itsomkar30.liquidglass.components.GlassAlertDialog
import com.github.itsomkar30.liquidglass.components.GlassCarousel
import com.github.itsomkar30.liquidglass.components.GlassCarouselItem
import com.github.itsomkar30.liquidglass.components.GlassCollapsibleTopBar
import com.github.itsomkar30.liquidglass.components.GlassAvatar
import com.github.itsomkar30.liquidglass.components.GlassBadge
import com.github.itsomkar30.liquidglass.components.GlassBottomSheet
import com.github.itsomkar30.liquidglass.components.GlassButton
import com.github.itsomkar30.liquidglass.components.GlassCard
import com.github.itsomkar30.liquidglass.components.GlassCheckbox
import com.github.itsomkar30.liquidglass.components.GlassChip
import com.github.itsomkar30.liquidglass.components.GlassCircularProgressIndicator
import com.github.itsomkar30.liquidglass.components.GlassDialog
import com.github.itsomkar30.liquidglass.components.GlassDivider
import com.github.itsomkar30.liquidglass.components.GlassDropdownMenu
import com.github.itsomkar30.liquidglass.components.GlassDropdownMenuItem
import com.github.itsomkar30.liquidglass.components.GlassExtendedFloatingActionButton
import com.github.itsomkar30.liquidglass.components.GlassFilterChip
import com.github.itsomkar30.liquidglass.components.GlassFloatingActionButton
import com.github.itsomkar30.liquidglass.components.GlassIconButton
import com.github.itsomkar30.liquidglass.components.GlassListItem
import com.github.itsomkar30.liquidglass.components.GlassNavigationDrawer
import com.github.itsomkar30.liquidglass.components.GlassNavigationDrawerItem
import com.github.itsomkar30.liquidglass.components.GlassNavigationRail
import com.github.itsomkar30.liquidglass.components.GlassNavigationRailItem
import com.github.itsomkar30.liquidglass.components.GlassRadioButton
import com.github.itsomkar30.liquidglass.components.GlassSearchBar
import com.github.itsomkar30.liquidglass.components.GlassSegmentedButton
import com.github.itsomkar30.liquidglass.components.GlassSegmentedButtonRow
import com.github.itsomkar30.liquidglass.components.GlassSlider
import com.github.itsomkar30.liquidglass.components.GlassSnackbar
import com.github.itsomkar30.liquidglass.components.GlassSurface
import com.github.itsomkar30.liquidglass.components.GlassSwitch
import com.github.itsomkar30.liquidglass.components.GlassTab
import com.github.itsomkar30.liquidglass.components.GlassTabRow
import com.github.itsomkar30.liquidglass.components.GlassTextField
import com.github.itsomkar30.liquidglass.components.GlassTooltip
import com.github.itsomkar30.liquidglass.components.GlassTopBar
import com.github.itsomkar30.liquidglass.core.LiquidGlassHost
import com.github.itsomkar30.liquidglass.core.LiquidGlassStyle

private val Ink = Color.White
private val InkSoft = Color.White.copy(alpha = 0.72f)
private val InkDim = Color.White.copy(alpha = 0.50f)

@Composable private fun G(t: String) = BasicText(t, style = TextStyle(Ink, 20.sp, FontWeight.Medium))

@Composable private fun Sec(label: String) {
    Spacer(Modifier.height(10.dp))
    BasicText(label, style = TextStyle(InkDim, 11.sp, FontWeight.Bold, letterSpacing = 2.5.sp))
}

// ═══════════════════════════════════════════════════════════════
//  HOME
// ═══════════════════════════════════════════════════════════════

@Composable
internal fun HomeScreen(style: LiquidGlassStyle) {
    val scrollState = rememberScrollState()
    LiquidGlassHost(style = style, background = { AuroraBackdrop() }) {
        Column(
            Modifier.fillMaxSize().verticalScroll(scrollState).statusBarsPadding().padding(top = 0.dp, bottom = 96.dp).padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Spacer(Modifier.height(180.dp)) // space for expanded bar
            GlassSurface(Modifier.fillMaxWidth().height(180.dp), cornerRadius = 32.dp) {
                Column(Modifier.padding(28.dp), verticalArrangement = Arrangement.Center) {
                    BasicText("Likwid", style = TextStyle(Ink, 34.sp, FontWeight.Bold, letterSpacing = 2.sp))
                    Spacer(Modifier.height(6.dp))
                    BasicText("Liquid Glass UI for Android", style = TextStyle(InkSoft, 15.sp))
                    Spacer(Modifier.height(4.dp))
                    BasicText("50+ Components \u2022 AGSL \u2022 API 24+", style = TextStyle(InkDim, 12.sp))
                }
            }
            GlassCard(cornerRadius = 22.dp) {
                BasicText("Real-Time Refraction", style = TextStyle(Ink, 17.sp, FontWeight.SemiBold))
                Spacer(Modifier.height(4.dp))
                BasicText("SDF lens with chromatic dispersion.", style = TextStyle(InkSoft, 13.sp))
            }
            GlassCard(cornerRadius = 22.dp) {
                BasicText("Gyro-Driven Lighting", style = TextStyle(Ink, 17.sp, FontWeight.SemiBold))
                Spacer(Modifier.height(4.dp))
                BasicText("Tilt your phone \u2014 the highlight follows.", style = TextStyle(InkSoft, 13.sp))
            }
            GlassCard(cornerRadius = 22.dp) {
                BasicText("Touch Bulge", style = TextStyle(Ink, 17.sp, FontWeight.SemiBold))
                Spacer(Modifier.height(4.dp))
                BasicText("Press a button \u2014 a lens bump appears.", style = TextStyle(InkSoft, 13.sp))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                GlassButton(text = "Get Started", onClick = {}, contentColor = Ink)
                GlassIconButton(onClick = {}) { G("\u2764") }
                Spacer(Modifier.width(4.dp))
                GlassAvatar(Modifier.size(46.dp)) { G("A") }
            }
        }
        GlassCollapsibleTopBar(
            title = "Likwid",
            scrollState = scrollState,
            modifier = Modifier.align(Alignment.TopCenter),
            navigationIcon = { G("\u25C9") },
            actions = { BasicText("v1.0", style = TextStyle(InkDim, 11.sp)) },
        )
    }
}

// ═══════════════════════════════════════════════════════════════
//  WIDGETS
// ═══════════════════════════════════════════════════════════════

@Composable
internal fun WidgetsScreen(style: LiquidGlassStyle) {
    var taps by remember { mutableIntStateOf(0) }
    var filterOn by remember { mutableStateOf(true) }
    LiquidGlassHost(style = style, background = { OceanBackdrop() }) {
        LazyColumn(
            Modifier.fillMaxSize().statusBarsPadding().padding(top = 72.dp, bottom = 96.dp).clipToBounds().padding(horizontal = 16.dp),
            contentPadding = PaddingValues(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item { Sec("CARD") }
            item { GlassCard(onClick = { taps++ }, cornerRadius = 20.dp) {
                BasicText("Clickable Card \u2014 $taps taps", style = TextStyle(Ink, 16.sp, FontWeight.SemiBold))
                Spacer(Modifier.height(4.dp))
                BasicText("Press to feel the touch-bulge effect.", style = TextStyle(InkSoft, 13.sp))
            } }

            item { Sec("BUTTON") }
            item { Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                GlassButton(text = "Button", onClick = { taps++ }, contentColor = Ink)
                GlassIconButton(onClick = { taps++ }) { G("\u2605") }
            } }

            item { Sec("FAB") }
            item { GlassExtendedFloatingActionButton(onClick = {}, text = "Create", icon = { G("\uFF0B") }) }

            item { Sec("CAROUSEL") }
            item {
                GlassCarousel {
                    repeat(5) { i ->
                        GlassCarouselItem(
                            modifier = Modifier.width(220.dp).height(140.dp),
                        ) {
                            BasicText("Card ${i + 1}", style = TextStyle(Ink, 18.sp, FontWeight.SemiBold))
                        }
                    }
                }
            }

            item { Sec("CHIP") }
            item { Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GlassChip(label = { BasicText("Chip", style = TextStyle(InkSoft, 13.sp)) }, onClick = {})
                GlassFilterChip(selected = filterOn, label = { BasicText("Filter", style = TextStyle(InkSoft, 13.sp)) }, onClick = { filterOn = !filterOn })
            } }

            item { Sec("BADGE") }
            item { GlassBadge(count = 5) }

            item { Sec("LIST ITEM") }
            item { GlassListItem(
                headlineContent = { BasicText("Primary Text", style = TextStyle(Ink, 15.sp, FontWeight.SemiBold)) },
                supportingContent = { BasicText("Secondary line", style = TextStyle(InkSoft, 13.sp)) },
                leadingContent = { GlassSurface(Modifier.size(40.dp), cornerRadius = Dp.Infinity, shadow = false) { G("\u2605") } },
            ) }

            item { Sec("DIVIDER") }
            item { GlassDivider(Modifier.fillMaxWidth()) }

            item { Sec("SNACKBAR") }
            item { GlassSnackbar(message = "Item archived", action = { GlassButton(text = "Undo", onClick = {}, contentColor = Ink) }) }
        }
        GlassTopBar(title = "Widgets", modifier = Modifier.align(Alignment.TopCenter))
    }
}

// ═══════════════════════════════════════════════════════════════
//  CONTROLS
// ═══════════════════════════════════════════════════════════════

@Composable
internal fun ControlsScreen(style: LiquidGlassStyle) {
    var textVal by remember { mutableStateOf("") }
    var searchVal by remember { mutableStateOf("") }
    var switchOn by remember { mutableStateOf(false) }
    var check by remember { mutableStateOf(true) }
    var radio by remember { mutableIntStateOf(0) }
    var slider by remember { mutableFloatStateOf(0.4f) }
    var segIdx by remember { mutableIntStateOf(0) }
    var tabIdx by remember { mutableIntStateOf(0) }

    LiquidGlassHost(style = style, background = { AuroraBackdrop() }) {
        LazyColumn(
            Modifier.fillMaxSize().statusBarsPadding().padding(top = 72.dp, bottom = 96.dp).clipToBounds().padding(horizontal = 16.dp),
            contentPadding = PaddingValues(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item { Sec("TEXT FIELD") }
            item { GlassTextField(value = textVal, onValueChange = { textVal = it }, placeholder = "Type here\u2026", modifier = Modifier.fillMaxWidth()) }

            item { Sec("SEARCH BAR") }
            item { GlassSearchBar(query = searchVal, onQueryChange = { searchVal = it }, placeholder = "Search\u2026", modifier = Modifier.fillMaxWidth()) }

            item { Sec("SWITCH") }
            item { Row(verticalAlignment = Alignment.CenterVertically) {
                BasicText("Feature", style = TextStyle(InkSoft, 14.sp)); Spacer(Modifier.width(12.dp))
                GlassSwitch(checked = switchOn, onCheckedChange = { switchOn = it })
            } }

            item { Sec("CHECKBOX") }
            item { Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                GlassCheckbox(checked = check, onCheckedChange = { check = it })
                BasicText("Accept terms", style = TextStyle(InkSoft, 14.sp))
            } }

            item { Sec("RADIO") }
            item { Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("S", "M", "L").forEachIndexed { i, l -> GlassRadioButton(selected = radio == i, onClick = { radio = i }); BasicText(l, style = TextStyle(InkSoft, 14.sp)) }
            } }

            item { Sec("SLIDER") }
            item { Row(verticalAlignment = Alignment.CenterVertically) {
                BasicText("${(slider * 100).toInt()}%", style = TextStyle(InkDim, 12.sp), modifier = Modifier.width(36.dp))
                GlassSlider(value = slider, onValueChange = { slider = it }, modifier = Modifier.weight(1f))
            } }

            item { Sec("SEGMENTED BUTTON") }
            item { GlassSegmentedButtonRow(selectedIndex = segIdx, modifier = Modifier.fillMaxWidth()) {
                listOf("Day", "Week", "Month").forEachIndexed { i, l -> GlassSegmentedButton(selected = segIdx == i, onClick = { segIdx = i }, label = { BasicText(l, style = TextStyle(InkSoft, 13.sp)) }) }
            } }

            item { Sec("TABS") }
            item { GlassTabRow(selectedTabIndex = tabIdx, modifier = Modifier.fillMaxWidth()) {
                listOf("All", "Recent", "Starred").forEachIndexed { i, l ->
                    GlassTab(selected = tabIdx == i, onClick = { tabIdx = i },
                        text = { BasicText(l, style = TextStyle(if (tabIdx == i) Ink else InkDim, 13.sp, if (tabIdx == i) FontWeight.SemiBold else FontWeight.Normal)) })
                }
            } }
        }
        GlassTopBar(title = "Controls", modifier = Modifier.align(Alignment.TopCenter))
    }
}

// ═══════════════════════════════════════════════════════════════
//  OVERLAYS & MORE
// ═══════════════════════════════════════════════════════════════

@Composable
internal fun OverlaysScreen(style: LiquidGlassStyle, onShowSheet: () -> Unit, onShowDialog: () -> Unit, onShowAlert: () -> Unit) {
    var menuExpanded by remember { mutableStateOf(false) }
    var railIdx by remember { mutableIntStateOf(0) }

    LiquidGlassHost(style = style, background = { SunsetBackdrop() }) {
        LazyColumn(
            Modifier.fillMaxSize().statusBarsPadding().padding(top = 72.dp, bottom = 96.dp).clipToBounds().padding(horizontal = 16.dp),
            contentPadding = PaddingValues(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item { Sec("OVERLAYS") }
            item { Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GlassButton(text = "Sheet", onClick = onShowSheet, contentColor = Ink)
                GlassButton(text = "Dialog", onClick = onShowDialog, contentColor = Ink)
                GlassButton(text = "Alert", onClick = onShowAlert, contentColor = Ink)
            } }

            item { Sec("DROPDOWN") }
            item { Box {
                GlassButton(text = "Menu", onClick = { menuExpanded = true }, contentColor = Ink)
                GlassDropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                    GlassDropdownMenuItem(text = { BasicText("Option A", style = TextStyle(InkSoft, 14.sp)) }, onClick = { menuExpanded = false })
                    GlassDropdownMenuItem(text = { BasicText("Option B", style = TextStyle(InkSoft, 14.sp)) }, onClick = { menuExpanded = false })
                }
            } }

            item { Sec("TOOLTIP") }
            item { GlassTooltip(tooltip = { BasicText("Long-press info", style = TextStyle(InkSoft, 13.sp)) }) {
                GlassSurface(Modifier.fillMaxWidth().height(44.dp), cornerRadius = 14.dp) { BasicText("Long-press me", style = TextStyle(InkSoft, 14.sp)) }
            } }

            item { Sec("PROGRESS") }
            item { Row(horizontalArrangement = Arrangement.spacedBy(28.dp), verticalAlignment = Alignment.CenterVertically) {
                GlassCircularProgressIndicator(progress = 0.65f)
                GlassCircularProgressIndicator()
            } }

            item { Sec("NAVIGATION RAIL") }
            item { Box(Modifier.fillMaxWidth().height(200.dp)) {
                GlassNavigationRail(modifier = Modifier.align(Alignment.CenterStart)) {
                    listOf("\u2302" to "Home", "\u2605" to "Favs", "\u2699" to "Set").forEachIndexed { i, (ic, lb) ->
                        GlassNavigationRailItem(selected = railIdx == i, onClick = { railIdx = i }, icon = { G(ic) },
                            label = { BasicText(lb, style = TextStyle(InkDim, 11.sp)) })
                    }
                }
                BasicText("Selected: ${listOf("Home", "Favs", "Settings")[railIdx]}", style = TextStyle(InkSoft, 14.sp), modifier = Modifier.align(Alignment.Center))
            } }

            item { Sec("NAVIGATION DRAWER") }
            item {
                var drawerOpen by remember { mutableStateOf(false) }
                Box(Modifier.fillMaxWidth().height(280.dp)) {
                    GlassNavigationDrawer(
                        drawerOpen = drawerOpen,
                        onClose = { drawerOpen = false },
                        drawerWidth = 220.dp,
                        drawerContent = {
                            listOf("Home" to true, "Profile" to false, "Settings" to false).forEach { (label, sel) ->
                                GlassNavigationDrawerItem(
                                    label = { BasicText(label, style = TextStyle(Ink, 14.sp)) },
                                    selected = sel,
                                    onClick = { drawerOpen = false },
                                )
                            }
                        },
                    ) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            GlassButton(text = "Open Drawer", onClick = { drawerOpen = true }, contentColor = Ink)
                        }
                    }
                }
            }
        }
        GlassTopBar(title = "Overlays", modifier = Modifier.align(Alignment.TopCenter))
    }
}

// ═══════════════════════════════════════════════════════════════
//  OVERLAY HOST
// ═══════════════════════════════════════════════════════════════

@Composable
internal fun OverlayHost(style: LiquidGlassStyle, showSheet: Boolean, dismissSheet: () -> Unit, showDialog: Boolean, dismissDialog: () -> Unit, showAlert: Boolean, dismissAlert: () -> Unit) {
    LiquidGlassHost(style = style, background = { OverlayBackdrop() }) {
        GlassBottomSheet(visible = showSheet, onDismissRequest = dismissSheet, cornerRadius = 28.dp) {
            BasicText("Glass Bottom Sheet", style = TextStyle(Ink, 18.sp, FontWeight.SemiBold))
            Spacer(Modifier.height(8.dp))
            BasicText("Drag down or tap scrim to dismiss.", style = TextStyle(InkSoft, 14.sp))
            Spacer(Modifier.height(16.dp))
            GlassButton(text = "Close", onClick = dismissSheet, contentColor = Ink)
            Spacer(Modifier.height(8.dp))
        }
        GlassDialog(visible = showDialog, onDismissRequest = dismissDialog, modifier = Modifier.widthIn(max = 320.dp), cornerRadius = 28.dp) {
            BasicText("Glass Dialog", style = TextStyle(Ink, 18.sp, FontWeight.SemiBold))
            Spacer(Modifier.height(8.dp)); BasicText("Real-time refraction via AGSL.", style = TextStyle(InkSoft, 14.sp))
            Spacer(Modifier.height(20.dp))
            Row(Modifier.align(Alignment.End), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GlassButton(text = "Cancel", onClick = dismissDialog, contentColor = Ink)
                GlassButton(text = "OK", onClick = dismissDialog, contentColor = Ink)
            }
        }
        GlassAlertDialog(visible = showAlert, onDismissRequest = dismissAlert,
            title = { BasicText("Delete Item?", style = TextStyle(Ink, 18.sp, FontWeight.SemiBold)) },
            text = { BasicText("This cannot be undone.", style = TextStyle(InkSoft, 14.sp)) },
            confirmButton = { GlassButton(text = "Delete", onClick = dismissAlert, contentColor = Color(0xFFFF5252)) },
            dismissButton = { GlassButton(text = "Cancel", onClick = dismissAlert, contentColor = Ink) })
    }
}

// ═══════════════════════════════════════════════════════════════
//  BACKDROPS
// ═══════════════════════════════════════════════════════════════

@Composable private fun AuroraBackdrop() = Canvas(Modifier.fillMaxSize()) {
    drawRect(Brush.verticalGradient(listOf(Color(0xFF050510), Color(0xFF0A1A3F), Color(0xFF1A0A3E), Color(0xFF061225))))
    drawCircle(Color(0xFFE040FB).copy(alpha = 0.5f), size.width * 0.35f, Offset(size.width * 0.2f, size.height * 0.15f))
    drawCircle(Color(0xFF00BCD4).copy(alpha = 0.4f), size.width * 0.3f, Offset(size.width * 0.8f, size.height * 0.3f))
    drawCircle(Color(0xFFFF6D00).copy(alpha = 0.35f), size.width * 0.25f, Offset(size.width * 0.5f, size.height * 0.7f))
    drawCircle(Color(0xFFFF4081), 36.dp.toPx(), Offset(size.width * 0.15f, size.height * 0.52f))
    drawRoundRect(Color(0xFFE91E63).copy(alpha = 0.6f), Offset(size.width * 0.58f, size.height * 0.05f), Size(size.width * 0.35f, size.width * 0.22f), CornerRadius(24.dp.toPx()))
    drawRoundRect(Color(0xFF2979FF).copy(alpha = 0.5f), Offset(size.width * 0.04f, size.height * 0.30f), Size(size.width * 0.38f, size.width * 0.16f), CornerRadius(18.dp.toPx()))
    // Bottom shapes for navbar refraction
    drawRoundRect(Color(0xFFFF6D00).copy(alpha = 0.7f), Offset(size.width * 0.08f, size.height * 0.88f), Size(size.width * 0.35f, size.width * 0.14f), CornerRadius(20.dp.toPx()))
    drawRoundRect(Color(0xFF00E5FF).copy(alpha = 0.6f), Offset(size.width * 0.55f, size.height * 0.86f), Size(size.width * 0.38f, size.width * 0.12f), CornerRadius(16.dp.toPx()))
    drawCircle(Color(0xFFFFEA00).copy(alpha = 0.8f), 44.dp.toPx(), Offset(size.width * 0.5f, size.height * 0.93f))
    drawCircle(Color(0xFFE040FB).copy(alpha = 0.6f), 32.dp.toPx(), Offset(size.width * 0.15f, size.height * 0.95f))
    drawCircle(Color(0xFF69F0AE).copy(alpha = 0.7f), 36.dp.toPx(), Offset(size.width * 0.82f, size.height * 0.94f))
}

@Composable private fun OceanBackdrop() = Canvas(Modifier.fillMaxSize()) {
    drawRect(Brush.verticalGradient(listOf(Color(0xFF0A0E2A), Color(0xFF0D47A1), Color(0xFF00695C), Color(0xFF0A0E2A))))
    drawCircle(Color(0xFFFF6D00).copy(alpha = 0.4f), size.width * 0.28f, Offset(size.width * 0.15f, size.height * 0.18f))
    drawCircle(Color(0xFF00E5FF).copy(alpha = 0.35f), size.width * 0.32f, Offset(size.width * 0.75f, size.height * 0.35f))
    drawCircle(Color(0xFFFF4081).copy(alpha = 0.3f), size.width * 0.22f, Offset(size.width * 0.4f, size.height * 0.75f))
    drawRoundRect(Color(0xFF00BFA5).copy(alpha = 0.5f), Offset(size.width * 0.52f, size.height * 0.50f), Size(size.width * 0.42f, size.width * 0.18f), CornerRadius(16.dp.toPx()))
    // Bottom shapes for navbar refraction
    drawRoundRect(Color(0xFFFF4081).copy(alpha = 0.7f), Offset(size.width * 0.05f, size.height * 0.87f), Size(size.width * 0.4f, size.width * 0.13f), CornerRadius(18.dp.toPx()))
    drawRoundRect(Color(0xFFFFEA00).copy(alpha = 0.6f), Offset(size.width * 0.52f, size.height * 0.85f), Size(size.width * 0.42f, size.width * 0.11f), CornerRadius(14.dp.toPx()))
    drawCircle(Color(0xFF00E5FF).copy(alpha = 0.8f), 40.dp.toPx(), Offset(size.width * 0.3f, size.height * 0.94f))
    drawCircle(Color(0xFFE040FB).copy(alpha = 0.7f), 34.dp.toPx(), Offset(size.width * 0.72f, size.height * 0.95f))
}

@Composable private fun ForestBackdrop() = Canvas(Modifier.fillMaxSize()) {
    drawRect(Brush.verticalGradient(listOf(Color(0xFF0A1A0A), Color(0xFF1B5E20), Color(0xFF004D40), Color(0xFF0A1A0A))))
    drawCircle(Color(0xFF69F0AE).copy(alpha = 0.4f), size.width * 0.3f, Offset(size.width * 0.2f, size.height * 0.2f))
    drawCircle(Color(0xFFFFD600).copy(alpha = 0.35f), size.width * 0.25f, Offset(size.width * 0.8f, size.height * 0.4f))
    drawCircle(Color(0xFF00BCD4).copy(alpha = 0.3f), size.width * 0.28f, Offset(size.width * 0.5f, size.height * 0.75f))
    drawRoundRect(Color(0xFF76FF03).copy(alpha = 0.4f), Offset(size.width * 0.06f, size.height * 0.38f), Size(size.width * 0.35f, size.width * 0.14f), CornerRadius(14.dp.toPx()))
    // Bottom shapes for navbar refraction
    drawRoundRect(Color(0xFFB2FF59).copy(alpha = 0.7f), Offset(size.width * 0.1f, size.height * 0.87f), Size(size.width * 0.35f, size.width * 0.12f), CornerRadius(16.dp.toPx()))
    drawRoundRect(Color(0xFFFF6D00).copy(alpha = 0.65f), Offset(size.width * 0.55f, size.height * 0.86f), Size(size.width * 0.38f, size.width * 0.13f), CornerRadius(18.dp.toPx()))
    drawCircle(Color(0xFF18FFFF).copy(alpha = 0.8f), 42.dp.toPx(), Offset(size.width * 0.5f, size.height * 0.94f))
    drawCircle(Color(0xFFFFD600).copy(alpha = 0.7f), 30.dp.toPx(), Offset(size.width * 0.2f, size.height * 0.96f))
}

@Composable private fun SunsetBackdrop() = Canvas(Modifier.fillMaxSize()) {
    drawRect(Brush.verticalGradient(listOf(Color(0xFF1A0505), Color(0xFFBF360C), Color(0xFF4A148C), Color(0xFF0D0D2B))))
    drawCircle(Color(0xFFFF6D00).copy(alpha = 0.45f), size.width * 0.32f, Offset(size.width * 0.25f, size.height * 0.15f))
    drawCircle(Color(0xFFE040FB).copy(alpha = 0.35f), size.width * 0.28f, Offset(size.width * 0.78f, size.height * 0.30f))
    drawCircle(Color(0xFFFFD600).copy(alpha = 0.3f), size.width * 0.24f, Offset(size.width * 0.5f, size.height * 0.65f))
    drawRoundRect(Color(0xFFFF5252).copy(alpha = 0.5f), Offset(size.width * 0.55f, size.height * 0.42f), Size(size.width * 0.38f, size.width * 0.16f), CornerRadius(16.dp.toPx()))
    // Bottom shapes for navbar refraction
    drawRoundRect(Color(0xFFFFEA00).copy(alpha = 0.7f), Offset(size.width * 0.08f, size.height * 0.86f), Size(size.width * 0.38f, size.width * 0.14f), CornerRadius(20.dp.toPx()))
    drawRoundRect(Color(0xFF7C4DFF).copy(alpha = 0.65f), Offset(size.width * 0.52f, size.height * 0.88f), Size(size.width * 0.4f, size.width * 0.12f), CornerRadius(16.dp.toPx()))
    drawCircle(Color(0xFFFF6D00).copy(alpha = 0.8f), 38.dp.toPx(), Offset(size.width * 0.35f, size.height * 0.94f))
    drawCircle(Color(0xFF00E5FF).copy(alpha = 0.7f), 32.dp.toPx(), Offset(size.width * 0.75f, size.height * 0.95f))
}

@Composable private fun OverlayBackdrop() = Canvas(Modifier.fillMaxSize()) {
    drawRect(Brush.verticalGradient(listOf(Color(0xFF0D0D1A), Color(0xFF1A1A2E), Color(0xFF0D0D1A))))
    drawCircle(Color(0xFF7C4DFF).copy(alpha = 0.3f), size.width * 0.3f, Offset(size.width * 0.3f, size.height * 0.3f))
    drawCircle(Color(0xFF00BCD4).copy(alpha = 0.25f), size.width * 0.25f, Offset(size.width * 0.7f, size.height * 0.6f))
}
