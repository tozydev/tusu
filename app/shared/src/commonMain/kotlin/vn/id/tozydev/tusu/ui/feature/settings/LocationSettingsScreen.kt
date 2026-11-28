package vn.id.tozydev.tusu.ui.feature.settings

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import org.jetbrains.compose.resources.stringResource
import vn.id.tozydev.tusu.domain.model.LocationMode
import vn.id.tozydev.tusu.generated.resources.Res
import vn.id.tozydev.tusu.generated.resources.settings_location
import vn.id.tozydev.tusu.generated.resources.settings_location_mode
import vn.id.tozydev.tusu.ui.feature.settings.component.SettingsChoiceSection
import vn.id.tozydev.tusu.ui.feature.settings.component.SettingsScaffold
import vn.id.tozydev.tusu.ui.feature.settings.component.description
import vn.id.tozydev.tusu.ui.feature.settings.component.label
import vn.id.tozydev.tusu.ui.theme.AppTheme

@Composable
fun LocationSettingsScreen(
    locationMode: LocationMode,
    onBack: () -> Unit,
    onLocationModeChange: (LocationMode) -> Unit,
    modifier: Modifier = Modifier,
) {
    SettingsScaffold(
        title = stringResource(Res.string.settings_location),
        onBack = onBack,
        modifier = modifier,
    ) {
        SettingsChoiceSection(
            title = stringResource(Res.string.settings_location_mode),
            options = LocationMode.entries,
            selected = locationMode,
            onSelect = onLocationModeChange,
            label = { stringResource(it.label) },
            description = { stringResource(it.description) },
        )
    }
}

@Preview
@Composable
private fun LocationSettingsScreenPreview() {
    AppTheme {
        LocationSettingsScreen(
            locationMode = LocationMode.SUGGEST,
            onBack = {},
            onLocationModeChange = {},
        )
    }
}
