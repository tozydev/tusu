package vn.id.tozydev.tusu.ui.feature.calendar

import kotlinx.datetime.LocalDate
import kotlinx.datetime.YearMonth
import kotlinx.datetime.isoDayNumber
import kotlinx.datetime.yearMonth

/** Days of the first week that belong to the previous month; weeks start on Monday. */
internal fun leadingBlanks(month: YearMonth): Int = month.firstDay.dayOfWeek.isoDayNumber - 1

/** Rows of the month grid. */
internal fun weekCount(month: YearMonth): Int = (leadingBlanks(month) + month.lastDay.day + 6) / 7

/** The grid row that holds [date]; a date of another month maps to the first row. */
internal fun weekIndexOf(month: YearMonth, date: LocalDate): Int =
    if (date.yearMonth != month) 0 else (leadingBlanks(month) + date.day - 1) / 7

/** After jumping to [target], today stays selected when it is in that month, else its first day. */
internal fun selectionAfterJump(target: YearMonth, today: LocalDate): LocalDate =
    if (today.yearMonth == target) today else target.firstDay
