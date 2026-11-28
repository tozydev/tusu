package vn.id.tozydev.tusu.ui.feature.settings.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import org.jetbrains.compose.resources.stringResource
import vn.id.tozydev.tusu.domain.model.PIN_LENGTH
import vn.id.tozydev.tusu.generated.resources.Res
import vn.id.tozydev.tusu.generated.resources.action_cancel
import vn.id.tozydev.tusu.generated.resources.pin_confirm_title
import vn.id.tozydev.tusu.generated.resources.pin_current_title
import vn.id.tozydev.tusu.generated.resources.pin_new_title
import vn.id.tozydev.tusu.ui.component.PinDots
import vn.id.tozydev.tusu.ui.component.PinPad
import vn.id.tozydev.tusu.ui.feature.settings.PinFlow
import vn.id.tozydev.tusu.ui.feature.settings.PinPurpose
import vn.id.tozydev.tusu.ui.feature.settings.PinStep
import vn.id.tozydev.tusu.ui.format.asString
import vn.id.tozydev.tusu.ui.theme.AppTheme

/** Full-screen PIN entry for setting, confirming or checking the app lock PIN. */
@Composable
fun PinDialog(
    flow: PinFlow,
    onDigit: (Char) -> Unit,
    onDelete: () -> Unit,
    onCancel: () -> Unit,
) {
    Dialog(
        onDismissRequest = onCancel,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        PinDialogContent(flow, onDigit, onDelete, onCancel)
    }
}

@Composable
private fun PinDialogContent(
    flow: PinFlow,
    onDigit: (Char) -> Unit,
    onDelete: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxSize().safeDrawingPadding().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterVertically),
        ) {
            Text(
                text = stringResource(flow.step.title),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
            )
            PinDots(filled = flow.entered.length, length = PIN_LENGTH, isError = flow.error != null)
            Text(
                text = flow.error?.asString().orEmpty(),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
                textAlign = TextAlign.Center,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            )
            PinPad(onDigit = onDigit, onDelete = onDelete, enabled = !flow.isWorking)
            TextButton(onClick = onCancel) { Text(stringResource(Res.string.action_cancel)) }
        }
    }
}

private val PinStep.title
    get() =
        when (this) {
            PinStep.CURRENT -> Res.string.pin_current_title
            PinStep.NEW -> Res.string.pin_new_title
            PinStep.CONFIRM -> Res.string.pin_confirm_title
        }

@Preview
@Composable
private fun PinDialogContentPreview() {
    AppTheme {
        PinDialogContent(
            flow = PinFlow(PinPurpose.ENABLE, PinStep.NEW, entered = "12"),
            onDigit = {},
            onDelete = {},
            onCancel = {},
        )
    }
}
