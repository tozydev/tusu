package vn.id.tozydev.tusu.ui.component.datetime

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.YearMonth
import kotlinx.datetime.minus
import kotlinx.datetime.number
import kotlinx.datetime.plus
import kotlinx.datetime.yearMonth
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringArrayResource
import org.jetbrains.compose.resources.stringResource
import vn.id.tozydev.tusu.generated.resources.Res
import vn.id.tozydev.tusu.generated.resources.action_cancel
import vn.id.tozydev.tusu.generated.resources.action_done
import vn.id.tozydev.tusu.generated.resources.calendar_next_month
import vn.id.tozydev.tusu.generated.resources.calendar_previous_month
import vn.id.tozydev.tusu.generated.resources.calendar_weekdays_narrow
import vn.id.tozydev.tusu.generated.resources.date_picker_day_before
import vn.id.tozydev.tusu.generated.resources.date_picker_entry_day
import vn.id.tozydev.tusu.generated.resources.date_picker_future
import vn.id.tozydev.tusu.generated.resources.date_picker_last_week
import vn.id.tozydev.tusu.generated.resources.date_today
import vn.id.tozydev.tusu.generated.resources.date_yesterday
import vn.id.tozydev.tusu.generated.resources.ic_chevron_left_24px
import vn.id.tozydev.tusu.generated.resources.ic_chevron_right_24px
import vn.id.tozydev.tusu.ui.component.emoji.EmojiBadgeShape
import vn.id.tozydev.tusu.ui.component.text
import vn.id.tozydev.tusu.ui.format.LocalAppDateTimeFormatter
import vn.id.tozydev.tusu.ui.format.ProvideAppDateTimeFormatter
import vn.id.tozydev.tusu.ui.theme.AppTheme

/**
 * Picks the day of an entry: quick chips for the last few days, then a month grid where the chosen
 * day sits in a cookie and today has a ring. Days after [today] cannot be picked, since an entry
 * records something that happened. [onConfirm] gets the chosen day.
 */
@Composable
fun EntryDatePickerDialog(
    initial: LocalDate,
    today: LocalDate,
    onConfirm: (LocalDate) -> Unit,
    onDismiss: () -> Unit,
) {
    var selected by rememberSaveable { mutableStateOf(initial.toEpochDays()) }
    var shownMonth by rememberSaveable { mutableStateOf(initial.yearMonth.toString()) }
    val date = LocalDate.fromEpochDays(selected)
    val month = YearMonth.parse(shownMonth)
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
        ) {
            Column(
                Modifier.padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                PickerHeading(
                    label = stringResource(Res.string.date_picker_entry_day),
                    value = bigDate(date, today),
                )
                QuickDays(
                    today = today,
                    selected = date,
                    onPick = {
                        selected = it.toEpochDays()
                        shownMonth = it.yearMonth.toString()
                    },
                )
                MonthSwitcher(
                    month = month,
                    canGoForward = month < today.yearMonth,
                    onMonthChange = { shownMonth = it.toString() },
                )
                MonthDays(
                    month = month,
                    today = today,
                    selected = date,
                    onPick = { selected = it.toEpochDays() },
                )
                DialogActions(onDismiss = onDismiss, onConfirm = { onConfirm(date) })
            }
        }
    }
}

@Composable
private fun bigDate(date: LocalDate, today: LocalDate): String {
    val formatter = LocalAppDateTimeFormatter.current
    val day = formatter.longDay(date)
    // The long day starts with the weekday; today reads better as "Today" in its place.
    return if (date == today)
        "${stringResource(Res.string.date_today)}, ${day.substringAfter(", ")}"
    else day
}

/** A small [label] over a big [value]; shared by the date and the time picker. */
@Composable
internal fun PickerHeading(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier.padding(horizontal = 8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium,
            letterSpacing = (-0.5).sp,
        )
    }
}

private class QuickDay(val label: StringResource, val daysAgo: Int)

private val QuickDays =
    listOf(
        QuickDay(Res.string.date_today, 0),
        QuickDay(Res.string.date_yesterday, 1),
        QuickDay(Res.string.date_picker_day_before, 2),
        QuickDay(Res.string.date_picker_last_week, 7),
    )

