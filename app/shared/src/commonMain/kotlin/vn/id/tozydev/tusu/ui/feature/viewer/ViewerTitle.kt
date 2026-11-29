package vn.id.tozydev.tusu.ui.feature.viewer

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import kotlin.time.Clock
import kotlinx.datetime.toLocalDateTime
import vn.id.tozydev.tusu.domain.model.Entry
import vn.id.tozydev.tusu.ui.format.LocalAppDateTimeFormatter

/** The day and time of [entry] for the viewer's top bar, in the zone it was written in. */
internal data class ViewerTitle(val day: String?, val time: String?)

@Composable
internal fun viewerTitleOf(entry: Entry?): ViewerTitle {
    val formatter = LocalAppDateTimeFormatter.current
    val clock = remember { Clock.System }
    if (entry == null) return ViewerTitle(null, null)
    val zone = entry.timeZone
    val date = entry.occurredAt.toLocalDateTime(zone).date
    return context(clock, zone) {
        ViewerTitle(formatter.weekdayDate(date), formatter.time(entry.occurredAt))
    }
}
