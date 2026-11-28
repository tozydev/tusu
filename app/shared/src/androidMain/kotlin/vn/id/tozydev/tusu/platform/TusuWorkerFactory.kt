package vn.id.tozydev.tusu.platform

import android.content.Context
import androidx.work.ListenableWorker
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters
import vn.id.tozydev.tusu.data.media.MediaJobRunner
import vn.id.tozydev.tusu.domain.usecase.PurgeExpiredTrashUseCase

/**
 * Builds workers that need app dependencies. WorkManager would otherwise construct them with a
 * no-argument constructor, which cannot receive the graph.
 */
class TusuWorkerFactory(
    private val mediaJobRunner: MediaJobRunner,
    private val purgeExpiredTrash: PurgeExpiredTrashUseCase,
) : WorkerFactory() {
    override fun createWorker(
        appContext: Context,
        workerClassName: String,
        workerParameters: WorkerParameters,
    ): ListenableWorker? =
        when (workerClassName) {
            CompressImageWorker::class.java.name ->
                CompressImageWorker(appContext, workerParameters, mediaJobRunner)
            PurgeTrashWorker::class.java.name ->
                PurgeTrashWorker(appContext, workerParameters, purgeExpiredTrash)
            // Null lets WorkManager fall back to its default reflection for other workers.
            else -> null
        }
}
