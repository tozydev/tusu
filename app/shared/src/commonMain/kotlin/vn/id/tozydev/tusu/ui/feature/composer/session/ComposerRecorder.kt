package vn.id.tozydev.tusu.ui.feature.composer.session

import kotlin.time.TimeSource
import kotlin.uuid.Uuid
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.getAndUpdate
import kotlinx.coroutines.launch
import vn.id.tozydev.tusu.domain.error.MediaError
import vn.id.tozydev.tusu.domain.error.Outcome
import vn.id.tozydev.tusu.domain.model.MediaType
import vn.id.tozydev.tusu.domain.repository.MediaFileStore
import vn.id.tozydev.tusu.domain.repository.SettingsRepository
import vn.id.tozydev.tusu.domain.usecase.AttachMediaUseCase
import vn.id.tozydev.tusu.platform.AudioRecorder
import vn.id.tozydev.tusu.platform.AudioRecording
import vn.id.tozydev.tusu.ui.feature.composer.RecordingUi
import vn.id.tozydev.tusu.ui.format.toUiText

/** Voice notes recorded into the entry, from start to the attached file. */
internal class ComposerRecorder(
    private val session: ComposerSession,
    private val audioRecorder: AudioRecorder,
    private val attachMedia: AttachMediaUseCase,
    private val mediaFiles: MediaFileStore,
    private val settingsRepository: SettingsRepository,
    private val recordStep: () -> Unit,
) {
    /** The recording in progress. A state flow for its compare-and-set: its jobs run off main. */
    private val active = MutableStateFlow<ActiveRecording?>(null)

    /**
     * Starts recording a voice into the media folder. The microphone permission must already be
     * granted; a new entry is written first, because the recording needs its row.
     */
    fun start() {
        val target = session.editableTarget() ?: return
        val id = Uuid.random()
        val recording = ActiveRecording(id, mediaFiles.newRelativePath(id, AUDIO_EXTENSION))
        if (!active.compareAndSet(null, recording)) return
        val isNewEntry = session.claimRow(target)
        session.update { it.copy(recording = RecordingUi(TimeSource.Monotonic.markNow())) }
        recording.levelsJob = session.scope.launch { showLevels() }
        recording.startJob = session.track {
            if (isNewEntry && !session.awaitEntryWritten()) {
                abandon(recording)
                return@track
            }
            val bitRate = settingsRepository.settings.first().mediaQuality.audioBitRate
            val destination = mediaFiles.resolve(recording.relativePath)
            when (val started = audioRecorder.start(destination, bitRate)) {
                is Outcome.Success -> recording.started = true
                is Outcome.Failure -> {
                    session.post(started.error.toUiText())
                    abandon(recording)
                }
            }
        }
    }

    /** Stops the recording and attaches it to the entry. */
    fun stop() {
        if (active.value != null) recordStep()
        end(keep = true)
    }

    /** Stops the recording and throws it away. */
    fun cancel() {
        end(keep = false)
    }

    /**
     * The microphone was refused. A permanent refusal offers [openSettings], since the system no
     * longer shows its prompt.
     */
    fun onPermissionDenied(error: MediaError.PermissionRequired, openSettings: () -> Unit) {
        session.post(permissionMessage(error.toUiText(), error.error, openSettings))
    }

    /** Ends the recording in progress, if any; [keep] attaches it, otherwise it is discarded. */
    fun end(keep: Boolean) {
        val recording = active.getAndUpdate { null } ?: return
        recording.levelsJob?.cancel()
        session.update { it.copy(recording = null) }
        val entryId = session.target?.id ?: return
        session.track {
            recording.startJob?.join()
            if (!recording.started) return@track
            if (!keep) {
                audioRecorder.cancel()
                return@track
            }
            when (val stopped = audioRecorder.stop()) {
                is Outcome.Failure -> session.post(stopped.error.toUiText())
                is Outcome.Success -> attach(entryId, recording, stopped.value)
            }
        }
    }

    private suspend fun showLevels() {
        audioRecorder.amplitudes.collect { level ->
            session.update { state ->
                val recording = state.recording ?: return@update state
                state.copy(
                    recording =
                        recording.copy(levels = (recording.levels + level).takeLast(LIVE_LEVELS)),
                )
            }
        }
    }

    /** Clears a recording that never started. */
    private fun abandon(recording: ActiveRecording) {
        if (!active.compareAndSet(recording, null)) return
        recording.levelsJob?.cancel()
        session.update { it.copy(recording = null) }
    }

    private suspend fun attach(entryId: Uuid, recording: ActiveRecording, audio: AudioRecording) {
        val outcome =
            attachMedia.register(
                entryId = entryId,
                id = recording.id,
                relativePath = recording.relativePath,
                type = MediaType.AUDIO,
                duration = audio.duration,
                waveform = audio.waveform,
            )
        when (outcome) {
            is Outcome.Success -> session.media.onAdded(outcome.value.id)
            is Outcome.Failure -> session.post(outcome.error.toUiText())
        }
    }

    private companion object {
        const val AUDIO_EXTENSION = "m4a"

        /** Live levels the recording bar draws. */
        const val LIVE_LEVELS = 40
    }
}
