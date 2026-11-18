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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.itsomkar30.liquidglass.components.GlassBottomSheet
import com.github.itsomkar30.liquidglass.components.GlassButton
import com.github.itsomkar30.liquidglass.components.GlassCard
import com.github.itsomkar30.liquidglass.components.GlassDialog
import com.github.itsomkar30.liquidglass.components.GlassFloatingActionButton
import com.github.itsomkar30.liquidglass.components.GlassIconButton
import com.github.itsomkar30.liquidglass.components.GlassSearchBar
import com.github.itsomkar30.liquidglass.components.GlassTab
import com.github.itsomkar30.liquidglass.components.GlassTabRow
import com.github.itsomkar30.liquidglass.components.GlassTopBar
import com.github.itsomkar30.liquidglass.core.LiquidGlassHost
import com.github.itsomkar30.liquidglass.core.LiquidGlassStyle
import com.github.itsomkar30.liquidglass.core.LiquidGlassType
import com.github.itsomkar30.liquidglass.theme.GlassTheme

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
            background = { AppBackdrop() }
        ) {
            // ── Content ──
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    top = 116.dp,
                    bottom = 100.dp,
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
                        placeholder = "Search...",
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Content cards
                item {
                    GlassCard(onClick = { showSheet = true }) {
                        BasicText(
                            "Liquid Glass",
                            style = TextStyle(Color.White, 20.sp, FontWeight.SemiBold)
                        )
                        Spacer(Modifier.height(6.dp))
                        BasicText(
                            "Real-time AGSL shader rendering with refraction, dispersion, and rim lighting. Tap to learn more.",
                            style = TextStyle(Color.White.copy(alpha = 0.7f), 14.sp, lineHeight = 20.sp)
                        )
                    }
                }

                item {
                    GlassCard {
                        BasicText(
                            "Pure Compose",
                            style = TextStyle(Color.White, 20.sp, FontWeight.SemiBold)
                        )
                        Spacer(Modifier.height(6.dp))
                        BasicText(
                            "35+ glass components. Zero Material dependency. Works on API 24+ with graceful fallback.",
                            style = TextStyle(Color.White.copy(alpha = 0.7f), 14.sp, lineHeight = 20.sp)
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
                            modifier = Modifier.weight(1f)
                        )
                        GlassButton(
                            text = "Dialog",
                            onClick = { showDialog = true },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                item { Spacer(Modifier.height(32.dp)) }
            }

            // ── Top Bar ──
            GlassTopBar(
                title = "Likwid",
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 4.dp),
                navigationIcon = {
                    BasicText("◉", style = TextStyle(Color.White, 20.sp))
                },
                actions = {
                    GlassIconButton(onClick = { showDialog = true }) {
                        BasicText("⚙", style = TextStyle(Color.White, 18.sp))
                    }
                }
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
                                        color = if (selectedTab == i) Color.White
                                        else Color.White.copy(alpha = 0.5f),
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
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 20.dp, bottom = 80.dp)
            ) {
                BasicText("＋", style = TextStyle(Color.White, 24.sp, FontWeight.Light))
            }

            // ── Bottom Sheet ──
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
                    "Every component refracts, blurs, and lights the content behind it using real-time AGSL shaders. No images, no fakes.",
                    style = TextStyle(Color.White.copy(alpha = 0.75f), 14.sp, lineHeight = 20.sp)
                )
                Spacer(Modifier.height(20.dp))
                GlassButton(text = "Close", onClick = { showSheet = false })
                Spacer(Modifier.height(8.dp))
            }

            // ── Dialog ──
            GlassDialog(
                visible = showDialog,
                onDismissRequest = { showDialog = false }
            ) {
                BasicText(
                    "Glass Dialog",
                    style = TextStyle(Color.White, 18.sp, FontWeight.SemiBold)
                )
                Spacer(Modifier.height(8.dp))
                BasicText(
                    "This modal refracts the backdrop behind it in real time.",
                    style = TextStyle(Color.White.copy(alpha = 0.75f), 14.sp, lineHeight = 20.sp)
                )
                Spacer(Modifier.height(20.dp))
                Row(
                    modifier = Modifier.align(Alignment.End),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GlassButton(text = "Cancel", onClick = { showDialog = false })
                    GlassButton(text = "OK", onClick = { showDialog = false })
                }
            }
        }
    }
}

@Composable
private fun AppBackdrop() {
    Canvas(Modifier.fillMaxSize()) {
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
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(Color.Transparent, Color(0x14FFFFFF), Color.Transparent),
                start = Offset(0f, size.height * 0.2f),
                end = Offset(size.width, size.height * 0.6f)
            )
        )
        drawCircle(Color(0xFFE040FB), 44.dp.toPx(), Offset(size.width * 0.12f, size.height * 0.15f))
        drawCircle(Color(0xFF00E5FF), 36.dp.toPx(), Offset(size.width * 0.78f, size.height * 0.10f))
        drawCircle(Color(0xFFFF6D00), 50.dp.toPx(), Offset(size.width * 0.65f, size.height * 0.32f))
        drawCircle(Color(0xFFFFEA00), 28.dp.toPx(), Offset(size.width * 0.20f, size.height * 0.48f))
        drawCircle(Color(0xFFFF4081), 40.dp.toPx(), Offset(size.width * 0.50f, size.height * 0.62f))
        drawCircle(Color(0xFF69F0AE), 32.dp.toPx(), Offset(size.width * 0.85f, size.height * 0.52f))
        drawCircle(Color(0xFF7C4DFF), 46.dp.toPx(), Offset(size.width * 0.30f, size.height * 0.78f))
        drawCircle(Color(0xFF00B0FF), 30.dp.toPx(), Offset(size.width * 0.75f, size.height * 0.85f))
    }
}
