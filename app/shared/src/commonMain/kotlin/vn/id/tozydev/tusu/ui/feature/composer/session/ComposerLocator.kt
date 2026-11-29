package vn.id.tozydev.tusu.ui.feature.composer.session

import kotlin.concurrent.Volatile
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import vn.id.tozydev.tusu.domain.error.LocationError
import vn.id.tozydev.tusu.domain.error.Outcome
import vn.id.tozydev.tusu.domain.error.getOrNull
import vn.id.tozydev.tusu.domain.model.EntryLocation
import vn.id.tozydev.tusu.domain.model.LocationMode
import vn.id.tozydev.tusu.domain.repository.EntryRepository
import vn.id.tozydev.tusu.domain.repository.SettingsRepository
import vn.id.tozydev.tusu.platform.LocationProvider
import vn.id.tozydev.tusu.platform.label
import vn.id.tozydev.tusu.ui.format.toUiText

/** Where the entry happened: picked, typed, found for the user, or suggested by the setting. */
internal class ComposerLocator(
    private val session: ComposerSession,
    private val locationProvider: LocationProvider,
    private val settingsRepository: SettingsRepository,
    private val entryRepository: EntryRepository,
    private val recordStep: () -> Unit,
) {
    /** Set once the user picks or removes a place, so a late automatic location does not win. */
    @Volatile private var touched = false

    fun observeRecent() {
        session.scope.launch {
            entryRepository.observeRecentLocations(RECENT_LOCATIONS).collect { recent ->
                session.update { it.copy(recentLocations = recent) }
            }
        }
    }

    /**
     * Sets the place of the entry, a free-typed name or a found one; null removes it. Like the
     * emoji, a place alone does not create a new entry.
     */
    fun change(location: EntryLocation?) {
        if (!session.editable) return
        touched = true
        recordStep()
        set(location)
    }

    /** Finds where the user is now. The location permission must already be granted. */
    fun useCurrent() {
        if (!session.editable || session.uiState.value.isLocating) return
        touched = true
        session.scope.launch {
            when (val found = locate()) {
                is Outcome.Success -> {
                    recordStep()
                    set(found.value)
                }
                is Outcome.Failure -> session.post(found.error.toUiText())
            }
        }
    }

    /** The location permission was refused; a permanent refusal offers [openSettings]. */
    fun onPermissionDenied(error: LocationError.PermissionRequired, openSettings: () -> Unit) {
        session.post(permissionMessage(error.toUiText(), error.error, openSettings))
    }

    /**
     * Places a new entry where the user is, as the location setting asks. Nothing is reported when
     * this fails: the user did not ask for it, and "Add location" stays available.
     */
    fun autoLocate() {
        session.scope.launch {
            val mode = settingsRepository.settings.first().locationMode
            if (mode == LocationMode.OFF) return@launch
            val found = locate().getOrNull() ?: return@launch
            // A place the user chose meanwhile wins over the one found for them.
            if (touched) return@launch
            if (mode == LocationMode.ALWAYS) set(found)
            else session.update { it.copy(suggestedLocation = found) }
        }
    }

    private fun set(location: EntryLocation?) {
        val target = session.target ?: return
        target.location = location
        session.update { it.copy(location = location, suggestedLocation = null) }
        session.syncDraft()
    }

    private suspend fun locate(): Outcome<EntryLocation, LocationError> {
        session.update { it.copy(isLocating = true) }
        try {
            val point =
                when (val fix = locationProvider.currentLocation()) {
                    is Outcome.Success -> fix.value
                    is Outcome.Failure -> return fix
                }
            return when (val named = locationProvider.reverseGeocode(point)) {
                is Outcome.Success -> named
                // The geocoder needs the network; the coordinates still place the entry.
                is Outcome.Failure ->
                    Outcome.Success(EntryLocation(name = point.label(), coordinates = point))
            }
        } finally {
            session.update { it.copy(isLocating = false) }
        }
    }

    private companion object {
        /** Places offered in the location sheet. */
        const val RECENT_LOCATIONS = 5
    }
}
