# Room 3 patterns in Tusu

## Entity

From `data/db/entry/EntryEntity.kt`:

```kotlin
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
    val emoji: String?,
    @ColumnInfo(name = "occurred_at") val occurredAt: Instant,
    val timezone: String,
    @ColumnInfo(name = "local_date") val localDate: LocalDate,
    @ColumnInfo(name = "created_at") val createdAt: Instant,
    @ColumnInfo(name = "updated_at") val updatedAt: Instant,
    @ColumnInfo(name = "deleted_at") val deletedAt: Instant?,
)
```

- Flatten small value objects into columns rather than JSON blobs so they remain queryable.
- Converters in `data/db/Converters.kt` use Room 3's `@ColumnTypeConverter` and are registered via `@ColumnTypeConverters(Converters::class)` on `TusuDatabase`.

## DAO and relations

```kotlin
@Dao
@DaoReturnTypeConverters(PagingSourceDaoReturnTypeConverter::class)
abstract class EntryDao {
    // Observing queries return Flow; one-shot queries are suspend; paged queries return PagingSource
}
```

- DAOs are `abstract class`es so they can hold non-abstract helpers next to queries.
- Write all SQL in lowercase (keywords, data types, clauses, constraints).
- Soft delete is `update … set deleted_at = :now, updated_at = :now`, never `delete`, except when purging expired trash.
- Multi-table reads use `@Relation` projection classes (e.g. `EntryWithRelations`, `EntryLabelWithLabel`) with Room 3's plural `parentColumns` / `entityColumns` attributes — never domain models directly.

## Mapper

Extension functions (`XxxEntity.toDomain(...)`, `Xxx.toEntity(...)`) live in the table group folder (`data/db/<group>/`). Pass related rows loaded from other DAOs as parameters; map enums by name.

## Transactions

From `data/db/TransactionScope.kt`:

```kotlin
suspend fun <R> TusuDatabase.transaction(block: suspend context(TransactionScope) () -> R): R =
    withWriteTransaction {
        block(TransactionScope())
    }
```

Every multi-statement write runs inside `database.transaction { }`. Helpers that must not execute outside a write transaction require `context(tx: TransactionScope)`.

## Database construction

`data/db/TusuDatabaseFactory.kt` → `buildTusuDatabase(builder)` configures `BundledSQLiteDriver()`, `Dispatchers.IO`, and `addMigrations(*ALL_MIGRATIONS)`. Platform builders (`androidMain/.../data/db/DatabaseBuilder.kt`, `jvmMain/.../data/db/DatabaseBuilder.kt`) supply the file path; tests use `Room.inMemoryDatabaseBuilder<TusuDatabase>(factory = TusuDatabaseConstructor::initialize)`.
