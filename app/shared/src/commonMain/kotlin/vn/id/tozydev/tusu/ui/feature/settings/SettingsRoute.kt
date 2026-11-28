package vn.id.tozydev.tusu.ui.feature.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.zacsweers.metrox.viewmodel.metroViewModel
import io.github.vinceglb.filekit.dialogs.FileKitDialogSettings
import io.github.vinceglb.filekit.dialogs.FileKitType
import io.github.vinceglb.filekit.dialogs.compose.rememberFilePickerLauncher
import io.github.vinceglb.filekit.dialogs.compose.rememberFileSaverLauncher
import org.jetbrains.compose.resources.stringResource
import vn.id.tozydev.tusu.generated.resources.Res
import vn.id.tozydev.tusu.generated.resources.backup_file_name

/** The main settings list. */
@Composable
fun SettingsRoute(
    onBack: () -> Unit,
    onOpenPage: (SettingsPage) -> Unit,
    onOpenLabels: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel = metroViewModel<SettingsViewModel>()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    SettingsScreen(
        state = state,
        onBack = onBack,
        onOpenPage = onOpenPage,
        onOpenLabels = onOpenLabels,
        modifier = modifier,
    )
}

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
            LocationSettingsScreen(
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
        SettingsPage.PRIVACY -> PrivacyRoute(onBack = onBack, modifier = modifier)
        SettingsPage.DATA ->
            DataRoute(onBack = onBack, onOpenTrash = onOpenTrash, modifier = modifier)
        SettingsPage.ABOUT ->
            AboutScreen(versionName = state.versionName, onBack = onBack, modifier = modifier)
    }
}

@Composable
private fun PrivacyRoute(onBack: () -> Unit, modifier: Modifier = Modifier) {
    val viewModel = metroViewModel<PrivacyViewModel>()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    PrivacySettingsScreen(
        state = state,
        actions =
            PrivacyActions(
                onBack = onBack,
                onLockToggle = viewModel::onLockToggle,
                onBiometricsToggle = viewModel::onBiometricsToggle,
                onChangePin = viewModel::onChangePin,
                onPinDigit = viewModel::onPinDigit,
                onPinDelete = viewModel::onPinDelete,
                onPinCancel = viewModel::onPinCancel,
            ),
        modifier = modifier,
    )
}

@Composable
private fun DataRoute(onBack: () -> Unit, onOpenTrash: () -> Unit, modifier: Modifier = Modifier) {
    val viewModel = metroViewModel<BackupViewModel>()
    val running by viewModel.running.collectAsStateWithLifecycle()
    val fileName = stringResource(Res.string.backup_file_name, viewModel.fileStamp())
    val saver =
        rememberFileSaverLauncher(dialogSettings = FileKitDialogSettings.createDefault()) { file ->
            file?.let(viewModel::onExport)
        }
    val picker =
        rememberFilePickerLauncher(type = FileKitType.File(BACKUP_EXTENSION)) { file ->
            file?.let(viewModel::onImport)
        }
    DataSettingsScreen(
        running = running,
        onBack = onBack,
        onExport = { saver.launch(suggestedName = fileName, defaultExtension = BACKUP_EXTENSION) },
        onImport = { picker.launch() },
        onOpenTrash = onOpenTrash,
        modifier = modifier,
    )
}

private const val BACKUP_EXTENSION = "zip"
