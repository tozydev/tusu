package vn.id.tozydev.tusu.ui.feature.settings

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import vn.id.tozydev.tusu.generated.resources.Res
import vn.id.tozydev.tusu.generated.resources.ic_delete_24px
import vn.id.tozydev.tusu.generated.resources.settings_data
import vn.id.tozydev.tusu.generated.resources.settings_data_section_trash
import vn.id.tozydev.tusu.generated.resources.settings_data_trash_summary
import vn.id.tozydev.tusu.generated.resources.trash_title
import vn.id.tozydev.tusu.ui.feature.settings.component.SettingsLinkRow
import vn.id.tozydev.tusu.ui.feature.settings.component.SettingsScaffold
import vn.id.tozydev.tusu.ui.feature.settings.component.SettingsSection
import vn.id.tozydev.tusu.ui.feature.settings.component.SettingsTone
import vn.id.tozydev.tusu.ui.theme.AppTheme

/** Where the user's data goes: the trash. */
@Composable
fun DataSettingsScreen(onBack: () -> Unit, onOpenTrash: () -> Unit, modifier: Modifier = Modifier) {
    SettingsScaffold(
        title = stringResource(Res.string.settings_data),
        onBack = onBack,
        modifier = modifier,
    ) {
        SettingsSection(
            count = 1,
            title = stringResource(Res.string.settings_data_section_trash),
        ) { _, shape ->
            SettingsLinkRow(
                icon = painterResource(Res.drawable.ic_delete_24px),
                tone =
                    SettingsTone(
                        MaterialTheme.colorScheme.tertiaryContainer,
                        MaterialTheme.colorScheme.onTertiaryContainer,
                    ),
                title = stringResource(Res.string.trash_title),
                summary = stringResource(Res.string.settings_data_trash_summary),
                onClick = onOpenTrash,
                shape = shape,
            )
        }
    }
}

@Preview
@Composable
private fun DataSettingsScreenPreview() {
    AppTheme { DataSettingsScreen(onBack = {}, onOpenTrash = {}) }
}
