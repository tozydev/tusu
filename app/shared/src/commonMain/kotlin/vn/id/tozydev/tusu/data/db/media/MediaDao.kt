package vn.id.tozydev.tusu.data.db.media

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Upsert
import kotlin.uuid.Uuid

@Dao
abstract class MediaDao {
    @Query("select * from media where id = :id and deleted_at is null")
    abstract suspend fun find(id: Uuid): MediaEntity?

    /** Includes removed media, whose files are still on disk. */
    @Query("select * from media where entry_id in (:entryIds)")
    abstract suspend fun allOfEntries(entryIds: List<Uuid>): List<MediaEntity>

    @Upsert abstract suspend fun upsert(media: List<MediaEntity>)
}
