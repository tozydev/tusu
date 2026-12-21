package vn.id.tozydev.tusu

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.zacsweers.metrox.viewmodel.LocalMetroViewModelFactory
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import vn.id.tozydev.tusu.core.designsystem.theme.AppTheme
import vn.id.tozydev.tusu.core.designsystem.theme.TusuSeedColor
import vn.id.tozydev.tusu.domain.model.AppSettings
import vn.id.tozydev.tusu.domain.model.ThemeColor
import vn.id.tozydev.tusu.domain.model.ThemeMode

@Composable
fun App(appGraph: AppGraph) {
    val settings by appGraph.settingsRepository.settings.collectAsStateWithLifecycle(AppSettings())
    val onboardingCompleted by
        remember(appGraph) {
                appGraph.settingsRepository.settings
                    .map { it.isOnboardingCompleted }
                    .distinctUntilChanged()
            }
            .collectAsStateWithLifecycle(null)
    CompositionLocalProvider(LocalMetroViewModelFactory provides appGraph.metroViewModelFactory) {
        AppTheme(
            isDark = settings.themeMode.isDark,
            seedColor = settings.themeColor.seedColor,
        ) {}
    }
}

private val ThemeMode.isDark: Boolean
    @Composable
    get() =
        when (this) {
            ThemeMode.System -> isSystemInDarkTheme()
            ThemeMode.Light -> false
            ThemeMode.Dark -> true
        }

private val ThemeColor.seedColor: Color
    get() =
        when (this) {
            ThemeColor.Tusu -> TusuSeedColor
        }
