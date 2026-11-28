package vn.id.tozydev.tusu.domain.repository

import kotlinx.io.RawSink
import kotlinx.io.RawSource
import vn.id.tozydev.tusu.domain.error.BackupError
import vn.id.tozydev.tusu.domain.error.Outcome
import vn.id.tozydev.tusu.domain.model.BackupSummary

interface BackupRepository {
    /**
     * Writes every table, a Markdown file per entry and all media as a ZIP archive to [sink], and
     * closes it.
     */
    suspend fun exportTo(sink: RawSink): Outcome<BackupSummary, BackupError>

    /**
     * Merges the archive read from [source] into the local data and closes it; for a record present
     * on both sides the later `updatedAt` wins.
     */
    suspend fun importFrom(source: RawSource): Outcome<BackupSummary, BackupError>
}
