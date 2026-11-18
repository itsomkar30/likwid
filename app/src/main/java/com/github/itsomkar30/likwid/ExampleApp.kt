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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.BasicText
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.itsomkar30.liquidglass.components.GlassAvatar
import com.github.itsomkar30.liquidglass.components.GlassBottomSheet
import com.github.itsomkar30.liquidglass.components.GlassButton
import com.github.itsomkar30.liquidglass.components.GlassCard
import com.github.itsomkar30.liquidglass.components.GlassChip
import com.github.itsomkar30.liquidglass.components.GlassDivider
import com.github.itsomkar30.liquidglass.components.GlassFloatingActionButton
import com.github.itsomkar30.liquidglass.components.GlassIconButton
import com.github.itsomkar30.liquidglass.components.GlassSearchBar
import com.github.itsomkar30.liquidglass.components.GlassSlider
import com.github.itsomkar30.liquidglass.components.GlassSurface
import com.github.itsomkar30.liquidglass.components.GlassSwitch
import com.github.itsomkar30.liquidglass.components.GlassTab
import com.github.itsomkar30.liquidglass.components.GlassTabRow
import com.github.itsomkar30.liquidglass.components.GlassTopBar
import com.github.itsomkar30.liquidglass.core.LiquidGlassHost
import com.github.itsomkar30.liquidglass.core.LiquidGlassStyle
import com.github.itsomkar30.liquidglass.core.LiquidGlassType
import com.github.itsomkar30.liquidglass.theme.GlassTheme

/**
 * A polished example app that demonstrates the Liquid Glass SDK
 * in a real-world layout — not a component dump.
 */
