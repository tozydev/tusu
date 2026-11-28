package vn.id.tozydev.tusu.data.repository

import androidx.sqlite.SQLiteException
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlin.time.Clock
import kotlinx.io.IOException
import kotlinx.io.RawSink
import kotlinx.io.RawSource
import kotlinx.io.files.SystemFileSystem
import kotlinx.io.readByteArray
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import vn.id.tozydev.tusu.data.backup.BackupPayload
import vn.id.tozydev.tusu.data.backup.entryMarkdown
import vn.id.tozydev.tusu.data.backup.markdownPathOf
import vn.id.tozydev.tusu.data.backup.toEntity
import vn.id.tozydev.tusu.data.backup.toRecord
import vn.id.tozydev.tusu.data.db.TusuDatabase
import vn.id.tozydev.tusu.data.db.entry.reindexEntry
import vn.id.tozydev.tusu.data.db.transaction
import vn.id.tozydev.tusu.domain.error.BackupError
import vn.id.tozydev.tusu.domain.error.Outcome
import vn.id.tozydev.tusu.domain.model.BackupSummary
import vn.id.tozydev.tusu.domain.repository.BackupRepository
import vn.id.tozydev.tusu.domain.repository.MediaFileStore
import vn.id.tozydev.tusu.platform.AppInfo
import vn.id.tozydev.tusu.platform.ZipArchiver

private val logger = KotlinLogging.logger {}

private const val PAYLOAD_NAME = "tusu.json"
private const val MEDIA_PREFIX = "media/"

private val BackupJson = Json {
    ignoreUnknownKeys = true
    prettyPrint = true
}

/** Thrown inside an import to stop it with a typed error; caught at the top of [importFrom]. */
private class ImportStop(val error: BackupError) : Exception()

