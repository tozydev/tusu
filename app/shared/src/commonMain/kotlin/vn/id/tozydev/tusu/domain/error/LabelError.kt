package vn.id.tozydev.tusu.domain.error

sealed interface LabelError {
    data object NotFound : LabelError

    data object GroupNotFound : LabelError

    data object BlankName : LabelError

    /** Another label (or group) has this name, ignoring case and diacritics. */
    data object DuplicateName : LabelError

    data object StorageFailed : LabelError
}
