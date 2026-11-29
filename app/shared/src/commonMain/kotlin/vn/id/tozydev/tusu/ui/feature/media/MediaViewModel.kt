package vn.id.tozydev.tusu.ui.feature.media

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.filter
import androidx.paging.insertSeparators
import androidx.paging.map
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.datetime.TimeZone
import vn.id.tozydev.tusu.domain.model.MediaType
import vn.id.tozydev.tusu.domain.repository.MediaFileStore
import vn.id.tozydev.tusu.domain.repository.MediaRepository
import vn.id.tozydev.tusu.ui.component.media.toUi

/** Which kind of media the library shows; video joins once it is supported. */
enum class MediaFilter(val type: MediaType?) {
    ALL(null),
    PHOTO(MediaType.PHOTO),
    VOICE(MediaType.AUDIO),
}

/** The media library: every ready photo and voice note of live entries, by month. */
@ContributesIntoMap(AppScope::class)
@ViewModelKey
@Inject
class MediaViewModel(
    private val mediaRepository: MediaRepository,
    private val files: MediaFileStore,
    private val timeZone: TimeZone,
) : ViewModel() {
    private val _filter = MutableStateFlow(MediaFilter.ALL)
    val filter: StateFlow<MediaFilter> = _filter.asStateFlow()

    /** Paging data is its own stream, so it is not folded into a `UiState`. */
    @OptIn(ExperimentalCoroutinesApi::class)
    val items: Flow<PagingData<MediaGridItem>> =
        _filter
            .flatMapLatest { mediaRepository.observeLibrary(it.type) }
            .map { page ->
                page
                    // Video cannot be shown yet, so "All" leaves it out.
                    .filter { it.type != MediaType.VIDEO }
                    .map { media ->
                        MediaGridItem.Tile(
                            media = media.toUi(files),
                            entryId = media.entryId,
                            month = context(timeZone) { media.libraryMonth() },
                        )
                    }
                    .insertSeparators<MediaGridItem.Tile, MediaGridItem> { before, after ->
                        monthHeaderBefore(before?.month, after?.month)?.let {
                            MediaGridItem.Month(it)
                        }
                    }
            }
            .cachedIn(viewModelScope)

    fun onFilterChange(filter: MediaFilter) {
        _filter.value = filter
    }
}
