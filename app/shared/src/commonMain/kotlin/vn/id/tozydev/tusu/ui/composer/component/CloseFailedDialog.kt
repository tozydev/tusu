package vn.id.tozydev.tusu.ui.composer.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import vn.id.tozydev.tusu.core.designsystem.message.message
import vn.id.tozydev.tusu.core.designsystem.theme.AppTheme
import vn.id.tozydev.tusu.domain.error.EntryError
import vn.id.tozydev.tusu.generated.resources.Res
import vn.id.tozydev.tusu.generated.resources.action_retry
import vn.id.tozydev.tusu.generated.resources.composer_leave_title
import vn.id.tozydev.tusu.generated.resources.composer_leave_warning
import vn.id.tozydev.tusu.generated.resources.composer_leave_without_saving

/** Dismissing it stays on the page; leaving is only possible after reading what would be lost. */
@Composable
fun CloseFailedDialog(
    error: EntryError,
    onRetry: () -> Unit,
    onLeave: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(Res.string.composer_leave_title)) },
        text = { CloseFailedDialogContent(error) },
        confirmButton = {
            TextButton(onClick = onRetry) { Text(stringResource(Res.string.action_retry)) }
        },
        dismissButton = {
            TextButton(onClick = onLeave) {
                Text(stringResource(Res.string.composer_leave_without_saving))
            }
        },
    )
}

@Composable
private fun CloseFailedDialogContent(error: EntryError) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(error.message())
        Text(stringResource(Res.string.composer_leave_warning))
    }
}

@Preview
@Composable
private fun CloseFailedDialogContentPreview() {
    AppTheme { Surface { CloseFailedDialogContent(EntryError.StorageFailed) } }
}
