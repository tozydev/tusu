package vn.id.tozydev.tusu.ui.component.place

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import kotlin.uuid.Uuid
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import vn.id.tozydev.tusu.domain.error.Outcome
import vn.id.tozydev.tusu.domain.error.PlaceError
import vn.id.tozydev.tusu.domain.model.Place
import vn.id.tozydev.tusu.domain.repository.PlaceRepository
import vn.id.tozydev.tusu.ui.format.toUiText
import vn.id.tozydev.tusu.ui.message.AppMessages
import vn.id.tozydev.tusu.ui.message.UiMessage

/**
 * Saved places such as Home or Work, shared by the location picker, which offers them, and Settings
 * → Location, which manages them. Failed writes are posted as messages.
 */
@ContributesIntoMap(AppScope::class)
@ViewModelKey(SavedPlacesViewModel::class)
@Inject
class SavedPlacesViewModel(
    private val repository: PlaceRepository,
    private val appMessages: AppMessages,
) : ViewModel() {
    val places: StateFlow<List<Place>> =
        repository
            .observePlaces()
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                emptyList(),
            )

    fun onAdd(name: String, address: String?) = write {
        repository.create(name, address, coordinates = null)
    }

    fun onUpdate(place: Place) = write { repository.update(place) }

    fun onDelete(id: Uuid) = write { repository.delete(id) }

    private fun write(block: suspend () -> Outcome<*, PlaceError>) {
        viewModelScope.launch {
            val outcome = block()
            if (outcome is Outcome.Failure) appMessages.post(UiMessage(outcome.error.toUiText()))
        }
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
