package vn.id.tozydev.tusu.data.db.entry

import androidx.paging.PagingSource
import androidx.room3.ColumnInfo
import androidx.room3.Dao
import androidx.room3.DaoReturnTypeConverters
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.Upsert
import androidx.room3.paging.PagingSourceDaoReturnTypeConverter
import kotlin.time.Instant
import kotlin.uuid.Uuid
import kotlinx.coroutines.flow.Flow

/** A live label name of one entry, as read for the search index. */
data class EntryLabelName(
    @ColumnInfo(name = "entry_id") val entryId: Uuid,
    val name: String,
)

@Dao
@DaoReturnTypeConverters(PagingSourceDaoReturnTypeConverter::class)
abstract class EntryDao {
    @Transaction
    @Query("select * from entries where deleted_at is null order by occurred_at desc, id desc")
    abstract fun timeline(): PagingSource<Int, EntryWithRelations>

    @Transaction
    @Query("select * from entries where id = :id and deleted_at is null")
    abstract fun observe(id: Uuid): Flow<EntryWithRelations?>

    @Transaction
    @Query("select * from entries where deleted_at is not null order by deleted_at desc, id desc")
    abstract fun observeTrash(): Flow<List<EntryWithRelations>>

    /** Includes trashed entries. */
    @Query("select * from entries where id = :id") abstract suspend fun find(id: Uuid): EntryEntity?

    /** Includes trashed entries. */
    @Query("select * from entries where id in (:ids)")
    abstract suspend fun findAll(ids: List<Uuid>): List<EntryEntity>

    @Upsert abstract suspend fun upsert(entry: EntryEntity)

    /** Leaves an already trashed entry, and so its first timestamp, alone. */
    @Query(
        "update entries set deleted_at = :now, updated_at = :now " +
            "where id = :id and deleted_at is null",
    )
    abstract suspend fun trash(id: Uuid, now: Instant)

    @Query(
        "update entries set deleted_at = null, updated_at = :now " +
            "where id = :id and deleted_at is not null",
    )
    abstract suspend fun restore(id: Uuid, now: Instant)

    @Query("select id from entries where deleted_at is not null and deleted_at <= :cutoff")
    abstract suspend fun trashedUpTo(cutoff: Instant): List<Uuid>

    /** Cascades to media and label links, but not to the search index. */
    @Query("delete from entries where id in (:ids)") abstract suspend fun delete(ids: List<Uuid>)

    @Query(
        "select entry_labels.entry_id, labels.name from entry_labels " +
            "join labels on labels.id = entry_labels.label_id " +
            "where entry_labels.entry_id in (:entryIds) " +
            "and entry_labels.deleted_at is null and labels.deleted_at is null " +
            "order by labels.sort_order, labels.name",
    )
    abstract suspend fun labelNames(entryIds: List<Uuid>): List<EntryLabelName>

    @Query("delete from entries_fts where entry_id in (:entryIds)")
    abstract suspend fun deleteSearchRows(entryIds: List<Uuid>)

    @Insert abstract suspend fun insertSearchRows(rows: List<EntryFtsEntity>)
}
