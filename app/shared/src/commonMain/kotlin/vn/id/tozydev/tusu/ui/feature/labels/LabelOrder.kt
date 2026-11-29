package vn.id.tozydev.tusu.ui.feature.labels

/** This list with the item at [from] moved to [to]; out-of-range positions change nothing. */
internal fun <T> List<T>.moved(from: Int, to: Int): List<T> {
    if (from !in indices || to !in indices || from == to) return this
    return toMutableList().apply { add(to, removeAt(from)) }
}
