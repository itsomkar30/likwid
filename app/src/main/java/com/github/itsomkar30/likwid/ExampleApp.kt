package com.github.itsomkar30.likwid

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.itsomkar30.liquidglass.components.GlassBottomSheet
import com.github.itsomkar30.liquidglass.components.GlassButton
import com.github.itsomkar30.liquidglass.components.GlassCard
import com.github.itsomkar30.liquidglass.components.GlassDialog
import com.github.itsomkar30.liquidglass.components.GlassFloatingActionButton
import com.github.itsomkar30.liquidglass.components.GlassIconButton
import com.github.itsomkar30.liquidglass.components.GlassSearchBar
import com.github.itsomkar30.liquidglass.components.GlassSurface
import com.github.itsomkar30.liquidglass.components.GlassTab
import com.github.itsomkar30.liquidglass.components.GlassTabRow
import com.github.itsomkar30.liquidglass.core.LiquidGlassHost
import com.github.itsomkar30.liquidglass.core.LiquidGlassStyle
import com.github.itsomkar30.liquidglass.core.LiquidGlassType
import com.github.itsomkar30.liquidglass.theme.GlassTheme

/** Content colour for light theme — dark text on bright glass. */
private val Ink = Color(0xFF1A1A2E)
private val InkSoft = Color(0xFF3A3A5C)

@Composable
internal fun ExampleApp() {
    val style = remember { LiquidGlassStyle(type = LiquidGlassType.Liquid) }

    var searchQuery by remember { mutableStateOf("") }
    var selectedTab by remember { mutableIntStateOf(0) }
    var showSheet by remember { mutableStateOf(false) }
    var showDialog by remember { mutableStateOf(false) }

    GlassTheme {
        LiquidGlassHost(
            style = style,
            background = { LightBackdrop() }
        ) {
            // ── Content ──
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    top = 136.dp,   // below docked top bar + extra breathing room
                    bottom = 100.dp,
                    start = 16.dp,
                    end = 16.dp
                ),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Search — pushed down with spacer
                item { Spacer(Modifier.height(4.dp)) }
                item {
                    GlassSearchBar(
                        query = searchQuery,
                        onQueryChange = { searchQuery = it },
                        placeholder = "Search...",
                        modifier = Modifier.fillMaxWidth(),
                        contentColor = Ink,
                        placeholderColor = InkSoft,
                    )
                }

                // Cards
                item {
                    GlassCard(onClick = { showSheet = true }, cornerRadius = 20.dp) {
                        BasicText(
                            "Liquid Glass",
                            style = TextStyle(Ink, 20.sp, FontWeight.SemiBold)
                        )
                        Spacer(Modifier.height(6.dp))
                        BasicText(
                            "Real-time AGSL shader rendering with refraction, dispersion, and rim lighting. Tap to learn more.",
                            style = TextStyle(InkSoft, 14.sp, lineHeight = 20.sp)
                        )
                    }
                }

                item {
                    GlassCard(cornerRadius = 20.dp) {
                        BasicText(
                            "Pure Compose",
                            style = TextStyle(Ink, 20.sp, FontWeight.SemiBold)
                        )
                        Spacer(Modifier.height(6.dp))
                        BasicText(
                            "35+ glass components. Zero Material dependency. Works on API 24+ with graceful fallback.",
                            style = TextStyle(InkSoft, 14.sp, lineHeight = 20.sp)
                        )
                    }
                }

                // Buttons
                item {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        GlassButton(
                            text = "Open Sheet",
                            onClick = { showSheet = true },
                            modifier = Modifier.weight(1f),
                            contentColor = Ink,
                        )
                        GlassButton(
                            text = "Dialog",
                            onClick = { showDialog = true },
                            modifier = Modifier.weight(1f),
                            contentColor = Ink,
                        )
                    }
                }

                item { Spacer(Modifier.height(32.dp)) }
            }

            // ── Docked Top Bar (edge-to-edge, no pill) ──
            DockedTopBar(
                title = "Likwid",
                modifier = Modifier.align(Alignment.TopCenter),
                navigationIcon = {
                    BasicText("◉", style = TextStyle(Ink, 20.sp))
                },
                actions = {
                    GlassIconButton(onClick = { showDialog = true }) {
                        BasicText("⚙", style = TextStyle(Ink, 18.sp))
                    }
                },
                style = style,
            )

            // ── Bottom Nav ──
            GlassTabRow(
                selectedTabIndex = selectedTab,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 12.dp)
                    .fillMaxWidth(),
            ) {
                listOf("🏠" to "Home", "🔍" to "Explore", "♥" to "Saved", "⚙" to "Settings")
                    .forEachIndexed { i, (icon, label) ->
                        GlassTab(
                            selected = selectedTab == i,
                            onClick = { selectedTab = i },
                            icon = { BasicText(icon, style = TextStyle(fontSize = 18.sp)) },
                            text = {
                                BasicText(
                                    label,
                                    style = TextStyle(
                                        color = if (selectedTab == i) Ink else InkSoft,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                )
                            }
                        )
                    }
            }

            // ── FAB ──
            GlassFloatingActionButton(
                onClick = { showSheet = true },
                cornerRadius = 18.dp,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 20.dp, bottom = 80.dp)
            ) {
                BasicText("＋", style = TextStyle(Ink, 24.sp, FontWeight.Light))
            }

            // ── Bottom Sheet ──
            GlassBottomSheet(
                visible = showSheet,
                onDismissRequest = { showSheet = false },
                cornerRadius = 24.dp,
            ) {
                BasicText(
                    "About Liquid Glass",
                    style = TextStyle(Ink, 18.sp, FontWeight.SemiBold)
                )
                Spacer(Modifier.height(10.dp))
                BasicText(
                    "Every component refracts, blurs, and lights the content behind it using real-time AGSL shaders. No images, no fakes.",
                    style = TextStyle(InkSoft, 14.sp, lineHeight = 20.sp)
                )
                Spacer(Modifier.height(20.dp))
                GlassButton(text = "Close", onClick = { showSheet = false }, contentColor = Ink)
                Spacer(Modifier.height(8.dp))
            }

            // ── Dialog ──
            GlassDialog(
                visible = showDialog,
                onDismissRequest = { showDialog = false },
                cornerRadius = 24.dp,
            ) {
                BasicText(
                    "Glass Dialog",
                    style = TextStyle(Ink, 18.sp, FontWeight.SemiBold)
                )
                Spacer(Modifier.height(8.dp))
                BasicText(
                    "This modal refracts the backdrop behind it in real time.",
                    style = TextStyle(InkSoft, 14.sp, lineHeight = 20.sp)
                )
                Spacer(Modifier.height(20.dp))
                Row(
                    modifier = Modifier.align(Alignment.End),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GlassButton(text = "Cancel", onClick = { showDialog = false }, contentColor = Ink)
                    GlassButton(text = "OK", onClick = { showDialog = false }, contentColor = Ink)
                }
            }
        }
    }
}

