package vn.id.tozydev.tusu.ui.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import androidx.savedstate.serialization.SavedStateConfiguration
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import vn.id.tozydev.tusu.ui.composer.ComposerRoute
import vn.id.tozydev.tusu.ui.entry.EntryRoute
import vn.id.tozydev.tusu.ui.timeline.TimelineRoute

@OptIn(ExperimentalSerializationApi::class)
private val backStackConfiguration = SavedStateConfiguration {
    serializersModule = SerializersModule {
        polymorphic(NavKey::class) {
            subclassesOfSealed<AppRoute>()
        }
    }
}

// The default fade takes 700 ms, which reads as a screen that is slow to open.
private const val SCREEN_FADE_MILLIS = 150

private fun screenFade() =
    fadeIn(tween(SCREEN_FADE_MILLIS)) togetherWith fadeOut(tween(SCREEN_FADE_MILLIS))

@Composable
fun AppNavigation(modifier: Modifier = Modifier) {
    val backStack = rememberNavBackStack(backStackConfiguration, AppRoute.Timeline)
    NavDisplay(
        backStack = backStack,
        modifier = modifier,
        onBack = { backStack.removeLastOrNull() },
        transitionSpec = { screenFade() },
        popTransitionSpec = { screenFade() },
        entryDecorators =
            listOf(
                rememberSaveableStateHolderNavEntryDecorator(),
                rememberViewModelStoreNavEntryDecorator(),
            ),
        entryProvider =
            entryProvider {
                entry<AppRoute.Timeline> {
                    // A second tap during the transition must not open another screen.
                    fun openFromTimeline(route: AppRoute) {
                        if (backStack.lastOrNull() == AppRoute.Timeline) backStack.add(route)
                    }
                    TimelineRoute(
                        onNewEntry = { openFromTimeline(AppRoute.Composer(it, isNew = true)) },
                        onOpenEntry = { openFromTimeline(AppRoute.Entry(it)) },
                    )
                }
                entry<AppRoute.Entry> { route ->
                    EntryRoute(
                        onBack = {
                            if (backStack.lastOrNull() == route) backStack.removeLastOrNull()
                        },
                        onEdit = {
                            if (backStack.lastOrNull() == route) {
                                backStack.add(AppRoute.Composer(route.entryId))
                            }
                        },
                    )
                }
                entry<AppRoute.Composer> { route ->
                    ComposerRoute(
                        entryId = route.entryId,
                        isNew = route.isNew,
                        onClose = {
                            if (backStack.lastOrNull() == route) backStack.removeLastOrNull()
                        },
                    )
                }
            },
    )
}
