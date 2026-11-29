package vn.id.tozydev.tusu.ui.feature.viewer

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.zacsweers.metrox.viewmodel.metroViewModel
import kotlin.uuid.Uuid
import vn.id.tozydev.tusu.ui.feature.viewer.component.LibraryCaption

/**
 * Full-screen photos of the whole library, opened at [mediaId]; the caption shows the entry of the
 * photo on screen and [onOpenEntry] opens it.
 */
@Composable
fun LibraryViewerRoute(
    mediaId: Uuid,
    onClose: () -> Unit,
    onOpenEntry: (Uuid) -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel = metroViewModel<LibraryViewerViewModel>()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val entry by viewModel.currentEntry.collectAsStateWithLifecycle()
    // The pager reads the start page once, when the first photos arrive.
    val startIndex =
        remember(state.isLoading) {
            state.photos.indexOfFirst { it.id == mediaId }.coerceAtLeast(0)
        }
    val title = viewerTitleOf(entry)
    ViewerScreen(
        state = state,
        startIndex = startIndex,
        onClose = onClose,
        onPageChange = viewModel::onPageChange,
        title = title.day,
        time = title.time,
        caption = { captionModifier ->
            entry?.let { current ->
                LibraryCaption(
                    emoji = current.emoji,
                    text = current.textPlain,
                    onOpenEntry = { onOpenEntry(current.id) },
                    modifier = captionModifier,
                )
            }
        },
        modifier = modifier,
    )
}
