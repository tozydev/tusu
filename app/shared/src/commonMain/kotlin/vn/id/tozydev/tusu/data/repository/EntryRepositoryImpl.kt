package vn.id.tozydev.tusu.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.map
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import com.github.michaelbull.result.Result
import com.github.michaelbull.result.andThen
import com.github.michaelbull.result.map
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlin.time.Clock
import kotlin.uuid.Uuid
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.datetime.IllegalTimeZoneException
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.toLocalDateTime
import vn.id.tozydev.tusu.data.db.TransactionScope
import vn.id.tozydev.tusu.data.db.TusuDatabase
import vn.id.tozydev.tusu.data.db.entry.EntryEntity
import vn.id.tozydev.tusu.data.db.entry.deriveText
import vn.id.tozydev.tusu.data.db.entry.reindex
import vn.id.tozydev.tusu.data.db.entry.toDomain
import vn.id.tozydev.tusu.data.db.label.EntryLabelEntity
import vn.id.tozydev.tusu.domain.error.EntryError
import vn.id.tozydev.tusu.domain.model.Entry
import vn.id.tozydev.tusu.domain.model.EntryDraft
import vn.id.tozydev.tusu.domain.model.LabelSelection
import vn.id.tozydev.tusu.domain.model.TRASH_RETENTION
import vn.id.tozydev.tusu.domain.repository.EntryRepository
import vn.id.tozydev.tusu.domain.repository.MediaFileStore

private const val PAGE_SIZE = 20

@ContributesBinding(AppScope::class)
@SingleIn(AppScope::class)
@Inject
class EntryRepositoryImpl(
    private val database: TusuDatabase,
    private val fileStore: MediaFileStore,
    private val clock: Clock,
    private val timeZoneContext: TimeZoneContext,
) : EntryRepository {
    private val entryDao = database.entryDao()
    private val labelDao = database.labelDao()

    override fun timeline(): Flow<PagingData<Entry>> =
        Pager(PagingConfig(pageSize = PAGE_SIZE)) { entryDao.timeline() }
            .flow
            .map { page -> page.map { it.toDomain() } }

    override fun observe(id: Uuid): Flow<Entry?> = entryDao.observe(id).map { it?.toDomain() }

    override fun observeTrash(): Flow<List<Entry>> =
        entryDao.observeTrash().map { rows -> rows.map { it.toDomain() } }

    override suspend fun save(draft: EntryDraft): Result<Unit, EntryError> {
        val zone =
            try {
                timeZoneContext.get(draft.timeZone)
            } catch (_: IllegalTimeZoneException) {
                return Err(EntryError.InvalidTimeZone)
            }
        return deriveText(draft.body).andThen { text ->
            write {
                val now = clock.now()
                val existing = entryDao.find(draft.id)
                entryDao.upsert(
                    EntryEntity(
                        id = draft.id,
                        body = draft.body,
                        textPlain = text.plain,
                        textSearch = text.search,
                        emoji = draft.emoji,
                        occurredAt = draft.occurredAt,
                        timezone = draft.timeZone,
                        localDate = draft.occurredAt.toLocalDateTime(zone).date,
                        createdAt = existing?.createdAt ?: now,
                        updatedAt = now,
                        deletedAt = existing?.deletedAt,
                    ),
                )
                database.reindex(listOf(draft.id))
                Ok(Unit)
            }
        }
    }

    override suspend fun setLabels(
        entryId: Uuid,
        labelIds: List<Uuid>,
    ): Result<Unit, EntryError> = write {
        val entry = entryDao.find(entryId)
        val labels = labelDao.labels().associateBy { it.id }
        if (entry == null || entry.deletedAt != null) return@write Err(EntryError.NotFound)
        if (!labelIds.all(labels::containsKey)) return@write Err(EntryError.LabelNotFound)

        val singleGroups =
            labelDao
                .groups()
                .filter { it.selection == LabelSelection.Single }
                .mapTo(mutableSetOf()) { it.id }
        // Keyed by the single-selection group where there is one, so a later label replaces it.
        val target =
            labelIds
                .associateBy { id -> labels[id]?.groupId?.takeIf { it in singleGroups } ?: id }
                .values
                .toSet()
        val links = labelDao.linksOfEntry(entryId)
        val live = links.filter { it.deletedAt == null }.mapTo(mutableSetOf()) { it.labelId }
        val now = clock.now()
        labelDao.upsertLinks(
            (target - live).map { EntryLabelEntity(entryId, it, now, null) } +
                (live - target).map { EntryLabelEntity(entryId, it, now, now) },
        )
        database.reindex(listOf(entryId))
        Ok(Unit)
    }

    override suspend fun trash(id: Uuid): Result<Unit, EntryError> = write {
        if (entryDao.find(id) == null) return@write Err(EntryError.NotFound)
        entryDao.trash(id, clock.now())
        Ok(Unit)
    }

    override suspend fun restore(id: Uuid): Result<Unit, EntryError> = write {
        if (entryDao.find(id) == null) return@write Err(EntryError.NotFound)
        entryDao.restore(id, clock.now())
        Ok(Unit)
    }

    override suspend fun deletePermanently(id: Uuid): Result<Unit, EntryError> = delete {
        val entry = entryDao.find(id)
        if (entry?.deletedAt == null) Err(EntryError.NotFound) else Ok(listOf(id))
    }
        .map {}

    override suspend fun purgeExpired(): Result<Int, EntryError> = delete {
        Ok(entryDao.trashedUpTo(clock.now() - TRASH_RETENTION))
    }

    /** Removes the rows first and their files only once that has committed. */
    private suspend fun delete(
        select: suspend context(TransactionScope) () -> Result<List<Uuid>, EntryError>,
    ): Result<Int, EntryError> =
        // Not cancellable, or files of deleted rows would be left behind.
        withContext(NonCancellable) {
            write {
                select().map { ids ->
                    val paths = database.mediaDao().allOfEntries(ids).map { it.localPath }
                    entryDao.deleteSearchRows(ids)
                    entryDao.delete(ids)
                    ids.size to paths
                }
            }
                .andThen { [count, paths] ->
                    val failed = fileStore.delete(paths)
                    if (failed == 0) Ok(count) else Err(EntryError.FilesNotDeleted(failed))
                }
        }

    private suspend fun <V> write(
        block: suspend context(TransactionScope) () -> Result<V, EntryError>,
    ): Result<V, EntryError> = database.write(EntryError.StorageFailed, block)
}
