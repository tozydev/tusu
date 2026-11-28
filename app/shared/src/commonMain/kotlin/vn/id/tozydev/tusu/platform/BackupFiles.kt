package vn.id.tozydev.tusu.platform

import io.github.oshai.kotlinlogging.KotlinLogging
import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.sink
import io.github.vinceglb.filekit.source
import kotlinx.io.IOException
import kotlinx.io.RawSink
import kotlinx.io.RawSource
import vn.id.tozydev.tusu.domain.error.BackupError
import vn.id.tozydev.tusu.domain.error.Outcome

private val logger = KotlinLogging.logger {}

/** Opens a file the user chose to save a backup to; a file that cannot be opened is an error. */
fun PlatformFile.openBackupSink(): Outcome<RawSink, BackupError> =
    try {
        Outcome.Success(sink())
    } catch (e: IOException) {
        logger.warn(e) { "Could not open the backup file for writing" }
        Outcome.Failure(BackupError.WriteFailed)
    }

/** Opens a backup the user picked; a file that cannot be opened is an error. */
fun PlatformFile.openBackupSource(): Outcome<RawSource, BackupError> =
    try {
        Outcome.Success(source())
    } catch (e: IOException) {
        logger.warn(e) { "Could not open the backup file for reading" }
        Outcome.Failure(BackupError.ReadFailed)
    }
