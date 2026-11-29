package vn.id.tozydev.tusu.ui.feature.composer.component

import vn.id.tozydev.tusu.domain.model.EntryLocation
import vn.id.tozydev.tusu.domain.model.Place
import vn.id.tozydev.tusu.text.foldDiacritics

/** The places the location picker lists for one query, and what each [PlaceChoice] picks. */
internal class PlaceOptions
private constructor(
    val current: EntryLocation?,
    val saved: List<Place>,
    val recent: List<EntryLocation>,
) {
    /** The place [choice] stands for; null for [PlaceChoice.Current] or a choice that is gone. */
    fun locationOf(choice: PlaceChoice, freeName: String): EntryLocation? =
        when (choice) {
            PlaceChoice.Current -> null
            PlaceChoice.Attached -> current
            PlaceChoice.Free ->
                freeName.takeIf { it.isNotEmpty() }?.let { EntryLocation(name = it) }
            is PlaceChoice.Recent -> recent.getOrNull(choice.index)
            is PlaceChoice.Saved ->
                saved.getOrNull(choice.index)?.let {
                    EntryLocation(
                        name = it.name,
                        address = it.address,
                        coordinates = it.coordinates,
                    )
                }
        }

    companion object {
        /**
         * Saved and recent places whose name or address contains [query], ignoring case and
         * diacritics; the attached place is offered on its own, not among the recent ones.
         */
        fun of(
            recent: List<EntryLocation>,
            current: EntryLocation?,
            saved: List<Place>,
            query: String,
        ): PlaceOptions {
            val folded = query.trim().foldDiacritics()
            fun matches(name: String, address: String?) =
                folded.isEmpty() || "$name ${address.orEmpty()}".foldDiacritics().contains(folded)
            return PlaceOptions(
                current = current,
                saved = saved.filter { matches(it.name, it.address) },
                recent = recent.filter { it != current && matches(it.name, it.address) },
            )
        }
    }
}
