package vn.id.tozydev.tusu.ui.feature.media

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.compose.collectAsLazyPagingItems
import dev.zacsweers.metrox.viewmodel.metroViewModel
import kotlin.uuid.Uuid

/** [contentPadding] is the space the floating navigation bar covers; scroll content under it. */
@Composable
fun MediaRoute(
    contentPadding: PaddingValues,
    onPhotoClick: (mediaId: Uuid) -> Unit,
    onEntryClick: (entryId: Uuid) -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel = metroViewModel<MediaViewModel>()
    val filter by viewModel.filter.collectAsStateWithLifecycle()
    MediaScreen(
        filter = filter,
        items = viewModel.items.collectAsLazyPagingItems(),
        contentPadding = contentPadding,
        onFilterChange = viewModel::onFilterChange,
        onPhotoClick = onPhotoClick,
        onEntryClick = onEntryClick,
        modifier = modifier,
    )
}
