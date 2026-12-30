package vn.id.tozydev.tusu.domain.model

import kotlin.time.Instant
import kotlin.uuid.Uuid
import kotlinx.io.Source

data class Media(
    val id: Uuid,
    val entryId: Uuid,
    val type: MediaType,
    /** Relative to the media folder. */
    val localPath: String,
    val mimeType: String?,
    val fileSize: Long?,
    val width: Int?,
    val height: Int?,
    val sortOrder: Int,
    val takenAt: Instant?,
)

/** A file to copy into the journal; [open] is read once and closed by the store. */
class MediaImport(
    val fileName: String,
    val mimeType: String?,
    val type: MediaType = MediaType.Photo,
    val width: Int? = null,
    val height: Int? = null,
    val takenAt: Instant? = null,
    val open: () -> Source,
)

/** A file the store has written. */
data class StoredFile(
    val path: String,
    val mimeType: String?,
    val size: Long,
)
