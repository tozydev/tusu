package vn.id.tozydev.tusu.ui.feature.search

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import kotlin.uuid.Uuid
import kotlinx.coroutines.flow.flowOf
import org.jetbrains.compose.resources.stringResource
import vn.id.tozydev.tusu.domain.model.Entry
import vn.id.tozydev.tusu.generated.resources.Res
import vn.id.tozydev.tusu.generated.resources.action_retry
import vn.id.tozydev.tusu.generated.resources.label_group_other
import vn.id.tozydev.tusu.generated.resources.search_clear_filters
import vn.id.tozydev.tusu.generated.resources.search_empty_description
import vn.id.tozydev.tusu.generated.resources.search_empty_title
import vn.id.tozydev.tusu.generated.resources.search_idle_hint
import vn.id.tozydev.tusu.generated.resources.search_kind_photo
import vn.id.tozydev.tusu.generated.resources.search_kind_place
import vn.id.tozydev.tusu.generated.resources.search_kind_voice
import vn.id.tozydev.tusu.generated.resources.search_load_error
import vn.id.tozydev.tusu.generated.resources.search_results
import vn.id.tozydev.tusu.generated.resources.search_row_emoji
import vn.id.tozydev.tusu.generated.resources.search_row_media
import vn.id.tozydev.tusu.ui.component.EmptyState
import vn.id.tozydev.tusu.ui.component.emoji.EmojiBadge
import vn.id.tozydev.tusu.ui.component.groupedItemShape
import vn.id.tozydev.tusu.ui.feature.search.component.RecentSearches
import vn.id.tozydev.tusu.ui.feature.search.component.SearchChip
import vn.id.tozydev.tusu.ui.feature.search.component.SearchFilterRow
import vn.id.tozydev.tusu.ui.feature.search.component.SearchResultRow
import vn.id.tozydev.tusu.ui.feature.search.component.SearchTopBar
import vn.id.tozydev.tusu.ui.format.ProvideAppDateTimeFormatter
import vn.id.tozydev.tusu.ui.theme.AppTheme

/** Everything the search screen can ask for. */
class SearchActions(
    val onBack: () -> Unit,
    val onQueryChange: (String) -> Unit,
    val onKindToggle: (SearchKind) -> Unit,
    val onLabelToggle: (groupId: Uuid?, labelId: Uuid) -> Unit,
    val onEmojiToggle: (String) -> Unit,
    val onClear: () -> Unit,
    val onEntryClick: (Uuid) -> Unit,
    val onSubmit: () -> Unit = {},
    val onRecentSearch: (String) -> Unit = {},
    val onClearRecentSearches: () -> Unit = {},
)

@Composable
fun SearchScreen(
    state: SearchUiState,
    results: LazyPagingItems<Entry>,
    actions: SearchActions,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(Modifier.fillMaxSize().safeDrawingPadding()) {
            SearchTopBar(
                query = state.selection.query,
                onQueryChange = actions.onQueryChange,
                onBack = actions.onBack,
                onSubmit = actions.onSubmit,
            )
            SearchFilters(
                state = state,
                actions = actions,
                modifier = Modifier.padding(bottom = 10.dp),
            )
            Surface(
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                modifier = Modifier.fillMaxSize(),
            ) {
                SearchBody(state = state, results = results, actions = actions)
            }
        }
    }
}

