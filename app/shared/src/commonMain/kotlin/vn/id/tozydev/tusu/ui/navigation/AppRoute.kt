package vn.id.tozydev.tusu.ui.navigation

import androidx.navigation3.runtime.NavKey
import kotlin.uuid.Uuid
import kotlinx.datetime.LocalDate
import kotlinx.serialization.Serializable
import vn.id.tozydev.tusu.ui.component.WritingPrompt

/** Every destination of the app; features reach each other only by pushing one of these. */
@Serializable
sealed interface AppRoute : NavKey {
    /** A destination reachable from the floating navigation bar. */
    sealed interface TopLevel : AppRoute

    @Serializable data object Timeline : TopLevel

    @Serializable data object Calendar : TopLevel

    @Serializable data object Media : TopLevel

    /**
     * Writes a new entry, dated [date] and started from [prompt] when given, or edits the one with
     * [entryId].
     */
    @Serializable
    data class Composer(
        val entryId: Uuid? = null,
        val date: LocalDate? = null,
        val prompt: WritingPrompt? = null,
    ) : AppRoute

    /** Shows one entry in full. */
    @Serializable data class EntryDetail(val entryId: Uuid) : AppRoute

    /** Label groups and labels, opened from Settings. */
    @Serializable data object Labels : AppRoute

    /** The main settings list. */
    @Serializable data object Settings : AppRoute

    /** Full-text search with filters, opened from the timeline. */
    @Serializable data object Search : AppRoute

    /** Trashed entries, opened from Settings → Data. */
    @Serializable data object Trash : AppRoute

    /** One page of settings, opened from the main list. */
    @Serializable
    data class SettingsPage(
        val page: vn.id.tozydev.tusu.ui.feature.settings.SettingsPage,
    ) : AppRoute

    /** Full-screen photos of the whole library, opened at [mediaId]. */
    @Serializable data class LibraryViewer(val mediaId: Uuid) : AppRoute

    /** Full-screen photos of one entry, opened at [startIndex]. */
    @Serializable data class Viewer(val entryId: Uuid, val startIndex: Int = 0) : AppRoute
}
