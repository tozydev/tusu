package vn.id.tozydev.tusu.ui.timeline

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.LoadStates
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import kotlin.uuid.Uuid
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.datetime.LocalDateTime
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import vn.id.tozydev.tusu.core.designsystem.theme.AppTheme
import vn.id.tozydev.tusu.generated.resources.Res
import vn.id.tozydev.tusu.generated.resources.app_name
import vn.id.tozydev.tusu.generated.resources.ic_add_24px
import vn.id.tozydev.tusu.generated.resources.nav_new_entry
import vn.id.tozydev.tusu.ui.timeline.component.TimelineAppendError
import vn.id.tozydev.tusu.ui.timeline.component.TimelineEmpty
import vn.id.tozydev.tusu.ui.timeline.component.TimelineLoadError
import vn.id.tozydev.tusu.ui.timeline.component.TimelineRow

/** The main screen: a plain list of pages until the full timeline lands. */
@Composable
fun TimelineScreen(
    entries: LazyPagingItems<TimelineItem>,
    onNewEntry: () -> Unit,
    onOpenEntry: (Uuid) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = { TopAppBar(title = { Text(stringResource(Res.string.app_name)) }) },
        floatingActionButton = {
            FloatingActionButton(onClick = onNewEntry) {
                Icon(
                    painterResource(Res.drawable.ic_add_24px),
                    contentDescription = stringResource(Res.string.nav_new_entry),
                )
            }
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            val refresh = entries.loadState.refresh
            when {
                entries.itemCount > 0 -> EntryList(entries, onOpenEntry)
                refresh is LoadState.Error -> TimelineLoadError(onRetry = entries::retry)
                refresh is LoadState.NotLoading -> TimelineEmpty(onNewEntry = onNewEntry)
                else -> LoadingIndicator(Modifier.align(Alignment.Center))
            }
        }
    }
}

@Composable
private fun EntryList(entries: LazyPagingItems<TimelineItem>, onOpenEntry: (Uuid) -> Unit) {
    // The bottom space keeps the last page clear of the create button.
    LazyColumn(contentPadding = PaddingValues(bottom = 88.dp)) {
        items(count = entries.itemCount, key = entries.itemKey { it.id.toString() }) { index ->
            entries[index]?.let { item ->
                TimelineRow(item = item, onClick = { onOpenEntry(item.id) })
            }
        }
        if (entries.loadState.append is LoadState.Error) {
            item { TimelineAppendError(onRetry = entries::retry) }
        }
    }
}

@Composable
private fun PreviewTimeline(items: List<TimelineItem>) {
    val done = LoadState.NotLoading(endOfPaginationReached = true)
    val entries = remember {
        MutableStateFlow(PagingData.from(items, LoadStates(done, done, done)))
    }
        .collectAsLazyPagingItems()
    AppTheme {
        TimelineScreen(
            entries = entries,
            onNewEntry = {},
            onOpenEntry = {},
        )
    }
}

@Preview
@Composable
private fun TimelineScreenEmptyPreview() {
    PreviewTimeline(emptyList())
}

@Preview
@Composable
private fun TimelineScreenPreview() {
    PreviewTimeline(
        listOf(
            TimelineItem(
                id = Uuid.fromLongs(0, 1),
                firstLine = "Hôm nay trời Đà Lạt se lạnh.",
                writtenAt = LocalDateTime(2027, 1, 1, 8, 30),
            ),
        ),
    )
}
