package vn.id.tozydev.tusu.data.repository

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlin.time.Clock
import kotlinx.io.RawSink
import kotlinx.io.RawSource
import vn.id.tozydev.tusu.data.backup.BackupExporter
import vn.id.tozydev.tusu.data.backup.BackupImporter
import vn.id.tozydev.tusu.data.db.TusuDatabase
import vn.id.tozydev.tusu.domain.error.BackupError
import vn.id.tozydev.tusu.domain.error.Outcome
import vn.id.tozydev.tusu.domain.model.BackupSummary
import vn.id.tozydev.tusu.domain.repository.BackupRepository
import vn.id.tozydev.tusu.domain.repository.MediaFileStore
import vn.id.tozydev.tusu.platform.AppInfo
import vn.id.tozydev.tusu.platform.ZipArchiver

@ContributesBinding(AppScope::class)
@SingleIn(AppScope::class)
@Inject
class BackupRepositoryImpl(
    database: TusuDatabase,
    files: MediaFileStore,
    archiver: ZipArchiver,
    clock: Clock,
    appInfo: AppInfo,
) : BackupRepository {
    private val exporter = BackupExporter(database, files, archiver, clock, appInfo)
    private val importer = BackupImporter(database, files, archiver)

    override suspend fun exportTo(sink: RawSink): Outcome<BackupSummary, BackupError> =
        exporter.export(sink)

    override suspend fun importFrom(source: RawSource): Outcome<BackupSummary, BackupError> =
        importer.import(source)
}
