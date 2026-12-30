package vn.id.tozydev.tusu.domain.repository

import com.github.michaelbull.result.Result
import kotlin.uuid.Uuid
import vn.id.tozydev.tusu.domain.error.MediaError
import vn.id.tozydev.tusu.domain.model.MediaImport

/** Media are read through their entry. */
interface MediaRepository {
    /** Copies the file and appends it to the entry's album. */
    suspend fun add(entryId: Uuid, source: MediaImport): Result<Uuid, MediaError>

    /** Hides the media; its file stays until the entry is deleted for good. */
    suspend fun remove(id: Uuid): Result<Unit, MediaError>

    suspend fun reorder(entryId: Uuid, ids: List<Uuid>): Result<Unit, MediaError>
}
