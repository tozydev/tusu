package vn.id.tozydev.tusu.ui.feature.timeline

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import kotlin.time.Clock
import kotlin.uuid.Uuid
import kotlinx.coroutines.flow.flowOf
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import org.jetbrains.compose.resources.stringResource
import vn.id.tozydev.tusu.domain.model.Entry
import vn.id.tozydev.tusu.domain.model.LabelGroup
import vn.id.tozydev.tusu.generated.resources.Res
import vn.id.tozydev.tusu.generated.resources.action_retry
import vn.id.tozydev.tusu.generated.resources.timeline_empty_action
import vn.id.tozydev.tusu.generated.resources.timeline_empty_description
import vn.id.tozydev.tusu.generated.resources.timeline_empty_title
import vn.id.tozydev.tusu.generated.resources.timeline_load_error_description
import vn.id.tozydev.tusu.generated.resources.timeline_load_error_title
import vn.id.tozydev.tusu.ui.component.EmojiBadge
import vn.id.tozydev.tusu.ui.component.EmojiPickerRoute
import vn.id.tozydev.tusu.ui.component.EmptyState
import vn.id.tozydev.tusu.ui.component.LocalMessageHostState
import vn.id.tozydev.tusu.ui.component.MessageHostState
import vn.id.tozydev.tusu.ui.component.UiMessage
import vn.id.tozydev.tusu.ui.feature.timeline.component.TimelineAppendFooter
import vn.id.tozydev.tusu.ui.feature.timeline.component.TimelineDayHeader
import vn.id.tozydev.tusu.ui.feature.timeline.component.TimelineEntryRow
import vn.id.tozydev.tusu.ui.feature.timeline.component.TimelineTopBar
import vn.id.tozydev.tusu.ui.feature.timeline.component.samplePhotos
import vn.id.tozydev.tusu.ui.feature.timeline.component.sampleTimelineEntries
import vn.id.tozydev.tusu.ui.format.LocalAppDateTimeFormatter
import vn.id.tozydev.tusu.ui.format.UiText
import vn.id.tozydev.tusu.ui.theme.AppTheme

@Composable
fun TimelineScreen(
    items: LazyPagingItems<TimelineItem>,
    dayEmojis: Map<LocalDate, List<String>>,
    labelGroups: List<LabelGroup>,
    contentPadding: PaddingValues,
    onNewEntryClick: () -> Unit,
    onEntryClick: (Uuid) -> Unit,
    onEmojiChange: (entryId: Uuid, emoji: String?) -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier,
    onSearchClick: (() -> Unit)? = null,
) {
    // The entry whose emoji is being changed from a long press, with its current emoji.
    var emojiTarget by remember { mutableStateOf<Entry?>(null) }
    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(Modifier.fillMaxSize().statusBarsPadding()) {
            TimelineTopBar(onSettingsClick = onSettingsClick, onSearchClick = onSearchClick)
            TimelineContent(
                items = items,
                dayEmojis = dayEmojis,
                labelGroups = labelGroups,
                contentPadding = contentPadding,
                onNewEntryClick = onNewEntryClick,
                onEntryClick = onEntryClick,
                onEntryLongClick = { emojiTarget = it },
                modifier = Modifier.weight(1f),
            )
        }
    }
    emojiTarget?.let { target ->
        EmojiPickerRoute(
            selected = target.emoji,
            onSelect = { emoji ->
                emojiTarget = null
                onEmojiChange(target.id, emoji)
            },
            onDismiss = { emojiTarget = null },
        )
    }
}

