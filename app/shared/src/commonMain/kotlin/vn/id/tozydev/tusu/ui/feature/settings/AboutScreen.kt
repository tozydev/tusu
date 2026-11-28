package vn.id.tozydev.tusu.ui.feature.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import vn.id.tozydev.tusu.generated.resources.Res
import vn.id.tozydev.tusu.generated.resources.about_contact
import vn.id.tozydev.tusu.generated.resources.about_contact_value
import vn.id.tozydev.tusu.generated.resources.about_license
import vn.id.tozydev.tusu.generated.resources.about_license_value
import vn.id.tozydev.tusu.generated.resources.about_source
import vn.id.tozydev.tusu.generated.resources.about_tagline
import vn.id.tozydev.tusu.generated.resources.about_version
import vn.id.tozydev.tusu.generated.resources.app_name
import vn.id.tozydev.tusu.generated.resources.ic_code_24px
import vn.id.tozydev.tusu.generated.resources.ic_info_24px
import vn.id.tozydev.tusu.generated.resources.ic_link_24px
import vn.id.tozydev.tusu.generated.resources.ic_sell_24px
import vn.id.tozydev.tusu.generated.resources.settings_about
import vn.id.tozydev.tusu.ui.feature.settings.component.SettingsLinkRow
import vn.id.tozydev.tusu.ui.feature.settings.component.SettingsScaffold
import vn.id.tozydev.tusu.ui.feature.settings.component.SettingsSection
import vn.id.tozydev.tusu.ui.feature.settings.component.SettingsTone
import vn.id.tozydev.tusu.ui.theme.AppTheme

private const val REPOSITORY_URL = "https://github.com/tozydev/tusu"
private const val LICENSE_URL = "$REPOSITORY_URL/blob/main/LICENSE"
private const val ISSUES_URL = "$REPOSITORY_URL/issues"

/** Version, license and where to reach the project; links open in the browser. */
@Composable
fun AboutScreen(versionName: String, onBack: () -> Unit, modifier: Modifier = Modifier) {
    val uriHandler = LocalUriHandler.current
    val tone =
        SettingsTone(
            MaterialTheme.colorScheme.secondaryContainer,
            MaterialTheme.colorScheme.onSecondaryContainer,
        )
    SettingsScaffold(
        title = stringResource(Res.string.settings_about),
        onBack = onBack,
        modifier = modifier,
    ) {
        AboutHeader()
        SettingsSection(count = 4) { index, shape ->
            when (index) {
                0 ->
                    SettingsLinkRow(
                        icon = painterResource(Res.drawable.ic_info_24px),
                        tone = tone,
                        title = stringResource(Res.string.about_version),
                        summary = versionName,
                        onClick = {},
                        shape = shape,
                        showChevron = false,
                    )
                1 ->
                    SettingsLinkRow(
                        icon = painterResource(Res.drawable.ic_sell_24px),
                        tone = tone,
                        title = stringResource(Res.string.about_license),
                        summary = stringResource(Res.string.about_license_value),
                        onClick = { uriHandler.openUri(LICENSE_URL) },
                        shape = shape,
                    )
                2 ->
                    SettingsLinkRow(
                        icon = painterResource(Res.drawable.ic_code_24px),
                        tone = tone,
                        title = stringResource(Res.string.about_source),
                        summary = REPOSITORY_URL.removePrefix("https://"),
                        onClick = { uriHandler.openUri(REPOSITORY_URL) },
                        shape = shape,
                    )
                else ->
                    SettingsLinkRow(
                        icon = painterResource(Res.drawable.ic_link_24px),
                        tone = tone,
                        title = stringResource(Res.string.about_contact),
                        summary = stringResource(Res.string.about_contact_value),
                        onClick = { uriHandler.openUri(ISSUES_URL) },
                        shape = shape,
                    )
            }
        }
    }
}

@Composable
private fun AboutHeader(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth().padding(vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = stringResource(Res.string.app_name).lowercase(),
            style = MaterialTheme.typography.displaySmall,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = stringResource(Res.string.about_tagline),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Preview
@Composable
private fun AboutScreenPreview() {
    AppTheme { AboutScreen(versionName = "2026.11.0", onBack = {}) }
}
