package vn.id.tozydev.tusu.platform

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlin.time.Duration.Companion.days
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import vn.id.tozydev.tusu.domain.error.onFailure
import vn.id.tozydev.tusu.domain.usecase.PurgeExpiredTrashUseCase

private val logger = KotlinLogging.logger {}

/** Purges at start and then daily while the app runs; there is no background job on desktop. */
@ContributesBinding(AppScope::class)
@SingleIn(AppScope::class)
@Inject
class CoroutineTrashPurgeScheduler(
    private val scope: CoroutineScope,
    private val purgeExpiredTrash: PurgeExpiredTrashUseCase,
) : TrashPurgeScheduler {
    private var started = false

    override fun schedule() {
        if (started) return
        started = true
        scope.launch {
            while (isActive) {
                // The trash screen still shows what is left, so a failure only waits for the
                // next round.
                purgeExpiredTrash().onFailure { logger.warn { "Purging the trash failed: $it" } }
                delay(1.days)
            }
        }
    }
}
