package com.github.itsomkar30.likwid

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.github.itsomkar30.liquidglass.core.LiquidGlassStyle
import com.github.itsomkar30.liquidglass.core.LiquidGlassType
import com.github.itsomkar30.liquidglass.navbar.DefaultLiquidNavItems
import com.github.itsomkar30.liquidglass.navbar.LiquidGlassNavBarHost
import com.github.itsomkar30.liquidglass.navbar.LiquidNavBarStyle
import com.github.itsomkar30.liquidglass.theme.GlassTheme
import kotlinx.coroutines.delay

@Composable
internal fun ExampleApp() {
    val style = remember { LiquidGlassStyle(type = LiquidGlassType.Liquid) }
    var selectedTab by remember { mutableIntStateOf(0) }

    var showSheet by remember { mutableStateOf(false) }
    var showDialog by remember { mutableStateOf(false) }
    var showAlert by remember { mutableStateOf(false) }

    GlassTheme {
        val anyOverlay = showSheet || showDialog || showAlert
        var overlayHostActive by remember { mutableStateOf(false) }
        LaunchedEffect(anyOverlay) {
            if (anyOverlay) overlayHostActive = true
            else { delay(600L); overlayHostActive = false }
        }

        Box(Modifier.fillMaxSize()) {
            LiquidGlassNavBarHost(
                items = DefaultLiquidNavItems,
                selectedIndex = selectedTab,
                onSelect = { selectedTab = it },
                barStyle = LiquidNavBarStyle.Floating,
                contentColor = Color.White,
            ) {
                when (selectedTab) {
                    0 -> HomeScreen(style)
                    1 -> WidgetsScreen(style)
                    2 -> ControlsScreen(style)
                    3 -> OverlaysScreen(style, { showSheet = true }, { showDialog = true }, { showAlert = true })
                }
            }

            if (overlayHostActive) {
                OverlayHost(style, showSheet, { showSheet = false }, showDialog, { showDialog = false }, showAlert, { showAlert = false })
            }
        }
    }
}
