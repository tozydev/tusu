package vn.id.tozydev.tusu.ui.feature.media

import kotlin.uuid.Uuid
import kotlinx.datetime.TimeZone
import kotlinx.datetime.YearMonth
import kotlinx.datetime.toLocalDateTime
import kotlinx.datetime.yearMonth
import vn.id.tozydev.tusu.domain.model.Media
import vn.id.tozydev.tusu.ui.component.media.MediaUi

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

/** How many tiles open each month in the large mosaic: one big tile and two stacked beside it. */
const val HERO_TILES = 3

/**
 * The tiles that open the month whose header is at [monthIndex], when the next [HERO_TILES] items
 * are all tiles of that month; null otherwise, and the grid then shows them as plain cells.
 */
fun heroTilesAfter(
    monthIndex: Int,
    count: Int,
    peek: (Int) -> MediaGridItem?,
): List<MediaGridItem.Tile>? {
    if (monthIndex + HERO_TILES >= count) return null
    val tiles = (1..HERO_TILES).map { peek(monthIndex + it) as? MediaGridItem.Tile ?: return null }
    return tiles
}
