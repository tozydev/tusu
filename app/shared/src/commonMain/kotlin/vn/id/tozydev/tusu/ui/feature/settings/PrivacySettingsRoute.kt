package vn.id.tozydev.tusu.ui.feature.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.zacsweers.metrox.viewmodel.metroViewModel

/** Settings → Privacy: the app lock and its PIN. */
@Composable
internal fun PrivacySettingsRoute(onBack: () -> Unit, modifier: Modifier = Modifier) {
    val viewModel = metroViewModel<PrivacyViewModel>()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    PrivacySettingsScreen(
        state = state,
        actions =
            PrivacyActions(
                onBack = onBack,
                onLockToggle = viewModel::onLockToggle,
                onBiometricsToggle = viewModel::onBiometricsToggle,
                onChangePin = viewModel::onChangePin,
                onPinDigit = viewModel::onPinDigit,
                onPinDelete = viewModel::onPinDelete,
                onPinCancel = viewModel::onPinCancel,
            ),
        modifier = modifier,
    )
}
