package vn.id.tozydev.tusu.platform

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import java.util.concurrent.TimeUnit

private const val UNIQUE_WORK_NAME = "purge-trash"

/** A daily [PurgeTrashWorker]; the first run comes right after scheduling. */
@ContributesBinding(AppScope::class)
@SingleIn(AppScope::class)
@Inject
class WorkManagerTrashPurgeScheduler(private val context: Context) : TrashPurgeScheduler {
    override fun schedule() {
        val request = PeriodicWorkRequestBuilder<PurgeTrashWorker>(1, TimeUnit.DAYS).build()
        WorkManager.getInstance(context)
            .enqueueUniquePeriodicWork(UNIQUE_WORK_NAME, ExistingPeriodicWorkPolicy.KEEP, request)
    }
}
