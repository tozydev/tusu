package vn.id.tozydev.tusu.ui.composer

/** What happens to the stored page when the editor closes. */
enum class CloseDecision {
    Keep,
    DeletePermanently,
}

/** Only an empty page created in this session is removed; an older page is never discarded. */
fun decideOnClose(isEmpty: Boolean, isNew: Boolean, isStored: Boolean): CloseDecision =
    if (isEmpty && isNew && isStored) CloseDecision.DeletePermanently else CloseDecision.Keep
