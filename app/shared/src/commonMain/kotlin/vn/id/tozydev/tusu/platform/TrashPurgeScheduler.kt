package vn.id.tozydev.tusu.platform

/** Runs `PurgeExpiredTrashUseCase` in the background, now and then once a day. */
interface TrashPurgeScheduler {
    /** Safe to call at every app start; an already scheduled job is kept. */
    fun schedule()
}
