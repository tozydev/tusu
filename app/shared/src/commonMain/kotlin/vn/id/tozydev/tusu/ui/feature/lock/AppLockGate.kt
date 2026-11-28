package vn.id.tozydev.tusu.ui.feature.lock

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlin.time.Clock
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import vn.id.tozydev.tusu.domain.repository.AppLockRepository

/**
 * Time in the background after which the app locks again. Shorter trips, such as taking a photo
 * with the camera app, keep it open.
 */
private val RELOCK_AFTER = 30.seconds

/** Decides when the lock screen covers the app: at start and after a while in the background. */
@SingleIn(AppScope::class)
@Inject
class AppLockGate(
    repository: AppLockRepository,
    private val clock: Clock,
    scope: CoroutineScope,
) {
    private val unlocked = MutableStateFlow(false)
    private var backgroundSince: Instant? = null

    /** Null until the lock settings are read, so nothing private shows before then. */
    val isLocked: StateFlow<Boolean?> =
        combine(
                // A disabled lock counts as unlocked, so turning it on later does not lock the
                // app the user has open.
                repository.config.onEach { if (!it.isEnabled) unlocked.value = true },
                unlocked,
            ) { config, isUnlocked ->
                config.isEnabled && !isUnlocked
            }
            .stateIn(scope, SharingStarted.Eagerly, null)

    fun onUnlocked() {
        unlocked.value = true
    }

    fun onBackground() {
        backgroundSince = clock.now()
    }

    fun onForeground() {
        val since = backgroundSince ?: return
        backgroundSince = null
        if (clock.now() - since >= RELOCK_AFTER) unlocked.value = false
    }
}
