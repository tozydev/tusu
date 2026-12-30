package vn.id.tozydev.tusu.domain.error

sealed interface EntryError {
    data object NotFound : EntryError

    /** The body is not rich text JSON this version can read; nothing was written. */
    data object UnreadableBody : EntryError

    data object InvalidTimeZone : EntryError

    data object LabelNotFound : EntryError

    /** The entries are gone, but [count] of their media files could not be removed. */
    data class FilesNotDeleted(val count: Int) : EntryError

    data object StorageFailed : EntryError
}
