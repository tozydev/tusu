package vn.id.tozydev.tusu.ui.feature.composer

import kotlin.uuid.Uuid
import vn.id.tozydev.tusu.domain.model.EntryLocation

/** What Undo brings back: everything in the composer the user edits, except the time. */
data class ComposerSnapshot(
    val body: String,
    val emoji: String?,
    val labelIds: Set<Uuid>,
    val location: EntryLocation?,
    /** Live photos and voice notes. */
    val mediaIds: Set<Uuid>,
)
