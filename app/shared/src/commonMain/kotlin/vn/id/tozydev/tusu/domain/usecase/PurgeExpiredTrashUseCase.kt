package vn.id.tozydev.tusu.domain.usecase

import dev.zacsweers.metro.Inject
import kotlin.time.Clock
import vn.id.tozydev.tusu.domain.error.EntryError
import vn.id.tozydev.tusu.domain.error.Outcome
import vn.id.tozydev.tusu.domain.model.TrashRetention
import vn.id.tozydev.tusu.domain.repository.EntryRepository

/**
 * Deletes permanently the entries that have been in the trash longer than [TrashRetention]; run by
 * the daily background job and at app start.
 */
@Inject
class PurgeExpiredTrashUseCase(
    private val entries: EntryRepository,
    private val clock: Clock,
) {
    /** Returns how many entries were removed. */
    suspend operator fun invoke(): Outcome<Int, EntryError> =
        entries.deleteTrashed(deletedBefore = clock.now() - TrashRetention)
}
