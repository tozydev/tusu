package vn.id.tozydev.tusu.ui.feature.settings

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import vn.id.tozydev.tusu.generated.resources.Res
import vn.id.tozydev.tusu.generated.resources.backup_export
import vn.id.tozydev.tusu.generated.resources.backup_export_description
import vn.id.tozydev.tusu.generated.resources.backup_exporting
import vn.id.tozydev.tusu.generated.resources.backup_import
import vn.id.tozydev.tusu.generated.resources.backup_import_description
import vn.id.tozydev.tusu.generated.resources.backup_importing
import vn.id.tozydev.tusu.generated.resources.backup_section
import vn.id.tozydev.tusu.generated.resources.ic_delete_24px
import vn.id.tozydev.tusu.generated.resources.ic_download_24px
import vn.id.tozydev.tusu.generated.resources.ic_upload_file_24px
import vn.id.tozydev.tusu.generated.resources.settings_data
import vn.id.tozydev.tusu.generated.resources.settings_data_section_trash
import vn.id.tozydev.tusu.generated.resources.settings_data_trash_summary
import vn.id.tozydev.tusu.generated.resources.trash_title
import vn.id.tozydev.tusu.ui.feature.settings.component.SettingsLinkRow
import vn.id.tozydev.tusu.ui.feature.settings.component.SettingsScaffold
import vn.id.tozydev.tusu.ui.feature.settings.component.SettingsSection
import vn.id.tozydev.tusu.ui.feature.settings.component.SettingsTone
import vn.id.tozydev.tusu.ui.theme.AppTheme

/** The backup (export and import of a ZIP) and the trash. */
@Composable
fun DataSettingsScreen(
    running: BackupTask?,
    onBack: () -> Unit,
    onExport: () -> Unit,
    onImport: () -> Unit,
    onOpenTrash: () -> Unit,
    modifier: Modifier = Modifier,
) {
    SettingsScaffold(
        title = stringResource(Res.string.settings_data),
        onBack = onBack,
        modifier = modifier,
    ) {
        BackupSection(running = running, onExport = onExport, onImport = onImport)
        SettingsSection(
            count = 1,
            title = stringResource(Res.string.settings_data_section_trash),
        ) { _, shape ->
            SettingsLinkRow(
                icon = painterResource(Res.drawable.ic_delete_24px),
                tone = tertiaryTone(),
                title = stringResource(Res.string.trash_title),
                summary = stringResource(Res.string.settings_data_trash_summary),
                onClick = onOpenTrash,
                shape = shape,
            )
        }
    }
}

@Composable
private fun BackupSection(running: BackupTask?, onExport: () -> Unit, onImport: () -> Unit) {
    val tone =
        SettingsTone(
            MaterialTheme.colorScheme.primaryContainer,
            MaterialTheme.colorScheme.onPrimaryContainer,
        )
    SettingsSection(count = 2, title = stringResource(Res.string.backup_section)) { index, shape ->
        if (index == 0) {
            SettingsLinkRow(
                icon = painterResource(Res.drawable.ic_download_24px),
                tone = tone,
                title = stringResource(Res.string.backup_export),
                summary =
                    stringResource(
                        if (running == BackupTask.EXPORT) Res.string.backup_exporting
                        else Res.string.backup_export_description,
                    ),
                // A second backup waits for the first, so the rows do nothing meanwhile.
                onClick = { if (running == null) onExport() },
                shape = shape,
                showChevron = false,
            )
        } else {
            SettingsLinkRow(
                icon = painterResource(Res.drawable.ic_upload_file_24px),
                tone = tone,
                title = stringResource(Res.string.backup_import),
                summary =
                    stringResource(
                        if (running == BackupTask.IMPORT) Res.string.backup_importing
                        else Res.string.backup_import_description,
                    ),
                onClick = { if (running == null) onImport() },
                shape = shape,
                showChevron = false,
            )
        }
    }
}

@Composable
private fun tertiaryTone() =
    SettingsTone(
        MaterialTheme.colorScheme.tertiaryContainer,
        MaterialTheme.colorScheme.onTertiaryContainer,
    )

@Preview
@Composable
private fun DataSettingsScreenPreview() {
    AppTheme {
        DataSettingsScreen(
            running = BackupTask.EXPORT,
            onBack = {},
            onExport = {},
            onImport = {},
            onOpenTrash = {},
        )
    }
}
