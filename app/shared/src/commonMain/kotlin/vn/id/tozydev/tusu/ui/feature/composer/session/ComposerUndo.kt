package vn.id.tozydev.tusu.ui.feature.composer.session

import com.mohamedrejeb.richeditor.annotation.ExperimentalRichTextApi
import com.mohamedrejeb.richeditor.json.setJson
import com.mohamedrejeb.richeditor.json.toJson
import kotlin.time.Duration.Companion.seconds
import kotlin.uuid.Uuid
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import vn.id.tozydev.tusu.ui.feature.composer.ComposerHistory
import vn.id.tozydev.tusu.ui.feature.composer.ComposerSnapshot

/**
 * Undo and Redo of one session: text, emoji, labels, place and media go back together, one step at
 * a time. A burst of keystrokes is one step.
 */
@OptIn(ExperimentalRichTextApi::class)
internal class ComposerUndo(
    private val session: ComposerSession,
    private val restoreLabels: (EntryTarget, Set<Uuid>) -> Unit,
    private val restoreMedia: (entryId: Uuid, mediaIds: Set<Uuid>) -> Unit,
) {
    private val history = ComposerHistory()

    /** The body as of the last text change, the "before" state of the next typing step. */
    private var lastBody = ""

    /** Running while the user keeps typing; changes until it ends join the same step. */
    private var typingStep: Job? = null

    /** True while Undo or Redo puts a state back, so that is not recorded as a new step. */
    private var restoring = false

    /** Takes the current text as the start of history, when the session's content is loaded. */
    fun resetBaseline() {
        lastBody = session.richTextState.toJson()
    }

    fun onTextChanged() {
        if (session.editable && !restoring) recordTyping()
    }

    fun undo() {
        val current = snapshot() ?: return
        history.undo(current)?.let(::restore)
    }

    fun redo() {
        val current = snapshot() ?: return
        history.redo(current)?.let(::restore)
    }

    /** Records the state before a change that is not typing; it also ends a typing step. */
    fun recordStep() {
        if (restoring) return
        endTypingStep()
        snapshot()?.let(::record)
    }

    /**
     * Opens a typing step on the first change after a pause and keeps it open while changes keep
     * coming, so a burst of keystrokes is undone at once.
     */
    private fun recordTyping() {
        val body = session.richTextState.toJson()
        if (body == lastBody) return
        if (typingStep == null) snapshot(body = lastBody)?.let(::record)
        lastBody = body
        typingStep?.cancel()
        typingStep =
            session.scope.launch {
                delay(TYPING_PAUSE)
                typingStep = null
            }
    }

    private fun record(before: ComposerSnapshot) {
        history.record(before)
        publish()
    }

    private fun endTypingStep() {
        typingStep?.cancel()
        typingStep = null
    }

    private fun publish() {
        session.update { it.copy(canUndo = history.canUndo, canRedo = history.canRedo) }
    }

    private fun snapshot(body: String = session.richTextState.toJson()): ComposerSnapshot? {
        val target = session.editableTarget() ?: return null
        val state = session.uiState.value
        return ComposerSnapshot(
            body = body,
            emoji = target.emoji,
            labelIds = target.labelIds,
            location = target.location,
            mediaIds = (state.photos + state.voices).map { it.id }.toSet(),
        )
    }

    /** Puts [snapshot] back and saves it like any other edit. */
    private fun restore(snapshot: ComposerSnapshot) {
        val target = session.target ?: return
        endTypingStep()
        restoring = true
        try {
            val richText = session.richTextState
            if (snapshot.body != richText.toJson()) {
                richText.setJson(snapshot.body)
                session.markdownShortcuts.sync()
            }
            lastBody = snapshot.body
            target.emoji = snapshot.emoji
            target.location = snapshot.location
            val labelsChanged = target.labelIds != snapshot.labelIds
            target.labelIds = snapshot.labelIds
            session.update {
                it.copy(
                    emoji = snapshot.emoji,
                    location = snapshot.location,
                    selectedLabelIds = snapshot.labelIds,
                )
            }
            if (labelsChanged) restoreLabels(target, snapshot.labelIds)
            restoreMedia(target.id, snapshot.mediaIds)
            session.syncDraft()
        } finally {
            restoring = false
        }
        publish()
    }

    private companion object {
        /** A pause this long ends a typing step. */
        val TYPING_PAUSE = 1.seconds
    }
}
