package vn.id.tozydev.tusu.ui.feature.settings

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import org.jetbrains.compose.resources.stringResource
import vn.id.tozydev.tusu.domain.model.AppLanguage
import vn.id.tozydev.tusu.domain.model.DateFormat
import vn.id.tozydev.tusu.domain.model.TimeFormat
import vn.id.tozydev.tusu.generated.resources.Res
import vn.id.tozydev.tusu.generated.resources.settings_date_format
import vn.id.tozydev.tusu.generated.resources.settings_language
import vn.id.tozydev.tusu.generated.resources.settings_language_format
import vn.id.tozydev.tusu.generated.resources.settings_time_format
import vn.id.tozydev.tusu.ui.feature.settings.component.SettingsChoiceSection
import vn.id.tozydev.tusu.ui.feature.settings.component.SettingsScaffold
import vn.id.tozydev.tusu.ui.feature.settings.component.label
import vn.id.tozydev.tusu.ui.theme.AppTheme

@Composable
fun LanguageSettingsScreen(
    language: AppLanguage,
    timeFormat: TimeFormat,
    dateFormat: DateFormat,
    onBack: () -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onTimeFormatChange: (TimeFormat) -> Unit,
    onDateFormatChange: (DateFormat) -> Unit,
    modifier: Modifier = Modifier,
) {
    SettingsScaffold(
        title = stringResource(Res.string.settings_language_format),
        onBack = onBack,
        modifier = modifier,
    ) {
        SettingsChoiceSection(
            title = stringResource(Res.string.settings_language),
            options = AppLanguage.entries,
            selected = language,
            onSelect = onLanguageChange,
            label = { stringResource(it.label) },
        )
        SettingsChoiceSection(
            title = stringResource(Res.string.settings_time_format),
            options = TimeFormat.entries,
            selected = timeFormat,
            onSelect = onTimeFormatChange,
            label = { stringResource(it.label) },
        )
        SettingsChoiceSection(
            title = stringResource(Res.string.settings_date_format),
            options = DateFormat.entries,
            selected = dateFormat,
            onSelect = onDateFormatChange,
            label = { stringResource(it.label) },
        )
    }
}

@Preview
@Composable
private fun LanguageSettingsScreenPreview() {
    AppTheme {
        LanguageSettingsScreen(
            language = AppLanguage.VIETNAMESE,
            timeFormat = TimeFormat.H24,
            dateFormat = DateFormat.DAY_MONTH_YEAR,
            onBack = {},
            onLanguageChange = {},
            onTimeFormatChange = {},
            onDateFormatChange = {},
        )
    }
}
