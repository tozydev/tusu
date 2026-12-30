package vn.id.tozydev.tusu.data.repository

import androidx.sqlite.SQLiteException
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Result
import io.github.oshai.kotlinlogging.KotlinLogging
import vn.id.tozydev.tusu.data.db.TransactionScope
import vn.id.tozydev.tusu.data.db.TusuDatabase
import vn.id.tozydev.tusu.data.db.transaction

private val logger = KotlinLogging.logger {}

/**
 * Runs [block] in one write transaction and maps a database failure to [storageError]. An `Err`
 * returned by [block] does not roll back, so it has to be returned before the first write.
 */
internal suspend fun <V, E> TusuDatabase.write(
    storageError: E,
    block: suspend context(TransactionScope) () -> Result<V, E>,
): Result<V, E> =
    try {
        transaction { block() }
    } catch (e: SQLiteException) {
        logger.error(e) { "Database write failed" }
        Err(storageError)
    }
