package vn.id.tozydev.tusu.ui.feature.settings

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.tooling.preview.Preview
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import vn.id.tozydev.tusu.domain.model.AppSettings
import vn.id.tozydev.tusu.generated.resources.Res
import vn.id.tozydev.tusu.generated.resources.accent_custom
import vn.id.tozydev.tusu.generated.resources.accent_wallpaper
import vn.id.tozydev.tusu.generated.resources.ic_database_24px
import vn.id.tozydev.tusu.generated.resources.ic_info_24px
import vn.id.tozydev.tusu.generated.resources.ic_location_on_24px
import vn.id.tozydev.tusu.generated.resources.ic_lock_24px
import vn.id.tozydev.tusu.generated.resources.ic_media_24px
import vn.id.tozydev.tusu.generated.resources.ic_palette_24px
import vn.id.tozydev.tusu.generated.resources.ic_sell_24px
import vn.id.tozydev.tusu.generated.resources.ic_translate_24px
import vn.id.tozydev.tusu.generated.resources.places_count
import vn.id.tozydev.tusu.generated.resources.settings_about
import vn.id.tozydev.tusu.generated.resources.settings_about_summary
import vn.id.tozydev.tusu.generated.resources.settings_appearance
import vn.id.tozydev.tusu.generated.resources.settings_data
import vn.id.tozydev.tusu.generated.resources.settings_data_summary
import vn.id.tozydev.tusu.generated.resources.settings_group_display
import vn.id.tozydev.tusu.generated.resources.settings_group_privacy_data
import vn.id.tozydev.tusu.generated.resources.settings_group_writing
import vn.id.tozydev.tusu.generated.resources.settings_labels
import vn.id.tozydev.tusu.generated.resources.settings_labels_summary
import vn.id.tozydev.tusu.generated.resources.settings_language_format
import vn.id.tozydev.tusu.generated.resources.settings_location
import vn.id.tozydev.tusu.generated.resources.settings_media
import vn.id.tozydev.tusu.generated.resources.settings_privacy
import vn.id.tozydev.tusu.generated.resources.settings_privacy_summary_off
import vn.id.tozydev.tusu.generated.resources.settings_privacy_summary_on
import vn.id.tozydev.tusu.generated.resources.settings_title
import vn.id.tozydev.tusu.ui.feature.settings.component.SettingsLinkRow
import vn.id.tozydev.tusu.ui.feature.settings.component.SettingsScaffold
import vn.id.tozydev.tusu.ui.feature.settings.component.SettingsSection
import vn.id.tozydev.tusu.ui.feature.settings.component.SettingsTone
import vn.id.tozydev.tusu.ui.feature.settings.component.label
import vn.id.tozydev.tusu.ui.theme.AppTheme

/** One row of the main list: what it shows and what it opens. */
private class SettingsEntry(
    val icon: DrawableResource,
    val tone: @Composable () -> SettingsTone,
    val title: String,
    val summary: String,
    val onClick: () -> Unit,
)