@Composable
internal fun ExampleApp() {
    val style = remember { LiquidGlassStyle(type = LiquidGlassType.Liquid) }

    // State
    var searchQuery by remember { mutableStateOf("") }
    var selectedTab by remember { mutableIntStateOf(0) }
    var darkMode by remember { mutableStateOf(true) }
    var volume by remember { mutableFloatStateOf(0.7f) }
    var showSheet by remember { mutableStateOf(false) }

    GlassTheme {
        LiquidGlassHost(
            style = style,
            background = { AppBackdrop() }
        ) {
            // ── Main scrollable content ──
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    top = 108.dp,   // below top bar
                    bottom = 96.dp, // above bottom bar area
                    start = 16.dp,
                    end = 16.dp
                ),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Search
                item {
                    GlassSearchBar(
                        query = searchQuery,
                        onQueryChange = { searchQuery = it },
                        placeholder = "Search anything...",
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Tabs
                item {
                    GlassTabRow(
                        selectedTabIndex = selectedTab,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        listOf("Discover", "Trending", "Library").forEachIndexed { i, label ->
                            GlassTab(
                                selected = selectedTab == i,
                                onClick = { selectedTab = i },
                                text = {
                                    BasicText(
                                        label,
                                        style = TextStyle(
                                            color = if (selectedTab == i) Color.White
                                            else Color.White.copy(alpha = 0.6f),
                                            fontSize = 13.sp,
                                            fontWeight = if (selectedTab == i) FontWeight.SemiBold
                                            else FontWeight.Normal
                                        )
                                    )
                                }
                            )
                        }
                    }
                }

                // Featured card
                item {
                    GlassCard(onClick = { showSheet = true }) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            GlassAvatar(
                                size = 56.dp,
                                ringWidth = 2.dp,
                            ) {
                                BasicText(
                                    "LG",
                                    style = TextStyle(
                                        Color.White, 18.sp, FontWeight.Bold,
                                        textAlign = TextAlign.Center
                                    )
                                )
                            }
                            Spacer(Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                BasicText(
                                    "Liquid Glass SDK",
                                    style = TextStyle(Color.White, 18.sp, FontWeight.SemiBold)
                                )
                                Spacer(Modifier.height(2.dp))
                                BasicText(
                                    "35+ glass components for Compose",
                                    style = TextStyle(Color.White.copy(alpha = 0.65f), 13.sp)
                                )
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Compose", "AGSL", "Glass").forEach { tag ->
                                GlassChip(
                                    label = {
                                        BasicText(
                                            tag,
                                            style = TextStyle(Color.White, 12.sp, FontWeight.Medium)
                                        )
                                    },
                                    onClick = { }
                                )
                            }
                        }
                    }
                }

                // Horizontal card row
                item {
                    BasicText(
                        "Quick Actions",
                        style = TextStyle(
                            Color.White.copy(alpha = 0.5f), 11.sp,
                            FontWeight.Bold, letterSpacing = 2.sp
                        )
                    )
                }
                item {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(listOf("🏠" to "Home", "🔍" to "Search", "♥" to "Favs", "★" to "Top", "⚡" to "New")) { (icon, label) ->
                            GlassSurface(
                                modifier = Modifier.size(80.dp),
                                cornerRadius = 20.dp,
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    BasicText(icon, style = TextStyle(fontSize = 24.sp))
                                    Spacer(Modifier.height(4.dp))
                                    BasicText(
                                        label,
                                        style = TextStyle(Color.White.copy(alpha = 0.8f), 11.sp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Settings section
                item {
                    Spacer(Modifier.height(4.dp))
                    BasicText(
                        "PREFERENCES",
                        style = TextStyle(
                            Color.White.copy(alpha = 0.5f), 11.sp,
                            FontWeight.Bold, letterSpacing = 2.sp
                        )
                    )
                }
                item {
                    GlassCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            BasicText(
                                "Dark Mode",
                                style = TextStyle(Color.White, 15.sp, FontWeight.Medium)
                            )
                            GlassSwitch(
                                checked = darkMode,
                                onCheckedChange = { darkMode = it }
                            )
                        }
                        Spacer(Modifier.height(16.dp))
                        GlassDivider(modifier = Modifier.fillMaxWidth())
                        Spacer(Modifier.height(16.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            BasicText(
                                "Volume",
                                style = TextStyle(Color.White, 15.sp, FontWeight.Medium),
                                modifier = Modifier.width(64.dp)
                            )
                            GlassSlider(
                                value = volume,
                                onValueChange = { volume = it },
                                modifier = Modifier.weight(1f)
                            )
                            BasicText(
                                "${(volume * 100).toInt()}%",
                                style = TextStyle(Color.White.copy(alpha = 0.6f), 12.sp),
                                modifier = Modifier.width(36.dp)
                            )
                        }
                    }
                }

                // Action buttons
                item {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        GlassButton(
                            text = "Get Started",
                            onClick = { showSheet = true },
                            modifier = Modifier.weight(1f)
                        )
                        GlassIconButton(onClick = { showSheet = true }) {
                            BasicText("⋯", style = TextStyle(Color.White, 20.sp))
                        }
                    }
                }

                item { Spacer(Modifier.height(16.dp)) }
            }

            // ── Top bar ──
            GlassTopBar(
                title = "Likwid",
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 4.dp),
                navigationIcon = {
                    BasicText("◉", style = TextStyle(Color.White, 20.sp))
                },
                actions = {
                    GlassIconButton(onClick = { }) {
                        BasicText("⚙", style = TextStyle(Color.White, 18.sp))
                    }
                }
            )

            // ── FAB ──
            GlassFloatingActionButton(
                onClick = { showSheet = true },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 20.dp, bottom = 24.dp)
            ) {
                BasicText("＋", style = TextStyle(Color.White, 24.sp, FontWeight.Light))
            }

            // ── Bottom sheet ──
            GlassBottomSheet(
                visible = showSheet,
                onDismissRequest = { showSheet = false }
            ) {
                BasicText(
                    "About Liquid Glass",
                    style = TextStyle(Color.White, 18.sp, FontWeight.SemiBold)
                )
                Spacer(Modifier.height(10.dp))
                BasicText(
                    "A pure Compose UI library with real-time AGSL shader rendering. " +
                        "Every component refracts, blurs, and lights the content behind it — " +
                        "no images, no fakes.",
                    style = TextStyle(Color.White.copy(alpha = 0.75f), 14.sp, lineHeight = 20.sp)
                )
                Spacer(Modifier.height(20.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    GlassButton(text = "GitHub", onClick = { showSheet = false })
                    GlassButton(text = "Docs", onClick = { showSheet = false })
                }
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

// ============================================================================
// Backdrop — rich gradient with colourful orbs for glass refraction
// ============================================================================

@Composable
private fun AppBackdrop() {
    Canvas(Modifier.fillMaxSize()) {
        // Deep gradient
        drawRect(
            brush = Brush.verticalGradient(
                listOf(
                    Color(0xFF0A1628),
                    Color(0xFF0D2B5E),
                    Color(0xFF0A4D7A),
                    Color(0xFF083D5A),
                    Color(0xFF06142B),
                )
            )
        )

        // Luminous diagonal band
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(Color.Transparent, Color(0x14FFFFFF), Color.Transparent),
                start = Offset(0f, size.height * 0.2f),
                end = Offset(size.width, size.height * 0.6f)
            )
        )

        // Vibrant orbs
        drawCircle(Color(0xFFE040FB), 44.dp.toPx(), Offset(size.width * 0.12f, size.height * 0.15f))
        drawCircle(Color(0xFF00E5FF), 36.dp.toPx(), Offset(size.width * 0.78f, size.height * 0.10f))
        drawCircle(Color(0xFFFF6D00), 50.dp.toPx(), Offset(size.width * 0.65f, size.height * 0.32f))
        drawCircle(Color(0xFFFFEA00), 28.dp.toPx(), Offset(size.width * 0.20f, size.height * 0.48f))
        drawCircle(Color(0xFFFF4081), 40.dp.toPx(), Offset(size.width * 0.50f, size.height * 0.62f))
        drawCircle(Color(0xFF69F0AE), 32.dp.toPx(), Offset(size.width * 0.85f, size.height * 0.52f))
        drawCircle(Color(0xFF7C4DFF), 46.dp.toPx(), Offset(size.width * 0.30f, size.height * 0.78f))
        drawCircle(Color(0xFF00B0FF), 30.dp.toPx(), Offset(size.width * 0.75f, size.height * 0.85f))

        // Subtle grid
        val gap = 20.dp.toPx()
        var y = 0f
        while (y < size.height) {
            drawRect(
                color = Color.White.copy(alpha = 0.02f),
                topLeft = Offset(0f, y),
                size = androidx.compose.ui.geometry.Size(size.width, 1.dp.toPx())
            )
            y += gap
        }
    }
}
