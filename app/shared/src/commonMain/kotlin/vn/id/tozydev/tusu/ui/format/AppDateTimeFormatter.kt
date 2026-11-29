package vn.id.tozydev.tusu.ui.format

import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Instant
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.number
import kotlinx.datetime.toLocalDateTime
import vn.id.tozydev.tusu.domain.model.DateFormat
import vn.id.tozydev.tusu.domain.model.TimeFormat

class AppDateTimeFormatter(
    private val names: DateTimeNames,
    private val timeFormat: TimeFormat = TimeFormat.H24,
    private val dateFormat: DateFormat = DateFormat.DAY_MONTH_YEAR,
) {

    /** Time of day in the chosen clock, for example `17:40` or `5:40 PM`. */
    context(timeZone: TimeZone)
    fun time(instant: Instant): String =
        instant.toLocalDateTime(timeZone).let { time(it.hour, it.minute) }

    /** Timeline header: "Today", "Yesterday", or the date, with the year only outside this year. */
    context(clock: Clock, timeZone: TimeZone)
    fun dayHeader(date: LocalDate): String {
        val today = clock.now().toLocalDateTime(timeZone).date
        return when {
            date == today -> names.today
            date == today.minus(DatePeriod(days = 1)) -> names.yesterday
            date.year == today.year -> render(names.dayHeaderPattern, date)
            else -> render(names.dayHeaderWithYearPattern, date)
        }
    }

    /** Big line of a day header: "Today", "Yesterday", or the weekday. */
    context(clock: Clock, timeZone: TimeZone)
    fun dayTitle(date: LocalDate): String {
        val today = clock.now().toLocalDateTime(timeZone).date
        return when (date) {
            today -> names.today
            today.minus(DatePeriod(days = 1)) -> names.yesterday
            else -> names.weekdays[date.dayOfWeek.ordinal]
        }
    }

    /**
     * Small line under [dayTitle]: the date, with the weekday when the title says "Today" or
     * "Yesterday", and the year only outside this year.
     */
    context(clock: Clock, timeZone: TimeZone)
    fun daySubtitle(date: LocalDate): String {
        val today = clock.now().toLocalDateTime(timeZone).date
        return when {
            date == today || date == today.minus(DatePeriod(days = 1)) ->
                render(names.dayHeaderPattern, date)
            date.year == today.year -> shortDate(date)
            else -> numericDate(date)
        }
    }

    /** Weekday, day and month name, for example "Thứ Năm, 12 tháng 11". */
    fun longDay(date: LocalDate): String = render(names.longDayPattern, date)

    /** Weekday and date, with the year only outside this year: "Thứ Năm, 12/11". */
    context(clock: Clock, timeZone: TimeZone)
    fun weekdayDate(date: LocalDate): String {
        val today = clock.now().toLocalDateTime(timeZone).date
        val pattern =
            if (date.year == today.year) names.dayHeaderPattern else names.dayHeaderWithYearPattern
        return render(pattern, date)
    }

    /** The month alone, for example "Tháng 11" or "November". */
    fun monthName(date: LocalDate): String = names.monthsFull[date.month.ordinal]

    fun monthTitle(date: LocalDate): String = render(names.monthTitlePattern, date)

    context(timeZone: TimeZone)
    fun fullDateTime(instant: Instant): String {
        val local = instant.toLocalDateTime(timeZone)
        return render(names.fullDateTimePattern, local.date, time(local.hour, local.minute))
    }

    /** Day, month and year as numbers in the chosen order, for example `7/3/2026`. */
    fun numericDate(date: LocalDate): String =
        when (dateFormat) {
            DateFormat.DAY_MONTH_YEAR -> "${date.day}/${date.month.number}/${date.year}"
            DateFormat.MONTH_DAY_YEAR -> "${date.month.number}/${date.day}/${date.year}"
            DateFormat.YEAR_MONTH_DAY ->
                "${date.year}-${pad(date.month.number.toLong())}-${pad(date.day.toLong())}"
        }

    /** [numericDate] without the year, for lists that are already grouped by year. */
    fun shortDate(date: LocalDate): String =
        when (dateFormat) {
            DateFormat.DAY_MONTH_YEAR -> "${date.day}/${date.month.number}"
            DateFormat.MONTH_DAY_YEAR -> "${date.month.number}/${date.day}"
            DateFormat.YEAR_MONTH_DAY ->
                "${pad(date.month.number.toLong())}-${pad(date.day.toLong())}"
        }

    /** Media length as `m:ss`, or `h:mm:ss` from one hour; fractions are dropped. */
    fun duration(duration: Duration): String {
        val totalSeconds = duration.inWholeSeconds.coerceAtLeast(0)
        val hours = totalSeconds / 3600
        val minutes = totalSeconds % 3600 / 60
        val seconds = totalSeconds % 60
        return if (hours > 0) "$hours:${pad(minutes)}:${pad(seconds)}"
        else "$minutes:${pad(seconds)}"
    }

    private fun time(hour: Int, minute: Int): String =
        when (timeFormat) {
            TimeFormat.H24 -> "${pad(hour.toLong())}:${pad(minute.toLong())}"
            TimeFormat.H12 -> {
                // 0 and 12 both read as 12; the marker tells them apart.
                val clockHour = (hour % 12).let { if (it == 0) 12 else it }
                val marker = if (hour < 12) names.amMarker else names.pmMarker
                "$clockHour:${pad(minute.toLong())} $marker"
            }
        }

    private fun pad(value: Long) = value.toString().padStart(2, '0')

    private fun render(pattern: String, date: LocalDate, time: String = ""): String {
        val monthIndex = date.month.ordinal
        return pattern
            .replace("{numDateYear}", numericDate(date))
            .replace("{numDate}", shortDate(date))
            .replace("{weekday}", names.weekdays[date.dayOfWeek.ordinal])
            .replace("{day}", date.day.toString())
            .replace("{monthShort}", names.monthsShort[monthIndex])
            .replace("{monthName}", names.monthsFull[monthIndex])
            .replace("{month}", (monthIndex + 1).toString())
            .replace("{year}", date.year.toString())
            .replace("{time}", time)
    }
}
