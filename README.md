# Liquid Glass SDK

A pure Compose UI component library that brings Apple-style liquid glass effects to Android. Every component is powered by a real-time AGSL shader engine with refraction, dispersion, blur, and rim lighting — no images, no fakes.

**35+ components** | **Full theme engine** | **API 24+ with shader on API 33+** | **Zero Material dependency**

## Setup

Add the dependency from Maven Central:

```kotlin
// build.gradle.kts
dependencies {
    implementation("io.github.itsomkar30:liquidglass:1.0.0")
}
```

## Quick Start

Wrap your screen in `LiquidGlassHost` — it records the background so glass widgets can refract it:

```kotlin
LiquidGlassHost(
    background = { MyScreenContent() }
) {
    GlassTopBar(
        title = "Home",
        modifier = Modifier.align(Alignment.TopCenter)
    )

    GlassButton(text = "Get Started", onClick = { })
}
```

## Theming

`GlassTheme` provides colors, typography, and shapes to all glass widgets — just like `MaterialTheme`:

```kotlin
GlassTheme(
    colorScheme = GlassColorScheme.dark(),  // or .light()
    typography = GlassTypography(),
    shapes = GlassShapes(),
) {
    LiquidGlassHost(background = { ... }) {
        // All glass widgets read from the theme
    }
}
```

## Glass Types

```kotlin
// Clear glass: refraction, dispersion, rim light
LiquidGlassStyle(type = LiquidGlassType.Liquid)

// Frosted glass: wide blur, milky tint
LiquidGlassStyle(type = LiquidGlassType.Frosted)
```

Pass a style to `LiquidGlassHost` to set the default, or override per-widget.

## Components

### Layout & Navigation
| Component | Description |
|-----------|-------------|
| `GlassScaffold` | Top bar + bottom bar + FAB + snackbar layout |
| `GlassTopBar` | Floating glass title bar |
| `GlassCollapsibleTopBar` | Large-to-small title on scroll |
| `GlassBottomAppBar` | Bottom bar with actions + FAB slot |
| `GlassNavigationDrawer` | Sliding side drawer with scrim |
| `GlassNavigationRail` | Vertical 80dp nav strip |
| `GlassTabRow` | Horizontal tabs with animated indicator |
| `GlassAdaptiveNavigation` | Auto-switches bar/rail/drawer by screen width |
| `LiquidGlassNavBarHost` | Full nav bar with shader-rendered droplet |

### Surfaces & Cards
| Component | Description |
|-----------|-------------|
| `GlassSurface` | Base glass container — every widget is built on this |
| `GlassCard` | Content card (non-clickable + clickable variants) |
| `GlassCarousel` | Horizontal scrolling cards with parallax scale |
| `GlassAvatar` | Circular glass ring frame (small / standard / large) |

### Buttons
| Component | Description |
|-----------|-------------|
| `GlassButton` | Text button with spring press |
| `GlassIconButton` | Round icon button |
| `GlassIconToggleButton` | Toggleable icon with scale pulse |
| `GlassFloatingActionButton` | Standard 56dp FAB |
| `GlassSmallFloatingActionButton` | Small 40dp FAB |
| `GlassLargeFloatingActionButton` | Large 96dp FAB |
| `GlassExtendedFloatingActionButton` | Pill FAB with icon + text label |

### Input
| Component | Description |
|-----------|-------------|
| `GlassTextField` | Pill text field with placeholder + icons |
| `GlassSearchBar` | Search bar with keyboard action |
| `GlassSlider` | Continuous or stepped slider |
| `GlassRangeSlider` | Dual-thumb range selection |
| `GlassSwitch` | Toggle with glass track + thumb |
| `GlassCheckbox` | Glass square with animated checkmark |
| `GlassRadioButton` | Glass circle with animated dot |

### Selection
| Component | Description |
|-----------|-------------|
| `GlassChip` | Basic pill chip |
| `GlassFilterChip` | Chip with animated checkmark |
| `GlassInputChip` | Chip with dismiss action |
| `GlassSegmentedButton` | iOS-style toggle group |

### Feedback & Overlays
| Component | Description |
|-----------|-------------|
| `GlassDialog` / `GlassAlertDialog` | In-composition modal with scale animation |
| `GlassBottomSheet` | Slide-up sheet with drag dismiss |
| `GlassDropdownMenu` | Expanding inline menu |
| `GlassSnackbar` | Pill notification with action |
| `GlassTooltip` | Long-press info popup |
| `GlassLinearProgressIndicator` | Determinate + indeterminate bar |
| `GlassCircularProgressIndicator` | Spinner with tail-chasing animation |
| `GlassBadge` | Dot or count badge |

### Utility
| Component | Description |
|-----------|-------------|
| `GlassDivider` / `GlassVerticalDivider` | Theme-aware separators |
| `GlassListItem` | 5-slot list item layout |

## Customization

Every component is fully customizable, just like Material:

```kotlin
// Per-widget style override
GlassCard(
    cornerRadius = 32.dp,
    shadow = false,
    style = LiquidGlassStyle(
        type = LiquidGlassType.Frosted,
        blur = 10.dp,
        tint = Color.Cyan,
    ),
) {
    BasicText("Custom card")
}

// Use the low-level modifier for custom shapes
Box(
    Modifier
        .size(200.dp)
        .liquidGlass(
            state = rememberLiquidGlassState(),
            cornerRadius = 16.dp,
            style = LiquidGlassStyle(refraction = 1.5f),
        )
)
```

## Fallback

On devices below API 33 (no AGSL), every component automatically falls back to a translucent tinted surface with the same shape, shadow, and layout. No code changes needed — same API, same behavior, graceful degradation.

Force fallback for testing:
```kotlin
LiquidGlassStyle(enableShader = false)
```

## Architecture

```
liquidglass/
├── core/           Engine: state, modifiers, host, style
├── theme/          GlassTheme, ColorScheme, Typography, Shapes
├── components/     All 35+ UI components
├── navbar/         Shader-rendered navigation bar
└── internal/       AGSL shaders, geometry, fallback renderers
```

The engine records your background into a `GraphicsLayer`, then each glass surface replays it through an AGSL shader that applies bevel refraction, Gaussian blur, chromatic dispersion, vibrancy, and rim lighting — all in a single render pass.

## Requirements

- **Min SDK**: 24 (glass shader requires 33, fallback on older)
- **Compose BOM**: 2026.02.01+
- **Kotlin**: 2.2.10+
- **Dependencies**: `compose.ui` + `compose.foundation` only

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
