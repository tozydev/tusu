package vn.id.tozydev.tusu.ui.feature.viewer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import vn.id.tozydev.tusu.domain.model.Entry
import vn.id.tozydev.tusu.domain.model.MediaType
import vn.id.tozydev.tusu.domain.repository.EntryRepository
import vn.id.tozydev.tusu.domain.repository.MediaFileStore
import vn.id.tozydev.tusu.domain.repository.MediaRepository
import vn.id.tozydev.tusu.ui.component.media.toUi

/** Every photo of the library, newest first, with the entry of the photo on screen. */
@ContributesIntoMap(AppScope::class)
@ViewModelKey
@Inject
class LibraryViewerViewModel(
    mediaRepository: MediaRepository,
    private val entryRepository: EntryRepository,
    private val files: MediaFileStore,
) : ViewModel() {
    private val photos = mediaRepository.observeLibraryList(MediaType.PHOTO)
    private val page = MutableStateFlow(0)

    val uiState: StateFlow<ViewerUiState> =
        photos
            .map { list -> ViewerUiState(isLoading = false, photos = list.map { it.toUi(files) }) }
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                ViewerUiState(),
            )

    /** The entry of the photo on screen, for the caption; null while it loads or is gone. */
    @OptIn(ExperimentalCoroutinesApi::class)
    val currentEntry: StateFlow<Entry?> =
        combine(photos, page) { list, index -> list.getOrNull(index)?.entryId }
            .distinctUntilChanged()
            .flatMapLatest { id ->
                if (id == null) flowOf(null) else entryRepository.observeEntry(id)
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), null)

    fun onPageChange(index: Int) {
        page.value = index
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
