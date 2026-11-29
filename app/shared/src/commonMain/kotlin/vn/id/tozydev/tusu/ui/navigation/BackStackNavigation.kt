package vn.id.tozydev.tusu.ui.navigation

import androidx.navigation3.runtime.NavKey
import kotlin.uuid.Uuid
import kotlinx.datetime.LocalDate
import vn.id.tozydev.tusu.ui.component.WritingPrompt
import vn.id.tozydev.tusu.ui.feature.settings.SettingsPage

// The back stack is [Timeline, <other tab>?, Search?, EntryDetail?, Composer? | Viewer?], or
// [Timeline, <other tab>?, Settings, SettingsPage? | Labels?, Trash?]: Timeline is always the root
// so that back from any tab lands there, and the other tabs replace each other instead of piling
// up. The entry detail sits on a tab or on search, and the composer or the viewer sits on the
// detail.

val List<NavKey>.currentRoute: AppRoute?
    get() = lastOrNull() as? AppRoute

/** The selected tab, or null while a non-tab destination such as the composer is on top. */
val List<NavKey>.currentTab: AppRoute.TopLevel?
    get() = currentRoute as? AppRoute.TopLevel

val List<NavKey>.showsNavigationBar: Boolean
    get() = currentTab != null

/** Returns whether the stack changed; re-selecting the tab or selecting off a tab is a no-op. */
fun MutableList<NavKey>.selectTab(tab: AppRoute.TopLevel): Boolean {
    val current = currentTab ?: return false
    if (current == tab) return false
    clear()
    add(AppRoute.Timeline)
    if (tab != AppRoute.Timeline) add(tab)
    return true
}

/** Opens the entry detail over the current tab; returns false when a tab is not on top. */
fun MutableList<NavKey>.openEntry(entryId: Uuid): Boolean {
    val overList = currentRoute == AppRoute.Search || currentRoute is AppRoute.LibraryViewer
    if (currentTab == null && !overList) return false
    add(AppRoute.EntryDetail(entryId))
    return true
}

/** Opens the library viewer over the Media tab; returns false from any other route. */
fun MutableList<NavKey>.openLibraryViewer(mediaId: Uuid): Boolean {
    if (currentTab != AppRoute.Media) return false
    add(AppRoute.LibraryViewer(mediaId))
    return true
}

/** Opens search over a tab; returns false from any other route. */
fun MutableList<NavKey>.openSearch(): Boolean {
    if (currentTab == null) return false
    add(AppRoute.Search)
    return true
}

/** Opens the composer over a tab or the entry detail; returns false from any other route. */
fun MutableList<NavKey>.openComposer(
    entryId: Uuid? = null,
    date: LocalDate? = null,
    prompt: WritingPrompt? = null,
): Boolean {
    if (!canOpenOverContent()) return false
    add(AppRoute.Composer(entryId, date, prompt))
    return true
}

/** Opens the viewer over a tab or the entry detail; returns false from any other route. */
fun MutableList<NavKey>.openViewer(entryId: Uuid, startIndex: Int = 0): Boolean {
    if (!canOpenOverContent()) return false
    add(AppRoute.Viewer(entryId, startIndex))
    return true
}

/** Opens the label screen over the settings list; returns false from any other route. */
fun MutableList<NavKey>.openLabels(): Boolean {
    if (currentRoute != AppRoute.Settings) return false
    add(AppRoute.Labels)
    return true
}

/** Opens the settings list over a tab; returns false from any other route. */
fun MutableList<NavKey>.openSettings(): Boolean {
    if (currentTab == null) return false
    add(AppRoute.Settings)
    return true
}

/** Opens the trash over Settings → Data; returns false from any other route. */
fun MutableList<NavKey>.openTrash(): Boolean {
    if (currentRoute != AppRoute.SettingsPage(SettingsPage.DATA)) return false
    add(AppRoute.Trash)
    return true
}

/** Opens one settings page over the settings list; returns false from any other route. */
fun MutableList<NavKey>.openSettingsPage(page: SettingsPage): Boolean {
    if (currentRoute != AppRoute.Settings) return false
    add(AppRoute.SettingsPage(page))
    return true
}

private fun List<NavKey>.canOpenOverContent(): Boolean =
    currentTab != null || currentRoute is AppRoute.EntryDetail

/** Pops the top route; returns false when only the root is left, i.e. the app should close. */
fun MutableList<NavKey>.navigateBack(): Boolean {
    if (size <= 1) return false
    removeAt(lastIndex)
    return true
}
