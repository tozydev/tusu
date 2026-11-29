package vn.id.tozydev.tusu.data.backup

import androidx.sqlite.SQLiteException
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlin.time.Clock
import kotlinx.io.IOException
import kotlinx.io.RawSink
import kotlinx.io.files.SystemFileSystem
import vn.id.tozydev.tusu.data.db.TusuDatabase
import vn.id.tozydev.tusu.domain.error.BackupError
import vn.id.tozydev.tusu.domain.error.Outcome
import vn.id.tozydev.tusu.domain.model.BackupSummary
import vn.id.tozydev.tusu.domain.repository.MediaFileStore
import vn.id.tozydev.tusu.platform.AppInfo
import vn.id.tozydev.tusu.platform.ZipArchiver
import vn.id.tozydev.tusu.platform.ZipWriter

private val logger = KotlinLogging.logger {}

/** Writes every row, a readable Markdown copy of each entry and the media files into a ZIP. */
internal class BackupExporter(
    private val database: TusuDatabase,
    private val files: MediaFileStore,
    private val archiver: ZipArchiver,
    private val clock: Clock,
    private val appInfo: AppInfo,
) {
    suspend fun export(sink: RawSink): Outcome<BackupSummary, BackupError> {
        val payload =
            try {
                readPayload()
            } catch (e: SQLiteException) {
                logger.warn(e) { "Could not read the database for a backup" }
                sink.close()
                return Outcome.Failure(BackupError.ReadFailed)
            }
        return try {
            var mediaWritten = 0
            archiver.write(sink) {
                add(
                    BackupArchive.PAYLOAD_NAME,
                    BackupArchive.json
                        .encodeToString(BackupPayload.serializer(), payload)
                        .encodeToByteArray(),
                )
                writeMarkdown(payload)
                for (media in payload.media) {
                    val path = files.resolve(media.localPath)
                    // A row whose file is gone still travels; the import counts it as missing.
                    if (SystemFileSystem.metadataOrNull(path)?.isRegularFile != true) continue
                    add(BackupArchive.MEDIA_PREFIX + media.localPath, SystemFileSystem.source(path))
                    mediaWritten++
                }
            }
            Outcome.Success(BackupSummary(entries = payload.entries.size, media = mediaWritten))
        } catch (e: IOException) {
            logger.warn(e) { "Could not write the backup" }
            Outcome.Failure(e.toBackupError(BackupError.WriteFailed))
        }
    }

    private suspend fun readPayload(): BackupPayload {
        val entryDao = database.entryDao()
        val labelDao = database.labelDao()
        return BackupPayload(
            schemaVersion = BackupPayload.SCHEMA_VERSION,
            exportedAt = clock.now().toString(),
            appVersion = appInfo.versionName,
            labelGroups = labelDao.getAllGroups().map { it.toRecord() },
            labels = labelDao.getAllLabels().map { it.toRecord() },
            entries = entryDao.getAll().map { it.toRecord() },
            entryLabels = labelDao.getAllEntryLabels().map { it.toRecord() },
            media = database.mediaDao().getAll().map { it.toRecord() },
            places = database.placeDao().getAll().map { it.toRecord() },
        )
    }

    /** One readable Markdown file per live entry, next to the data the import uses. */
    private suspend fun ZipWriter.writeMarkdown(payload: BackupPayload) {
        val labelNames =
            payload.labels.filter { it.deletedAt == null }.associate { it.id to it.name }
        val labelsOf =
            payload.entryLabels
                .filter { it.deletedAt == null }
                .groupBy({ it.entryId }, { labelNames[it.labelId] })
        val mediaOf = payload.media.filter { it.deletedAt == null }.groupBy { it.entryId }
        for (record in payload.entries) {
            if (record.deletedAt != null) continue
            val entry = record.toEntity()
            val text =
                entryMarkdown(
                    entry = entry,
                    labels = labelsOf[record.id].orEmpty().filterNotNull(),
                    media = mediaOf[record.id].orEmpty().map { it.toEntity() },
                )
            add(markdownPathOf(entry), text.encodeToByteArray())
        }
    }
}
