package vn.id.tozydev.tusu.ui.feature.composer.session

import kotlin.time.Duration.Companion.seconds
import kotlin.uuid.Uuid
import kotlinx.coroutines.launch
import vn.id.tozydev.tusu.domain.error.EntryError
import vn.id.tozydev.tusu.domain.error.Outcome
import vn.id.tozydev.tusu.domain.model.EntryDraft
import vn.id.tozydev.tusu.domain.repository.EntryRepository
import vn.id.tozydev.tusu.generated.resources.Res
import vn.id.tozydev.tusu.generated.resources.action_undo
import vn.id.tozydev.tusu.generated.resources.composer_empty_trashed
import vn.id.tozydev.tusu.generated.resources.composer_saved_message
import vn.id.tozydev.tusu.ui.format.UiText
import vn.id.tozydev.tusu.ui.format.toUiText
import vn.id.tozydev.tusu.ui.message.UiMessage
import vn.id.tozydev.tusu.ui.message.UiMessageAction
import vn.id.tozydev.tusu.util.SaveState

/**
 * What closing a session does: an entry left empty is dropped or trashed, anything else is kept,
 * and either way the user gets Undo for the whole session.
 */
internal class ComposerSessionEnd(
    private val session: ComposerSession,
    private val entryRepository: EntryRepository,
    private val media: ComposerMedia,
) {
    /** Waits for the session's pending work, then applies the empty-entry rule. */
    suspend fun close(textIsBlank: Boolean) {
        // Media work ends first, so what it adds or removes counts as this session's changes.
        session.awaitWork()
        session.autoSaver.awaitIdle()
        val target = session.target ?: return
        // Nothing typed or changed means nothing to save, delete or report.
        if (!session.editable || !session.submitted) return
        if (session.autoSaver.state.value is SaveState.Failed) {
            // The editor is going away, so retry once before the content would be lost.
            val draft = session.lastDraft ?: return
            if (!succeeded(entryRepository.save(draft))) return
        }
        val changes = session.media.changes()
        val original = target.original
        when {
            !textIsBlank || media.hasLive(target.id) -> offerUndo(target, changes)
            original == null -> succeeded(entryRepository.deletePermanently(target.id))
            else -> {
                if (succeeded(entryRepository.moveToTrash(target.id))) {
                    offerRestore(target.id, original, changes)
                }
            }
        }
    }

    private fun offerUndo(target: EntryTarget, changes: MediaChanges) {
        post(UiText.of(Res.string.composer_saved_message)) { undoSession(target, changes) }
    }

    private fun offerRestore(id: Uuid, original: EntryDraft, changes: MediaChanges) {
        post(UiText.of(Res.string.composer_empty_trashed)) {
            succeeded(entryRepository.save(original))
            succeeded(entryRepository.restoreFromTrash(id))
            media.revert(changes)
        }
    }

    private fun post(text: UiText, undo: suspend () -> Unit) {
        session.post(
            UiMessage(
                text = text,
                action =
                    UiMessageAction(label = UiText.of(Res.string.action_undo)) {
                        session.appScope.launch { undo() }
                    },
                timeout = UNDO_DURATION,
            ),
        )
    }

    /**
     * New entry: moved to the trash. Existing entry: the content, labels and media it had when the
     * composer opened.
     */
    private suspend fun undoSession(target: EntryTarget, changes: MediaChanges) {
        val original = target.original
        if (original == null) {
            succeeded(entryRepository.moveToTrash(target.id))
            return
        }
        succeeded(entryRepository.save(original))
        if (target.labelIds != target.originalLabelIds) {
            succeeded(entryRepository.setLabels(target.id, target.originalLabelIds))
        }
        media.revert(changes)
    }

    /** Posts the error of a failed [outcome] so the user sees it; returns true on success. */
    private fun succeeded(outcome: Outcome<Unit, EntryError>): Boolean =
        when (outcome) {
            is Outcome.Success -> true
            is Outcome.Failure -> {
                session.post(outcome.error.toUiText())
                false
            }
        }

    private companion object {
        val UNDO_DURATION = 5.seconds
    }
}