/** The groups of settings; each row opens a page, the label screen or another destination. */
@Composable
fun SettingsScreen(
    state: SettingsUiState,
    onBack: () -> Unit,
    onOpenPage: (SettingsPage) -> Unit,
    onOpenLabels: () -> Unit,
    modifier: Modifier = Modifier,
    placeCount: Int = 0,
) {
    val settings = state.settings
    SettingsScaffold(
        title = stringResource(Res.string.settings_title),
        onBack = onBack,
        modifier = modifier,
    ) {
        SettingsGroup(
            title = stringResource(Res.string.settings_group_display),
            entries =
                listOf(
                    SettingsEntry(
                        icon = Res.drawable.ic_palette_24px,
                        tone = { primaryTone() },
                        title = stringResource(Res.string.settings_appearance),
                        summary = appearanceSummary(settings),
                        onClick = { onOpenPage(SettingsPage.APPEARANCE) },
                    ),
                    SettingsEntry(
                        icon = Res.drawable.ic_translate_24px,
                        tone = { primaryTone() },
                        title = stringResource(Res.string.settings_language_format),
                        summary =
                            listOf(
                                    stringResource(settings.language.label),
                                    stringResource(settings.timeFormat.label),
                                    stringResource(settings.dateFormat.label),
                                )
                                .joinToString(SummarySeparator),
                        onClick = { onOpenPage(SettingsPage.LANGUAGE_FORMAT) },
                    ),
                ),
        )
        SettingsGroup(
            title = stringResource(Res.string.settings_group_writing),
            entries =
                listOf(
                    SettingsEntry(
                        icon = Res.drawable.ic_location_on_24px,
                        tone = { tertiaryTone() },
                        title = stringResource(Res.string.settings_location),
                        summary =
                            listOfNotNull(
                                    stringResource(settings.locationMode.label),
                                    if (placeCount > 0) {
                                        pluralStringResource(
                                            Res.plurals.places_count,
                                            placeCount,
                                            placeCount,
                                        )
                                    } else null,
                                )
                                .joinToString(" · "),
                        onClick = { onOpenPage(SettingsPage.LOCATION) },
                    ),
                    SettingsEntry(
                        icon = Res.drawable.ic_sell_24px,
                        tone = { tertiaryTone() },
                        title = stringResource(Res.string.settings_labels),
                        summary =
                            pluralStringResource(
                                Res.plurals.settings_labels_summary,
                                state.labelCount,
                                state.labelCount,
                            ),
                        onClick = onOpenLabels,
                    ),
                    SettingsEntry(
                        icon = Res.drawable.ic_media_24px,
                        tone = { secondaryTone() },
                        title = stringResource(Res.string.settings_media),
                        summary = stringResource(settings.mediaQuality.label),
                        onClick = { onOpenPage(SettingsPage.MEDIA) },
                    ),
                ),
        )
        SettingsGroup(
            title = stringResource(Res.string.settings_group_privacy_data),
            entries =
                listOf(
                    SettingsEntry(
                        icon = Res.drawable.ic_lock_24px,
                        tone = { tertiaryTone() },
                        title = stringResource(Res.string.settings_privacy),
                        summary =
                            stringResource(
                                if (state.isAppLockEnabled) Res.string.settings_privacy_summary_on
                                else Res.string.settings_privacy_summary_off,
                            ),
                        onClick = { onOpenPage(SettingsPage.PRIVACY) },
                    ),
                    SettingsEntry(
                        icon = Res.drawable.ic_database_24px,
                        tone = { primaryTone() },
                        title = stringResource(Res.string.settings_data),
                        summary = stringResource(Res.string.settings_data_summary),
                        onClick = { onOpenPage(SettingsPage.DATA) },
                    ),
                    SettingsEntry(
                        icon = Res.drawable.ic_info_24px,
                        tone = { secondaryTone() },
                        title = stringResource(Res.string.settings_about),
                        summary = stringResource(Res.string.settings_about_summary),
                        onClick = { onOpenPage(SettingsPage.ABOUT) },
                    ),
                ),
        )
    }
}

@Composable
private fun SettingsGroup(
    title: String,
    entries: List<SettingsEntry>,
    modifier: Modifier = Modifier,
) {
    SettingsSection(count = entries.size, title = title, modifier = modifier) { index, shape ->
        SettingsEntryRow(entries[index], shape)
    }
}

@Composable
private fun SettingsEntryRow(entry: SettingsEntry, shape: Shape) {
    SettingsLinkRow(
        icon = painterResource(entry.icon),
        tone = entry.tone(),
        title = entry.title,
        summary = entry.summary,
        onClick = entry.onClick,
        shape = shape,
    )
}

@Composable
private fun appearanceSummary(settings: AppSettings): String {
    val accent =
        if (settings.seedColor == null) Res.string.accent_wallpaper else Res.string.accent_custom
    return stringResource(settings.themeMode.label) + SummarySeparator + stringResource(accent)
}

private const val SummarySeparator = " · "

@Composable
private fun primaryTone() =
    SettingsTone(
        MaterialTheme.colorScheme.primaryContainer,
        MaterialTheme.colorScheme.onPrimaryContainer,
    )

@Composable
private fun secondaryTone() =
    SettingsTone(
        MaterialTheme.colorScheme.secondaryContainer,
        MaterialTheme.colorScheme.onSecondaryContainer,
    )

@Composable
private fun tertiaryTone() =
    SettingsTone(
        MaterialTheme.colorScheme.tertiaryContainer,
        MaterialTheme.colorScheme.onTertiaryContainer,
    )

@Preview
@Composable
private fun SettingsScreenPreview() {
    AppTheme {
        SettingsScreen(
            state = SettingsUiState(labelCount = 5, versionName = "2026.11.0"),
            onBack = {},
            onOpenPage = {},
            onOpenLabels = {},
        )
    }
}
