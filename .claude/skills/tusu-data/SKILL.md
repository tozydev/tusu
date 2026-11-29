---
name: tusu-data
description: Tusu's data layer - Room 3 table and column conventions, Entity/Dao/Mapper per table group, soft delete, TransactionScope, the FTS5 search index, derived text columns, DataStore settings, repository implementations, and the full checklist for a schema change (version bump, migration, exported schema, migration test, FTS, backup payload, round-trip test). Use when adding or changing a table, column, query, DAO or repository, touching search, settings storage, or ZIP backup/import.
---

# Tusu data layer

Room 3 (`androidx.room3`) on `BundledSQLiteDriver` (FTS5 available on every platform),
`room3-paging` for the timeline and search, DataStore Preferences for settings.

## Tables and columns

- Table names are **plural snake_case**: `entries`, `media`, `label_groups`, `labels`,
  `entry_labels`, `places`, `entries_fts`. Entity classes are singular: `EntryEntity` with
  `@Entity(tableName = "entries")`.
- Columns are snake_case via `@ColumnInfo(name = "occurred_at")`; Kotlin properties camelCase.
- Primary keys are `Uuid` generated on device (`Uuid.random()`); timestamps are `Instant`. Converters
  live in `data/db/Converters.kt` (Room has no `kotlin.uuid.Uuid` converter).
- **Every table has `updated_at` and `deleted_at`** (soft delete). Reads filter
  `deleted_at IS NULL` unless they are trash or backup queries. Every write sets
  `updated_at = clock.now()` — backup import and v1.1 sync merge rows by `updated_at`.
- Trash keeps entries for `TrashRetention` (30 days); `PurgeExpiredTrashUseCase` hard-deletes after.
- Add an `Index` for every column used in `WHERE`/`ORDER BY` on large tables (see `EntryEntity`).

## One folder per table group

`data/db/<group>/` (`entry/`, `media/`, `label/`, `place/`) holds `XxxEntity`, `XxxDao`,
`XxxMapper.kt` (`toDomain()` / `toEntity()` extension functions), query row classes
(`CalendarRow`, `EntryWithRelations`) and group helpers (`EntryFtsIndex.kt`). Patterns and
snippets: [references/room.md](references/room.md).

## Derived text and search

- `entries.body` stores Compose Rich Editor JSON from `RichTextState.toJson()` **exactly as
  produced**; load with `setJson()`. Never rewrite it — unknown marks must survive.
- `text_plain` and `text_search` are derived from `body` on save via `text/RichText.deriveText()`;
  `text_search` is folded with `foldDiacritics()` (lower-case, diacritics removed, `đ` → `d`).
  Search folds the query the same way. Markdown is generated only for ZIP export.
- `entries_fts` is a standalone FTS5 table rebuilt per entry by `reindexEntry(entryId)` — in the
  **same transaction** as the change. Anything that changes searchable data (body, label names,
  place name, entry labels) must reindex the affected entries (`reindexEntriesWithLabel`…).

## Repositories

Interface in `domain/repository/`, `XxxRepositoryImpl` in `data/repository/` with
`@ContributesBinding(AppScope::class) @SingleIn(AppScope::class) @Inject`, constructor-injected
`TusuDatabase` and `Clock`. The Impl owns consistency:

- reads: `Flow` from the DAO mapped to domain models; paging via `room3-paging`;
- writes: one private `write { }` helper that opens `outcome { database.transaction { … } }` and
  maps `SQLiteException` to `XxxError.StorageFailed` (see `tusu-errors`);
- helpers that must run in a transaction take `context(tx: TransactionScope)`.

## Settings

`SettingsRepositoryImpl` wraps DataStore Preferences; keys are `snake_case` constants at file top
(`stringPreferencesKey("theme_mode")`). Enums are stored by name and read back with a default when
unknown. Settings changes are not schema changes, but a new setting that should survive a backup
needs a field in the backup payload.

## Schema change checklist

Follow [references/schema-change.md](references/schema-change.md) for every entity change — no
exceptions, the database has no destructive-migration fallback. Summary:

- [ ] Entity/Dao/Mapper updated in the group folder; `updated_at`/`deleted_at` present on new tables
- [ ] `TusuDatabase` `version` bumped, new entity listed
- [ ] `Migration(n, n+1)` added to `ALL_MIGRATIONS` in `data/db/migration/Migrations.kt`
- [ ] Schema exported to `app/shared/schemas/vn.id.tozydev.tusu.data.db.TusuDatabase/<n+1>.json`
      (compile generates it) and committed
- [ ] Migration test case for `n → n+1`
- [ ] FTS: reindex if searchable data changed
- [ ] Backup: `BackupPayload` record, `BackupMapper`, importer merge, `SCHEMA_VERSION` bump if
      older readers can't follow; round-trip test updated ([references/backup.md](references/backup.md))
- [ ] Repository tests against the in-memory DB (see `tusu-testing`)
