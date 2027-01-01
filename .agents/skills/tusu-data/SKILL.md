---
name: tusu-data
description: Tusu's data layer - Room 3 table and column conventions, Entity/Dao/Mapper per table group, soft delete, TransactionScope, rich text and search indexing, DataStore settings, repository implementations, and the full checklist for a schema change (version bump, migration, exported schema, migration test, backup payload, round-trip test). Use when adding or changing a table, column, query, DAO or repository, touching search, settings storage, or ZIP backup/import.
---

# Tusu data layer

Room 3 (`androidx.room3`) on `BundledSQLiteDriver`, `room3-paging` for paged queries, and DataStore Preferences for settings.

## Tables and columns

- Table names are **plural snake_case**: `entries`, `media`, `label_groups`, `labels`, `entry_labels`. Entity classes are singular: `EntryEntity` with `@Entity(tableName = "entries")`.
- Columns are `snake_case` via `@ColumnInfo(name = "occurred_at")`; Kotlin properties are `camelCase`.
- Primary keys are `Uuid` UUIDv7 generated on device with `clock.newUuid()` (`core/util/Uuids.kt`, wraps `Uuid.generateV7NonMonotonicAt`; never `Uuid.random()`); timestamps are `Instant`; calendar dates are `LocalDate`. Converters live in `data/db/Converters.kt` (`@ColumnTypeConverter`).
- **Every table has `updated_at` and `deleted_at`** (soft delete). Reads filter `deleted_at is null` unless they are trash or backup queries. Every write sets `updated_at = clock.now()` so backup imports merge by recency.
- **SQL is written in lowercase** (keywords, data types, clauses and constraints).
- Add an `Index` for columns used in `where`/`order by` on large tables (see `EntryEntity`, `MediaEntity`).

## One folder per table group

`data/db/<group>/` (`entry/`, `label/`, `media/`) holds `XxxEntity`, `XxxDao`, mappers (`toDomain()` / `toEntity()`), and relation/projection row classes (`EntryWithRelations`, `EntryLabelWithLabel`). Patterns and snippets: [references/room.md](references/room.md).

## Rich text and search

- `entries.body` stores Compose Rich Editor JSON from `RichTextState.toJson()` **exactly as produced**; load with `RichTextState.load()` (`core/richtext/`, wraps `setJson()` and returns `RichTextError`). Never rewrite it — unknown marks must survive; a page that was only opened is not saved.
- Derived plain/search text comes from `deriveText` (`data/db/entry/DeriveText.kt`) and folds with `foldDiacritics` (`core/text/`: lower-case, diacritics stripped, `đ` → `d`); search queries fold the same way.
- When an FTS5 index table is present, rebuild affected rows in the **same transaction** as any write that alters searchable data (entry body, label names, entry-label links) with `database.reindex(entryIds)` (`data/db/entry/Reindex.kt`). `entries_fts` has no cascade, so permanent delete removes its rows too.
- `@Relation` returns soft-deleted rows as well; mappers filter them (`EntryMapper.kt`).

## Repositories and storage

Interfaces live in `domain/repository/` (`EntryRepository`, `LabelRepository`, `MediaRepository`, `SettingsRepository`, `BackupRepository`, `MediaFileStore`); implementations live in `data/repository/` and `data/storage/` (`MediaFileStoreImpl`) with `@ContributesBinding(AppScope::class) @SingleIn(AppScope::class) @Inject`.

- **Reads:** Room `Flow`s mapped to domain models; paging via `@DaoReturnTypeConverters(PagingSourceDaoReturnTypeConverter::class)`.
- **Writes:** use `database.write(XxxError.StorageFailed) { … }` (`data/repository/Write.kt`), which runs one transaction and maps `SQLiteException` (see `tusu-errors`). An `Err` returned by the block does not roll back, so validate before the first write.
- Helpers that must run inside a write transaction take `context(tx: TransactionScope)`.

## Settings

`SettingsRepositoryImpl` wraps `DataStore<Preferences>` (provided by `core/di/DataBindings.kt` with `ReplaceFileCorruptionHandler`). Use `snake_case` preference key constants at file top. Store enums by name and fall back to a default when an unknown value is read.

## Schema change checklist

Follow [references/schema-change.md](references/schema-change.md) for every entity change — the database has no destructive-migration fallback.

- [ ] Entity, DAO and mapper updated in `data/db/<group>/`; `updated_at`/`deleted_at` present on new tables
- [ ] `TusuDatabase` `version` bumped and new entities listed
- [ ] `Migration(n, n+1)` added to `ALL_MIGRATIONS` in `data/db/migration/Migrations.kt`
- [ ] Schema JSON exported to `app/shared/schemas/vn.id.tozydev.tusu.data.db.TusuDatabase/<n+1>.json` and committed
- [ ] Migration test case for `n → n+1`
- [ ] Search index updated if searchable data changed
- [ ] Backup payload, merge logic and round-trip test updated if persisted data changed ([references/backup.md](references/backup.md))
- [ ] Critical repository tests updated against the in-memory DB (see `tusu-testing`)