/** The feed, or its loading, empty or error state. */
@Composable
private fun TimelineContent(
    items: LazyPagingItems<TimelineItem>,
    dayEmojis: Map<LocalDate, List<String>>,
    labelGroups: List<LabelGroup>,
    contentPadding: PaddingValues,
    onNewEntryClick: () -> Unit,
    onEntryClick: (Uuid) -> Unit,
    onEntryLongClick: (Entry) -> Unit,
    modifier: Modifier = Modifier,
) {
    val refresh = items.loadState.refresh
    // A refresh error with entries already on screen keeps the list; it is reported as a message.
    val refreshErrorWithItems = (refresh as? LoadState.Error)?.takeIf { items.itemCount > 0 }
    RefreshErrorMessage(error = refreshErrorWithItems, onRetry = items::retry)
    Box(modifier) {
        when {
            refresh is LoadState.Error && items.itemCount == 0 ->
                TimelineLoadError(onRetry = items::retry, contentPadding = contentPadding)
            refresh is LoadState.Loading && items.itemCount == 0 ->
                TimelineLoading(contentPadding = contentPadding)
            items.itemCount == 0 ->
                TimelineEmpty(onNewEntryClick = onNewEntryClick, contentPadding = contentPadding)
            else ->
                TimelineList(
                    items = items,
                    dayEmojis = dayEmojis,
                    labelGroups = labelGroups,
                    contentPadding = contentPadding,
                    onEntryClick = onEntryClick,
                    onEntryLongClick = onEntryLongClick,
                )
        }
    }
}

/** Posts one retryable message per [error]; a new error object posts again. */
@Composable
private fun RefreshErrorMessage(error: LoadState.Error?, onRetry: () -> Unit) {
    val messageHost = LocalMessageHostState.current
    LaunchedEffect(error) {
        if (error != null) {
            messageHost.show(
                UiMessage.retryable(UiText.of(Res.string.timeline_load_error_title), onRetry),
            )
        }
    }
}

