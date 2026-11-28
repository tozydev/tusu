package vn.id.tozydev.tusu.ui.feature.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import vn.id.tozydev.tusu.domain.model.ThemeMode
import vn.id.tozydev.tusu.generated.resources.Res
import vn.id.tozydev.tusu.generated.resources.accent_custom
import vn.id.tozydev.tusu.generated.resources.accent_wallpaper
import vn.id.tozydev.tusu.generated.resources.settings_accent
import vn.id.tozydev.tusu.generated.resources.settings_appearance
import vn.id.tozydev.tusu.generated.resources.settings_theme_mode
import vn.id.tozydev.tusu.ui.feature.settings.component.AccentColorPicker
import vn.id.tozydev.tusu.ui.feature.settings.component.AccentSeeds
import vn.id.tozydev.tusu.ui.feature.settings.component.SettingsChoiceRow
import vn.id.tozydev.tusu.ui.feature.settings.component.SettingsChoiceSection
import vn.id.tozydev.tusu.ui.feature.settings.component.SettingsScaffold
import vn.id.tozydev.tusu.ui.feature.settings.component.SettingsSection
import vn.id.tozydev.tusu.ui.feature.settings.component.label
import vn.id.tozydev.tusu.ui.theme.AppTheme

/** Light or dark, and the accent: the wallpaper colour or one of the offered seeds. */
@Composable
fun AppearanceSettingsScreen(
    themeMode: ThemeMode,
    seedColor: Int?,
    onBack: () -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onSeedColorChange: (Int?) -> Unit,
    modifier: Modifier = Modifier,
) {
    SettingsScaffold(
        title = stringResource(Res.string.settings_appearance),
        onBack = onBack,
        modifier = modifier,
    ) {
        SettingsChoiceSection(
            title = stringResource(Res.string.settings_theme_mode),
            options = ThemeMode.entries,
            selected = themeMode,
            onSelect = onThemeModeChange,
            label = { stringResource(it.label) },
        )
        AccentSection(seedColor = seedColor, onSeedColorChange = onSeedColorChange)
    }
}

@Composable
private fun AccentSection(
    seedColor: Int?,
    onSeedColorChange: (Int?) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        SettingsSection(count = 2, title = stringResource(Res.string.settings_accent)) {
            index,
            shape ->
            if (index == 0) {
                SettingsChoiceRow(
                    title = stringResource(Res.string.accent_wallpaper),
                    selected = seedColor == null,
                    onClick = { onSeedColorChange(null) },
                    shape = shape,
                )
            } else {
                SettingsChoiceRow(
                    title = stringResource(Res.string.accent_custom),
                    selected = seedColor != null,
                    // Choosing "custom" without a swatch starts from the first seed.
                    onClick = { if (seedColor == null) onSeedColorChange(DefaultCustomSeed) },
                    shape = shape,
                )
            }
        }
        if (seedColor != null) {
            AccentColorPicker(selected = seedColor, onSelect = onSeedColorChange)
        }
    }
}

private val DefaultCustomSeed: Int = AccentSeeds.first().toArgb()

@Preview
@Composable
private fun AppearanceSettingsScreenPreview() {
    AppTheme {
        AppearanceSettingsScreen(
            themeMode = ThemeMode.SYSTEM,
            seedColor = 0xFF3D5F90.toInt(),
            onBack = {},
            onThemeModeChange = {},
            onSeedColorChange = {},
        )
    }
}
