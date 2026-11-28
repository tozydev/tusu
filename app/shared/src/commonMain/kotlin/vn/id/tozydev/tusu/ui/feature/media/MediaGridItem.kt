package vn.id.tozydev.tusu.ui.feature.media

import kotlin.uuid.Uuid
import kotlinx.datetime.TimeZone
import kotlinx.datetime.YearMonth
import kotlinx.datetime.toLocalDateTime
import kotlinx.datetime.yearMonth
import vn.id.tozydev.tusu.domain.model.Media
import vn.id.tozydev.tusu.ui.component.MediaUi

/** One cell of the library grid: a month header spanning the row, or a media tile. */
sealed interface MediaGridItem {
    data class Month(val month: YearMonth) : MediaGridItem

    data class Tile(val media: MediaUi, val entryId: Uuid, val month: YearMonth) : MediaGridItem
}

/** The month the library files an item under: when it was taken, or else when it was stored. */
context(timeZone: TimeZone)
fun Media.libraryMonth(): YearMonth =
    (takenAt ?: updatedAt).toLocalDateTime(timeZone).date.yearMonth

/** The month header to put between two tiles of the newest-first library, if any. */
fun monthHeaderBefore(before: YearMonth?, after: YearMonth?): YearMonth? =
    if (after != null && after != before) after else null
