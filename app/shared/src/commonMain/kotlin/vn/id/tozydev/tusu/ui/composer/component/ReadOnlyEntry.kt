package vn.id.tozydev.tusu.ui.composer.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import vn.id.tozydev.tusu.core.designsystem.message.message
import vn.id.tozydev.tusu.core.designsystem.theme.AppTheme
import vn.id.tozydev.tusu.domain.error.RichTextError
import vn.id.tozydev.tusu.generated.resources.Res
import vn.id.tozydev.tusu.generated.resources.composer_read_only_notice

@Composable
fun ReadOnlyEntry(text: String, error: RichTextError, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Surface(
            color = MaterialTheme.colorScheme.errorContainer,
            shape = MaterialTheme.shapes.medium,
        ) {
            Column(Modifier.padding(16.dp)) {
                Text(error.message())
                Text(stringResource(Res.string.composer_read_only_notice))
            }
        }
        SelectionContainer { Text(text, style = MaterialTheme.typography.bodyLarge) }
    }
}

@Preview
@Composable
private fun ReadOnlyEntryPreview() {
    AppTheme {
        Surface {
            ReadOnlyEntry(
                text = "Bài học hôm nay: đi chậm lại.",
                error = RichTextError.Malformed,
            )
        }
    }
}
