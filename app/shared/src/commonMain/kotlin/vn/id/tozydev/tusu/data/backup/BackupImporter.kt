package vn.id.tozydev.tusu.data.backup

import androidx.sqlite.SQLiteException
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlin.time.Instant
import kotlin.uuid.Uuid
import kotlinx.io.IOException
import kotlinx.io.RawSource
import kotlinx.io.readByteArray
import kotlinx.serialization.SerializationException
import vn.id.tozydev.tusu.data.db.TusuDatabase
import vn.id.tozydev.tusu.data.db.entry.reindexEntry
import vn.id.tozydev.tusu.data.db.transaction
import vn.id.tozydev.tusu.domain.error.BackupError
import vn.id.tozydev.tusu.domain.error.Outcome
import vn.id.tozydev.tusu.domain.model.BackupSummary
import vn.id.tozydev.tusu.domain.repository.MediaFileStore
import vn.id.tozydev.tusu.platform.ZipArchiver

private val logger = KotlinLogging.logger {}

/** Thrown inside an import to stop it with a typed error; caught at the top of [import]. */
private class ImportStop(val error: BackupError) : Exception()

/**
 * Merges a backup ZIP into the database: media files stream in while the archive is read, then
 * every row that is new or newer than the local one is written in one transaction.
 */
internal class BackupImporter(
    private val database: TusuDatabase,
    private val files: MediaFileStore,
    private val archiver: ZipArchiver,
) {
    suspend fun import(source: RawSource): Outcome<BackupSummary, BackupError> =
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

    private suspend fun merge(source: RawSource): BackupSummary {
        var payload: BackupPayload? = null
        val arrivedFiles = mutableSetOf<String>()
        archiver.read(source) { name, content ->
            if (payload == null) {
                // tusu.json comes first in every archive the app writes, so the media can be
                // checked against it while they stream past.
                if (name != BackupArchive.PAYLOAD_NAME) throw ImportStop(BackupError.InvalidArchive)
                payload = parsePayload(content.readByteArray().decodeToString())
                return@read
            }
            val path = name.removePrefix(BackupArchive.MEDIA_PREFIX)
            if (!name.startsWith(BackupArchive.MEDIA_PREFIX) || !isSafeRelativePath(path)) {
                return@read
            }
            val wanted = payload?.media?.any { it.localPath == path } == true
            if (wanted && !files.exists(path)) {
                when (files.write(path, content)) {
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
                BackupArchive.json.decodeFromString(BackupPayload.serializer(), text)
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
            val touched = mutableSetOf<Uuid>()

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
private fun newer(incoming: Instant, local: Instant?): Boolean = local == null || incoming > local

/** Only paths inside the media folder are accepted, so an archive cannot write elsewhere. */
private fun isSafeRelativePath(path: String): Boolean =
    path.isNotEmpty() &&
        !path.startsWith("/") &&
        !path.contains('\\') &&
        path.split('/').none { it == ".." || it.isEmpty() }
