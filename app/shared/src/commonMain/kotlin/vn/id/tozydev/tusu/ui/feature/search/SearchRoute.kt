package vn.id.tozydev.tusu.ui.feature.search

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.compose.collectAsLazyPagingItems
import dev.zacsweers.metrox.viewmodel.metroViewModel
import kotlin.uuid.Uuid

@Composable
fun SearchRoute(onBack: () -> Unit, onEntryClick: (Uuid) -> Unit, modifier: Modifier = Modifier) {
    val viewModel = metroViewModel<SearchViewModel>()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    SearchScreen(
        state = state,
        results = viewModel.results.collectAsLazyPagingItems(),
        actions =
            SearchActions(
                onBack = onBack,
                onQueryChange = viewModel::onQueryChange,
                onKindToggle = viewModel::onKindToggle,
                onLabelToggle = viewModel::onLabelToggle,
                onEmojiToggle = viewModel::onEmojiToggle,
                onClear = viewModel::onClear,
                onEntryClick = {
                    viewModel.onResultOpen()
                    onEntryClick(it)
                },
                onSubmit = viewModel::onQuerySubmit,
                onRecentSearch = viewModel::onRecentSearch,
                onClearRecentSearches = viewModel::onClearRecentSearches,
            ),
        modifier = modifier,
    )
}
