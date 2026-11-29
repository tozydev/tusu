package vn.id.tozydev.tusu.ui.component.datetime

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import kotlinx.datetime.LocalTime
import org.jetbrains.compose.resources.stringResource
import vn.id.tozydev.tusu.generated.resources.Res
import vn.id.tozydev.tusu.generated.resources.time_picker_entry_time
import vn.id.tozydev.tusu.generated.resources.time_picker_now
import vn.id.tozydev.tusu.ui.component.text
import vn.id.tozydev.tusu.ui.theme.AppTheme

/**
 * Picks the time of an entry on the Material clock, in the design's frame: a label on top, "Now" on
 * the left of the actions and a filled Done. [now] is the time "Now" jumps to.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EntryTimePickerDialog(
    initial: LocalTime,
    now: LocalTime,
    onConfirm: (LocalTime) -> Unit,
    onDismiss: () -> Unit,
) {
    val state =
        rememberTimePickerState(
            initialHour = initial.hour,
            initialMinute = initial.minute,
            is24Hour = true,
        )
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
        ) {
            Column(
                Modifier.padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = stringResource(Res.string.time_picker_entry_time),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.align(Alignment.Start).padding(start = 8.dp),
                )
                TimePicker(state = state)
                DialogActions(
                    onDismiss = onDismiss,
                    onConfirm = { onConfirm(LocalTime(state.hour, state.minute)) },
                    leading = {
                        TextButton(onClick = { onConfirm(now) }) {
                            Text(stringResource(Res.string.time_picker_now))
                        }
                    },
                )
            }
        }
    }
}

@Preview
@Composable
private fun EntryTimePickerDialogPreview() {
    AppTheme {
        EntryTimePickerDialog(
            initial = LocalTime(13, 42),
            now = LocalTime(14, 0),
            onConfirm = {},
            onDismiss = {},
        )
    }
}
