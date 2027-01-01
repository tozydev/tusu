package vn.id.tozydev.tusu

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.zacsweers.metrox.viewmodel.LocalMetroViewModelFactory
import vn.id.tozydev.tusu.core.designsystem.theme.AppTheme
import vn.id.tozydev.tusu.core.designsystem.theme.TusuSeedColor
import vn.id.tozydev.tusu.domain.model.AppSettings
import vn.id.tozydev.tusu.domain.model.ThemeColor
import vn.id.tozydev.tusu.domain.model.ThemeMode
import vn.id.tozydev.tusu.ui.navigation.AppNavigation
import vn.id.tozydev.tusu.ui.onboarding.OnboardingRoute

@Composable
fun App(appGraph: AppGraph) {
    // Null until the stored settings are read, so a returning user never sees onboarding flash.
    val stored by appGraph.settingsRepository.settings.collectAsStateWithLifecycle(null)
    val settings = stored ?: AppSettings()
    CompositionLocalProvider(LocalMetroViewModelFactory provides appGraph.metroViewModelFactory) {
        AppTheme(
            isDark = settings.themeMode.isDark,
            seedColor = settings.themeColor.seedColor,
        ) {
            when (stored?.isOnboardingCompleted) {
                null -> Unit
                false -> OnboardingRoute()
                true -> AppNavigation()
            }
        }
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
