package vn.id.tozydev.tusu.ui.feature.calendar

import vn.id.tozydev.tusu.domain.model.Entry
import vn.id.tozydev.tusu.domain.model.MediaType
import vn.id.tozydev.tusu.domain.repository.MediaFileStore
import vn.id.tozydev.tusu.ui.component.media.MediaUi
import vn.id.tozydev.tusu.ui.component.media.toUi

/** One entry of the selected day with its live photos and voice notes, in album order. */
data class CalendarEntry(
    val entry: Entry,
    val photos: List<MediaUi> = emptyList(),
    val voices: List<MediaUi> = emptyList(),
)

internal fun Entry.toCalendarEntry(files: MediaFileStore): CalendarEntry {
    val live = media.filter { it.deletedAt == null }.sortedBy { it.position }
    return CalendarEntry(
        entry = this,
        photos = live.filter { it.type == MediaType.PHOTO }.map { it.toUi(files) },
        voices = live.filter { it.type == MediaType.AUDIO }.map { it.toUi(files) },
    )
}
