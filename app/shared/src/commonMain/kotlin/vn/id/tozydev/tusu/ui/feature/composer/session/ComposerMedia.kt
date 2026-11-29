package vn.id.tozydev.tusu.ui.feature.composer.session

import kotlin.uuid.Uuid
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import vn.id.tozydev.tusu.domain.error.MediaError
import vn.id.tozydev.tusu.domain.error.Outcome
import vn.id.tozydev.tusu.domain.model.MediaStatus
import vn.id.tozydev.tusu.domain.model.MediaType
import vn.id.tozydev.tusu.domain.repository.MediaFileStore
import vn.id.tozydev.tusu.domain.repository.MediaRepository
import vn.id.tozydev.tusu.domain.usecase.AttachMediaUseCase
import vn.id.tozydev.tusu.platform.MediaJobQueue
import vn.id.tozydev.tusu.ui.component.media.toUi
import vn.id.tozydev.tusu.ui.format.toUiText
import vn.id.tozydev.tusu.ui.platform.PickedPhoto

/**
 * The photos and voices of the entry: shown in order, picked, removed, retried and put back. Every
 * change runs on the app scope, since the session may close while files are still being copied.
 */
internal class ComposerMedia(
    private val session: ComposerSession,
    private val mediaRepository: MediaRepository,
    private val attachMedia: AttachMediaUseCase,
    private val mediaFiles: MediaFileStore,
    private val mediaJobQueue: MediaJobQueue,
    private val recordStep: () -> Unit,
) {
    /** Keeps the photos and voices of the state in step with the entry's album, in order. */
    fun observe(entryId: Uuid) {
        session.scope.launch {
            mediaRepository.observeEntryMedia(entryId).collect { items ->
                val live = items.filter { it.deletedAt == null }.sortedBy { it.position }
                val photos = live.filter { it.type == MediaType.PHOTO }.map { it.toUi(mediaFiles) }
                val voices = live.filter { it.type == MediaType.AUDIO }.map { it.toUi(mediaFiles) }
                session.update { it.copy(photos = photos, voices = voices) }
            }
        }
    }

    /**
     * Stores the photos in the order given. A new entry is written first: a photo needs its row.
     */
    fun pickPhotos(photos: List<PickedPhoto>) {
        val target = session.editableTarget() ?: return
        if (photos.isEmpty()) return
        recordStep()
        val isNewEntry = session.claimRow(target)
        session.track {
            if (isNewEntry && !session.awaitEntryWritten()) return@track
            for (photo in photos) attachPhoto(target.id, photo)
        }
    }

    /** Soft-deletes a photo or voice; Undo of this session brings it back. */
    fun remove(mediaId: Uuid) {
        if (!session.editable) return
        recordStep()
        session.submitted = true
        session.track { removeNow(mediaId) }
    }

    /** Queues compression again for a photo whose compression failed. */
    fun retry(mediaId: Uuid) {
        if (!session.editable) return
        val photos = session.uiState.value.photos
        if (photos.none { it.id == mediaId && it.status == MediaStatus.FAILED }) return
        session.track {
            when (val outcome = mediaRepository.setStatus(mediaId, MediaStatus.PROCESSING)) {
                is Outcome.Success -> mediaJobQueue.enqueueCompression(mediaId)
                is Outcome.Failure -> session.post(outcome.error.toUiText())
            }
        }
    }

    /** The system picker or camera could not hand over a photo. */
    fun onPickerFailed() {
        session.post(MediaError.FileUnreadable.toUiText())
    }

    /** Removes the media added since [mediaIds] was taken and brings back the media removed. */
    fun restore(entryId: Uuid, mediaIds: Set<Uuid>) {
        val shown = session.uiState.value.let { (it.photos + it.voices).map { m -> m.id }.toSet() }
        if (shown == mediaIds) return
        session.submitted = true
        session.track {
            val live = liveMedia(entryId)
            for (id in live - mediaIds) removeNow(id)
            for (id in mediaIds - live) {
                if (succeeded(mediaRepository.restore(id))) session.media.onRestored(id)
            }
        }
    }

    /** Removes the media a closed session added and brings back the ones it removed. */
    suspend fun revert(changes: MediaChanges) {
        changes.added.forEach { succeeded(mediaRepository.remove(it)) }
        changes.removed.forEach { succeeded(mediaRepository.restore(it)) }
    }

    suspend fun hasLive(entryId: Uuid): Boolean = liveMedia(entryId).isNotEmpty()

    private suspend fun liveMedia(entryId: Uuid): Set<Uuid> =
        mediaRepository
            .observeEntryMedia(entryId)
            .first()
            .filter { it.deletedAt == null }
            .map { it.id }
            .toSet()

    private suspend fun removeNow(mediaId: Uuid) {
        when (val outcome = mediaRepository.remove(mediaId)) {
            is Outcome.Success -> session.media.onRemoved(mediaId)
            is Outcome.Failure -> session.post(outcome.error.toUiText())
        }
    }

    private suspend fun attachPhoto(entryId: Uuid, photo: PickedPhoto) {
        when (val outcome = attachMedia(entryId, photo.open(), MediaType.PHOTO, photo.extension)) {
            is Outcome.Success -> session.media.onAdded(outcome.value.id)
            is Outcome.Failure -> session.post(outcome.error.toUiText())
        }
    }

    /** Posts the error of a failed [outcome] so the user sees it; returns true on success. */
    private fun succeeded(outcome: Outcome<Unit, MediaError>): Boolean =
        when (outcome) {
            is Outcome.Success -> true
            is Outcome.Failure -> {
                session.post(outcome.error.toUiText())
                false
            }
        }
}
