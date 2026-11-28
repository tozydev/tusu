package vn.id.tozydev.tusu.ui.feature.trash.component

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import vn.id.tozydev.tusu.generated.resources.Res
import vn.id.tozydev.tusu.generated.resources.action_cancel
import vn.id.tozydev.tusu.generated.resources.ic_delete_24px
import vn.id.tozydev.tusu.generated.resources.trash_confirm_delete_message
import vn.id.tozydev.tusu.generated.resources.trash_confirm_delete_title
import vn.id.tozydev.tusu.generated.resources.trash_delete_forever
import vn.id.tozydev.tusu.ui.theme.AppTheme

/** Asks before something is deleted for good; nothing happens until [onConfirm]. */
@Composable
fun TrashConfirmDialog(
    title: String,
    message: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                painter = painterResource(Res.drawable.ic_delete_24px),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
            )
        },
        title = { Text(title) },
        text = { Text(message) },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors =
                    ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError,
                    ),
            ) {
                Text(stringResource(Res.string.trash_delete_forever))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(Res.string.action_cancel)) }
        },
        modifier = modifier,
    )
}

@Preview
@Composable
private fun TrashConfirmDialogPreview() {
    AppTheme {
        TrashConfirmDialog(
            title = stringResource(Res.string.trash_confirm_delete_title),
            message = stringResource(Res.string.trash_confirm_delete_message),
            onConfirm = {},
            onDismiss = {},
        )
    }
}
