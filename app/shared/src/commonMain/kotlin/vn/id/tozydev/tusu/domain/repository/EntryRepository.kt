package vn.id.tozydev.tusu.domain.repository

import androidx.paging.PagingData
import com.github.michaelbull.result.Result
import kotlin.uuid.Uuid
import kotlinx.coroutines.flow.Flow
import vn.id.tozydev.tusu.domain.error.EntryError
import vn.id.tozydev.tusu.domain.model.Entry
import vn.id.tozydev.tusu.domain.model.EntryDraft

interface EntryRepository {
    /** Non-trashed entries, newest first. */
    fun timeline(): Flow<PagingData<Entry>>

    /** Null once the entry is trashed or deleted. */
    fun observe(id: Uuid): Flow<Entry?>

    /** Trashed entries, most recently trashed first. */
    fun observeTrash(): Flow<List<Entry>>

    /** Creates or updates; saving a trashed entry keeps it in the trash. */
    suspend fun save(draft: EntryDraft): Result<Unit, EntryError>

    /**
     * Replaces the entry's labels. When several belong to one single-selection group, the last one
     * in [labelIds] wins.
     */
    suspend fun setLabels(entryId: Uuid, labelIds: List<Uuid>): Result<Unit, EntryError>

    suspend fun trash(id: Uuid): Result<Unit, EntryError>

    suspend fun restore(id: Uuid): Result<Unit, EntryError>

    /** Only a trashed entry can be deleted for good. */
    suspend fun deletePermanently(id: Uuid): Result<Unit, EntryError>

    /** Deletes entries trashed longer than the retention period and returns how many. */
    suspend fun purgeExpired(): Result<Int, EntryError>
}
