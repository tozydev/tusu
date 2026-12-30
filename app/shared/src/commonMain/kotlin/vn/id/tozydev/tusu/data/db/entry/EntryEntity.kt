package vn.id.tozydev.tusu.data.db.entry

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.Index
import androidx.room3.PrimaryKey
import kotlin.time.Instant
import kotlin.uuid.Uuid
import kotlinx.datetime.LocalDate

@Entity(
    tableName = "entries",
    indices =
        [
            Index(
                value = ["deleted_at", "occurred_at"],
                orders = [Index.Order.ASC, Index.Order.DESC],
            ),
            Index(value = ["local_date"]),
        ],
)
data class EntryEntity(
    @PrimaryKey val id: Uuid,
    val body: String,
    /** Preview text derived from [body]; kept out of the rich text JSON so lists can read it. */
    @ColumnInfo(name = "text_plain") val textPlain: String,
    /** [textPlain] folded to lowercase without diacritics; also stored in `entries_fts`. */
    @ColumnInfo(name = "text_search") val textSearch: String,
    val emoji: String?,
    @ColumnInfo(name = "occurred_at") val occurredAt: Instant,
    val timezone: String,
    @ColumnInfo(name = "local_date") val localDate: LocalDate,
    @ColumnInfo(name = "created_at") val createdAt: Instant,
    @ColumnInfo(name = "updated_at") val updatedAt: Instant,
    @ColumnInfo(name = "deleted_at") val deletedAt: Instant?,
)
