package vn.id.tozydev.tusu.data.repository

import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import com.github.michaelbull.result.Result
import com.github.michaelbull.result.andThen
import com.github.michaelbull.result.getOrElse
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlin.time.Clock
import kotlin.uuid.Uuid
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import vn.id.tozydev.tusu.core.util.newUuid
import vn.id.tozydev.tusu.data.db.TransactionScope
import vn.id.tozydev.tusu.data.db.TusuDatabase
import vn.id.tozydev.tusu.data.db.media.MediaEntity
import vn.id.tozydev.tusu.domain.error.MediaError
import vn.id.tozydev.tusu.domain.model.MediaImport
import vn.id.tozydev.tusu.domain.model.StoredFile
import vn.id.tozydev.tusu.domain.repository.MediaFileStore
import vn.id.tozydev.tusu.domain.repository.MediaRepository

@ContributesBinding(AppScope::class)
@SingleIn(AppScope::class)
@Inject
class MediaRepositoryImpl(
    private val database: TusuDatabase,
    private val fileStore: MediaFileStore,
    private val clock: Clock,
) : MediaRepository {
    private val dao = database.mediaDao()

    override suspend fun add(entryId: Uuid, source: MediaImport): Result<Uuid, MediaError> {
        // Checked before copying as well, so a missing entry costs no file write.
        write { requireEntry(entryId) }
            .getOrElse {
                return Err(it)
            }
        return fileStore.save(source).andThen { file -> insert(entryId, source, file) }
    }

    private suspend fun insert(
        entryId: Uuid,
        source: MediaImport,
        file: StoredFile,
    ): Result<Uuid, MediaError> {
        var inserted = false
        try {
            val result = write {
                requireEntry(entryId).andThen {
                    val media =
                        MediaEntity(
                            id = clock.newUuid(),
                            entryId = entryId,
                            type = source.type,
                            localPath = file.path,
                            mimeType = file.mimeType,
                            fileSize = file.size,
                            width = source.width,
                            height = source.height,
                            sortOrder =
                                (dao.allOfEntries(listOf(entryId)).maxOfOrNull { it.sortOrder }
                                    ?: -1) + 1,
                            takenAt = source.takenAt,
                            updatedAt = clock.now(),
                            deletedAt = null,
                        )
                    dao.upsert(listOf(media))
                    Ok(media.id)
                }
            }
            inserted = result.isOk
            return result
        } finally {
            // A copy without a row would never be found again.
            if (!inserted) withContext(NonCancellable) { fileStore.delete(listOf(file.path)) }
        }
    }

    override suspend fun remove(id: Uuid): Result<Unit, MediaError> = write {
        val media = dao.find(id) ?: return@write Err(MediaError.NotFound)
        val now = clock.now()
        dao.upsert(listOf(media.copy(updatedAt = now, deletedAt = now)))
        Ok(Unit)
    }

    override suspend fun reorder(entryId: Uuid, ids: List<Uuid>): Result<Unit, MediaError> = write {
        val media =
            dao.allOfEntries(listOf(entryId)).filter { it.deletedAt == null }.associateBy { it.id }
        if (!ids.all(media::containsKey)) return@write Err(MediaError.NotFound)
        val now = clock.now()
        dao.upsert(
            ids.mapIndexedNotNull { index, id ->
                media[id]
                    ?.takeIf { it.sortOrder != index }
                    ?.copy(sortOrder = index, updatedAt = now)
            },
        )
        Ok(Unit)
    }

    private suspend fun requireEntry(entryId: Uuid): Result<Unit, MediaError> {
        val entry = database.entryDao().find(entryId)
        return if (entry == null || entry.deletedAt != null) Err(MediaError.EntryNotFound)
        else Ok(Unit)
    }

    private suspend fun <V> write(
        block: suspend context(TransactionScope) () -> Result<V, MediaError>,
    ): Result<V, MediaError> = database.write(MediaError.StorageFailed, block)
}