@Composable
private fun TimelineList(
    items: LazyPagingItems<TimelineItem>,
    dayEmojis: Map<LocalDate, List<String>>,
    labelGroups: List<LabelGroup>,
    contentPadding: PaddingValues,
    onEntryClick: (Uuid) -> Unit,
    onEntryLongClick: (Entry) -> Unit,
    modifier: Modifier = Modifier,
) {
    val clock = remember { Clock.System }
    val timeZone = remember { TimeZone.currentSystemDefault() }
    val formatter = LocalAppDateTimeFormatter.current
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = contentPadding,
    ) {
        // A plain index loop instead of items(): stickyHeader is only available per item, and
        // peek() reads a row without loading it, so each row is registered with items[index].
        for (index in 0 until items.itemCount) {
            when (val row = items.peek(index)) {
                is TimelineItem.Day ->
                    stickyHeader(key = "day-${row.date}", contentType = "day") {
                        items[index]
                        val (title, subtitle) =
                            context(clock, timeZone) {
                                formatter.dayTitle(row.date) to formatter.daySubtitle(row.date)
                            }
                        TimelineDayHeader(
                            title = title,
                            subtitle = subtitle,
                            emojis = dayEmojis[row.date].orEmpty(),
                        )
                    }
                is TimelineItem.EntryItem -> {
                    // The cards of a day read as one stack: round outer corners, tight inner ones.
                    val first = index == 0 || items.peek(index - 1) !is TimelineItem.EntryItem
                    val last =
                        index == items.itemCount - 1 ||
                            items.peek(index + 1) !is TimelineItem.EntryItem
                    item(key = row.entry.id.toString(), contentType = "entry") {
                        items[index]
                        TimelineEntryRow(
                            entry = row.entry,
                            photos = row.photos,
                            voices = row.voices,
                            onClick = { onEntryClick(row.entry.id) },
                            onLongClick = { onEntryLongClick(row.entry) },
                            labelGroups = labelGroups,
                            shape = dayCardShape(first, last),
                            modifier = Modifier.padding(bottom = if (last) 16.dp else 4.dp),
                        )
                    }
                }
                null -> Unit // Placeholders are disabled in the repository, so this is rare.
            }
        }
        item(key = "append-footer", contentType = "footer") {
            TimelineAppendFooter(state = items.loadState.append, onRetry = items::retry)
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun TimelineLoading(contentPadding: PaddingValues, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxSize().padding(contentPadding),
        contentAlignment = Alignment.Center,
    ) {
        LoadingIndicator()
    }
}

@Composable
private fun TimelineEmpty(
    onNewEntryClick: () -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    EmptyState(
        title = stringResource(Res.string.timeline_empty_title),
        description = stringResource(Res.string.timeline_empty_description),
        illustration = { EmojiBadge(emoji = "📔", size = 72.dp) },
        actionLabel = stringResource(Res.string.timeline_empty_action),
        onActionClick = onNewEntryClick,
        modifier = modifier.fillMaxSize().padding(contentPadding),
    )
}

@Composable
private fun TimelineLoadError(
    onRetry: () -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    EmptyState(
        title = stringResource(Res.string.timeline_load_error_title),
        description = stringResource(Res.string.timeline_load_error_description),
        illustration = { EmojiBadge(emoji = "😕", size = 72.dp) },
        actionLabel = stringResource(Res.string.action_retry),
        onActionClick = onRetry,
        modifier = modifier.fillMaxSize().padding(contentPadding),
    )
}

@Preview
@Composable
private fun TimelineScreenPreview() {
    AppTheme {
        CompositionLocalProvider(LocalMessageHostState provides remember { MessageHostState() }) {
            val items = flowOf(PagingData.from(previewTimelineItems())).collectAsLazyPagingItems()
            TimelineScreen(
                items = items,
                dayEmojis = previewDayEmojis(),
                labelGroups = emptyList(),
                contentPadding = PaddingValues(bottom = 104.dp),
                onNewEntryClick = {},
                onEntryClick = {},
                onEmojiChange = { _, _ -> },
                onSettingsClick = {},
            )
        }
    }
}

@Preview
@Composable
private fun TimelineScreenEmptyPreview() {
    AppTheme {
        CompositionLocalProvider(LocalMessageHostState provides remember { MessageHostState() }) {
            val items = flowOf(PagingData.empty<TimelineItem>()).collectAsLazyPagingItems()
            TimelineScreen(
                items = items,
                dayEmojis = emptyMap(),
                labelGroups = emptyList(),
                contentPadding = PaddingValues(bottom = 104.dp),
                onNewEntryClick = {},
                onEntryClick = {},
                onEmojiChange = { _, _ -> },
                onSettingsClick = {},
            )
        }
    }
}

@Preview
@Composable
private fun TimelineEmptyPreview() {
    AppTheme { TimelineEmpty(onNewEntryClick = {}, contentPadding = PaddingValues()) }
}

@Preview
@Composable
private fun TimelineLoadErrorPreview() {
    AppTheme { TimelineLoadError(onRetry = {}, contentPadding = PaddingValues()) }
}

/** One day header followed by the sample entries, which all fall on the same day. */
private fun previewTimelineItems(): List<TimelineItem> {
    val entries = sampleTimelineEntries()
    val day = TimelineItem.Day(entries.first().localDate)
    return listOf(day) +
        entries.mapIndexed { index, entry ->
            // The middle entry shows photos so the preview covers the grid as well.
            val photos = if (index == 1) samplePhotos(3) else emptyList()
            TimelineItem.EntryItem(entry = entry, photos = photos)
        }
}

private fun previewDayEmojis(): Map<LocalDate, List<String>> =
    sampleTimelineEntries()
        .groupBy { it.localDate }
        .mapValues { (_, entries) -> entries.mapNotNull { it.emoji } }

private val CardOuter = 28.dp
private val CardInner = 8.dp

private fun dayCardShape(first: Boolean, last: Boolean) =
    RoundedCornerShape(
        topStart = if (first) CardOuter else CardInner,
        topEnd = if (first) CardOuter else CardInner,
        bottomEnd = if (last) CardOuter else CardInner,
        bottomStart = if (last) CardOuter else CardInner,
    )
