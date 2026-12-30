package vn.id.tozydev.tusu.domain.repository

import com.github.michaelbull.result.Result
import vn.id.tozydev.tusu.domain.error.MediaError
import vn.id.tozydev.tusu.domain.model.MediaImport
import vn.id.tozydev.tusu.domain.model.StoredFile

/** Files of the media folder. The database keeps only the path relative to that folder. */
interface MediaFileStore {
    /** Copies the source byte for byte. */
    suspend fun save(source: MediaImport): Result<StoredFile, MediaError>

    /**
     * Tries every path and returns how many could not be removed. A missing file counts as gone.
     */
    suspend fun delete(paths: List<String>): Int
}
