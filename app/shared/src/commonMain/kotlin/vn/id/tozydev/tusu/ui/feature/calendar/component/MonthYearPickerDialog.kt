package vn.id.tozydev.tusu.ui.feature.calendar.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlinx.datetime.YearMonth
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringArrayResource
import org.jetbrains.compose.resources.stringResource
import vn.id.tozydev.tusu.generated.resources.Res
import vn.id.tozydev.tusu.generated.resources.action_cancel
import vn.id.tozydev.tusu.generated.resources.calendar_jump_title
import vn.id.tozydev.tusu.generated.resources.calendar_next_year
import vn.id.tozydev.tusu.generated.resources.calendar_previous_year
import vn.id.tozydev.tusu.generated.resources.calendar_this_month
import vn.id.tozydev.tusu.generated.resources.date_months_short
import vn.id.tozydev.tusu.generated.resources.ic_chevron_left_24px
import vn.id.tozydev.tusu.generated.resources.ic_chevron_right_24px
import vn.id.tozydev.tusu.ui.theme.AppTheme

private const val MonthsPerRow = 4

/** Steps through years and picks a month in one tap; [current] is the month shown now. */
@Composable
fun MonthYearPickerDialog(
    current: YearMonth,
    thisMonth: YearMonth,
    onPick: (YearMonth) -> Unit,
    onDismiss: () -> Unit,
) {
    var year by rememberSaveable { mutableIntStateOf(current.year) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(Res.string.calendar_jump_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                YearStepper(year = year, onChange = { year = it })
                MonthChips(
                    year = year,
                    current = current,
                    onPick = onPick,
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onPick(thisMonth) }) {
                Text(stringResource(Res.string.calendar_this_month))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(Res.string.action_cancel)) }
        },
    )
}

@Composable
private fun YearStepper(year: Int, onChange: (Int) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = { onChange(year - 1) }) {
            Icon(
                painter = painterResource(Res.drawable.ic_chevron_left_24px),
                contentDescription = stringResource(Res.string.calendar_previous_year),
            )
        }
        Text(
            text = year.toString(),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(1f),
        )
        IconButton(onClick = { onChange(year + 1) }) {
            Icon(
                painter = painterResource(Res.drawable.ic_chevron_right_24px),
                contentDescription = stringResource(Res.string.calendar_next_year),
            )
        }
    }
}

@Composable
private fun MonthChips(year: Int, current: YearMonth, onPick: (YearMonth) -> Unit) {
    val names = stringArrayResource(Res.array.date_months_short)
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        names.chunked(MonthsPerRow).forEachIndexed { row, chunk ->
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                chunk.forEachIndexed { column, name ->
                    val month = YearMonth(year, row * MonthsPerRow + column + 1)
                    FilterChip(
                        selected = month == current,
                        onClick = { onPick(month) },
                        label = {
                            Text(
                                name,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun MonthYearPickerDialogPreview() {
    AppTheme {
        MonthYearPickerDialog(
            current = YearMonth(2026, 11),
            thisMonth = YearMonth(2026, 11),
            onPick = {},
            onDismiss = {},
        )
    }
}
