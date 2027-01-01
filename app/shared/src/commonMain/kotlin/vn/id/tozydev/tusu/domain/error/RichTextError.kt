package vn.id.tozydev.tusu.domain.error

/** Why a stored body cannot be opened in the editor. */
sealed interface RichTextError {
    data object Malformed : RichTextError

    /** Written by a newer version of the editor. */
    data object UnsupportedVersion : RichTextError
}
