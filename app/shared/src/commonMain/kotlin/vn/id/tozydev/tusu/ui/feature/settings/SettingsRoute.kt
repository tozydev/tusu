package vn.id.tozydev.tusu.ui.feature.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.zacsweers.metrox.viewmodel.metroViewModel
import vn.id.tozydev.tusu.ui.component.place.SavedPlacesViewModel

/** The main settings list. */
@Composable
fun SettingsRoute(
    onBack: () -> Unit,
    onOpenPage: (SettingsPage) -> Unit,
    onOpenLabels: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel = metroViewModel<SettingsViewModel>()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val places = metroViewModel<SavedPlacesViewModel>()
    SettingsScreen(
        state = state,
        onBack = onBack,
        onOpenPage = onOpenPage,
        onOpenLabels = onOpenLabels,
        modifier = modifier,
        placeCount = places.places.collectAsStateWithLifecycle().value.size,
    )
}
