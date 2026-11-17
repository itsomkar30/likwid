package com.github.itsomkar30.likwid

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import com.github.itsomkar30.liquidglass.components.GlassLinearProgressIndicator
import com.github.itsomkar30.liquidglass.components.GlassListItem
import com.github.itsomkar30.liquidglass.components.GlassNavigationRail
import com.github.itsomkar30.liquidglass.components.GlassNavigationRailItem
import com.github.itsomkar30.liquidglass.components.GlassRadioButton
import com.github.itsomkar30.liquidglass.components.GlassSearchBar
import com.github.itsomkar30.liquidglass.components.GlassSlider
import com.github.itsomkar30.liquidglass.components.GlassSmallFloatingActionButton
import com.github.itsomkar30.liquidglass.components.GlassSnackbar
import com.github.itsomkar30.liquidglass.components.GlassSurface
import com.github.itsomkar30.liquidglass.components.GlassSwitch
import com.github.itsomkar30.liquidglass.components.GlassTab
import com.github.itsomkar30.liquidglass.components.GlassTabRow
import com.github.itsomkar30.liquidglass.components.GlassTextField
import com.github.itsomkar30.liquidglass.components.GlassTopBar
import com.github.itsomkar30.liquidglass.core.LiquidGlassHost
import com.github.itsomkar30.liquidglass.core.LiquidGlassStyle
import com.github.itsomkar30.liquidglass.core.LiquidGlassType
import com.github.itsomkar30.liquidglass.theme.GlassTheme

/**
 * Comprehensive gallery showcasing every glass component over a vibrant
 * backdrop. Sample-only, not part of the SDK.
 */
