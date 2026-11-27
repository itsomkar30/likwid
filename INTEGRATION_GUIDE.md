# LiquidGlass SDK — Integration Guide

## Requirements

| | Minimum |
|---|---|
| Android | API 24+ |
| Kotlin | 2.2.10+ |
| Compose BOM | 2026.02.01+ |
| Shader (full effect) | API 33+ |

Below API 33 every component automatically falls back to a translucent tinted surface — no code changes required.

---

## 1. Add the Dependency

In your app's `build.gradle.kts`:

```kotlin
dependencies {
    implementation("io.github.itsomkar30:liquidglass:1.0.0")
}
```

Make sure `mavenCentral()` is in your repository list (it is by default in new Android projects).

---

## 2. Wrap Your Screen in `LiquidGlassHost`

`LiquidGlassHost` is the entry point for every screen that uses glass components. It records your background content into a `GraphicsLayer` so glass surfaces can refract and blur it in real time.

```kotlin
LiquidGlassHost(
    background = {
        // Your screen background — image, gradient, or any composable
        Image(
            painter = painterResource(R.drawable.bg),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
) {
    // All glass components go here
}
```

> Every glass component must live inside a `LiquidGlassHost`. Placing one outside will throw a clear runtime error.

---

## 3. Apply a Theme

`GlassTheme` provides colors, typography, and shapes to all components inside it — the same pattern as `MaterialTheme`.

```kotlin
GlassTheme(darkTheme = true) {              // or darkTheme = false
    LiquidGlassHost(background = { ... }) {
        // All widgets automatically read GlassTheme
    }
}
```

---

## 4. Set the Glass Style

`LiquidGlassStyle` controls how every surface looks. Pass it to `LiquidGlassHost` to set the app-wide default, or override per-component.

```kotlin
// Three built-in materials
LiquidGlassStyle(type = LiquidGlassType.Liquid)   // Clear: refraction + rim light
LiquidGlassStyle(type = LiquidGlassType.Frosted)  // Wide blur + milky tint
LiquidGlassStyle(type = LiquidGlassType.Clear)    // Vibrant, minimal blur

// Custom overrides
LiquidGlassStyle(
    type = LiquidGlassType.Frosted,
    blur = 12.dp,
    tint = Color.White.copy(alpha = 0.15f),
    refraction = 0.8f,
)
```

---

## 5. Full Screen Example

```kotlin
@Composable
fun HomeScreen() {
    var query by remember { mutableStateOf("") }

    GlassTheme(darkTheme = true) {
        LiquidGlassHost(
            background = {
                Image(
                    painter = painterResource(R.drawable.bg),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            },
            style = LiquidGlassStyle(type = LiquidGlassType.Liquid)
        ) {
            GlassScaffold(
                topBar = {
                    GlassTopBar(title = "Home")
                },
                bottomBar = {
                    GlassBottomAppBar {
                        GlassIconButton(onClick = { }) { /* Home icon */ }
                        GlassIconButton(onClick = { }) { /* Search icon */ }
                    }
                },
                floatingActionButton = {
                    GlassFloatingActionButton(onClick = { }) { /* + icon */ }
                }
            ) { padding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    GlassTextField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = "Search...",
                    )

                    GlassCard {
                        BasicText("Card content goes here")
                    }

                    GlassButton(
                        text = "Get Started",
                        onClick = { }
                    )
                }
            }
        }
    }
}
```

---

## 6. Low-Level: Custom Glass Shape

Use the `liquidGlass` modifier directly when you need glass on a custom composable.

```kotlin
val state = rememberLiquidGlassState()

Box(
    modifier = Modifier
        .size(200.dp)
        .liquidGlassSource(state)       // marks the background
) {
    MyBackground()
}

Box(
    modifier = Modifier
        .size(120.dp)
        .liquidGlass(
            state = state,
            cornerRadius = 24.dp,
            style = LiquidGlassStyle(type = LiquidGlassType.Frosted),
        )
) {
    BasicText("Glass box")
}
```

---

## 7. Force Fallback (Testing)

To preview the pre-API 33 fallback look on any device:

```kotlin
LiquidGlassStyle(enableShader = false)
```

---

## Component Reference

| Category | Components |
|---|---|
| Layout | `GlassScaffold`, `GlassTopBar`, `GlassCollapsibleTopBar`, `GlassBottomAppBar` |
| Navigation | `GlassNavigationDrawer`, `GlassNavigationRail`, `GlassTabRow`, `GlassAdaptiveNavigation` |
| Surfaces | `GlassSurface`, `GlassCard`, `GlassCarousel`, `GlassAvatar` |
| Buttons | `GlassButton`, `GlassIconButton`, `GlassIconToggleButton`, `GlassFloatingActionButton`, `GlassSmallFloatingActionButton`, `GlassLargeFloatingActionButton`, `GlassExtendedFloatingActionButton` |
| Input | `GlassTextField`, `GlassSearchBar`, `GlassSlider`, `GlassRangeSlider`, `GlassSwitch`, `GlassCheckbox`, `GlassRadioButton` |
| Selection | `GlassChip`, `GlassFilterChip`, `GlassInputChip`, `GlassSegmentedButton` |
| Overlays | `GlassDialog`, `GlassAlertDialog`, `GlassBottomSheet`, `GlassDropdownMenu`, `GlassSnackbar`, `GlassTooltip` |
| Feedback | `GlassLinearProgressIndicator`, `GlassCircularProgressIndicator`, `GlassBadge` |
| Utility | `GlassDivider`, `GlassVerticalDivider`, `GlassListItem` |
