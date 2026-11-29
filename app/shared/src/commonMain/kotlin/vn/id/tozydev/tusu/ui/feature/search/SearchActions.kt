package vn.id.tozydev.tusu.ui.feature.search

import kotlin.uuid.Uuid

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
