# Schema change, step by step

The app has no destructive-migration fallback: a missing or wrong migration crashes on upgrade instead of wiping the journal. Treat every entity edit as a schema change.

## 1. Write the migration test

Put migration tests in `app/shared/src/jvmTest/kotlin/vn/id/tozydev/tusu/data/db/migration/` using `room3-testing`'s `MigrationTestHelper` with `BundledSQLiteDriver` and the exported schemas in `app/shared/schemas`. Check the installed `room3-testing` source via Android Studio MCP (`search_symbol`) for the exact constructor before writing it.

Each migration case should:

1. Create the database at version `n` from `<n>.json` and insert representative rows with raw SQL (including a soft-deleted row and Vietnamese diacritics such as `Đà Lạt`).
2. Run `Migration(n, n+1)` and validate against `<n+1>.json`.
3. Read the rows back and assert that existing data survived and new columns hold their expected defaults.

## 2. Change the code

1. Edit the entity, DAO and mapper in `data/db/<group>/`. New tables include `id`, `updated_at` and `deleted_at`.
2. Bump `version` in `TusuDatabase.kt` and add any new entities to `entities = [...]`.
3. Add the migration to `ALL_MIGRATIONS` in `data/db/migration/Migrations.kt`:

```kotlin
private val MIGRATION_1_2 =
    object : Migration(1, 2) {
        override suspend fun migrate(connection: SQLiteConnection) {
            connection.execSQL("alter table entries add column mood integer")
        }
    }

val ALL_MIGRATIONS: Array<Migration> = arrayOf(MIGRATION_1_2)
```

   Write migration SQL in lowercase. Prefer `alter table … add column` with a default. For changes SQLite cannot alter in place, create the new table, copy rows, drop the old table, rename, and recreate indices matching the exported schema.
4. Compile (`./gradlew -q --console=plain :app:shared:compileKotlinJvm`) so KSP exports `app/shared/schemas/vn.id.tozydev.tusu.data.db.TusuDatabase/<n+1>.json`. Commit it; never edit an exported schema by hand or modify an old version.

## 3. Follow the data through

- **Search index / derived columns:** if searchable or derived fields change, update index rebuild logic and backfill existing rows inside the migration if needed.
- **Backup:** update backup serialization, import merge and round-trip tests (see [backup.md](backup.md)).
- **Domain + UI:** update domain models, mappers and repository writes (always updating `updated_at`).

## 4. Verify

Run `bash .agents/skills/tusu-workflow/scripts/verify.sh --android` — migration tests run in `allTests`, and the Android build verifies KSP on both targets.
