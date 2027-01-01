package vn.id.tozydev.tusu.ui.composer

import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.github.michaelbull.result.andThen
import com.github.michaelbull.result.fold
import com.mohamedrejeb.richeditor.annotation.ExperimentalRichTextApi
import com.mohamedrejeb.richeditor.json.toJson
import com.mohamedrejeb.richeditor.model.RichTextFeature
import com.mohamedrejeb.richeditor.model.RichTextState
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metrox.viewmodel.ManualViewModelAssistedFactory
import dev.zacsweers.metrox.viewmodel.ManualViewModelAssistedFactoryKey
import kotlin.time.Clock
import kotlin.uuid.Uuid
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZoneContext
import vn.id.tozydev.tusu.core.richtext.load
import vn.id.tozydev.tusu.core.util.AutoSaver
import vn.id.tozydev.tusu.core.util.SaveState
import vn.id.tozydev.tusu.domain.error.EntryError
import vn.id.tozydev.tusu.domain.model.Entry
import vn.id.tozydev.tusu.domain.model.EntryDraft
import vn.id.tozydev.tusu.domain.repository.EntryRepository

/**
 * Edits one page and saves it as the user types; an id with no stored entry is a new page. With
 * [startsBlank] the id is known to be unused, so the editor opens without looking it up.
 */
@OptIn(ExperimentalRichTextApi::class)
@AssistedInject
class ComposerViewModel(
    @Assisted private val entryId: Uuid,
    @Assisted startsBlank: Boolean,
    private val entryRepository: EntryRepository,
    private val clock: Clock,
    private val timeZoneContext: TimeZoneContext,
    private val appScope: CoroutineScope,
) : ViewModel() {
    val richTextState =
        RichTextState().apply {
            config.features =
                RichTextFeature.All -
                    setOf(
                        RichTextFeature.Table,
                        RichTextFeature.Math,
                        RichTextFeature.Divider,
                        RichTextFeature.CodeBlock,
                        RichTextFeature.Image,
                    )
            config.listTypingShortcutsEnabled = false
            config.autoLinkEnabled = false
        }

    // A child of the app scope, so the last write is not cancelled together with this ViewModel.
    private val saverScope =
        CoroutineScope(
            appScope.coroutineContext + SupervisorJob(appScope.coroutineContext[Job]),
        )
    private val saver = AutoSaver<EntryDraft, EntryError>(saverScope) { entryRepository.save(it) }

    private val state = MutableStateFlow(ComposerUiState())
    val uiState: StateFlow<ComposerUiState> = state.asStateFlow()

    // Null until the editor holds the page, and for a read-only page: nothing may be written then.
    private var session: Session? = null
    private var closing = false

    init {
        viewModelScope.launch {
            saver.state.collect { saveState ->
                // Typing after a failure must not hide it; only a successful save does.
                when (saveState) {
                    is SaveState.Failed -> state.update { it.copy(saveError = saveState.error) }
                    SaveState.Saved -> state.update { it.copy(saveError = null) }
                    else -> Unit
                }
            }
        }
        if (startsBlank) {
            open(null)
        } else {
            viewModelScope.launch { open(entryRepository.observe(entryId).first()) }
        }
    }

    fun onAction(action: ComposerAction) {
        when (action) {
            ComposerAction.Close -> close()
            ComposerAction.Flush -> {
                submitIfChanged()
                saver.flush()
                saver.retry()
            }
            ComposerAction.RetrySave -> saver.retry()
            ComposerAction.DismissCloseError -> state.update { it.copy(closeError = null) }
            ComposerAction.LeaveWithoutSaving -> {
                saverScope.cancel()
                finish()
            }
        }
    }

    private fun open(entry: Entry?) {
        if (entry != null) {
            richTextState
                .load(entry.body)
                .fold(
                    success = {},
                    failure = { error ->
                        state.update {
                            it.copy(content = ComposerContent.ReadOnly(entry.textPlain, error))
                        }
                        return
                    },
                )
        }
        val loadedBody = richTextState.toJson()
        session =
            Session(
                draft =
                    EntryDraft(
                        id = entryId,
                        body = loadedBody,
                        emoji = entry?.emoji,
                        occurredAt = entry?.occurredAt ?: clock.now(),
                        timeZone = entry?.timeZone ?: timeZoneContext.currentTimeZone().id,
                    ),
                isNew = entry == null,
                hasAttachments = entry != null && (entry.emoji != null || entry.media.isNotEmpty()),
            )
        state.update { it.copy(content = ComposerContent.Editor(isNew = entry == null)) }
        viewModelScope.launch {
            snapshotFlow { richTextState.annotatedString }.collect { submitIfChanged() }
        }
    }

    /** An empty new page is not saved, since closing removes it; an older page may be emptied. */
    private fun submitIfChanged() {
        val session = session ?: return
        val body = richTextState.toJson()
        if (body == session.submitted || session.isNew && isEmpty(session)) return
        session.submitted = body
        saver.submit(session.draft.copy(body = body))
    }

    private fun isEmpty(session: Session): Boolean =
        !session.hasAttachments &&
            richTextState.toRichTextDocument().blocks.all { it.text.isBlank() }

    private fun close() {
        if (closing || state.value.isClosed) return
        closing = true
        state.update { it.copy(closeError = null) }
        viewModelScope.launch {
            try {
                saveAndClose()
            } finally {
                closing = false
            }
        }
    }

    private suspend fun saveAndClose() {
        val session = session ?: return finish()
        submitIfChanged()
        saver.retry()
        saver.awaitIdle()
        val saveState = saver.state.value
        if (saveState is SaveState.Failed) {
            state.update { it.copy(closeError = saveState.error) }
            return
        }
        val isEmpty = isEmpty(session)
        val decision =
            decideOnClose(
                isEmpty = isEmpty,
                isNew = session.isNew,
                isStored = isEmpty && entryRepository.observe(entryId).first() != null,
            )
        when (decision) {
            CloseDecision.Keep -> finish()
            CloseDecision.DeletePermanently ->
                entryRepository
                    .trash(entryId)
                    .andThen { entryRepository.deletePermanently(entryId) }
                    .fold(
                        success = { finish() },
                        failure = { error -> state.update { it.copy(closeError = error) } },
                    )
        }
    }

    private fun finish() {
        state.update { it.copy(closeError = null, isClosed = true) }
    }

    override fun onCleared() {
        // Covers a screen removed without closing; a closed editor has nothing left to submit.
        if (!state.value.isClosed) submitIfChanged()
        appScope.launch {
            saver.awaitIdle()
            saverScope.cancel()
        }
    }

    private class Session(
        val draft: EntryDraft,
        val isNew: Boolean,
        val hasAttachments: Boolean,
    ) {
        var submitted: String = draft.body
    }

    @AssistedFactory
    @ManualViewModelAssistedFactoryKey(Factory::class)
    @ContributesIntoMap(AppScope::class)
    interface Factory : ManualViewModelAssistedFactory {
        fun create(@Assisted entryId: Uuid, @Assisted startsBlank: Boolean): ComposerViewModel
    }
}
