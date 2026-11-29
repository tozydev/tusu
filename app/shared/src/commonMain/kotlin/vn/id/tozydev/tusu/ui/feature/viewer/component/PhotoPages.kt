package vn.id.tozydev.tusu.ui.feature.viewer.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import vn.id.tozydev.tusu.ui.component.media.MediaUi

/**
 * Swipeable photos. Swiping is off while the current photo is zoomed, so a pan never turns into a
 * page change. The caller owns [pagerState], so other controls can turn pages too.
 */
@Composable
fun PhotoPages(
    photos: List<MediaUi>,
    pagerState: PagerState,
    onDismiss: () -> Unit,
    onDismissProgress: (Float) -> Unit,
    modifier: Modifier = Modifier,
    onPageChange: (Int) -> Unit = {},
) {
    val currentOnPageChange by rememberUpdatedState(onPageChange)
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.currentPage }.collect { currentOnPageChange(it) }
    }
    var zoomed by remember { mutableStateOf(false) }
    Box(modifier = modifier.fillMaxSize()) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize(),
            userScrollEnabled = !zoomed,
            beyondViewportPageCount = 1,
            key = { photos[it].id.toString() },
        ) { page ->
            ZoomablePhoto(
                path = photos[page].path,
                onZoomChange = { zoomed = it },
                onDismissProgress = onDismissProgress,
                onDismiss = onDismiss,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}
