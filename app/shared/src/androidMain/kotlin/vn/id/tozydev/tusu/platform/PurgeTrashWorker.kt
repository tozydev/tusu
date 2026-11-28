package vn.id.tozydev.tusu.platform

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import io.github.oshai.kotlinlogging.KotlinLogging
import vn.id.tozydev.tusu.domain.error.Outcome
import vn.id.tozydev.tusu.domain.usecase.PurgeExpiredTrashUseCase

private val logger = KotlinLogging.logger {}

/** Deletes the entries whose 30 days in the trash are over. */
class PurgeTrashWorker(
    context: Context,
    parameters: WorkerParameters,
    private val purgeExpiredTrash: PurgeExpiredTrashUseCase,
) : CoroutineWorker(context, parameters) {
    override suspend fun doWork(): Result =
        when (val outcome = purgeExpiredTrash()) {
            is Outcome.Success -> Result.success()
            // Nobody waits on this job, so the failure is retried rather than shown; the entries
            // stay visible in the trash, where they can still be deleted by hand.
            is Outcome.Failure -> {
                logger.warn { "Purging the trash failed: ${outcome.error}" }
                Result.retry()
            }
        }
}
