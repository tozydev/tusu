package vn.id.tozydev.tusu.ui.composer

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.mohamedrejeb.richeditor.model.RichTextState
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import vn.id.tozydev.tusu.core.designsystem.theme.AppTheme
import vn.id.tozydev.tusu.domain.error.RichTextError
import vn.id.tozydev.tusu.generated.resources.Res
import vn.id.tozydev.tusu.generated.resources.action_back
import vn.id.tozydev.tusu.generated.resources.ic_arrow_back_24px
import vn.id.tozydev.tusu.ui.composer.component.CloseFailedDialog
import vn.id.tozydev.tusu.ui.composer.component.EntryEditor
import vn.id.tozydev.tusu.ui.composer.component.FormatBar
import vn.id.tozydev.tusu.ui.composer.component.HistoryButtons
import vn.id.tozydev.tusu.ui.composer.component.ReadOnlyEntry
import vn.id.tozydev.tusu.ui.composer.component.SaveFailedSnackbar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComposerScreen(
    state: ComposerUiState,
    richTextState: RichTextState,
    onAction: (ComposerAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isEditing = state.content is ComposerContent.Editor
    Scaffold(
        modifier = modifier.imePadding(),
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = {
                    IconButton(onClick = { onAction(ComposerAction.Close) }) {
                        Icon(
                            painterResource(Res.drawable.ic_arrow_back_24px),
                            contentDescription = stringResource(Res.string.action_back),
                        )
                    }
                },
                actions = {
                    if (isEditing) {
                        HistoryButtons(
                            canUndo = richTextState.history.canUndo,
                            canRedo = richTextState.history.canRedo,
                            onUndo = { richTextState.history.undo() },
                            onRedo = { richTextState.history.redo() },
                        )
                    }
                },
            )
        },
        bottomBar = { if (isEditing) FormatBar(richTextState) },
        snackbarHost = {
            SaveFailedSnackbar(
                error = state.saveError,
                onRetry = { onAction(ComposerAction.RetrySave) },
            )
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            when (val content = state.content) {
                ComposerContent.Loading -> LoadingIndicator(Modifier.align(Alignment.Center))
                is ComposerContent.Editor ->
                    EntryEditor(state = richTextState, requestFocus = content.isNew)
                is ComposerContent.ReadOnly ->
                    ReadOnlyEntry(text = content.text, error = content.error)
            }
        }
    }

    state.closeError?.let { error ->
        CloseFailedDialog(
            error = error,
            onRetry = { onAction(ComposerAction.Close) },
            onLeave = { onAction(ComposerAction.LeaveWithoutSaving) },
            onDismiss = { onAction(ComposerAction.DismissCloseError) },
        )
    }
}

@Preview
@Composable
private fun ComposerScreenEditorPreview() {
    AppTheme {
        ComposerScreen(
            state = ComposerUiState(content = ComposerContent.Editor(isNew = true)),
            richTextState = RichTextState().apply { setText("Hôm nay trời Đà Lạt se lạnh.") },
            onAction = {},
        )
    }
}

@Preview
@Composable
private fun ComposerScreenReadOnlyPreview() {
    AppTheme {
        ComposerScreen(
            state =
                ComposerUiState(
                    content =
                        ComposerContent.ReadOnly(
                            text = "Bài học hôm nay: đi chậm lại.",
                            error = RichTextError.UnsupportedVersion,
                        ),
                ),
            richTextState = RichTextState(),
            onAction = {},
        )
    }
}
