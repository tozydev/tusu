package vn.id.tozydev.tusu.domain.model

import kotlin.time.Clock
import kotlin.time.Duration.Companion.days

/** How long a trashed entry is kept before it is deleted permanently. */
val TrashRetention = 30.days

private const val MINUTES_PER_DAY = 24 * 60

/**
 * Whole days until the entry leaves the trash for good, counting a started day as left; 0 once it
 * is due, null when it is not in the trash.
 */
context(clock: Clock)
fun Entry.trashDaysLeft(): Int? {
    val deleted = deletedAt ?: return null
    val left = deleted + TrashRetention - clock.now()
    val minutes = left.inWholeMinutes
    if (minutes <= 0) return 0
    return ((minutes + MINUTES_PER_DAY - 1) / MINUTES_PER_DAY).toInt()
}
