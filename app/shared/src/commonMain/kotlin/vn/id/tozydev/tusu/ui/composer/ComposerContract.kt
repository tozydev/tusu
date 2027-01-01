package vn.id.tozydev.tusu.ui.composer

import androidx.compose.runtime.Immutable
import vn.id.tozydev.tusu.domain.error.EntryError
import vn.id.tozydev.tusu.domain.error.RichTextError

@Immutable
data class ComposerUiState(
    val content: ComposerContent = ComposerContent.Loading,
    /** Set from a failed save until one succeeds. */
    val saveError: EntryError? = null,
    /** Set when closing failed and the user has to choose. */
    val closeError: EntryError? = null,
    val isClosed: Boolean = false,
)

sealed interface ComposerContent {
    data object Loading : ComposerContent

    data class Editor(val isNew: Boolean) : ComposerContent

    /** The stored body cannot be edited, so only its plain text is shown. */
    data class ReadOnly(val text: String, val error: RichTextError) : ComposerContent
}

sealed interface ComposerAction {
    /** Saves what is left and closes; also used to try again after a failure. */
    data object Close : ComposerAction

    data object Flush : ComposerAction

    data object RetrySave : ComposerAction

    data object DismissCloseError : ComposerAction

    data object LeaveWithoutSaving : ComposerAction
}
