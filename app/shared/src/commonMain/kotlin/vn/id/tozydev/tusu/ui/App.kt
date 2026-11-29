package vn.id.tozydev.tusu.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.setSingletonImageLoaderFactory
import dev.zacsweers.metrox.viewmodel.LocalMetroViewModelFactory
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import vn.id.tozydev.tusu.di.AppGraph
import vn.id.tozydev.tusu.domain.model.AppSettings
import vn.id.tozydev.tusu.ui.component.LocalMessageHostState
import vn.id.tozydev.tusu.ui.component.MessageEffect
import vn.id.tozydev.tusu.ui.component.MessageHostState
import vn.id.tozydev.tusu.ui.feature.lock.LockGate
import vn.id.tozydev.tusu.ui.format.ProvideAppDateTimeFormatter
import vn.id.tozydev.tusu.ui.navigation.AppNavigation
import vn.id.tozydev.tusu.ui.platform.ProvideAppLanguage
import vn.id.tozydev.tusu.ui.platform.newAppImageLoader
import vn.id.tozydev.tusu.ui.theme.AppTheme

@Composable
fun App(appGraph: AppGraph, modifier: Modifier = Modifier) {
    setSingletonImageLoaderFactory { context -> newAppImageLoader(context, appGraph.cacheDir) }
    val settings by appGraph.settingsRepository.settings.collectAsStateWithLifecycle(AppSettings())
    val onboardingCompleted by
        remember(appGraph) {
                appGraph.settingsRepository.settings
                    .map { it.isOnboardingCompleted }
                    .distinctUntilChanged()
            }
            .collectAsStateWithLifecycle(null)
    CompositionLocalProvider(LocalMetroViewModelFactory provides appGraph.metroViewModelFactory) {
        ProvideAppLanguage(settings.language) {
            ProvideAppDateTimeFormatter(settings.timeFormat, settings.dateFormat) {
                AppTheme(
                    themeMode = settings.themeMode,
                    seedColor = settings.seedColor?.let(::Color),
                ) {
                    val messageHostState = remember { MessageHostState() }
                    CompositionLocalProvider(LocalMessageHostState provides messageHostState) {
                        MessageEffect(appGraph.appMessages.messages, messageHostState)
                        Surface(modifier = modifier.fillMaxSize()) {
                            LockGate(appGraph.appLockGate) {
                                // Null until read, so the timeline never flashes before
                                // onboarding on the first start.
                                onboardingCompleted?.let { AppNavigation(showOnboarding = !it) }
                            }
                        }
                    }
                }
            }
        }
    }
}
