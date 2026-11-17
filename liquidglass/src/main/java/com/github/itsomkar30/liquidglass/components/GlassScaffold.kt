package com.github.itsomkar30.liquidglass.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Position of the floating action button within a [GlassScaffold].
 */
public enum class GlassFabPosition {
    /** Align the FAB to the bottom-start of the scaffold. */
    Start,

    /** Align the FAB to the bottom-center of the scaffold. */
    Center,

    /** Align the FAB to the bottom-end of the scaffold. */
    End,
}

/**
 * Default values for [GlassScaffold].
 */
@Immutable
public object GlassScaffoldDefaults {

    /** Padding around the floating action button. */
    public val FabPadding: Dp = 16.dp

    /** Padding between the snackbar and the bottom bar or screen edge. */
    public val SnackbarPadding: Dp = 16.dp
}

/**
 * A layout scaffold that arranges glass components in standard slots.
 *
 * [GlassScaffold] is a **pure layout component** — it does not draw a glass
 * surface itself. Use it to coordinate a [topBar], [bottomBar],
 * [floatingActionButton], and [snackbarHost] around your main [content].
 *
 * The [content] lambda receives [PaddingValues] that account for the measured
 * heights of the top and bottom bars, so you can inset your content to avoid
 * overlap.
 *
 * ```
 * GlassScaffold(
 *     topBar = { GlassTopBar(title = "Home") },
 *     bottomBar = { GlassNavigationBar { /* items */ } },
 *     floatingActionButton = {
 *         GlassFloatingActionButton(onClick = {}) { Icon(...) }
 *     },
 * ) { padding ->
 *     LazyColumn(contentPadding = padding) {
 *         // list items
 *     }
 * }
 * ```
 *
 * @param modifier Modifier applied to the root container.
 * @param topBar Composable shown at the top of the screen.
 * @param bottomBar Composable shown at the bottom of the screen.
 * @param floatingActionButton FAB composable, positioned according to
 *   [floatingActionButtonPosition].
 * @param floatingActionButtonPosition Where the FAB sits; defaults to
 *   [GlassFabPosition.End].
 * @param snackbarHost Composable for displaying snackbars, placed above the
 *   bottom bar.
 * @param content Main content that fills the scaffold area. Use the provided
 *   [PaddingValues] to avoid overlapping the top and bottom bars.
 */
@Composable
public fun GlassScaffold(
    modifier: Modifier = Modifier,
    topBar: @Composable () -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    floatingActionButton: @Composable () -> Unit = {},
    floatingActionButtonPosition: GlassFabPosition = GlassFabPosition.End,
    snackbarHost: @Composable () -> Unit = {},
    content: @Composable (PaddingValues) -> Unit,
) {
    val density = LocalDensity.current

    var topBarHeightPx by remember { mutableIntStateOf(0) }
    var bottomBarHeightPx by remember { mutableIntStateOf(0) }

    val topBarHeightDp = with(density) { topBarHeightPx.toDp() }
    val bottomBarHeightDp = with(density) { bottomBarHeightPx.toDp() }

    val contentPadding = PaddingValues(
        top = topBarHeightDp,
        bottom = bottomBarHeightDp,
    )

    val fabAlignment = when (floatingActionButtonPosition) {
        GlassFabPosition.Start -> Alignment.BottomStart
        GlassFabPosition.Center -> Alignment.BottomCenter
        GlassFabPosition.End -> Alignment.BottomEnd
    }

    Box(modifier = modifier.fillMaxSize()) {
        // Main content fills everything; uses contentPadding to avoid bars.
        content(contentPadding)

        // Top bar
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .onSizeChanged { topBarHeightPx = it.height },
        ) {
            topBar()
        }

        // Bottom bar
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .onSizeChanged { bottomBarHeightPx = it.height },
        ) {
            bottomBar()
        }

        // Floating action button
        Box(
            modifier = Modifier
                .align(fabAlignment)
                .padding(GlassScaffoldDefaults.FabPadding)
                .padding(bottom = bottomBarHeightDp),
        ) {
            floatingActionButton()
        }

        // Snackbar host, above the bottom bar
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(
                    bottom = bottomBarHeightDp + GlassScaffoldDefaults.SnackbarPadding,
                    start = GlassScaffoldDefaults.SnackbarPadding,
                    end = GlassScaffoldDefaults.SnackbarPadding,
                ),
        ) {
            snackbarHost()
        }
    }
}