@Composable
private fun QuickDays(today: LocalDate, selected: LocalDate, onPick: (LocalDate) -> Unit) {
    Row(
        Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        QuickDays.forEach { quick ->
            val day = today.minus(DatePeriod(days = quick.daysAgo))
            val on = day == selected
            val corner by animateDpAsState(if (on) 18.dp else 10.dp)
            val colors = MaterialTheme.colorScheme
            Surface(
                onClick = { onPick(day) },
                shape = RoundedCornerShape(corner),
                color = if (on) colors.primary else colors.surfaceContainerLowest,
                contentColor = if (on) colors.onPrimary else colors.onSurface,
                border = if (on) null else BorderStroke(1.dp, colors.outlineVariant),
                modifier = Modifier.height(36.dp).semantics { this.selected = on },
            ) {
                Box(Modifier.padding(horizontal = 14.dp), contentAlignment = Alignment.Center) {
                    Text(stringResource(quick.label), style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun MonthSwitcher(
    month: YearMonth,
    canGoForward: Boolean,
    onMonthChange: (YearMonth) -> Unit,
) {
    Row(Modifier.padding(start = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = LocalAppDateTimeFormatter.current.monthTitle(month.firstDay),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.weight(1f),
        )
        IconButton(onClick = { onMonthChange(month.plus(-1, DateTimeUnit.MONTH)) }) {
            Icon(
                painterResource(Res.drawable.ic_chevron_left_24px),
                contentDescription = stringResource(Res.string.calendar_previous_month),
            )
        }
        IconButton(
            onClick = { onMonthChange(month.plus(1, DateTimeUnit.MONTH)) },
            enabled = canGoForward,
        ) {
            Icon(
                painterResource(Res.drawable.ic_chevron_right_24px),
                contentDescription = stringResource(Res.string.calendar_next_month),
            )
        }
    }
}

@Composable
private fun MonthDays(
    month: YearMonth,
    today: LocalDate,
    selected: LocalDate,
    onPick: (LocalDate) -> Unit,
) {
    val blanks = month.firstDay.dayOfWeek.ordinal
    val count = month.lastDay.day
    val rows = (blanks + count + 6) / 7
    Column {
        Row(Modifier.fillMaxWidth()) {
            stringArrayResource(Res.array.calendar_weekdays_narrow).forEach {
                Text(
                    text = it,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f).padding(vertical = 4.dp),
                )
            }
        }
        repeat(rows) { row ->
            Row(Modifier.fillMaxWidth()) {
                repeat(7) { column ->
                    val day = row * 7 + column - blanks + 1
                    Box(Modifier.weight(1f).height(44.dp), contentAlignment = Alignment.Center) {
                        if (day in 1..count) {
                            val date = LocalDate(month.year, month.month.number, day)
                            DayButton(date, date == selected, date == today, date > today, onPick)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DayButton(
    date: LocalDate,
    selected: Boolean,
    isToday: Boolean,
    future: Boolean,
    onPick: (LocalDate) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val shape = if (selected) EmojiBadgeShape else CircleShape
    val dayText = date.day.toString()
    val label = if (future) stringResource(Res.string.date_picker_future, dayText) else dayText
    Box(
        Modifier.size(40.dp)
            .clip(shape)
            .background(if (selected) colors.primary else Color.Transparent)
            .then(
                if (isToday && !selected) Modifier.border(1.5.dp, colors.primary, shape)
                else Modifier,
            )
            .semantics {
                contentDescription = label
                this.selected = selected
            }
            .clickable(enabled = !future, role = Role.Button) { onPick(date) },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = dayText,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (selected || isToday) FontWeight.ExtraBold else FontWeight.Medium,
            color =
                when {
                    selected -> colors.onPrimary
                    future -> colors.onSurface.copy(alpha = 0.38f)
                    else -> colors.onSurface
                },
        )
    }
}

/** Cancel as text and Done as a filled pill, right-aligned; shared by both pickers. */
@Composable
internal fun DialogActions(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
    leading: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier.fillMaxWidth().padding(top = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        leading?.invoke()
        Box(Modifier.weight(1f))
        TextButton(onClick = onDismiss) { Text(stringResource(Res.string.action_cancel)) }
        Button(onClick = onConfirm) { Text(stringResource(Res.string.action_done)) }
    }
}

@Preview
@Composable
private fun EntryDatePickerDialogPreview() {
    AppTheme {
        ProvideAppDateTimeFormatter {
            EntryDatePickerDialog(
                initial = LocalDate(2026, 11, 12),
                today = LocalDate(2026, 11, 12),
                onConfirm = {},
                onDismiss = {},
            )
        }
    }
}
