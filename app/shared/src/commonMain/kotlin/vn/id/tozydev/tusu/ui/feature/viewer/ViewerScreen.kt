package vn.id.tozydev.tusu.ui.feature.viewer

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.pager.PagerState
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlin.uuid.Uuid
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import vn.id.tozydev.tusu.domain.model.MediaStatus
import vn.id.tozydev.tusu.domain.model.MediaType
import vn.id.tozydev.tusu.generated.resources.Res
import vn.id.tozydev.tusu.generated.resources.ic_chevron_left_24px
import vn.id.tozydev.tusu.generated.resources.ic_chevron_right_24px
import vn.id.tozydev.tusu.generated.resources.viewer_empty
import vn.id.tozydev.tusu.generated.resources.viewer_next
import vn.id.tozydev.tusu.generated.resources.viewer_page_indicator
import vn.id.tozydev.tusu.generated.resources.viewer_previous
import vn.id.tozydev.tusu.generated.resources.viewer_subtitle
import vn.id.tozydev.tusu.ui.component.EmptyState
import vn.id.tozydev.tusu.ui.component.media.MediaUi
import vn.id.tozydev.tusu.ui.feature.viewer.component.PhotoPages
import vn.id.tozydev.tusu.ui.feature.viewer.component.ViewerBackground
import vn.id.tozydev.tusu.ui.feature.viewer.component.ViewerFilmstrip
import vn.id.tozydev.tusu.ui.feature.viewer.component.ViewerRoundButton
import vn.id.tozydev.tusu.ui.feature.viewer.component.ViewerTopBar
import vn.id.tozydev.tusu.ui.platform.DarkSystemBars
import vn.id.tozydev.tusu.ui.theme.AppTheme

/** Chrome opacity at the end of a dismiss drag; it fades from 1 to this value. */
private const val MinChromeAlpha = 0.3f

/**
 * Full-screen photos on the dark viewer: the day and time on top with the page, previous and next
 * buttons over the photo, thumbnails and the optional [caption] below. The chrome fades while a
 * photo is dragged down to dismiss it; [onClose] runs for the close button and for a completed
 * dismiss drag. [title] and [time] describe the entry of the photo on screen.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ViewerScreen(
    state: ViewerUiState,
    startIndex: Int,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    onPageChange: (Int) -> Unit = {},
    title: String? = null,
    time: String? = null,
    caption: (@Composable (Modifier) -> Unit)? = null,
) {
    DarkSystemBars()
    var dismissProgress by remember { mutableFloatStateOf(0f) }
    val chromeAlpha = 1f - (1f - MinChromeAlpha) * dismissProgress
    val chrome = Modifier.graphicsLayer { alpha = chromeAlpha }
    val photoCount by rememberUpdatedState(state.photos.size)
    // Made again once the photos arrive, so it opens on the photo that was tapped.
    val pagerState =
        remember(state.isLoading) {
            PagerState(
                currentPage = startIndex.coerceIn(0, (state.photos.size - 1).coerceAtLeast(0)),
                pageCount = { photoCount },
            )
        }
    val counter =
        if (state.photos.size > 1) {
            stringResource(
                Res.string.viewer_page_indicator,
                pagerState.currentPage + 1,
                state.photos.size,
            )
        } else null
    val subtitle =
        when {
            time != null && counter != null ->
                stringResource(Res.string.viewer_subtitle, time, counter)
            else -> time ?: counter
        }
    Column(
        modifier =
            modifier
                .fillMaxSize()
                .background(ViewerBackground.copy(alpha = chromeAlpha))
                .safeDrawingPadding(),
    ) {
        ViewerTopBar(onClose = onClose, title = title, subtitle = subtitle, modifier = chrome)
        Box(Modifier.weight(1f).fillMaxWidth().padding(vertical = 8.dp)) {
            when {
                state.isLoading ->
                    LoadingIndicator(
                        modifier = Modifier.align(Alignment.Center),
                        color = Color.White,
                    )
                state.photos.isEmpty() -> ViewerEmpty(Modifier.align(Alignment.Center))
                else -> {
                    PhotoPages(
                        photos = state.photos,
                        pagerState = pagerState,
                        onDismiss = onClose,
                        onDismissProgress = { dismissProgress = it },
                        onPageChange = onPageChange,
                    )
                    PageButtons(pagerState, Modifier.matchParentSize().then(chrome))
                }
            }
        }
        if (state.photos.size > 1) {
            val scope = rememberCoroutineScope()
            ViewerFilmstrip(
                photos = state.photos,
                current = pagerState.currentPage,
                onSelect = { scope.launch { pagerState.animateScrollToPage(it) } },
                modifier = chrome.padding(bottom = 10.dp),
            )
        }
        if (caption != null && state.photos.isNotEmpty()) {
            caption(chrome.padding(start = 8.dp, end = 8.dp, bottom = 12.dp))
        }
    }
}

/** Previous and next buttons at the sides of the photo; each hides at its end of the album. */
@Composable
private fun PageButtons(pagerState: PagerState, modifier: Modifier = Modifier) {
    val scope = rememberCoroutineScope()
    val page = pagerState.currentPage
    Box(modifier.padding(horizontal = 16.dp)) {
        if (page > 0) {
            ViewerRoundButton(
                icon = painterResource(Res.drawable.ic_chevron_left_24px),
                contentDescription = stringResource(Res.string.viewer_previous),
                onClick = { scope.launch { pagerState.animateScrollToPage(page - 1) } },
                modifier = Modifier.align(Alignment.CenterStart),
            )
        }
        if (page < pagerState.pageCount - 1) {
            ViewerRoundButton(
                icon = painterResource(Res.drawable.ic_chevron_right_24px),
                contentDescription = stringResource(Res.string.viewer_next),
                onClick = { scope.launch { pagerState.animateScrollToPage(page + 1) } },
                modifier = Modifier.align(Alignment.CenterEnd),
            )
        }
    }
}

@Composable
private fun ViewerEmpty(modifier: Modifier = Modifier) {
    CompositionLocalProvider(LocalContentColor provides Color.White) {
        EmptyState(title = stringResource(Res.string.viewer_empty), modifier = modifier)
    }
}

@Preview
@Composable
private fun ViewerScreenLoadingPreview() {
    AppTheme { ViewerScreen(state = ViewerUiState(), startIndex = 0, onClose = {}) }
}

@Preview
@Composable
private fun ViewerScreenEmptyPreview() {
    AppTheme {
        ViewerScreen(state = ViewerUiState(isLoading = false), startIndex = 0, onClose = {})
    }
}

@Preview
@Composable
private fun ViewerScreenPhotosPreview() {
    AppTheme {
        ViewerScreen(
            state =
                ViewerUiState(
                    isLoading = false,
                    photos =
                        List(3) {
                            MediaUi(
                                Uuid.random(),
                                "",
                                MediaType.PHOTO,
                                MediaStatus.READY,
                                null,
                                null,
                            )
                        },
                ),
            startIndex = 1,
            onClose = {},
            title = "Thứ Năm, 12/11",
            time = "07:15",
        )
    }
}
