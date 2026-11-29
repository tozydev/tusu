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

/** Settings → Data: backup export and import, and the way to the trash. */
@Composable
internal fun DataSettingsRoute(
    onBack: () -> Unit,
    onOpenTrash: () -> Unit,
    modifier: Modifier = Modifier,
) {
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
