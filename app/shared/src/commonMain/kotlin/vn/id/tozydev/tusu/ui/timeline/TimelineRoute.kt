package vn.id.tozydev.tusu.ui.timeline

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.paging.compose.collectAsLazyPagingItems
import dev.zacsweers.metrox.viewmodel.metroViewModel
import kotlin.uuid.Uuid

@Composable
fun TimelineRoute(
    onNewEntry: (Uuid) -> Unit,
    onOpenEntry: (Uuid) -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel = metroViewModel<TimelineViewModel>()
    TimelineScreen(
        entries = viewModel.entries.collectAsLazyPagingItems(),
        onNewEntry = { onNewEntry(viewModel.newEntryId()) },
        onOpenEntry = onOpenEntry,
        modifier = modifier,
    )
}
