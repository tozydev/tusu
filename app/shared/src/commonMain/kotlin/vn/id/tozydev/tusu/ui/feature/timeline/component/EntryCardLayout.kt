package vn.id.tozydev.tusu.ui.feature.timeline.component

/** How the feed lays out one entry, following what it holds. */
enum class EntryCardLayout {
    /** Photos alone: they fill the card, with the time on a chip over them. */
    Photos,

    /** Text or voice without emoji, photos or labels: a tighter card with the time as a line. */
    Compact,

    /** Everything else: the emoji, time and place on top, then the content in order. */
    Standard,
}

internal fun entryCardLayout(
    hasText: Boolean,
    hasEmoji: Boolean,
    photos: Int,
    voices: Int,
    labels: Int,
): EntryCardLayout =
    when {
        photos > 0 && !hasText && voices == 0 && labels == 0 -> EntryCardLayout.Photos
        !hasEmoji && photos == 0 && labels == 0 -> EntryCardLayout.Compact
        else -> EntryCardLayout.Standard
    }
