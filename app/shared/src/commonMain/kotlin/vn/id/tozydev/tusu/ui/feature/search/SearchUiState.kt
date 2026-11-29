package vn.id.tozydev.tusu.ui.feature.search

import vn.id.tozydev.tusu.domain.model.LabelGroup

data class SearchUiState(
    val selection: SearchSelection = SearchSelection(),
    /** One chip row per group that has labels, then "Khác". */
    val labelRows: List<SearchLabelRow> = emptyList(),
    /** Emojis used in the journal, most used first. */
    val emojis: List<String> = emptyList(),
    /** Give the label chips of each result their order and colour. */
    val labelGroups: List<LabelGroup> = emptyList(),
    /** Searches run lately, most recent first, offered while nothing is typed or picked. */
    val recentSearches: List<String> = emptyList(),
)
