# Schema change, step by step

The app has no destructive-migration fallback: a missing or wrong migration crashes on upgrade
instead of wiping the journal. Treat every entity edit as a schema change.

## 1. Write the test first

The first schema change after version 1 also creates the migration test harness, since none exists
yet. Put it in `app/shared/src/jvmTest/kotlin/vn/id/tozydev/tusu/data/db/migration/MigrationTest.kt`
using `room3-testing`'s `MigrationTestHelper` (already a `commonTest` dependency) with
`BundledSQLiteDriver` and the exported schemas in `app/shared/schemas`. Check the current
`room3-testing` API (Context7 / the AndroidX docs) for the exact constructor before writing it.

Each migration gets a case that:

1. creates the database at version `n` from the exported schema and inserts representative rows
   with raw SQL (including a soft-deleted row and non-ASCII text such as `Đà Lạt`);
2. runs `Migration(n, n+1)` and validates against `<n+1>.json`;
3. reads the rows back and asserts that data survived and new columns hold their defaults.

`Migrations.kt` already promises this: *"Every schema change adds its migration here and a case in
`MigrationTest`."*

## 2. Change the code

1. Edit the entity (and DAO/mapper) in `data/db/<group>/`. New tables get `id`, `updated_at`,
   `deleted_at`.
2. Bump `version` in `TusuDatabase` and add new entities to `entities = [...]`.
3. Add the migration:

```kotlin
private val MIGRATION_1_2 =
    object : Migration(1, 2) {
        override suspend fun migrate(connection: SQLiteConnection) {
            connection.execSQL("ALTER TABLE entries ADD COLUMN mood INTEGER")
        }
    }

val ALL_MIGRATIONS: Array<Migration> = arrayOf(MIGRATION_1_2)
```

   Prefer `ALTER TABLE … ADD COLUMN` with a default. For a column change SQLite can't alter,
   create the new table, copy, drop, rename — inside the migration. Recreate indices exactly as the
   exported schema lists them.
4. Compile (`:app:shared:compileKotlinJvm`) — KSP writes
   `app/shared/schemas/vn.id.tozydev.tusu.data.db.TusuDatabase/<n+1>.json`. Commit it; never edit
   an exported schema by hand or change an old one.

## 3. Follow the data through

- **FTS:** if the change affects searchable text, update `reindexEntry` and decide whether the
  migration must rebuild `entries_fts` for existing rows.
- **Derived columns:** if derivation from `body` changes, existing rows need a backfill
  (migration or a one-off job), not just new saves.
- **Backup:** see [backup.md](backup.md).
- **Domain + UI:** model fields, mappers, repository writes (set `updated_at`), sample data in
  `data/sample/` if it should show the new field.

## 4. Verify

`bash .claude/skills/tusu-workflow/scripts/verify.sh --android` — migration tests run in
`allTests`; the Android build confirms KSP on both targets.