@ContributesBinding(AppScope::class)
@SingleIn(AppScope::class)
@Inject
class BackupRepositoryImpl(
    private val database: TusuDatabase,
    private val files: MediaFileStore,
    private val archiver: ZipArchiver,
    private val clock: Clock,
    private val appInfo: AppInfo,
) : BackupRepository {

    override suspend fun exportTo(sink: RawSink): Outcome<BackupSummary, BackupError> {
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
                    PAYLOAD_NAME,
                    BackupJson.encodeToString(BackupPayload.serializer(), payload)
                        .encodeToByteArray(),
                )
                writeMarkdown(payload)
                for (media in payload.media) {
                    val path = files.resolve(media.localPath)
                    // A row whose file is gone still travels; the import counts it as missing.
                    if (SystemFileSystem.metadataOrNull(path)?.isRegularFile != true) continue
                    add(MEDIA_PREFIX + media.localPath, SystemFileSystem.source(path))
                    mediaWritten++
                }
            }
            Outcome.Success(BackupSummary(entries = payload.entries.size, media = mediaWritten))
        } catch (e: IOException) {
            logger.warn(e) { "Could not write the backup" }
            Outcome.Failure(e.toBackupError(BackupError.WriteFailed))
        }
    }

    override suspend fun importFrom(source: RawSource): Outcome<BackupSummary, BackupError> =
        try {
            Outcome.Success(merge(source))
        } catch (e: ImportStop) {
            Outcome.Failure(e.error)
        } catch (e: IOException) {
            // A file that is not a ZIP at all fails while reading the first entry.
            logger.warn(e) { "Could not read the backup" }
            Outcome.Failure(e.toBackupError(BackupError.InvalidArchive))
        } catch (e: SQLiteException) {
            logger.warn(e) { "Could not write the imported rows" }
            Outcome.Failure(BackupError.WriteFailed)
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
    private suspend fun vn.id.tozydev.tusu.platform.ZipWriter.writeMarkdown(
        payload: BackupPayload,
    ) {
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

    private suspend fun merge(source: RawSource): BackupSummary {
        var payload: BackupPayload? = null
        val arrivedFiles = mutableSetOf<String>()
        archiver.read(source) { name, content ->
            if (payload == null) {
                // tusu.json comes first in every archive the app writes, so the media can be
                // checked against it while they stream past.
                if (name != PAYLOAD_NAME) throw ImportStop(BackupError.InvalidArchive)
                payload = parsePayload(content.readByteArray().decodeToString())
                return@read
            }
            val path = name.removePrefix(MEDIA_PREFIX)
            if (!name.startsWith(MEDIA_PREFIX) || !isSafeRelativePath(path)) return@read
            val wanted = payload?.media?.any { it.localPath == path } == true
            if (wanted && !files.exists(path)) {
                when (val written = files.write(path, content)) {
                    is Outcome.Success -> arrivedFiles += path
                    is Outcome.Failure -> throw ImportStop(BackupError.WriteFailed)
                }
            } else if (wanted) {
                arrivedFiles += path
            }
        }
        val parsed = payload ?: throw ImportStop(BackupError.InvalidArchive)
        return writeRows(parsed, arrivedFiles)
    }

    private fun parsePayload(text: String): BackupPayload {
        val payload =
            try {
                BackupJson.decodeFromString(BackupPayload.serializer(), text)
            } catch (e: SerializationException) {
                logger.warn(e) { "tusu.json is not a backup payload" }
                throw ImportStop(BackupError.InvalidArchive)
            } catch (e: IllegalArgumentException) {
                logger.warn(e) { "tusu.json is not a backup payload" }
                throw ImportStop(BackupError.InvalidArchive)
            }
        if (payload.schemaVersion > BackupPayload.SCHEMA_VERSION) {
            throw ImportStop(
                BackupError.UnsupportedSchemaVersion(
                    found = payload.schemaVersion,
                    supported = BackupPayload.SCHEMA_VERSION,
                ),
            )
        }
        return payload
    }

    /**
     * Writes every record that is new or newer than the local row, in an order that keeps foreign
     * keys satisfied, and rebuilds the search rows of the entries it touched.
     */
    private suspend fun writeRows(
        payload: BackupPayload,
        arrivedFiles: Set<String>,
    ): BackupSummary {
        val parsed =
            try {
                ParsedRows(payload)
            } catch (e: IllegalArgumentException) {
                logger.warn(e) { "tusu.json holds a malformed record" }
                throw ImportStop(BackupError.InvalidArchive)
            }
        return database.transaction {
            val entryDao = database.entryDao()
            val labelDao = database.labelDao()
            val mediaDao = database.mediaDao()
            val placeDao = database.placeDao()
            val touched = mutableSetOf<kotlin.uuid.Uuid>()

            val groups = labelDao.getAllGroups().associateBy { it.id }
            parsed.groups
                .filter { newer(it.updatedAt, groups[it.id]?.updatedAt) }
                .forEach { labelDao.upsertGroup(it) }
            val labels = labelDao.getAllLabels().associateBy { it.id }
            parsed.labels
                .filter { newer(it.updatedAt, labels[it.id]?.updatedAt) }
                .forEach { labelDao.upsertLabel(it) }

            val entries = entryDao.getAll().associateBy { it.id }
            val newEntries =
                parsed.entries.filter { newer(it.updatedAt, entries[it.id]?.updatedAt) }
            newEntries.forEach {
                entryDao.upsert(it)
                touched += it.id
            }

            val media = mediaDao.getAll().associateBy { it.id }
            var mediaAdded = 0
            var missing = 0
            for (row in parsed.media) {
                if (!newer(row.updatedAt, media[row.id]?.updatedAt)) continue
                // A row without its file would show a broken tile, so it stays out.
                if (row.localPath !in arrivedFiles && !files.exists(row.localPath)) {
                    missing++
                    continue
                }
                mediaDao.upsert(row)
                mediaAdded++
            }

            val links = labelDao.getAllEntryLabels().associateBy { it.entryId to it.labelId }
            parsed.entryLabels
                .filter { newer(it.updatedAt, links[it.entryId to it.labelId]?.updatedAt) }
                .forEach {
                    labelDao.upsertEntryLabel(it)
                    touched += it.entryId
                }

            val places = placeDao.getAll().associateBy { it.id }
            parsed.places
                .filter { newer(it.updatedAt, places[it.id]?.updatedAt) }
                .forEach { placeDao.upsert(it) }

            touched.forEach { database.reindexEntry(it) }
            BackupSummary(entries = newEntries.size, media = mediaAdded, missingMedia = missing)
        }
    }
}

/** The records of a payload as rows; building it throws on a malformed id, time or enum value. */
private class ParsedRows(payload: BackupPayload) {
    val groups = payload.labelGroups.map { it.toEntity() }
    val labels = payload.labels.map { it.toEntity() }
    val entries = payload.entries.map { it.toEntity() }
    val entryLabels = payload.entryLabels.map { it.toEntity() }
    val media = payload.media.map { it.toEntity() }
    val places = payload.places.map { it.toEntity() }
}

/** An incoming row wins when the local one is missing or older; a tie keeps the local row. */
private fun newer(incoming: kotlin.time.Instant, local: kotlin.time.Instant?): Boolean =
    local == null || incoming > local

/** Only paths inside the media folder are accepted, so an archive cannot write elsewhere. */
private fun isSafeRelativePath(path: String): Boolean =
    path.isNotEmpty() &&
        !path.startsWith("/") &&
        !path.contains('\\') &&
        path.split('/').none { it == ".." || it.isEmpty() }

private fun IOException.toBackupError(fallback: BackupError): BackupError =
    if (
        message.orEmpty().contains("ENOSPC") ||
            message.orEmpty().contains("No space", ignoreCase = true)
    ) {
        BackupError.InsufficientStorage
    } else {
        fallback
    }
