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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.height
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
import com.github.itsomkar30.liquidglass.core.LiquidGlassHost
import com.github.itsomkar30.liquidglass.core.LiquidGlassStyle
import com.github.itsomkar30.liquidglass.core.LiquidGlassType
import com.github.itsomkar30.liquidglass.navbar.LiquidGlassNavBarHost
import com.github.itsomkar30.liquidglass.navbar.LiquidNavBarStyle
import com.github.itsomkar30.liquidglass.navbar.LiquidNavItem
import com.github.itsomkar30.liquidglass.theme.GlassTheme

private val Ink = Color.White
private val InkSoft = Color.White.copy(alpha = 0.7f)

@Composable
internal fun ExampleApp() {
    val style = remember { LiquidGlassStyle(type = LiquidGlassType.Liquid) }

    var selectedTab by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    var showSheet by remember { mutableStateOf(false) }
    var showDialog by remember { mutableStateOf(false) }

    val navItems = remember {
        listOf(
            LiquidNavItem("Home") { tint ->
                BasicText("🏠", style = TextStyle(fontSize = 22.sp))
            },
            LiquidNavItem("Explore") { tint ->
                BasicText("🔍", style = TextStyle(fontSize = 22.sp))
            },
            LiquidNavItem("Saved") { tint ->
                BasicText("♥", style = TextStyle(fontSize = 22.sp, color = tint))
            },
            LiquidNavItem("Settings") { tint ->
                BasicText("⚙", style = TextStyle(fontSize = 22.sp, color = tint))
            },
        )
    }

    GlassTheme {
        // Outer: LiquidGlassNavBarHost renders the bottom nav with shader droplet
        LiquidGlassNavBarHost(
            items = navItems,
            selectedIndex = selectedTab,
            onSelect = { selectedTab = it },
            barStyle = LiquidNavBarStyle.Floating,
            contentColor = Color.White,
        ) {
            // Inner: LiquidGlassHost for glass widgets (top bar, cards, etc.)
            LiquidGlassHost(
                style = style,
                background = { LightBackdrop() }
            ) {
                // ── Content ──
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        top = 128.dp,
                        bottom = 120.dp,
                        start = 16.dp,
                        end = 16.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item { Spacer(Modifier.height(8.dp)) }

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

                // ── Docked Top Bar ──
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

                // ── FAB ──
                GlassFloatingActionButton(
                    onClick = { showSheet = true },
                    cornerRadius = 18.dp,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 20.dp, bottom = 100.dp)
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
                    modifier = Modifier.widthIn(max = 320.dp),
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
}

// ── Docked top bar: glass extends behind status bar, content below it ──
@Composable
private fun DockedTopBar(
    title: String,
    modifier: Modifier = Modifier,
    navigationIcon: (@Composable () -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    style: LiquidGlassStyle,
) {
    GlassSurface(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = 0.dp,
        shadow = false,
        style = style,
        contentAlignment = Alignment.BottomCenter,
    ) {
        // Status bar area is covered by the glass; content sits below it
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .height(56.dp)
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
                    style = TextStyle(color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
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

// ── Vibrant backdrop with varied shapes for glass refraction ──
@Composable
private fun LightBackdrop() {
    Canvas(Modifier.fillMaxSize()) {
        // Deep saturated gradient
        drawRect(
            brush = Brush.verticalGradient(
                listOf(
                    Color(0xFF1A0533),  // deep violet
                    Color(0xFF0D3B66),  // navy
                    Color(0xFF14746F),  // teal
                    Color(0xFF0D3B66),  // navy
                    Color(0xFF2E0854),  // plum
                )
            )
        )

        // Diagonal warm wash
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(Color.Transparent, Color(0x30FF6F00), Color.Transparent),
                start = Offset(0f, size.height * 0.4f),
                end = Offset(size.width, size.height * 0.1f)
            )
        )

        // Large rounded rects (cards / panels)
        drawRoundRect(
            color = Color(0xFFE91E63),
            topLeft = Offset(size.width * 0.55f, size.height * 0.06f),
            size = androidx.compose.ui.geometry.Size(size.width * 0.38f, size.width * 0.28f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(28.dp.toPx())
        )
        drawRoundRect(
            color = Color(0xFF2979FF),
            topLeft = Offset(size.width * 0.05f, size.height * 0.22f),
            size = androidx.compose.ui.geometry.Size(size.width * 0.42f, size.width * 0.22f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(20.dp.toPx())
        )
        drawRoundRect(
            color = Color(0xFF00BFA5),
            topLeft = Offset(size.width * 0.52f, size.height * 0.42f),
            size = androidx.compose.ui.geometry.Size(size.width * 0.44f, size.width * 0.18f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(16.dp.toPx())
        )

        // Vibrant orbs
        drawCircle(Color(0xFFFF6D00), 54.dp.toPx(), Offset(size.width * 0.18f, size.height * 0.10f))
        drawCircle(Color(0xFFAA00FF), 40.dp.toPx(), Offset(size.width * 0.75f, size.height * 0.28f))
        drawCircle(Color(0xFFFFD600), 46.dp.toPx(), Offset(size.width * 0.08f, size.height * 0.55f))
        drawCircle(Color(0xFF00E676), 36.dp.toPx(), Offset(size.width * 0.42f, size.height * 0.72f))
        drawCircle(Color(0xFFFF1744), 42.dp.toPx(), Offset(size.width * 0.88f, size.height * 0.65f))
        drawCircle(Color(0xFF00B0FF), 50.dp.toPx(), Offset(size.width * 0.30f, size.height * 0.90f))
        drawCircle(Color(0xFFFF9100), 32.dp.toPx(), Offset(size.width * 0.68f, size.height * 0.85f))

        // Thin stripe texture
        val gap = 24.dp.toPx()
        var y = 0f
        while (y < size.height) {
            drawRect(
                color = Color.White.copy(alpha = 0.03f),
                topLeft = Offset(0f, y),
                size = androidx.compose.ui.geometry.Size(size.width, 1.dp.toPx())
            )
            y += gap
        }
    }
}
