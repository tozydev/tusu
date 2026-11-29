package vn.id.tozydev.tusu.ui.feature.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.zacsweers.metrox.viewmodel.metroViewModel

/** One page of settings, all backed by the same view model. */
@Composable
fun SettingsPageRoute(
    page: SettingsPage,
    onBack: () -> Unit,
    onOpenTrash: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel = metroViewModel<SettingsViewModel>()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val settings = state.settings
    when (page) {
        SettingsPage.APPEARANCE ->
            AppearanceSettingsScreen(
                themeMode = settings.themeMode,
                seedColor = settings.seedColor,
                onBack = onBack,
                onThemeModeChange = viewModel::onThemeModeChange,
                onSeedColorChange = viewModel::onSeedColorChange,
                modifier = modifier,
            )
        SettingsPage.LANGUAGE_FORMAT ->
            LanguageSettingsScreen(
                language = settings.language,
                timeFormat = settings.timeFormat,
                dateFormat = settings.dateFormat,
                onBack = onBack,
                onLanguageChange = viewModel::onLanguageChange,
                onTimeFormatChange = viewModel::onTimeFormatChange,
                onDateFormatChange = viewModel::onDateFormatChange,
                modifier = modifier,
            )
        SettingsPage.LOCATION ->
            LocationSettingsRoute(
                locationMode = settings.locationMode,
                onBack = onBack,
                onLocationModeChange = viewModel::onLocationModeChange,
                modifier = modifier,
            )
        SettingsPage.MEDIA ->
            MediaSettingsScreen(
                mediaQuality = settings.mediaQuality,
                onBack = onBack,
                onMediaQualityChange = viewModel::onMediaQualityChange,
                modifier = modifier,
            )
        SettingsPage.PRIVACY -> PrivacySettingsRoute(onBack = onBack, modifier = modifier)
        SettingsPage.DATA ->
            DataSettingsRoute(onBack = onBack, onOpenTrash = onOpenTrash, modifier = modifier)
        SettingsPage.ABOUT ->
            AboutScreen(versionName = state.versionName, onBack = onBack, modifier = modifier)
    }
}
