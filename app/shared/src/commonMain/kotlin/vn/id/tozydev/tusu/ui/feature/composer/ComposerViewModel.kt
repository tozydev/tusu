package vn.id.tozydev.tusu.ui.feature.composer

import androidx.lifecycle.ViewModel
import com.mohamedrejeb.richeditor.annotation.ExperimentalRichTextApi
import com.mohamedrejeb.richeditor.model.RichTextState
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import kotlin.time.Clock
import kotlin.uuid.Uuid
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import vn.id.tozydev.tusu.domain.error.EntryError
import vn.id.tozydev.tusu.domain.error.LocationError
import vn.id.tozydev.tusu.domain.error.MediaError
import vn.id.tozydev.tusu.domain.model.EntryLocation
import vn.id.tozydev.tusu.domain.model.toDraft
import vn.id.tozydev.tusu.domain.repository.EntryRepository
import vn.id.tozydev.tusu.domain.repository.LabelRepository
import vn.id.tozydev.tusu.domain.repository.MediaFileStore
import vn.id.tozydev.tusu.domain.repository.MediaRepository
import vn.id.tozydev.tusu.domain.repository.SettingsRepository
import vn.id.tozydev.tusu.domain.usecase.AttachMediaUseCase
import vn.id.tozydev.tusu.platform.AudioRecorder
import vn.id.tozydev.tusu.platform.LocationProvider
import vn.id.tozydev.tusu.platform.MediaJobQueue
import vn.id.tozydev.tusu.ui.feature.composer.session.ComposerLabels
import vn.id.tozydev.tusu.ui.feature.composer.session.ComposerLocator
import vn.id.tozydev.tusu.ui.feature.composer.session.ComposerMedia
import vn.id.tozydev.tusu.ui.feature.composer.session.ComposerRecorder
import vn.id.tozydev.tusu.ui.feature.composer.session.ComposerSession
import vn.id.tozydev.tusu.ui.feature.composer.session.ComposerSessionEnd
import vn.id.tozydev.tusu.ui.feature.composer.session.ComposerUndo
import vn.id.tozydev.tusu.ui.feature.composer.session.EntryTarget
import vn.id.tozydev.tusu.ui.format.toUiText
import vn.id.tozydev.tusu.ui.message.AppMessages
import vn.id.tozydev.tusu.ui.platform.PickedPhoto

/**
 * One composer session: opens the entry, hands each event to the part of the session it concerns
 * (see [ComposerSession]), and ends in [finishSession], which runs on the app scope so it completes
 * after the screen is gone.
 */
