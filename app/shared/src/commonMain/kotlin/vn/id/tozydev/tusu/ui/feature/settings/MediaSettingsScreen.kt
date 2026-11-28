package vn.id.tozydev.tusu.ui.feature.settings

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import org.jetbrains.compose.resources.stringResource
import vn.id.tozydev.tusu.domain.model.MediaQuality
import vn.id.tozydev.tusu.generated.resources.Res
import vn.id.tozydev.tusu.generated.resources.settings_media
import vn.id.tozydev.tusu.generated.resources.settings_media_quality
import vn.id.tozydev.tusu.generated.resources.settings_media_quality_note
import vn.id.tozydev.tusu.ui.feature.settings.component.SettingsChoiceSection
import vn.id.tozydev.tusu.ui.feature.settings.component.SettingsScaffold
import vn.id.tozydev.tusu.ui.feature.settings.component.description
import vn.id.tozydev.tusu.ui.feature.settings.component.label
import vn.id.tozydev.tusu.ui.theme.AppTheme

@Composable
fun MediaSettingsScreen(
    mediaQuality: MediaQuality,
    onBack: () -> Unit,
    onMediaQualityChange: (MediaQuality) -> Unit,
    modifier: Modifier = Modifier,
) {
    SettingsScaffold(
        title = stringResource(Res.string.settings_media),
        onBack = onBack,
        modifier = modifier,
    ) {
        SettingsChoiceSection(
            title = stringResource(Res.string.settings_media_quality),
            options = MediaQuality.entries,
            selected = mediaQuality,
            onSelect = onMediaQualityChange,
            label = { stringResource(it.label) },
            description = { stringResource(it.description) },
            footer = stringResource(Res.string.settings_media_quality_note),
        )
    }
}

@Preview
@Composable
private fun MediaSettingsScreenPreview() {
    AppTheme {
        MediaSettingsScreen(
            mediaQuality = MediaQuality.BALANCED,
            onBack = {},
            onMediaQualityChange = {},
        )
    }
}
