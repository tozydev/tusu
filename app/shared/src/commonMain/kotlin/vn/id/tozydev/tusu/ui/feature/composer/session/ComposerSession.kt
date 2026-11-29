package vn.id.tozydev.tusu.ui.feature.composer.session

import com.mohamedrejeb.richeditor.annotation.ExperimentalRichTextApi
import com.mohamedrejeb.richeditor.json.MalformedRichTextJsonException
import com.mohamedrejeb.richeditor.json.UnsupportedRichTextJsonVersionException
import com.mohamedrejeb.richeditor.json.setJson
import com.mohamedrejeb.richeditor.json.toJson
import com.mohamedrejeb.richeditor.model.RichTextState
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import vn.id.tozydev.tusu.domain.error.EntryError
import vn.id.tozydev.tusu.domain.model.EntryDraft
import vn.id.tozydev.tusu.domain.repository.EntryRepository
import vn.id.tozydev.tusu.ui.feature.composer.ComposerUiState
import vn.id.tozydev.tusu.ui.feature.composer.MarkdownShortcuts
import vn.id.tozydev.tusu.ui.feature.composer.SaveIndicator
import vn.id.tozydev.tusu.ui.format.UiText
import vn.id.tozydev.tusu.ui.format.toUiText
import vn.id.tozydev.tusu.ui.message.AppMessages
import vn.id.tozydev.tusu.ui.message.UiMessage
import vn.id.tozydev.tusu.util.AutoSaver
import vn.id.tozydev.tusu.util.SaveState

/**
 * What every part of one composer session shares: the entry being written, its draft and auto-save,
 * the UI state and the work that closing the session waits for.
 */
@OptIn(ExperimentalRichTextApi::class)
internal class ComposerSession(
    val richTextState: RichTextState,
    val markdownShortcuts: MarkdownShortcuts,
    val appScope: CoroutineScope,
    entryRepository: EntryRepository,
    private val appMessages: AppMessages,
) {
    val uiState = MutableStateFlow(ComposerUiState())

    // Not viewModelScope: clearing the screen cancels that scope, and the last keystrokes must
    // still be written after it. Every session coroutine runs here, never on Dispatchers.Main.
    val scope =
        CoroutineScope(appScope.coroutineContext + SupervisorJob(appScope.coroutineContext[Job]))

    val autoSaver = AutoSaver<EntryDraft, EntryError>(scope = scope, save = entryRepository::save)

    val media = SessionMediaLedger()

    var target: EntryTarget? = null
        private set

    /** False until the body is loaded; a read-only or missing entry never becomes editable. */
    var editable = false
        private set

    /** True once anything of this session was written or is about to be. */
    var submitted = false

    /** The last draft written, or the baseline the session started from. */
    var lastDraft: EntryDraft? = null
        private set

    /** Runs after each draft is submitted; the labels use it to follow #hashtags. */
    var onDraftSubmitted: (EntryTarget) -> Unit = {}

    /** Work that closing the session joins before it decides what the session kept. */
    private val work = mutableListOf<Job>()

    init {
        scope.launch {
            autoSaver.state.collectLatest { state ->
                setSaveIndicator(state.toIndicator())
                if (state == SaveState.Saved) {
                    delay(SAVED_INDICATOR_DURATION)
                    setSaveIndicator(SaveIndicator.Hidden)
                }
            }
        }
    }

    /** The target, but only while the user may edit it. */
    fun editableTarget(): EntryTarget? = target?.takeIf { editable }

    fun attach(target: EntryTarget) {
        this.target = target
    }

    /** Lets the user edit; the content now is the baseline, so it does not count as an edit. */
    fun makeEditable(target: EntryTarget) {
        lastDraft = draftOf(target)
        editable = true
    }

    /** False when this version cannot read the stored JSON. */
    fun loadBody(body: String): Boolean {
        if (body.isBlank()) return true
        return try {
            richTextState.setJson(body)
            // The loaded text is not something typed, so it must not trigger a shortcut.
            markdownShortcuts.sync()
            true
        } catch (e: MalformedRichTextJsonException) {
            false
        } catch (e: UnsupportedRichTextJsonVersionException) {
            false
        }
    }

    fun update(transform: (ComposerUiState) -> ComposerUiState) = uiState.update(transform)

    fun post(text: UiText) = appMessages.post(UiMessage(text))

    fun post(message: UiMessage) = appMessages.post(message)

    /** Starts [block] on the app scope and remembers it, so closing the session waits for it. */
    fun track(block: suspend () -> Unit): Job = appScope.launch { block() }.also { work += it }

    suspend fun awaitWork() = work.toList().joinAll()

    /** The draft the session currently describes. */
    fun draftOf(target: EntryTarget): EntryDraft =
        EntryDraft(
            id = target.id,
            body = richTextState.toJson(),
            emoji = target.emoji,
            occurredAt = target.occurredAt,
            timeZone = target.timeZone,
            location = target.location,
        )

    /** Submits the current draft when it differs from the last one written or the baseline. */
    fun syncDraft() {
        val target = editableTarget() ?: return
        val draft = draftOf(target)
        if (draft == lastDraft) return
        // A new entry is written once it has text; an existing one is always written when edited.
        val persisted = target.original != null || submitted
        if (!persisted && richTextState.annotatedString.text.isBlank()) return
        lastDraft = draft
        submitted = true
        autoSaver.submit(draft)
        onDraftSubmitted(target)
    }

    /**
     * Marks the session as written and, for a new entry not written yet, submits its draft even
     * with blank text, since media and labels need its row. True when this call submitted it.
     */
    fun claimRow(target: EntryTarget): Boolean {
        val isNewEntry = target.original == null && !submitted
        if (isNewEntry) {
            val draft = draftOf(target)
            lastDraft = draft
            autoSaver.submit(draft)
        }
        submitted = true
        return isNewEntry
    }

    /** Waits until the entry is written; false, with the error posted, when the write failed. */
    suspend fun awaitEntryWritten(): Boolean {
        autoSaver.flush()
        autoSaver.awaitIdle()
        val state = autoSaver.state.value
        if (state is SaveState.Failed) {
            post(state.error.toUiText())
            return false
        }
        return true
    }

    private fun setSaveIndicator(indicator: SaveIndicator) {
        uiState.update { it.copy(saveIndicator = indicator) }
    }

    private fun SaveState<EntryError>.toIndicator(): SaveIndicator =
        when (this) {
            SaveState.Idle -> SaveIndicator.Hidden
            SaveState.Pending,
            SaveState.Saving -> SaveIndicator.Saving
            SaveState.Saved -> SaveIndicator.Saved
            is SaveState.Failed -> SaveIndicator.Failed(error.toUiText())
        }

    private companion object {
        val SAVED_INDICATOR_DURATION = 1500.milliseconds
    }
}
