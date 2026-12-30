package vn.id.tozydev.tusu.data.db.migration

import androidx.room3.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL

/**
 * Adds the derived text columns and the FTS5 search index. Existing entries get empty derived text;
 * the search index is backfilled by the repository when each entry is next saved, and the timeline
 * keeps working from the body JSON in the meantime.
 */
private val MIGRATION_1_2 =
    object : Migration(1, 2) {
        override suspend fun migrate(connection: SQLiteConnection) {
            connection.execSQL(
                "alter table entries add column text_plain text not null default ''",
            )
            connection.execSQL(
                "alter table entries add column text_search text not null default ''",
            )
            connection.execSQL(
                "create virtual table if not exists `entries_fts` using " +
                    "fts5(`entry_id` UNINDEXED, `text_search`, `label_names`, " +
                    "tokenize=`unicode61`)",
            )
        }
    }

/** Every schema change adds its migration here and a case in `MigrationTest`. */
val ALL_MIGRATIONS: Array<Migration> = arrayOf(MIGRATION_1_2)
