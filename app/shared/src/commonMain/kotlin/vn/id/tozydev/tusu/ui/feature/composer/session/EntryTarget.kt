package vn.id.tozydev.tusu.ui.feature.composer.session

import kotlin.time.Instant
import kotlin.uuid.Uuid
import kotlinx.datetime.TimeZone
import vn.id.tozydev.tusu.domain.model.EntryDraft
import vn.id.tozydev.tusu.domain.model.EntryLocation

/** The entry a composer session writes; [original] is null for a new entry. */
internal class EntryTarget(
    val id: Uuid,
    var occurredAt: Instant,
    var timeZone: TimeZone,
    val original: EntryDraft?,
    /** The emoji of this session; it can differ from [original] after the user changes it. */
    var emoji: String?,
    /** Labels when the session started; Undo writes them back. */
    val originalLabelIds: Set<Uuid> = emptySet(),
    var labelIds: Set<Uuid> = originalLabelIds,
    /** Where the entry happened in this session; Undo writes back the one in [original]. */
    var location: EntryLocation? = original?.location,
)
