package vn.id.tozydev.tusu.data.db

import androidx.room3.RoomDatabase
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlinx.coroutines.Dispatchers
import vn.id.tozydev.tusu.data.db.migration.ALL_MIGRATIONS

fun buildTusuDatabase(
    builder: RoomDatabase.Builder<TusuDatabase>,
): TusuDatabase =
    builder
        .setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(Dispatchers.IO)
        .addMigrations(*ALL_MIGRATIONS)
        .build()
