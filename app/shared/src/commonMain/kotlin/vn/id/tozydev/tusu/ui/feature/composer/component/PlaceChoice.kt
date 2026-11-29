package vn.id.tozydev.tusu.ui.feature.composer.component

/** What is ticked in the location picker. [key] saves it as text, so it survives rotation. */
internal sealed interface PlaceChoice {
    val key: String

    /** Where the user is now; found after the picker closes. */
    data object Current : PlaceChoice {
        override val key = "current"
    }

    /** The place the entry already has. */
    data object Attached : PlaceChoice {
        override val key = "attached"
    }

    /** The name typed in the search field, as a place of its own. */
    data object Free : PlaceChoice {
        override val key = "free"
    }

    data class Recent(val index: Int) : PlaceChoice {
        override val key = "$RECENT$index"
    }

    data class Saved(val index: Int) : PlaceChoice {
        override val key = "$SAVED$index"
    }

    companion object {
        private const val RECENT = "recent:"
        private const val SAVED = "saved:"

        fun fromKey(key: String): PlaceChoice =
            when {
                key == Attached.key -> Attached
                key == Free.key -> Free
                key.startsWith(RECENT) -> key.removePrefix(RECENT).toIntOrNull()?.let(::Recent)
                key.startsWith(SAVED) -> key.removePrefix(SAVED).toIntOrNull()?.let(::Saved)
                else -> null
            } ?: Current
    }
}
