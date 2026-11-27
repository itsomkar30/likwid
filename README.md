# LiquidGlass

[![Maven Central](https://img.shields.io/maven-central/v/io.github.itsomkar30/liquidglass)](https://central.sonatype.com/artifact/io.github.itsomkar30/liquidglass)
[![API](https://img.shields.io/badge/API-33%2B%20visual%20%7C%2024%2B%20fallback-brightgreen)](#api-levels)
[![License](https://img.shields.io/badge/License-Apache%202.0-blue)](LICENSE)

A Jetpack Compose library that brings iOS-style liquid glass effects to Android. Powered by real-time AGSL shaders — refraction, blur, dispersion, and rim lighting with zero image assets.

**35+ components** · **Zero Material dependency**

---

## API Levels

| API | Behavior |
|---|---|
| **33+** | Full liquid glass effect — AGSL shader with refraction, chromatic dispersion, and rim lighting |
| **31 – 32** | GPU blur fallback — real backdrop blur, no refraction |
| **24 – 30** | Translucent tinted surface — same shape and layout, no blur |

The library installs and runs on API 24+, but the **visual liquid glass effect requires API 33 minimum**. All fallbacks are automatic — no code changes needed.

---

## Installation

Add to your `build.gradle.kts`:

```kotlin
dependencies {
    implementation("io.github.itsomkar30:liquidglass:1.0.0")
}
```

`mavenCentral()` is included by default in all new Android projects.

---

## Imports

The SDK is split into four packages. Import from the relevant one based on what you're using.

**Core engine** — host, style, state, and low-level modifier:
```kotlin
import com.github.itsomkar30.liquidglass.core.LiquidGlassHost
import com.github.itsomkar30.liquidglass.core.LiquidGlassStyle
import com.github.itsomkar30.liquidglass.core.LiquidGlassType
import com.github.itsomkar30.liquidglass.core.LiquidGlassDefaults
import com.github.itsomkar30.liquidglass.core.LiquidGlassState
import com.github.itsomkar30.liquidglass.core.rememberLiquidGlassState
import com.github.itsomkar30.liquidglass.core.liquidGlass
import com.github.itsomkar30.liquidglass.core.liquidGlassSource
import com.github.itsomkar30.liquidglass.core.GlassTouchState
import com.github.itsomkar30.liquidglass.core.rememberGlassTouchState
```

**Theme** — colors, typography, shapes:
```kotlin
import com.github.itsomkar30.liquidglass.theme.GlassTheme
import com.github.itsomkar30.liquidglass.theme.GlassColorScheme
import com.github.itsomkar30.liquidglass.theme.GlassTypography
import com.github.itsomkar30.liquidglass.theme.GlassShapes
```

**Components** — all 35+ UI components:
```kotlin
// Layout & navigation
import com.github.itsomkar30.liquidglass.components.GlassScaffold
import com.github.itsomkar30.liquidglass.components.GlassTopBar
import com.github.itsomkar30.liquidglass.components.GlassCollapsibleTopBar
import com.github.itsomkar30.liquidglass.components.GlassBottomAppBar
import com.github.itsomkar30.liquidglass.components.GlassNavigationDrawer
import com.github.itsomkar30.liquidglass.components.GlassNavigationRail
import com.github.itsomkar30.liquidglass.components.GlassTabRow
import com.github.itsomkar30.liquidglass.components.GlassAdaptiveNavigation

// Surfaces
import com.github.itsomkar30.liquidglass.components.GlassSurface
import com.github.itsomkar30.liquidglass.components.GlassCard
import com.github.itsomkar30.liquidglass.components.GlassCarousel
import com.github.itsomkar30.liquidglass.components.GlassAvatar

// Buttons
import com.github.itsomkar30.liquidglass.components.GlassButton
import com.github.itsomkar30.liquidglass.components.GlassIconButton
import com.github.itsomkar30.liquidglass.components.GlassIconToggleButton
import com.github.itsomkar30.liquidglass.components.GlassFloatingActionButton
import com.github.itsomkar30.liquidglass.components.GlassSmallFloatingActionButton
import com.github.itsomkar30.liquidglass.components.GlassLargeFloatingActionButton
import com.github.itsomkar30.liquidglass.components.GlassExtendedFloatingActionButton

// Input
import com.github.itsomkar30.liquidglass.components.GlassTextField
import com.github.itsomkar30.liquidglass.components.GlassSearchBar
import com.github.itsomkar30.liquidglass.components.GlassSlider
import com.github.itsomkar30.liquidglass.components.GlassRangeSlider
import com.github.itsomkar30.liquidglass.components.GlassSwitch
import com.github.itsomkar30.liquidglass.components.GlassCheckbox
import com.github.itsomkar30.liquidglass.components.GlassRadioButton

// Selection
import com.github.itsomkar30.liquidglass.components.GlassChip
import com.github.itsomkar30.liquidglass.components.GlassFilterChip
import com.github.itsomkar30.liquidglass.components.GlassInputChip
import com.github.itsomkar30.liquidglass.components.GlassSegmentedButton

// Overlays & feedback
import com.github.itsomkar30.liquidglass.components.GlassDialog
import com.github.itsomkar30.liquidglass.components.GlassAlertDialog
import com.github.itsomkar30.liquidglass.components.GlassBottomSheet
import com.github.itsomkar30.liquidglass.components.GlassDropdownMenu
import com.github.itsomkar30.liquidglass.components.GlassSnackbar
import com.github.itsomkar30.liquidglass.components.GlassTooltip
import com.github.itsomkar30.liquidglass.components.GlassLinearProgressIndicator
import com.github.itsomkar30.liquidglass.components.GlassCircularProgressIndicator
import com.github.itsomkar30.liquidglass.components.GlassBadge

// Utility
import com.github.itsomkar30.liquidglass.components.GlassDivider
import com.github.itsomkar30.liquidglass.components.GlassVerticalDivider
import com.github.itsomkar30.liquidglass.components.GlassListItem
```

**Navbar** — shader-rendered navigation bar:
```kotlin
import com.github.itsomkar30.liquidglass.navbar.LiquidGlassNavBarHost
```

---

## Quick Start

Wrap your screen in `LiquidGlassHost`. It records the background so glass components can refract it in real time.

```kotlin
import com.github.itsomkar30.liquidglass.core.LiquidGlassHost
import com.github.itsomkar30.liquidglass.components.GlassTopBar
import com.github.itsomkar30.liquidglass.components.GlassButton

LiquidGlassHost(
    background = {
        Image(
            painter = painterResource(R.drawable.background),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
) {
    GlassTopBar(
        title = "Home",
        modifier = Modifier.align(Alignment.TopCenter)
    )

    GlassButton(
        text = "Get Started",
        onClick = { },
        modifier = Modifier.align(Alignment.Center)
    )
}
```

---

## Theming

`GlassTheme` works like `MaterialTheme` — wrap your app once and all components inherit colors, typography, and shapes.

```kotlin
import com.github.itsomkar30.liquidglass.theme.GlassTheme
import com.github.itsomkar30.liquidglass.theme.GlassColorScheme

GlassTheme(darkTheme = true) { // or false for light
    LiquidGlassHost(background = { ... }) {
        // All glass components read from GlassTheme
    }
}
```

---

## Glass Style

Control the look of every surface with `LiquidGlassStyle`. Set it on `LiquidGlassHost` for a global default, or override per component.

```kotlin
import com.github.itsomkar30.liquidglass.core.LiquidGlassStyle
import com.github.itsomkar30.liquidglass.core.LiquidGlassType

LiquidGlassStyle(type = LiquidGlassType.Liquid)   // Refraction + rim light — API 33+ (default)
LiquidGlassStyle(type = LiquidGlassType.Frosted)  // Wide blur + milky tint — API 31+
LiquidGlassStyle(type = LiquidGlassType.Clear)    // Vibrant, minimal blur — API 33+

// Fine-tune any parameter
LiquidGlassStyle(
    type = LiquidGlassType.Frosted,
    blur = 14.dp,
    tint = Color.White.copy(alpha = 0.12f),
    refraction = 0.6f,
)
```

---

## Full Screen Example

```kotlin
import com.github.itsomkar30.liquidglass.core.LiquidGlassHost
import com.github.itsomkar30.liquidglass.core.LiquidGlassStyle
import com.github.itsomkar30.liquidglass.core.LiquidGlassType
import com.github.itsomkar30.liquidglass.theme.GlassTheme
import com.github.itsomkar30.liquidglass.components.GlassScaffold
import com.github.itsomkar30.liquidglass.components.GlassTopBar
import com.github.itsomkar30.liquidglass.components.GlassBottomAppBar
import com.github.itsomkar30.liquidglass.components.GlassIconButton
import com.github.itsomkar30.liquidglass.components.GlassFloatingActionButton
import com.github.itsomkar30.liquidglass.components.GlassSearchBar
import com.github.itsomkar30.liquidglass.components.GlassCard
import com.github.itsomkar30.liquidglass.components.GlassChip
import com.github.itsomkar30.liquidglass.components.GlassFilterChip

@Composable
fun HomeScreen() {
    var searchQuery by remember { mutableStateOf("") }

    GlassTheme(darkTheme = true) {
        LiquidGlassHost(
            background = {
                Image(
                    painter = painterResource(R.drawable.background),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            },
            style = LiquidGlassStyle(type = LiquidGlassType.Liquid)
        ) {
            GlassScaffold(
                topBar = { GlassTopBar(title = "Discover") },
                bottomBar = {
                    GlassBottomAppBar {
                        GlassIconButton(onClick = { }) { /* Home icon */ }
                        GlassIconButton(onClick = { }) { /* Search icon */ }
                        GlassIconButton(onClick = { }) { /* Profile icon */ }
                    }
                },
                floatingActionButton = {
                    GlassFloatingActionButton(onClick = { }) { /* Add icon */ }
                }
            ) { padding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    GlassSearchBar(
                        query = searchQuery,
                        onQueryChange = { searchQuery = it },
                        placeholder = "Search..."
                    )

                    GlassCard {
                        BasicText("Featured content")
                    }

                    GlassCard(onClick = { }) {
                        BasicText("Tap me")
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GlassChip(label = { BasicText("Design") }, onClick = { })
                        GlassFilterChip(selected = true, label = { BasicText("Code") }, onClick = { })
                    }
                }
            }
        }
    }
}
```

---

## Custom Glass Surface

Apply glass to any composable using the `liquidGlass` modifier directly.

```kotlin
import com.github.itsomkar30.liquidglass.core.liquidGlass
import com.github.itsomkar30.liquidglass.core.rememberLiquidGlassState
import com.github.itsomkar30.liquidglass.core.LiquidGlassStyle
import com.github.itsomkar30.liquidglass.core.LiquidGlassType

Box(
    modifier = Modifier
        .size(160.dp)
        .liquidGlass(
            state = rememberLiquidGlassState(),
            cornerRadius = 24.dp,
            style = LiquidGlassStyle(type = LiquidGlassType.Frosted)
        )
) {
    BasicText("Custom surface", modifier = Modifier.align(Alignment.Center))
}
```

---

## Fallback Behavior

| API | What you see |
|---|---|
| 33+ | Full AGSL shader — refraction, dispersion, rim light |
| 31–32 | Real GPU blur via `RenderEffect`, no refraction |
| 24–30 | Translucent tinted surface, same shape and layout |

Force fallback for testing on any device:

```kotlin
LiquidGlassStyle(enableShader = false)
```

---

## Requirements

- **Full glass effect:** API 33+
- **GPU blur only:** API 31–32
- **Installs and runs:** API 24+
- **Kotlin:** 2.2.10+
- **Compose BOM:** 2026.02.01+
- **Dependencies:** `compose.ui` + `compose.foundation` only

---

## License

```
Copyright 2026 Omkar P

Licensed under the Apache License, Version 2.0 (the "License");
you may not use this file except in compliance with the License.
You may obtain a copy of the License at

    http://www.apache.org/licenses/LICENSE-2.0

Unless required by applicable law or agreed to in writing, software
distributed under the License is distributed on an "AS IS" BASIS,
WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
See the License for the specific language governing permissions and
limitations under the License.
```
