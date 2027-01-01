package vn.id.tozydev.tusu.ui.timeline

import androidx.compose.runtime.Immutable
import kotlin.uuid.Uuid
import kotlinx.datetime.LocalDateTime

/** One page in the list; [firstLine] is null when it has no text. */
@Immutable
data class TimelineItem(
    val id: Uuid,
    val firstLine: String?,
    val writtenAt: LocalDateTime,
)
