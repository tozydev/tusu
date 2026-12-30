package vn.id.tozydev.tusu.data.db.label

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Upsert
import kotlin.uuid.Uuid
import kotlinx.coroutines.flow.Flow

@Dao
abstract class LabelDao {
    @Query("select * from label_groups where deleted_at is null order by sort_order, name")
    abstract fun observeGroups(): Flow<List<LabelGroupEntity>>

    @Query("select * from labels where deleted_at is null order by sort_order, name")
    abstract fun observeLabels(): Flow<List<LabelEntity>>

    @Query("select * from label_groups where deleted_at is null order by sort_order, name")
    abstract suspend fun groups(): List<LabelGroupEntity>

    @Query("select * from labels where deleted_at is null order by sort_order, name")
    abstract suspend fun labels(): List<LabelEntity>

    @Upsert abstract suspend fun upsertGroups(groups: List<LabelGroupEntity>)

    @Upsert abstract suspend fun upsertLabels(labels: List<LabelEntity>)

    /** Includes removed links. */
    @Query("select * from entry_labels where entry_id = :entryId")
    abstract suspend fun linksOfEntry(entryId: Uuid): List<EntryLabelEntity>

    @Query("select * from entry_labels where label_id = :labelId and deleted_at is null")
    abstract suspend fun linksOfLabel(labelId: Uuid): List<EntryLabelEntity>

    @Upsert abstract suspend fun upsertLinks(links: List<EntryLabelEntity>)
}
