package vn.id.tozydev.tusu.ui.feature.search

import kotlin.uuid.Uuid
import vn.id.tozydev.tusu.domain.model.EntryFilter
import vn.id.tozydev.tusu.domain.model.MediaType

/** A chip of the media row. */
enum class SearchKind {
    PHOTO,
    VOICE,
    PLACE,
}

/** What the user typed and picked; every change returns a new value. */
data class SearchSelection(
    val query: String = "",
    val kinds: Set<SearchKind> = emptySet(),
    val emojis: Set<String> = emptySet(),
    /** Picked labels keyed by group id; null is "Khác". */
    val labels: Map<Uuid?, Set<Uuid>> = emptyMap(),
) {
    val isIdle: Boolean
        get() = toFilter().isEmpty

    fun toggleKind(kind: SearchKind): SearchSelection = copy(kinds = kinds.toggle(kind))

    fun toggleEmoji(emoji: String): SearchSelection = copy(emojis = emojis.toggle(emoji))

    fun toggleLabel(groupId: Uuid?, labelId: Uuid): SearchSelection {
        val picked = labels[groupId].orEmpty().toggle(labelId)
        return copy(
            labels = if (picked.isEmpty()) labels - groupId else labels + (groupId to picked),
        )
    }

    fun cleared(): SearchSelection = SearchSelection()

    fun toFilter(): EntryFilter =
        EntryFilter(
            query = query.trim(),
            mediaTypes =
                kinds.mapNotNullTo(mutableSetOf()) {
                    when (it) {
                        SearchKind.PHOTO -> MediaType.PHOTO
                        SearchKind.VOICE -> MediaType.AUDIO
                        SearchKind.PLACE -> null
                    }
                },
            hasLocation = SearchKind.PLACE in kinds,
            emojis = emojis,
            labelIdsByGroup = labels,
        )
}

private fun <T> Set<T>.toggle(value: T): Set<T> = if (value in this) this - value else this + value