// ============================================================================
// Docked top bar — edge-to-edge glass, no pill shape
// ============================================================================

@Composable
private fun DockedTopBar(
    title: String,
    modifier: Modifier = Modifier,
    navigationIcon: (@Composable () -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    style: LiquidGlassStyle,
) {
    GlassSurface(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .height(56.dp),
        cornerRadius = 0.dp,
        style = style,
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.size(40.dp), contentAlignment = Alignment.Center) {
                navigationIcon?.invoke()
            }
            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                BasicText(
                    text = title,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = TextStyle(
                        color = Ink,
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

// ============================================================================
// Light backdrop — warm pastels with soft orbs
// ============================================================================

@Composable
private fun LightBackdrop() {
    Canvas(Modifier.fillMaxSize()) {
        // Soft warm gradient
        drawRect(
            brush = Brush.verticalGradient(
                listOf(
                    Color(0xFFF0E6FF),  // lavender
                    Color(0xFFE8F4FD),  // ice blue
                    Color(0xFFFFF3E0),  // peach cream
                    Color(0xFFE8F5E9),  // mint
                    Color(0xFFF3E5F5),  // soft purple
                )
            )
        )

        // Warm light band
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(Color.Transparent, Color(0x18FFFFFF), Color.Transparent),
                start = Offset(0f, size.height * 0.15f),
                end = Offset(size.width, size.height * 0.5f)
            )
        )

        // Soft pastel orbs
        drawCircle(Color(0xFFFFAB91), 56.dp.toPx(), Offset(size.width * 0.15f, size.height * 0.12f))  // coral
        drawCircle(Color(0xFFB39DDB), 42.dp.toPx(), Offset(size.width * 0.80f, size.height * 0.08f))  // lavender
        drawCircle(Color(0xFF81D4FA), 48.dp.toPx(), Offset(size.width * 0.60f, size.height * 0.30f))  // sky blue
        drawCircle(Color(0xFFA5D6A7), 36.dp.toPx(), Offset(size.width * 0.22f, size.height * 0.50f))  // mint
        drawCircle(Color(0xFFF48FB1), 44.dp.toPx(), Offset(size.width * 0.50f, size.height * 0.65f))  // pink
        drawCircle(Color(0xFFFFCC80), 38.dp.toPx(), Offset(size.width * 0.85f, size.height * 0.48f))  // peach
        drawCircle(Color(0xFFCE93D8), 50.dp.toPx(), Offset(size.width * 0.35f, size.height * 0.82f))  // purple
        drawCircle(Color(0xFF80DEEA), 32.dp.toPx(), Offset(size.width * 0.72f, size.height * 0.88f))  // teal
    }
}
