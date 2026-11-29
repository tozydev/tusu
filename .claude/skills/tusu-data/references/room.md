# Room patterns in Tusu

## Entity

```kotlin
@Entity(
    tableName = "entries",
    indices = [Index(value = ["deleted_at", "occurred_at"], orders = [Index.Order.ASC, Index.Order.DESC])],
)
data class EntryEntity(
    @PrimaryKey val id: Uuid,
    val body: String,
    @ColumnInfo(name = "text_plain") val textPlain: String,
    @ColumnInfo(name = "occurred_at") val occurredAt: Instant,
    /** Zone id such as `Asia/Ho_Chi_Minh`; kept as text because kotlinx-datetime has no column type. */
    val timezone: String,
    @ColumnInfo(name = "updated_at") val updatedAt: Instant,
    @ColumnInfo(name = "deleted_at") val deletedAt: Instant?,
)
```

- Flatten small value objects into columns (`EntryLocation` → `place_name`, `place_address`,
  `latitude`, `longitude`, `map_snapshot_path`) rather than JSON blobs, so they stay queryable.
- Derived columns the domain doesn't carry (`text_search`, `local_date`) are filled by the mapper
  from arguments the repository computes: `fun Entry.toEntity(textSearch: String)`.

## DAO

```kotlin
@Dao
abstract class LabelDao {
    @Upsert abstract suspend fun upsertGroup(group: LabelGroupEntity)

    @Query("SELECT * FROM label_groups WHERE deleted_at IS NULL ORDER BY sort_order, name")
    abstract fun observeGroups(): Flow<List<LabelGroupEntity>>

    @Query("SELECT MAX(sort_order) FROM label_groups WHERE deleted_at IS NULL")
    abstract suspend fun maxGroupSortOrder(): Int?
}
```

- DAOs are `abstract class`es, so they can hold non-abstract helpers next to the queries.
- Observing queries return `Flow`, one-shot ones are `suspend`; paging queries return
  `PagingSource<Int, …>`.
- Soft delete is an `UPDATE … SET deleted_at = :now, updated_at = :now`, never `DELETE`, except
  for purging trash and removing rows that were never visible.
- Multi-table reads use a `@Relation` row class (`EntryWithRelations`) or a dedicated row
  (`CalendarRow`, `DayEmojiRow`) — not a domain model.

## Mapper

Extension functions in `XxxMapper.kt`: `XxxEntity.toDomain(...)`, `Xxx.toEntity(...)`. Relations
loaded by other DAOs are passed in as parameters. Enums map by name.

## Transactions

```kotlin
suspend fun <R> TusuDatabase.transaction(block: suspend context(TransactionScope) () -> R): R
```

Every multi-statement write goes through `database.transaction { }`. Helpers that require it take
`context(tx: TransactionScope)` so they can't be called outside one:

```kotlin
context(tx: TransactionScope)
suspend fun TusuDatabase.reindexEntry(entryId: Uuid) { … }
```

## Database construction

`data/db/TusuDatabaseFactory.kt` → `buildTusuDatabase(builder, clock, labelNames)` sets the driver,
`Dispatchers.IO`, `addMigrations(*ALL_MIGRATIONS)` and the default-label seed callback. The
platform builder (`androidMain/.../data/db/DatabaseBuilder.kt`) supplies the file path. Tests use
`Room.inMemoryDatabaseBuilder<TusuDatabase>(factory = TusuDatabaseConstructor::initialize)`.
