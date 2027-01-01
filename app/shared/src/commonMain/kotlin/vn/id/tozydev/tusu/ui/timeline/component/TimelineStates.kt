package vn.id.tozydev.tusu.ui.timeline.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import vn.id.tozydev.tusu.core.designsystem.theme.AppTheme
import vn.id.tozydev.tusu.generated.resources.Res
import vn.id.tozydev.tusu.generated.resources.action_retry
import vn.id.tozydev.tusu.generated.resources.timeline_append_error
import vn.id.tozydev.tusu.generated.resources.timeline_empty_action
import vn.id.tozydev.tusu.generated.resources.timeline_empty_description
import vn.id.tozydev.tusu.generated.resources.timeline_empty_title
import vn.id.tozydev.tusu.generated.resources.timeline_load_error_description
import vn.id.tozydev.tusu.generated.resources.timeline_load_error_title

@Composable
fun TimelineEmpty(onNewEntry: () -> Unit, modifier: Modifier = Modifier) {
    TimelineMessage(
        title = stringResource(Res.string.timeline_empty_title),
        description = stringResource(Res.string.timeline_empty_description),
        action = stringResource(Res.string.timeline_empty_action),
        onAction = onNewEntry,
        modifier = modifier,
    )
}

@Composable
fun TimelineLoadError(onRetry: () -> Unit, modifier: Modifier = Modifier) {
    TimelineMessage(
        title = stringResource(Res.string.timeline_load_error_title),
        description = stringResource(Res.string.timeline_load_error_description),
        action = stringResource(Res.string.action_retry),
        onAction = onRetry,
        modifier = modifier,
    )
}

@Composable
fun TimelineAppendError(onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(stringResource(Res.string.timeline_append_error), textAlign = TextAlign.Center)
        TextButton(onClick = onRetry) { Text(stringResource(Res.string.action_retry)) }
    }
}

@Composable
private fun TimelineMessage(
    title: String,
    description: String,
    action: String,
    onAction: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxSize().padding(32.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
        )
        Text(
            text = description,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Button(onClick = onAction) { Text(action) }
    }
}

@Preview
@Composable
private fun TimelineEmptyPreview() {
    AppTheme { Surface { TimelineEmpty(onNewEntry = {}) } }
}

@Preview
@Composable
private fun TimelineLoadErrorPreview() {
    AppTheme { Surface { TimelineLoadError(onRetry = {}) } }
}

@Preview
@Composable
private fun TimelineAppendErrorPreview() {
    AppTheme { Surface { TimelineAppendError(onRetry = {}) } }
}
