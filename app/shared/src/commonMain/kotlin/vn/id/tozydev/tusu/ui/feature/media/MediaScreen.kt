package vn.id.tozydev.tusu.ui.feature.media

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import kotlin.uuid.Uuid
import kotlinx.coroutines.flow.flowOf
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.stringResource
import vn.id.tozydev.tusu.domain.model.MediaType
import vn.id.tozydev.tusu.generated.resources.Res
import vn.id.tozydev.tusu.generated.resources.action_retry
import vn.id.tozydev.tusu.generated.resources.media_empty_description
import vn.id.tozydev.tusu.generated.resources.media_empty_title
import vn.id.tozydev.tusu.generated.resources.media_load_error
import vn.id.tozydev.tusu.generated.resources.media_title
import vn.id.tozydev.tusu.ui.component.EmojiBadge
import vn.id.tozydev.tusu.ui.component.EmptyState
import vn.id.tozydev.tusu.ui.component.MediaThumbnail
import vn.id.tozydev.tusu.ui.feature.media.component.MediaFilterBar
import vn.id.tozydev.tusu.ui.format.LocalAppDateTimeFormatter
import vn.id.tozydev.tusu.ui.format.ProvideAppDateTimeFormatter
import vn.id.tozydev.tusu.ui.theme.AppTheme

private const val GridColumns = 3

/**
 * The library grid by month. A photo opens the viewer over the whole library; a voice note opens
 * its entry, where it plays. [contentPadding] is the space the floating navigation bar covers.
 */
@Composable
fun MediaScreen(
    filter: MediaFilter,
    items: LazyPagingItems<MediaGridItem>,
    contentPadding: PaddingValues,
    onFilterChange: (MediaFilter) -> Unit,
    onPhotoClick: (mediaId: Uuid) -> Unit,
    onEntryClick: (entryId: Uuid) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(Modifier.fillMaxSize().statusBarsPadding()) {
            Text(
                text = stringResource(Res.string.media_title),
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.padding(start = 20.dp, end = 16.dp, top = 16.dp),
            )
            MediaFilterBar(
                selected = filter,
                onSelect = onFilterChange,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            )
            MediaContent(
                items = items,
                contentPadding = contentPadding,
                onTileClick = { tile ->
                    if (tile.media.type == MediaType.PHOTO) onPhotoClick(tile.media.id)
                    else onEntryClick(tile.entryId)
                },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun MediaContent(
    items: LazyPagingItems<MediaGridItem>,
    contentPadding: PaddingValues,
    onTileClick: (MediaGridItem.Tile) -> Unit,
    modifier: Modifier = Modifier,
) {
    val refresh = items.loadState.refresh
    Box(modifier.fillMaxSize()) {
        when {
            refresh is LoadState.Error && items.itemCount == 0 ->
                EmptyState(
                    title = stringResource(Res.string.media_load_error),
                    actionLabel = stringResource(Res.string.action_retry),
                    onActionClick = items::retry,
                    modifier = Modifier.fillMaxSize().padding(contentPadding),
                )
            refresh is LoadState.Loading && items.itemCount == 0 -> MediaLoading(contentPadding)
            items.itemCount == 0 ->
                EmptyState(
                    title = stringResource(Res.string.media_empty_title),
                    description = stringResource(Res.string.media_empty_description),
                    illustration = { EmojiBadge(emoji = "🖼️", size = 72.dp) },
                    modifier = Modifier.fillMaxSize().padding(contentPadding),
                )
            else ->
                MediaGrid(items = items, contentPadding = contentPadding, onTileClick = onTileClick)
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun MediaLoading(contentPadding: PaddingValues) {
    Box(Modifier.fillMaxSize().padding(contentPadding), contentAlignment = Alignment.Center) {
        LoadingIndicator()
    }
}

@Composable
private fun MediaGrid(
    items: LazyPagingItems<MediaGridItem>,
    contentPadding: PaddingValues,
    onTileClick: (MediaGridItem.Tile) -> Unit,
    modifier: Modifier = Modifier,
) {
    val formatter = LocalAppDateTimeFormatter.current
    LazyVerticalGrid(
        columns = GridCells.Fixed(GridColumns),
        modifier = modifier.fillMaxSize().padding(horizontal = 12.dp),
        contentPadding = contentPadding,
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        for (index in 0 until items.itemCount) {
            when (val row = items.peek(index)) {
                is MediaGridItem.Month ->
                    item(
                        key = "month-${row.month}",
                        span = { GridItemSpan(maxLineSpan) },
                        contentType = "month",
                    ) {
                        items[index]
                        val first = LocalDate(row.month.year, row.month.month, 1)
                        Row(
                            modifier =
                                Modifier.padding(
                                    start = 6.dp,
                                    end = 6.dp,
                                    top = 18.dp,
                                    bottom = 6.dp,
                                ),
                            verticalAlignment = Alignment.Bottom,
                        ) {
                            Text(
                                text = formatter.monthName(first),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                text = row.month.year.toString(),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                is MediaGridItem.Tile ->
                    item(key = row.media.id.toString(), contentType = "tile") {
                        items[index]
                        MediaThumbnail(
                            model = row.media.path,
                            type = row.media.type,
                            status = row.media.status,
                            durationText = row.media.duration?.let(formatter::duration),
                            waveform = row.media.waveform,
                            shape = RoundedCornerShape(8.dp),
                            onClick = { onTileClick(row) },
                        )
                    }
                null -> Unit
            }
        }
    }
}

@Preview
@Composable
private fun MediaScreenEmptyPreview() {
    AppTheme {
        ProvideAppDateTimeFormatter {
            MediaScreen(
                filter = MediaFilter.ALL,
                items = flowOf(PagingData.empty<MediaGridItem>()).collectAsLazyPagingItems(),
                contentPadding = PaddingValues(bottom = 104.dp),
                onFilterChange = {},
                onPhotoClick = {},
                onEntryClick = {},
            )
        }
    }
}
