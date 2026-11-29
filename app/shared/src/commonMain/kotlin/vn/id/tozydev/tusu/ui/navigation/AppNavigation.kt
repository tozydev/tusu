package vn.id.tozydev.tusu.ui.navigation

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.scene.Scene
import androidx.navigation3.ui.NavDisplay
import vn.id.tozydev.tusu.ui.component.LocalMessageHostState
import vn.id.tozydev.tusu.ui.feature.calendar.CalendarRoute
import vn.id.tozydev.tusu.ui.feature.composer.ComposerRoute
import vn.id.tozydev.tusu.ui.feature.entry.EntryDetailRoute
import vn.id.tozydev.tusu.ui.feature.labels.LabelsRoute
import vn.id.tozydev.tusu.ui.feature.media.MediaRoute
import vn.id.tozydev.tusu.ui.feature.onboarding.OnboardingRoute
import vn.id.tozydev.tusu.ui.feature.search.SearchRoute
import vn.id.tozydev.tusu.ui.feature.settings.SettingsPageRoute
import vn.id.tozydev.tusu.ui.feature.settings.SettingsRoute
import vn.id.tozydev.tusu.ui.feature.timeline.TimelineRoute
import vn.id.tozydev.tusu.ui.feature.trash.TrashRoute
import vn.id.tozydev.tusu.ui.feature.viewer.LibraryViewerRoute
import vn.id.tozydev.tusu.ui.feature.viewer.ViewerRoute

/**
 * The navigation host and app frame, or onboarding while [showOnboarding]. Needs
 * [LocalMessageHostState] to be provided.
 */
@Composable
fun AppNavigation(showOnboarding: Boolean, modifier: Modifier = Modifier) {
    val backStack = rememberNavBackStack(AppRouteSavedStateConfiguration, AppRoute.Timeline)
    val currentTab = backStack.currentTab
    // Keeps the bar's selection while it animates out over a non-tab destination.
    var lastTab by remember { mutableStateOf<AppRoute.TopLevel>(AppRoute.Timeline) }
    LaunchedEffect(currentTab) { currentTab?.let { lastTab = it } }

    AppFrame(
        selectedTab = currentTab ?: lastTab,
        barVisible = !showOnboarding && backStack.showsNavigationBar,
        onTabSelect = { backStack.selectTab(it) },
        onNewEntryClick = { backStack.openComposer() },
        messageHostState = LocalMessageHostState.current,
        modifier = modifier,
    ) { contentPadding ->
        Crossfade(targetState = showOnboarding) { onboarding ->
            if (onboarding) {
                // The back stack stays above, so the composer opened here waits underneath.
                OnboardingRoute(onWriteFirst = { backStack.openComposer(prompt = it) })
            } else {
                AppNavDisplay(backStack = backStack, contentPadding = contentPadding)
            }
        }
    }
}

@Composable
private fun AppNavDisplay(
    backStack: MutableList<NavKey>,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    val entries =
        remember(backStack, contentPadding) {
            entryProvider<NavKey> {
                entry<AppRoute.Timeline> {
                    TimelineRoute(
                        contentPadding,
                        onNewEntryClick = { backStack.openComposer() },
                        onEntryClick = { backStack.openEntry(it) },
                        onSettingsClick = { backStack.openSettings() },
                        onSearchClick = { backStack.openSearch() },
                    )
                }
                entry<AppRoute.Search> {
                    SearchRoute(
                        onBack = { backStack.navigateBack() },
                        onEntryClick = { backStack.openEntry(it) },
                    )
                }
                entry<AppRoute.Settings> {
                    SettingsRoute(
                        onBack = { backStack.navigateBack() },
                        onOpenPage = { backStack.openSettingsPage(it) },
                        onOpenLabels = { backStack.openLabels() },
                    )
                }
                entry<AppRoute.SettingsPage> { route ->
                    SettingsPageRoute(
                        page = route.page,
                        onBack = { backStack.navigateBack() },
                        onOpenTrash = { backStack.openTrash() },
                    )
                }
                entry<AppRoute.Trash> { TrashRoute(onBack = { backStack.navigateBack() }) }
                entry<AppRoute.Calendar> {
                    CalendarRoute(
                        contentPadding,
                        onNewEntryForDay = { backStack.openComposer(date = it) },
                        onEntryClick = { backStack.openEntry(it) },
                    )
                }
                entry<AppRoute.Media> {
                    MediaRoute(
                        contentPadding,
                        onPhotoClick = { backStack.openLibraryViewer(it) },
                        onEntryClick = { backStack.openEntry(it) },
                    )
                }
                entry<AppRoute.LibraryViewer> { route ->
                    LibraryViewerRoute(
                        mediaId = route.mediaId,
                        onClose = { backStack.navigateBack() },
                        onOpenEntry = { backStack.openEntry(it) },
                    )
                }
                entry<AppRoute.Labels> { LabelsRoute(onBack = { backStack.navigateBack() }) }
                entry<AppRoute.Composer>(metadata = ComposerMetadata) { route ->
                    ComposerRoute(
                        entryId = route.entryId,
                        date = route.date,
                        prompt = route.prompt,
                        onClose = { backStack.navigateBack() },
                    )
                }
                entry<AppRoute.EntryDetail> { route ->
                    EntryDetailRoute(
                        entryId = route.entryId,
                        onBack = { backStack.navigateBack() },
                        onEdit = { backStack.openComposer(it) },
                        onOpenViewer = { index -> backStack.openViewer(route.entryId, index) },
                    )
                }
                entry<AppRoute.Viewer> { route ->
                    ViewerRoute(
                        entryId = route.entryId,
                        startIndex = route.startIndex,
                        onClose = { backStack.navigateBack() },
                    )
                }
            }
        }
    NavDisplay(
        backStack = backStack,
        modifier = modifier,
        onBack = { backStack.navigateBack() },
        entryDecorators =
            listOf(
                rememberSaveableStateHolderNavEntryDecorator(),
                rememberViewModelStoreNavEntryDecorator(),
            ),
        transitionSpec = fadeThroughTransition(),
        popTransitionSpec = fadeThroughTransition(),
        entryProvider = entries,
    )
}

private val ComposerMetadata =
    NavDisplay.transitionSpec(composerEnterTransition()) +
        NavDisplay.popTransitionSpec(composerExitTransition()) +
        NavDisplay.predictivePopTransitionSpec { composerExitTransition<Scene<*>>().invoke(this) }
