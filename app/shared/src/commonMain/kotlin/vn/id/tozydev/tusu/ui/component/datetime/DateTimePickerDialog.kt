package vn.id.tozydev.tusu.ui.component.datetime

import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.Preview
import kotlin.time.Clock
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import vn.id.tozydev.tusu.ui.format.ProvideAppDateTimeFormatter
import vn.id.tozydev.tusu.ui.theme.AppTheme

/**
 * Picks a date, then a time. [onConfirm] gets the chosen local date-time; the caller decides the
 * time zone. [onDismiss] is called when either step is cancelled.
 */
@Composable
fun DateTimePickerDialog(
    initial: LocalDateTime,
    onConfirm: (LocalDateTime) -> Unit,
    onDismiss: () -> Unit,
) {
    val now = rememberNow()
    // Stored as epoch days so the chosen date survives rotation.
    var pickedDay by rememberSaveable { mutableStateOf<Long?>(null) }
    val pickedDate = pickedDay?.let { LocalDate.fromEpochDays(it) }
    if (pickedDate == null) {
        EntryDatePickerDialog(
            initial = initial.date,
            today = now.date,
            onConfirm = { pickedDay = it.toEpochDays() },
            onDismiss = onDismiss,
        )
    } else {
        EntryTimePickerDialog(
            initial = initial.time,
            now = now.time,
            onConfirm = { time -> onConfirm(LocalDateTime(pickedDate, time)) },
            onDismiss = onDismiss,
        )
    }
}

/** The local date-time when the picker opened; it does not tick while the dialog is up. */
@Composable
internal fun rememberNow(): LocalDateTime = remember {
    Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
}

@Preview
@Composable
private fun DateTimePickerDialogPreview() {
    AppTheme {
        ProvideAppDateTimeFormatter {
            Surface {
                DateTimePickerDialog(
                    initial = LocalDateTime(2026, 11, 15, 9, 30),
                    onConfirm = {},
                    onDismiss = {},
                )
            }
        }
    }
}
