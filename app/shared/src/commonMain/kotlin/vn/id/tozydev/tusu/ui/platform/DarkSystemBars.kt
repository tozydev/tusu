package vn.id.tozydev.tusu.ui.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf

/** Screens that are dark whatever the theme, such as the photo viewer, ask for light bar icons. */
@Stable
class SystemBarsOverride {
    private var requests by mutableIntStateOf(0)

    /** True while at least one screen on show wants light icons on a dark background. */
    val forceDark: Boolean
        get() = requests > 0

    internal fun request() {
        requests++
    }

    internal fun release() {
        requests--
    }
}

val LocalSystemBarsOverride = staticCompositionLocalOf { SystemBarsOverride() }

/** Light status and navigation bar icons while this is composed; the theme's come back after. */
@Composable
fun DarkSystemBars() {
    val override = LocalSystemBarsOverride.current
    DisposableEffect(override) {
        override.request()
        onDispose { override.release() }
    }
}