@Composable
private fun SearchFilters(
    state: SearchUiState,
    actions: SearchActions,
    modifier: Modifier = Modifier,
) {
    val selection = state.selection
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        SearchFilterRow(
            title = stringResource(Res.string.search_row_media),
            chips =
                listOf(
                        SearchKind.PHOTO to Res.string.search_kind_photo,
                        SearchKind.VOICE to Res.string.search_kind_voice,
                        SearchKind.PLACE to Res.string.search_kind_place,
                    )
                    .map { (kind, text) ->
                        SearchChip(kind.name, stringResource(text), kind in selection.kinds)
                    },
            onToggle = { actions.onKindToggle(SearchKind.valueOf(it)) },
        )
        val otherName = stringResource(Res.string.label_group_other)
        state.labelRows.forEach { row ->
            val picked = selection.labels[row.groupId].orEmpty()
            SearchFilterRow(
                title = row.group?.name ?: otherName,
                chips =
                    row.labels.map { label ->
                        SearchChip(
                            key = label.id.toString(),
                            text = label.name,
                            selected = label.id in picked,
                            tint = row.group?.let { Color(it.color) },
                        )
                    },
                onToggle = { actions.onLabelToggle(row.groupId, Uuid.parse(it)) },
            )
        }
        if (state.emojis.isNotEmpty()) {
            SearchFilterRow(
                title = stringResource(Res.string.search_row_emoji),
                chips = state.emojis.map { SearchChip(it, it, it in selection.emojis) },
                onToggle = actions.onEmojiToggle,
                large = true,
            )
        }
    }
}

@Composable
private fun SearchBody(
    state: SearchUiState,
    results: LazyPagingItems<Entry>,
    actions: SearchActions,
    modifier: Modifier = Modifier,
) {
    val refresh = results.loadState.refresh
    when {
        state.selection.isIdle ->
            SearchIdle(
                recent = state.recentSearches,
                onRecent = actions.onRecentSearch,
                onClearRecent = actions.onClearRecentSearches,
                modifier = modifier,
            )
        refresh is LoadState.Error ->
            EmptyState(
                title = stringResource(Res.string.search_load_error),
                actionLabel = stringResource(Res.string.action_retry),
                onActionClick = results::retry,
                modifier = modifier.fillMaxSize(),
            )
        refresh is LoadState.Loading && results.itemCount == 0 -> SearchLoading(modifier)
        results.itemCount == 0 ->
            EmptyState(
                title = stringResource(Res.string.search_empty_title),
                description = stringResource(Res.string.search_empty_description),
                illustration = { EmojiBadge(emoji = "🔍", size = 72.dp) },
                actionLabel = stringResource(Res.string.search_clear_filters),
                onActionClick = actions.onClear,
                modifier = modifier.fillMaxSize(),
            )
        else ->
            SearchResults(state = state, results = results, actions = actions, modifier = modifier)
    }
}

/** Recent searches as chips, when there are any, over the hint on what search covers. */
@Composable
private fun SearchIdle(
    recent: List<String>,
    onRecent: (String) -> Unit,
    onClearRecent: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
        if (recent.isNotEmpty()) RecentSearches(recent, onRecent, onClearRecent)
        Text(
            text = stringResource(Res.string.search_idle_hint),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp),
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SearchLoading(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) { LoadingIndicator() }
}

@Composable
private fun SearchResults(
    state: SearchUiState,
    results: LazyPagingItems<Entry>,
    actions: SearchActions,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        item(key = "header") {
            Row(
                modifier = Modifier.fillMaxWidth().padding(start = 6.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(Res.string.search_results),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
                TextButton(onClick = actions.onClear) {
                    Text(stringResource(Res.string.search_clear_filters))
                }
            }
        }
        items(count = results.itemCount, key = results.itemKey { it.id.toString() }) { index ->
            val entry = results[index] ?: return@items
            SearchResultRow(
                entry = entry,
                query = state.selection.query,
                labelGroups = state.labelGroups,
                onClick = { actions.onEntryClick(entry.id) },
                shape = groupedItemShape(index, results.itemCount, outer = 20.dp),
            )
        }
    }
}

@Preview
@Composable
private fun SearchScreenIdlePreview() {
    AppTheme {
        ProvideAppDateTimeFormatter {
            SearchScreen(
                state = SearchUiState(emojis = listOf("😌", "💪", "🌿")),
                results = flowOf(PagingData.empty<Entry>()).collectAsLazyPagingItems(),
                actions = SearchActions({}, {}, {}, { _, _ -> }, {}, {}, {}),
            )
        }
    }
}
