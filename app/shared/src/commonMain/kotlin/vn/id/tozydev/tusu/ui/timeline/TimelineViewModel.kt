package vn.id.tozydev.tusu.ui.timeline

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.map
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import kotlin.time.Clock
import kotlin.uuid.Uuid
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.IllegalTimeZoneException
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.toLocalDateTime
import vn.id.tozydev.tusu.core.util.newUuid
import vn.id.tozydev.tusu.domain.model.Entry
import vn.id.tozydev.tusu.domain.repository.EntryRepository

@ContributesIntoMap(AppScope::class)
@ViewModelKey
@Inject
class TimelineViewModel(
    private val entryRepository: EntryRepository,
    private val clock: Clock,
    private val timeZoneContext: TimeZoneContext,
) : ViewModel() {
    val entries: Flow<PagingData<TimelineItem>> =
        entryRepository.timeline().map { page -> page.map { it.toItem() } }.cachedIn(viewModelScope)

    fun newEntryId(): Uuid = clock.newUuid()

    // The time is shown as it was where the page was written.
    private fun Entry.toItem(): TimelineItem {
        val zone =
            try {
                timeZoneContext.get(timeZone)
            } catch (_: IllegalTimeZoneException) {
                timeZoneContext.currentTimeZone()
            }
        return TimelineItem(
            id = id,
            firstLine = textPlain.lineSequence().firstOrNull { it.isNotBlank() }?.trim(),
            writtenAt = occurredAt.toLocalDateTime(zone),
        )
    }
}
