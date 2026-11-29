package vn.id.tozydev.tusu.ui.feature.composer.session

import kotlin.uuid.Uuid
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * The media a session added and removed, so closing it can offer Undo. Written by media jobs on the
 * app scope, which can run on several threads at once.
 */
internal class SessionMediaLedger {
    private val lock = Mutex()
    private val added = mutableSetOf<Uuid>()
    private val removed = mutableSetOf<Uuid>()

    suspend fun onAdded(id: Uuid) = lock.withLock { added += id }

    // A photo added and removed in the same session is not kept, so there is nothing for the
    // closing Undo to restore.
    suspend fun onRemoved(id: Uuid) = lock.withLock { if (!added.remove(id)) removed += id }

    suspend fun onRestored(id: Uuid) = lock.withLock { if (!removed.remove(id)) added += id }

    suspend fun changes(): MediaChanges = lock.withLock {
        MediaChanges(added.toSet(), removed.toSet())
    }
}
