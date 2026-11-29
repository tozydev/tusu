package vn.id.tozydev.tusu.ui.feature.settings

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import vn.id.tozydev.tusu.domain.model.AppLockConfig
import vn.id.tozydev.tusu.generated.resources.Res
import vn.id.tozydev.tusu.generated.resources.ic_lock_24px
import vn.id.tozydev.tusu.generated.resources.privacy_biometrics
import vn.id.tozydev.tusu.generated.resources.privacy_biometrics_description
import vn.id.tozydev.tusu.generated.resources.privacy_biometrics_unavailable
import vn.id.tozydev.tusu.generated.resources.privacy_change_pin
import vn.id.tozydev.tusu.generated.resources.privacy_lock
import vn.id.tozydev.tusu.generated.resources.privacy_lock_description
import vn.id.tozydev.tusu.generated.resources.settings_privacy
import vn.id.tozydev.tusu.ui.component.pin.PinDialog
import vn.id.tozydev.tusu.ui.feature.settings.component.SettingsLinkRow
import vn.id.tozydev.tusu.ui.feature.settings.component.SettingsScaffold
import vn.id.tozydev.tusu.ui.feature.settings.component.SettingsSection
import vn.id.tozydev.tusu.ui.feature.settings.component.SettingsSwitchRow
import vn.id.tozydev.tusu.ui.feature.settings.component.SettingsTone
import vn.id.tozydev.tusu.ui.theme.AppTheme

/** Everything the privacy page can ask for. */
class PrivacyActions(
    val onBack: () -> Unit,
    val onLockToggle: (Boolean) -> Unit,
    val onBiometricsToggle: (Boolean) -> Unit,
    val onChangePin: () -> Unit,
    val onPinDigit: (Char) -> Unit,
    val onPinDelete: () -> Unit,
    val onPinCancel: () -> Unit,
)

/** The app lock: on or off, biometric unlock, and changing the PIN. */
@Composable
fun PrivacySettingsScreen(
    state: PrivacyUiState,
    actions: PrivacyActions,
    modifier: Modifier = Modifier,
) {
    val config = state.config
    SettingsScaffold(
        title = stringResource(Res.string.settings_privacy),
        onBack = actions.onBack,
        modifier = modifier,
    ) {
        val rows = if (config.isEnabled) 3 else 1
        SettingsSection(count = rows) { index, shape ->
            when (index) {
                0 ->
                    SettingsSwitchRow(
                        title = stringResource(Res.string.privacy_lock),
                        description = stringResource(Res.string.privacy_lock_description),
                        checked = config.isEnabled,
                        onCheckedChange = actions.onLockToggle,
                        shape = shape,
                    )
                1 ->
                    SettingsSwitchRow(
                        title = stringResource(Res.string.privacy_biometrics),
                        description =
                            stringResource(
                                if (state.biometricsAvailable)
                                    Res.string.privacy_biometrics_description
                                else Res.string.privacy_biometrics_unavailable,
                            ),
                        checked = config.useBiometrics,
                        enabled = state.biometricsAvailable,
                        onCheckedChange = actions.onBiometricsToggle,
                        shape = shape,
                    )
                else ->
                    SettingsLinkRow(
                        icon = painterResource(Res.drawable.ic_lock_24px),
                        tone =
                            SettingsTone(
                                MaterialTheme.colorScheme.tertiaryContainer,
                                MaterialTheme.colorScheme.onTertiaryContainer,
                            ),
                        title = stringResource(Res.string.privacy_change_pin),
                        onClick = actions.onChangePin,
                        shape = shape,
                    )
            }
        }
    }
    state.pinFlow?.let { flow ->
        PinDialog(
            step = flow.entry.step,
            entered = flow.entry.entered,
            error = flow.entry.error,
            isWorking = flow.entry.isWorking,
            onDigit = actions.onPinDigit,
            onDelete = actions.onPinDelete,
            onCancel = actions.onPinCancel,
        )
    }
}

@Preview
@Composable
private fun PrivacySettingsScreenPreview() {
    AppTheme {
        PrivacySettingsScreen(
            state =
                PrivacyUiState(
                    config = AppLockConfig(isEnabled = true, useBiometrics = true),
                    biometricsAvailable = true,
                ),
            actions = PrivacyActions({}, {}, {}, {}, {}, {}, {}),
        )
    }
}
