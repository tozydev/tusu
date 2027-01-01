package vn.id.tozydev.tusu.ui.navigation

import androidx.navigation3.runtime.NavKey
import kotlin.uuid.Uuid
import kotlinx.serialization.Serializable

@Serializable
sealed interface AppRoute : NavKey {
    @Serializable data object Timeline : AppRoute

    @Serializable data class Entry(val entryId: Uuid) : AppRoute

    /** The editor for [entryId]; an id with no stored entry starts a new page. */
    @Serializable data class Composer(val entryId: Uuid, val isNew: Boolean = false) : AppRoute
}
