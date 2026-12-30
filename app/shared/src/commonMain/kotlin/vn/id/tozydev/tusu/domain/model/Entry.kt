package vn.id.tozydev.tusu.domain.model

import kotlin.time.Duration.Companion.days
import kotlin.time.Instant
import kotlin.uuid.Uuid
import kotlinx.datetime.LocalDate

/** How long a trashed entry is kept before it is deleted for good. */
val TRASH_RETENTION = 30.days

/** A saved entry with its live media and labels. */
data class Entry(
    val id: Uuid,
    /** Rich Editor JSON, exactly as the editor produced it. */
    val body: String,
    val textPlain: String,
    val emoji: String?,
    val occurredAt: Instant,
    /** IANA zone id the entry was written in. */
    val timeZone: String,
    val localDate: LocalDate,
    val createdAt: Instant,
    val updatedAt: Instant,
    val deletedAt: Instant?,
    val media: List<Media>,
    val labels: List<Label>,
)

/** The editable part of an entry; the id is chosen by the caller so that auto-save can repeat. */
data class EntryDraft(
    val id: Uuid,
    val body: String,
    val emoji: String?,
    val occurredAt: Instant,
    val timeZone: String,
)
