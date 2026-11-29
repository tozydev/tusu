package vn.id.tozydev.tusu.domain.model

/** How many searches the "Recent searches" row remembers. */
const val MAX_RECENT_SEARCHES = 5

/**
 * Moves [query] to the front of the recent searches, trimmed; the same words in another case count
 * as one search. A blank query changes nothing.
 */
fun AppSettings.withRecentSearch(query: String): AppSettings {
    val trimmed = query.trim()
    if (trimmed.isEmpty()) return this
    val others = recentSearches.filterNot { it.equals(trimmed, ignoreCase = true) }
    return copy(recentSearches = (listOf(trimmed) + others).take(MAX_RECENT_SEARCHES))
}
