package vn.id.tozydev.tusu.ui.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

sealed interface AppRoute : NavKey {
    @Serializable data object Timeline : AppRoute
}