@Composable
internal fun ComponentGallery(modifier: Modifier = Modifier) {
    // ---- glass style controls ----
    var glassType by remember { mutableStateOf(LiquidGlassType.Liquid) }
    var useShader by remember { mutableStateOf(true) }
    val style = remember(glassType, useShader) {
        LiquidGlassStyle(type = glassType, enableShader = useShader)
    }

    // ---- interactive state for demos ----
    var buttonTaps by remember { mutableIntStateOf(0) }
    var switchOn by remember { mutableStateOf(false) }
    var check1 by remember { mutableStateOf(true) }
    var check2 by remember { mutableStateOf(false) }
    var radio by remember { mutableIntStateOf(0) }
    var sliderVal by remember { mutableFloatStateOf(0.4f) }
    var steppedVal by remember { mutableFloatStateOf(0.5f) }
    var textVal by remember { mutableStateOf("") }
    var searchVal by remember { mutableStateOf("") }
    var selectedTab by remember { mutableIntStateOf(0) }
    var filterSelected by remember { mutableStateOf(true) }
    var showDialog by remember { mutableStateOf(false) }
    var showSheet by remember { mutableStateOf(false) }
    var menuExpanded by remember { mutableStateOf(false) }
    var progress by remember { mutableFloatStateOf(0.65f) }

    GlassTheme {
        LiquidGlassHost(
            modifier = modifier,
            style = style,
            background = { GalleryBackdrop() }
        ) {
            // =================== SCROLLABLE GALLERY ===================
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(top = 128.dp, bottom = 110.dp)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // ───── CARDS ─────
                Label("CARDS")
                GlassCard {
                    BasicText("GlassCard", style = title())
                    Spacer(Modifier.height(4.dp))
                    BasicText("Non-clickable container for grouped content.", style = body())
                }
                GlassCard(onClick = { buttonTaps++ }) {
                    BasicText("Clickable Card", style = title())
                    Spacer(Modifier.height(4.dp))
                    BasicText("Tapped $buttonTaps times. Press to feel the spring.", style = body())
                }

                // ───── BUTTONS ─────
                Label("BUTTONS")
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    GlassButton(text = "Tap me", onClick = { buttonTaps++ })
                    GlassButton(text = "Disabled", onClick = {}, enabled = false)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    GlassIconButton(onClick = { buttonTaps++ }) { Glyph("♥") }
                    GlassIconButton(onClick = { buttonTaps++ }) { Glyph("★") }
                    GlassIconButton(onClick = { buttonTaps++ }) { Glyph("＋") }
                }

                // ───── FABs ─────
                Label("FLOATING ACTION BUTTONS")
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GlassSmallFloatingActionButton(onClick = { buttonTaps++ }) { Glyph("＋") }
                    GlassFloatingActionButton(onClick = { buttonTaps++ }) { Glyph("＋") }
                }
                GlassExtendedFloatingActionButton(
                    onClick = { buttonTaps++ },
                    text = "Create new",
                    icon = { Glyph("＋") }
                )

                // ───── TEXT INPUT ─────
                Label("TEXT INPUT")
                GlassTextField(
                    value = textVal,
                    onValueChange = { textVal = it },
                    placeholder = "Type something...",
                    modifier = Modifier.fillMaxWidth()
                )
                GlassSearchBar(
                    query = searchVal,
                    onQueryChange = { searchVal = it },
                    placeholder = "Search components...",
                    modifier = Modifier.fillMaxWidth()
                )

                // ───── SELECTION ─────
                Label("SELECTION CONTROLS")
                Row(verticalAlignment = Alignment.CenterVertically) {
                    BasicText("Switch", style = body())
                    Spacer(Modifier.width(12.dp))
                    GlassSwitch(checked = switchOn, onCheckedChange = { switchOn = it })
                    Spacer(Modifier.width(8.dp))
                    BasicText(if (switchOn) "ON" else "OFF", style = caption())
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    BasicText("Checkbox", style = body())
                    GlassCheckbox(checked = check1, onCheckedChange = { check1 = it })
                    GlassCheckbox(checked = check2, onCheckedChange = { check2 = it })
                    GlassCheckbox(checked = false, onCheckedChange = {}, enabled = false)
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    BasicText("Radio", style = body())
                    for (i in 0..2) {
                        GlassRadioButton(
                            selected = radio == i,
                            onClick = { radio = i }
                        )
                    }
                }

                // ───── CHIPS ─────
                Label("CHIPS")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GlassChip(label = { BasicText("Glass", style = body()) }, onClick = { })
                    GlassChip(label = { BasicText("Engine", style = body()) }, onClick = { })
                    GlassFilterChip(
                        selected = filterSelected,
                        label = { BasicText("Filter", style = body()) },
                        onClick = { filterSelected = !filterSelected }
                    )
                }

                // ───── SLIDER ─────
                Label("SLIDER")
                Row(verticalAlignment = Alignment.CenterVertically) {
                    BasicText("${(sliderVal * 100).toInt()}%", style = caption(), modifier = Modifier.width(44.dp))
                    GlassSlider(
                        value = sliderVal,
                        onValueChange = { sliderVal = it },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    BasicText("Steps", style = caption(), modifier = Modifier.width(44.dp))
                    GlassSlider(
                        value = steppedVal,
                        onValueChange = { steppedVal = it },
                        steps = 4,
                        modifier = Modifier.weight(1f)
                    )
                }

                // ───── PROGRESS ─────
                Label("PROGRESS INDICATORS")
                BasicText("Determinate (${(progress * 100).toInt()}%)", style = caption())
                GlassLinearProgressIndicator(progress = progress, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(4.dp))
                BasicText("Indeterminate", style = caption())
                GlassLinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        GlassCircularProgressIndicator(progress = progress)
                        Spacer(Modifier.height(4.dp))
                        BasicText("65%", style = caption())
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        GlassCircularProgressIndicator()
                        Spacer(Modifier.height(4.dp))
                        BasicText("Loading", style = caption())
                    }
                }

                // ───── TABS ─────
                Label("TABS")
                GlassTabRow(
                    selectedTabIndex = selectedTab,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    listOf("Home", "Search", "Profile").forEachIndexed { i, title ->
                        GlassTab(
                            selected = selectedTab == i,
                            onClick = { selectedTab = i },
                            text = {
                                BasicText(title, style = tabStyle(selectedTab == i))
                            }
                        )
                    }
                }

                // ───── BADGES ─────
                Label("BADGES")
                Row(
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        GlassBadge()
                        Spacer(Modifier.height(4.dp))
                        BasicText("Dot", style = caption())
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        GlassBadge(count = 3)
                        Spacer(Modifier.height(4.dp))
                        BasicText("Count", style = caption())
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        GlassBadge(count = 99)
                        Spacer(Modifier.height(4.dp))
                        BasicText("Large", style = caption())
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        GlassBadge(count = 1000)
                        Spacer(Modifier.height(4.dp))
                        BasicText("Max", style = caption())
                    }
                }

                // ───── LIST ITEMS ─────
                Label("LIST ITEMS")
                GlassListItem(
                    headlineContent = { BasicText("Primary text", style = title()) },
                    supportingContent = { BasicText("Secondary text goes here", style = body()) },
                    leadingContent = {
                        GlassSurface(
                            modifier = Modifier.size(40.dp),
                            cornerRadius = Dp.Infinity,
                            shadow = false
                        ) { Glyph("★") }
                    }
                )
                GlassListItem(
                    headlineContent = { BasicText("Another item", style = title()) },
                    trailingContent = {
                        GlassSwitch(checked = switchOn, onCheckedChange = { switchOn = it })
                    }
                )

                // ───── DIVIDER ─────
                Label("DIVIDER")
                GlassDivider(modifier = Modifier.fillMaxWidth())

                // ───── SNACKBAR ─────
                Label("SNACKBAR")
                GlassSnackbar(
                    message = "Item archived",
                    action = {
                        GlassButton(text = "Undo", onClick = { buttonTaps++ })
                    }
                )

                // ───── DROPDOWN MENU ─────
                Label("DROPDOWN MENU")
                Box {
                    GlassButton(text = "Show menu", onClick = { menuExpanded = true })
                    GlassDropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false }
                    ) {
                        GlassDropdownMenuItem(
                            text = { BasicText("Option 1", style = body()) },
                            onClick = { menuExpanded = false }
                        )
                        GlassDropdownMenuItem(
                            text = { BasicText("Option 2", style = body()) },
                            onClick = { menuExpanded = false }
                        )
                        GlassDropdownMenuItem(
                            text = { BasicText("Option 3", style = body()) },
                            onClick = { menuExpanded = false },
                            enabled = false
                        )
                    }
                }

                // ───── NAVIGATION RAIL ─────
                Label("NAVIGATION RAIL")
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp)
                ) {
                    var railIndex by remember { mutableIntStateOf(0) }
                    GlassNavigationRail(
                        modifier = Modifier.align(Alignment.CenterStart)
                    ) {
                        listOf("🏠" to "Home", "🔍" to "Search", "♥" to "Favs").forEachIndexed { i, (icon, label) ->
                            GlassNavigationRailItem(
                                selected = railIndex == i,
                                onClick = { railIndex = i },
                                icon = { Glyph(icon) },
                                label = { BasicText(label, style = caption()) }
                            )
                        }
                    }
                    BasicText(
                        "Selected: ${listOf("Home", "Search", "Favs")[railIndex]}",
                        style = body(),
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                // ───── OVERLAY TRIGGERS ─────
                Label("OVERLAYS")
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    GlassButton(text = "Dialog", onClick = { showDialog = true })
                    GlassButton(text = "Bottom Sheet", onClick = { showSheet = true })
                }

                Spacer(Modifier.height(24.dp))
            }

            // =================== TOP BAR ===================
            GlassTopBar(
                title = "Components",
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 48.dp),
                navigationIcon = { Glyph("‹") },
                actions = {
                    BasicText(
                        "Taps: $buttonTaps",
                        style = TextStyle(Color.White.copy(alpha = 0.7f), 13.sp)
                    )
                }
            )

            // =================== GLASS TYPE CONTROLS ===================
            Row(
                Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 16.dp, bottom = 32.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LiquidGlassType.entries.forEach {
                    FilterChip(
                        selected = glassType == it,
                        onClick = { glassType = it },
                        label = { Text(it.name) }
                    )
                }
                FilterChip(
                    selected = !useShader,
                    onClick = { useShader = !useShader },
                    label = { Text("Fallback") }
                )
            }

            // =================== OVERLAY COMPOSABLES ===================
            GlassDialog(
                visible = showDialog,
                onDismissRequest = { showDialog = false }
            ) {
                BasicText("Glass Dialog", style = title())
                Spacer(Modifier.height(8.dp))
                BasicText(
                    "This dialog is an in-composition overlay so the glass effect refracts the backdrop behind it.",
                    style = body()
                )
                Spacer(Modifier.height(20.dp))
                Row(
                    modifier = Modifier.align(Alignment.End),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GlassButton(text = "Cancel", onClick = { showDialog = false })
                    GlassButton(text = "Confirm", onClick = { showDialog = false })
                }
            }

            GlassBottomSheet(
                visible = showSheet,
                onDismissRequest = { showSheet = false }
            ) {
                BasicText("Glass Bottom Sheet", style = title())
                Spacer(Modifier.height(8.dp))
                BasicText(
                    "Drag the handle down or tap the scrim to dismiss. The glass surface slides up with a spring animation.",
                    style = body()
                )
                Spacer(Modifier.height(16.dp))
                GlassTextField(
                    value = textVal,
                    onValueChange = { textVal = it },
                    placeholder = "Type inside the sheet...",
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    GlassButton(text = "Action A", onClick = {})
                    GlassButton(text = "Action B", onClick = {})
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

// ============================================================================
// BACKDROP — vibrant, detailed background for glass refraction
// ============================================================================

@Composable
private fun GalleryBackdrop() {
    Box(Modifier.fillMaxSize()) {
        Canvas(Modifier.fillMaxSize()) {
            // Deep gradient base
            drawRect(
                brush = Brush.verticalGradient(
                    listOf(
                        Color(0xFF0D1B3E),
                        Color(0xFF1A237E),
                        Color(0xFF0D47A1),
                        Color(0xFF006064),
                        Color(0xFF0D1B3E)
                    )
                )
            )

            // Diagonal luminous band
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(Color.Transparent, Color(0x1AFFFFFF), Color.Transparent),
                    start = Offset(0f, size.height * 0.3f),
                    end = Offset(size.width, size.height * 0.7f)
                )
            )

            // Colourful orbs
            drawCircle(Color(0xFFFF6D00), 50.dp.toPx(), Offset(size.width * 0.15f, size.height * 0.18f))
            drawCircle(Color(0xFFE040FB), 36.dp.toPx(), Offset(size.width * 0.82f, size.height * 0.12f))
            drawCircle(Color(0xFF00E5FF), 42.dp.toPx(), Offset(size.width * 0.70f, size.height * 0.35f))
            drawCircle(Color(0xFFFFEA00), 28.dp.toPx(), Offset(size.width * 0.25f, size.height * 0.52f))
            drawCircle(Color(0xFFFF4081), 38.dp.toPx(), Offset(size.width * 0.55f, size.height * 0.65f))
            drawCircle(Color(0xFF69F0AE), 32.dp.toPx(), Offset(size.width * 0.10f, size.height * 0.78f))
            drawCircle(Color(0xFF7C4DFF), 44.dp.toPx(), Offset(size.width * 0.88f, size.height * 0.55f))
            drawCircle(Color(0xFFFF9100), 26.dp.toPx(), Offset(size.width * 0.42f, size.height * 0.88f))

            // Subtle horizontal grid lines
            val stripeGap = 22.dp.toPx()
            var y = 0f
            while (y < size.height) {
                drawRect(
                    color = Color.White.copy(alpha = 0.025f),
                    topLeft = Offset(0f, y),
                    size = Size(size.width, 1.dp.toPx())
                )
                y += stripeGap
            }
        }

        BasicText(
            text = "LIKWID\nGLASS",
            modifier = Modifier.align(Alignment.Center),
            style = TextStyle(
                color = Color.White.copy(alpha = 0.08f),
                fontSize = 80.sp,
                lineHeight = 84.sp,
                fontWeight = FontWeight.Black,
                textAlign = TextAlign.Center,
                letterSpacing = 6.sp
            )
        )
    }
}

// ============================================================================
// TINY HELPERS — text styles and glyphs for the gallery
// ============================================================================

@Composable
private fun Label(text: String) {
    Spacer(Modifier.height(6.dp))
    BasicText(
        text = text,
        style = TextStyle(
            color = Color.White.copy(alpha = 0.55f),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.sp
        )
    )
}

@Composable
private fun Glyph(text: String) {
    BasicText(text, style = TextStyle(Color.White, 20.sp, FontWeight.Medium))
}

@Composable
private fun title() = TextStyle(Color.White, 16.sp, FontWeight.SemiBold)

@Composable
private fun body() = TextStyle(Color.White.copy(alpha = 0.8f), 14.sp)

@Composable
private fun caption() = TextStyle(Color.White.copy(alpha = 0.6f), 12.sp, FontWeight.Medium)

@Composable
private fun tabStyle(selected: Boolean) = TextStyle(
    color = if (selected) Color.White else Color.White.copy(alpha = 0.6f),
    fontSize = 13.sp,
    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
)
