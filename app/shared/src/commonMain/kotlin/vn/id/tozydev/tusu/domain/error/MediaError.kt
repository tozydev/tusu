package vn.id.tozydev.tusu.domain.error

sealed interface MediaError {
    data object NotFound : MediaError

    data object EntryNotFound : MediaError

    /** The source could not be read or the copy could not be written. */
    data object ImportFailed : MediaError

    data object StorageFailed : MediaError
}
