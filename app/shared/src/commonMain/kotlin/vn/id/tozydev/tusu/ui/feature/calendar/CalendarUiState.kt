package vn.id.tozydev.tusu.ui.feature.calendar

import androidx.compose.runtime.Immutable
import kotlinx.datetime.LocalDate
import kotlinx.datetime.YearMonth
import vn.id.tozydev.tusu.domain.model.CalendarDay
import vn.id.tozydev.tusu.domain.model.LabelGroup

@Immutable
data class CalendarUiState(
    val month: YearMonth,
    val today: LocalDate,
    val selectedDate: LocalDate,
    /** Only days with entries have a value. */
    val days: Map<LocalDate, CalendarDay> = emptyMap(),
    /** Entries of [selectedDate], newest first. */
    val dayEntries: List<CalendarEntry> = emptyList(),
    /** Give the label chips their order and colour. */
    val labelGroups: List<LabelGroup> = emptyList(),
)
