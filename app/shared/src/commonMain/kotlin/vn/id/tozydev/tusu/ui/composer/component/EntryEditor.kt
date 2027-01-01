package vn.id.tozydev.tusu.ui.composer.component

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import com.mohamedrejeb.richeditor.model.RichTextState
import com.mohamedrejeb.richeditor.ui.material3.RichTextEditor
import com.mohamedrejeb.richeditor.ui.material3.RichTextEditorDefaults
import org.jetbrains.compose.resources.stringResource
import vn.id.tozydev.tusu.core.designsystem.theme.AppTheme
import vn.id.tozydev.tusu.generated.resources.Res
import vn.id.tozydev.tusu.generated.resources.composer_placeholder_feeling

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EntryEditor(state: RichTextState, requestFocus: Boolean, modifier: Modifier = Modifier) {
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(requestFocus) {
        if (requestFocus) focusRequester.requestFocus()
    }
    RichTextEditor(
        state = state,
        modifier = modifier.fillMaxSize().focusRequester(focusRequester),
        textStyle = MaterialTheme.typography.bodyLarge,
        placeholder = { Text(stringResource(Res.string.composer_placeholder_feeling)) },
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
        colors =
            RichTextEditorDefaults.richTextEditorColors(
                containerColor = Color.Transparent,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
            ),
    )
}

@Preview
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EntryEditorPreview() {
    AppTheme {
        EntryEditor(
            state = RichTextState().apply { setText("Chiều nay đi dạo quanh hồ Xuân Hương.") },
            requestFocus = false,
        )
    }
}
