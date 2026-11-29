package vn.id.tozydev.tusu.ui.feature.settings

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import kotlin.time.Instant
import kotlin.uuid.Uuid
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import vn.id.tozydev.tusu.domain.model.LocationMode
import vn.id.tozydev.tusu.domain.model.Place
import vn.id.tozydev.tusu.generated.resources.Res
import vn.id.tozydev.tusu.generated.resources.ic_add_24px
import vn.id.tozydev.tusu.generated.resources.ic_location_on_24px
import vn.id.tozydev.tusu.generated.resources.places_add
import vn.id.tozydev.tusu.generated.resources.places_empty
import vn.id.tozydev.tusu.generated.resources.places_title
import vn.id.tozydev.tusu.generated.resources.settings_location
import vn.id.tozydev.tusu.generated.resources.settings_location_mode
import vn.id.tozydev.tusu.ui.feature.settings.component.PlaceDialog
import vn.id.tozydev.tusu.ui.feature.settings.component.SettingsChoiceSection
import vn.id.tozydev.tusu.ui.feature.settings.component.SettingsLinkRow
import vn.id.tozydev.tusu.ui.feature.settings.component.SettingsScaffold
import vn.id.tozydev.tusu.ui.feature.settings.component.SettingsSection
import vn.id.tozydev.tusu.ui.feature.settings.component.SettingsTone
import vn.id.tozydev.tusu.ui.feature.settings.component.description
import vn.id.tozydev.tusu.ui.feature.settings.component.label
import vn.id.tozydev.tusu.ui.theme.AppTheme

/** Everything the location page can ask for. */
class LocationSettingsActions(
    val onBack: () -> Unit,
    val onLocationModeChange: (LocationMode) -> Unit,
    val onAddPlace: (name: String, address: String?) -> Unit,
    val onUpdatePlace: (Place) -> Unit,
    val onDeletePlace: (Uuid) -> Unit,
)

/** What the composer does with the current location, and the saved places the picker offers. */
@Composable
fun LocationSettingsScreen(
    locationMode: LocationMode,
    places: List<Place>,
    actions: LocationSettingsActions,
    modifier: Modifier = Modifier,
) {
    // The id of the place being edited; "new" while adding one.
    var editing by rememberSaveable { mutableStateOf<String?>(null) }
    SettingsScaffold(
        title = stringResource(Res.string.settings_location),
        onBack = actions.onBack,
        modifier = modifier,
    ) {
        SettingsChoiceSection(
            title = stringResource(Res.string.settings_location_mode),
            options = LocationMode.entries,
            selected = locationMode,
            onSelect = actions.onLocationModeChange,
            label = { stringResource(it.label) },
            description = { stringResource(it.description) },
        )
        SavedPlaces(places = places, onEdit = { editing = it })
    }
    val target = editing
    if (target != null) {
        val place = places.firstOrNull { it.id.toString() == target }
        PlaceDialog(
            initialName = place?.name.orEmpty(),
            initialAddress = place?.address.orEmpty(),
            onSave = { name, address ->
                editing = null
                if (place == null) actions.onAddPlace(name, address)
                else actions.onUpdatePlace(place.copy(name = name, address = address))
            },
            onDismiss = { editing = null },
            onDelete =
                place?.let {
                    {
                        editing = null
                        actions.onDeletePlace(it.id)
                    }
                },
        )
    }
}

private const val NewPlace = "new"

@Composable
private fun SavedPlaces(places: List<Place>, onEdit: (String) -> Unit) {
    val tone =
        SettingsTone(
            MaterialTheme.colorScheme.tertiaryContainer,
            MaterialTheme.colorScheme.onTertiaryContainer,
        )
    SettingsSection(
        count = places.size + 1,
        title = stringResource(Res.string.places_title),
        footer = if (places.isEmpty()) stringResource(Res.string.places_empty) else null,
    ) { index, shape ->
        val place = places.getOrNull(index)
        if (place != null) {
            SettingsLinkRow(
                icon = painterResource(Res.drawable.ic_location_on_24px),
                tone = tone,
                title = place.name,
                summary = place.address,
                onClick = { onEdit(place.id.toString()) },
                shape = shape,
            )
        } else {
            SettingsLinkRow(
                icon = painterResource(Res.drawable.ic_add_24px),
                tone =
                    SettingsTone(
                        MaterialTheme.colorScheme.surfaceContainerHighest,
                        MaterialTheme.colorScheme.primary,
                    ),
                title = stringResource(Res.string.places_add),
                onClick = { onEdit(NewPlace) },
                shape = shape,
                showChevron = false,
            )
        }
    }
}

@Preview
@Composable
private fun LocationSettingsScreenPreview() {
    val at = Instant.parse("2026-11-11T03:00:00Z")
    AppTheme {
        LocationSettingsScreen(
            locationMode = LocationMode.SUGGEST,
            places =
                listOf(
                    Place(Uuid.random(), "Nhà", "Phường 7, Quận 3", sortOrder = 0, updatedAt = at),
                    Place(Uuid.random(), "Công ty", sortOrder = 1, updatedAt = at),
                ),
            actions = LocationSettingsActions({}, {}, { _, _ -> }, {}, {}),
        )
    }
}
