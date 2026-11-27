# LiquidGlass

[![Maven Central](https://img.shields.io/maven-central/v/io.github.itsomkar30/liquidglass)](https://central.sonatype.com/artifact/io.github.itsomkar30/liquidglass)
[![API](https://img.shields.io/badge/API-24%2B-brightgreen)](https://android-arsenal.com/api?level=24)
[![License](https://img.shields.io/badge/License-Apache%202.0-blue)](LICENSE)

A Jetpack Compose library that brings iOS-style liquid glass effects to Android. Powered by real-time AGSL shaders — refraction, blur, dispersion, and rim lighting with zero image assets.

**35+ components** · **API 24+** · **Zero Material dependency**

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

## Quick Start

Wrap your screen in `LiquidGlassHost`. It records the background so glass components can refract it in real time.

```kotlin
LiquidGlassHost(
    background = {
        // Any composable — image, gradient, your screen content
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
GlassTheme(darkTheme = true) { // or false for light
    LiquidGlassHost(background = { ... }) {
        // All glass components read from GlassTheme
    }
}
```

Custom colors:

```kotlin
GlassTheme(
    colorScheme = GlassColorScheme.dark().copy(
        primary = Color(0xFF6EC6FF)
    )
) { ... }
```

---

## Glass Style

Control the look of every surface with `LiquidGlassStyle`. Set it on `LiquidGlassHost` for a global default, or override per component.

```kotlin
// Three built-in materials
LiquidGlassStyle(type = LiquidGlassType.Liquid)   // Refraction + rim light (default)
LiquidGlassStyle(type = LiquidGlassType.Frosted)  // Wide blur + milky tint
LiquidGlassStyle(type = LiquidGlassType.Clear)    // Vibrant, minimal blur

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
                topBar = {
                    GlassTopBar(title = "Discover")
                },
                bottomBar = {
                    GlassBottomAppBar {
                        GlassIconButton(onClick = { }) { /* Home */ }
                        GlassIconButton(onClick = { }) { /* Search */ }
                        GlassIconButton(onClick = { }) { /* Profile */ }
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

## Components

| Category | Components |
|---|---|
| Layout | `GlassScaffold` `GlassTopBar` `GlassCollapsibleTopBar` `GlassBottomAppBar` |
| Navigation | `GlassNavigationDrawer` `GlassNavigationRail` `GlassTabRow` `GlassAdaptiveNavigation` `LiquidGlassNavBarHost` |
| Surfaces | `GlassSurface` `GlassCard` `GlassCarousel` `GlassAvatar` |
| Buttons | `GlassButton` `GlassIconButton` `GlassIconToggleButton` `GlassFloatingActionButton` `GlassSmallFloatingActionButton` `GlassLargeFloatingActionButton` `GlassExtendedFloatingActionButton` |
| Input | `GlassTextField` `GlassSearchBar` `GlassSlider` `GlassRangeSlider` `GlassSwitch` `GlassCheckbox` `GlassRadioButton` |
| Selection | `GlassChip` `GlassFilterChip` `GlassInputChip` `GlassSegmentedButton` |
| Overlays | `GlassDialog` `GlassAlertDialog` `GlassBottomSheet` `GlassDropdownMenu` `GlassSnackbar` `GlassTooltip` |
| Feedback | `GlassLinearProgressIndicator` `GlassCircularProgressIndicator` `GlassBadge` |
| Utility | `GlassDivider` `GlassVerticalDivider` `GlassListItem` |

---

## Fallback Behavior

On devices below API 33 (no AGSL), every component automatically uses a translucent tinted surface with the same shape, shadow, and layout. No code changes needed.

Force fallback for testing on any device:

```kotlin
LiquidGlassStyle(enableShader = false)
```

---

## Requirements

- **Min SDK:** 24
- **Compile SDK:** 37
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
