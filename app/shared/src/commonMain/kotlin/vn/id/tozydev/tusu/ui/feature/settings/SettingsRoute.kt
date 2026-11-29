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
import vn.id.tozydev.tusu.domain.model.LocationMode
import vn.id.tozydev.tusu.generated.resources.Res
import vn.id.tozydev.tusu.generated.resources.backup_file_name
import vn.id.tozydev.tusu.ui.component.place.SavedPlacesViewModel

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
    val places = metroViewModel<SavedPlacesViewModel>()
    SettingsScreen(
        state = state,
        onBack = onBack,
        onOpenPage = onOpenPage,
        onOpenLabels = onOpenLabels,
        modifier = modifier,
        placeCount = places.places.collectAsStateWithLifecycle().value.size,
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
            LocationPageRoute(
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

/** The location page with the saved places, which have a ViewModel of their own. */
@Composable
private fun LocationPageRoute(
    locationMode: LocationMode,
    onBack: () -> Unit,
    onLocationModeChange: (LocationMode) -> Unit,
    modifier: Modifier = Modifier,
) {
    val places = metroViewModel<SavedPlacesViewModel>()
    LocationSettingsScreen(
        locationMode = locationMode,
        places = places.places.collectAsStateWithLifecycle().value,
        actions =
            LocationSettingsActions(
                onBack = onBack,
                onLocationModeChange = onLocationModeChange,
                onAddPlace = places::onAdd,
                onUpdatePlace = places::onUpdate,
                onDeletePlace = places::onDelete,
            ),
        modifier = modifier,
    )
}