@OptIn(ExperimentalRichTextApi::class)
@ContributesIntoMap(AppScope::class)
@ViewModelKey(ComposerViewModel::class)
@Inject
class ComposerViewModel(
    private val entryRepository: EntryRepository,
    labelRepository: LabelRepository,
    mediaRepository: MediaRepository,
    attachMedia: AttachMediaUseCase,
    mediaFiles: MediaFileStore,
    mediaJobQueue: MediaJobQueue,
    audioRecorder: AudioRecorder,
    locationProvider: LocationProvider,
    settingsRepository: SettingsRepository,
    appMessages: AppMessages,
    private val clock: Clock,
    private val timeZone: TimeZone,
    private val appScope: CoroutineScope,
) : ViewModel() {
    /** Owned here so the text survives configuration changes; the screen edits it directly. */
    // The editor keeps no history of its own: Undo covers text together with the rest, so one
    // Undo goes back one step whatever it changed.
    val richTextState = RichTextState(historyLimit = 0)

    /** Applies Markdown typed into [richTextState]; runs with each text change. */
    private val markdownShortcuts = MarkdownShortcuts(richTextState)

    private val session =
        ComposerSession(richTextState, markdownShortcuts, appScope, entryRepository, appMessages)

    val uiState: StateFlow<ComposerUiState> = session.uiState.asStateFlow()

    private val labels: ComposerLabels =
        ComposerLabels(session, labelRepository, entryRepository, recordStep = ::recordStep)
    private val locator: ComposerLocator =
        ComposerLocator(
            session,
            locationProvider,
            settingsRepository,
            entryRepository,
            recordStep = ::recordStep,
        )
    private val media: ComposerMedia =
        ComposerMedia(
            session,
            mediaRepository,
            attachMedia,
            mediaFiles,
            mediaJobQueue,
            recordStep = ::recordStep,
        )
    private val recorder: ComposerRecorder =
        ComposerRecorder(
            session,
            audioRecorder,
            attachMedia,
            mediaFiles,
            settingsRepository,
            recordStep = ::recordStep,
        )
    private val undo: ComposerUndo =
        ComposerUndo(session, restoreLabels = labels::write, restoreMedia = media::restore)
    private val end = ComposerSessionEnd(session, entryRepository, media)

    private var bound = false
    private var finishJob: Job? = null

    init {
        session.onDraftSubmitted = labels::applyHashtags
    }

    /**
     * Starts the session for [entryId], or for a new entry when it is null. A new entry written for
     * an earlier [date] keeps the current time of day on that date. Only the first call counts.
     */
    fun bind(entryId: Uuid?, date: LocalDate? = null) {
        if (bound) return
        bound = true
        session.update { it.copy(currentTimeZone = timeZone) }
        labels.observe()
        locator.observeRecent()
        if (entryId == null) startNewEntry(date) else session.scope.launch { openEntry(entryId) }
    }

    /** Called whenever the rich text changes. Saves only when the content really changed. */
    fun onBodyChanged() {
        markdownShortcuts.onTextChange()
        undo.onTextChanged()
        session.syncDraft()
    }

    /** Goes back one step: text, emoji, labels, place or media, whichever changed. */
    fun onUndo() = undo.undo()

    fun onRedo() = undo.redo()

    /** Sets or clears the emoji. A persisted entry is auto-saved like text. */
    fun onEmojiChange(emoji: String?) {
        val target = session.editableTarget() ?: return
        recordStep()
        target.emoji = emoji
        session.update { it.copy(emoji = emoji) }
        session.syncDraft()
    }

    fun onLabelToggle(labelId: Uuid) = labels.toggle(labelId)

    fun onCreateLabel(name: String, groupId: Uuid?) = labels.create(name, groupId)

    /**
     * Moves the entry to [local], read in the current zone, and makes that zone the entry's own. A
     * persisted entry is auto-saved like text.
     */
    fun onOccurredAtChange(local: LocalDateTime) {
        val target = session.editableTarget() ?: return
        val occurredAt = local.toInstant(timeZone)
        target.occurredAt = occurredAt
        target.timeZone = timeZone
        session.update { it.copy(occurredAt = occurredAt, timeZone = timeZone) }
        session.syncDraft()
    }

    fun onLocationChange(location: EntryLocation?) = locator.change(location)

    fun onUseCurrentLocation() = locator.useCurrent()

    fun onLocationPermissionDenied(
        error: LocationError.PermissionRequired,
        openSettings: () -> Unit,
    ) = locator.onPermissionDenied(error, openSettings)

    fun onPhotosPicked(photos: List<PickedPhoto>) = media.pickPhotos(photos)

    fun onRemoveMedia(mediaId: Uuid) = media.remove(mediaId)

    fun onRetryPhoto(mediaId: Uuid) = media.retry(mediaId)

    fun onPickerFailed() = media.onPickerFailed()

    fun onStartRecording() = recorder.start()

    fun onStopRecording() = recorder.stop()

    fun onCancelRecording() = recorder.cancel()

    fun onRecordingPermissionDenied(
        error: MediaError.PermissionRequired,
        openSettings: () -> Unit,
    ) = recorder.onPermissionDenied(error, openSettings)

    fun onBackground() {
        // Android stops delivering microphone input to an app in the background, so the
        // recording ends here and is kept rather than going silent.
        recorder.end(keep = true)
        session.autoSaver.flush()
    }

    fun retrySave() {
        session.autoSaver.retry()
    }

    /**
     * Ends the editing session: waits for pending saves, then applies the empty-entry rule and
     * offers Undo. Later calls return the same job.
     */
    internal fun finishSession(): Job {
        finishJob?.let {
            return it
        }
        // Read on the caller's thread, where the editor state is owned.
        val textIsBlank = richTextState.annotatedString.text.isBlank()
        // A recording still running when the composer closes is kept, like everything else.
        recorder.end(keep = true)
        return appScope
            .launch {
                try {
                    end.close(textIsBlank)
                } finally {
                    session.scope.cancel()
                }
            }
            .also { finishJob = it }
    }

    override fun onCleared() {
        finishSession()
    }

    private fun recordStep(): Unit = undo.recordStep()

    private fun startNewEntry(date: LocalDate?) {
        val current = clock.now()
        val now =
            if (date == null) current
            else LocalDateTime(date, current.toLocalDateTime(timeZone).time).toInstant(timeZone)
        val target =
            EntryTarget(
                id = Uuid.random(),
                occurredAt = now,
                timeZone = timeZone,
                original = null,
                emoji = null,
            )
        session.attach(target)
        session.makeEditable(target)
        undo.resetBaseline()
        session.update { it.copy(isLoading = false, occurredAt = now, timeZone = timeZone) }
        media.observe(target.id)
        locator.autoLocate()
    }

    private suspend fun openEntry(entryId: Uuid) {
        val entry = entryRepository.observeEntry(entryId).first()
        if (entry == null) {
            session.update {
                it.copy(isLoading = false, loadError = EntryError.NotFound.toUiText())
            }
            return
        }
        val target =
            EntryTarget(
                id = entry.id,
                occurredAt = entry.occurredAt,
                timeZone = entry.timeZone,
                original = entry.toDraft(),
                emoji = entry.emoji,
                originalLabelIds = entry.labels.map { it.id }.toSet(),
            )
        session.attach(target)
        if (!session.loadBody(entry.body)) {
            session.update {
                it.copy(isLoading = false, isReadOnly = true, readOnlyText = entry.textPlain)
            }
            return
        }
        session.makeEditable(target)
        undo.resetBaseline()
        session.update {
            it.copy(
                isLoading = false,
                occurredAt = entry.occurredAt,
                timeZone = entry.timeZone,
                emoji = entry.emoji,
                selectedLabelIds = target.labelIds,
                location = target.location,
            )
        }
        media.observe(target.id)
    }
}
