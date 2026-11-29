package vn.id.tozydev.tusu.ui.feature.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.zacsweers.metrox.viewmodel.metroViewModel
import vn.id.tozydev.tusu.domain.model.LocationMode
import vn.id.tozydev.tusu.ui.component.place.SavedPlacesViewModel

/** The location page with the saved places, which have a ViewModel of their own. */
@Composable
internal fun LocationSettingsRoute(
    locationMode: LocationMode,
    onBack: () -> Unit,
    onLocationModeChange: (LocationMode) -> Unit,
    modifier: Modifier = Modifier,
) {
    val places = metroViewModel<SavedPlacesViewModel>()
    LocationSettingsScreen(
        locationMode = locationMode,
        places = places.places.collectAsStateWithLifecycle().value,
        actions =
            LocationSettingsActions(
                onBack = onBack,
                onLocationModeChange = onLocationModeChange,
                onAddPlace = places::onAdd,
                onUpdatePlace = places::onUpdate,
                onDeletePlace = places::onDelete,
            ),
        modifier = modifier,
    )
}
