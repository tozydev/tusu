package vn.id.tozydev.tusu.ui.feature.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import kotlin.time.Duration.Companion.milliseconds
import kotlin.uuid.Uuid
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import vn.id.tozydev.tusu.domain.error.Outcome
import vn.id.tozydev.tusu.domain.model.AppSettings
import vn.id.tozydev.tusu.domain.model.Entry
import vn.id.tozydev.tusu.domain.model.Label
import vn.id.tozydev.tusu.domain.model.LabelGroup
import vn.id.tozydev.tusu.domain.model.withRecentSearch
import vn.id.tozydev.tusu.domain.repository.EntryRepository
import vn.id.tozydev.tusu.domain.repository.LabelRepository
import vn.id.tozydev.tusu.domain.repository.SettingsRepository
import vn.id.tozydev.tusu.ui.component.AppMessages
import vn.id.tozydev.tusu.ui.component.UiMessage
import vn.id.tozydev.tusu.ui.format.toUiText

private val QUERY_DEBOUNCE = 250.milliseconds

/** Search: the typed text and picked chips become an `EntryFilter` that pages the results. */
@ContributesIntoMap(AppScope::class)
@ViewModelKey
@Inject
class SearchViewModel(
    private val entryRepository: EntryRepository,
    labelRepository: LabelRepository,
    private val settingsRepository: SettingsRepository,
    private val appMessages: AppMessages,
) : ViewModel() {
    private val selection = MutableStateFlow(SearchSelection())

    val uiState: StateFlow<SearchUiState> =
        combine(
                selection,
                labelRepository.observeGroups(),
                labelRepository.observeLabels(),
                entryRepository.observeDayEmojis(),
                settingsRepository.settings.map { it.recentSearches }.distinctUntilChanged(),
            ) { selection, groups, labels, dayEmojis, recent ->
                val liveGroups = groups.filter { it.deletedAt == null }.sortedBy { it.sortOrder }
                SearchUiState(
                    selection = selection,
                    labelRows = labelRows(liveGroups, labels),
                    emojis = usedEmojis(dayEmojis.values.flatten()),
                    labelGroups = liveGroups,
                    recentSearches = recent,
                )
            }
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                SearchUiState(),
            )

    /** Results of the current selection; empty while nothing is typed or picked. */
    @OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
    val results: Flow<PagingData<Entry>> =
        selection
            .map { it.toFilter() }
            .distinctUntilChanged()
            // Typing waits for a pause; a tapped chip shows its results without that wait.
            .debounce { if (it.query.isNotEmpty()) QUERY_DEBOUNCE else 0.milliseconds }
            .flatMapLatest { filter ->
                if (filter.isEmpty) flowOf(PagingData.empty()) else entryRepository.search(filter)
            }
            .cachedIn(viewModelScope)

    fun onQueryChange(query: String) = selection.update { it.copy(query = query) }

    fun onKindToggle(kind: SearchKind) = selection.update { it.toggleKind(kind) }

    fun onEmojiToggle(emoji: String) = selection.update { it.toggleEmoji(emoji) }

    fun onLabelToggle(groupId: Uuid?, labelId: Uuid) = selection.update {
        it.toggleLabel(groupId, labelId)
    }

    fun onClear() = selection.update { it.cleared() }

    /** The keyboard's search key: the typed words join the recent searches. */
    fun onQuerySubmit() = rememberSearch(selection.value.query)

    /** Opening a result counts as a search worth remembering. */
    fun onResultOpen() = rememberSearch(selection.value.query)

    fun onRecentSearch(query: String) = selection.update { it.copy(query = query) }

    fun onClearRecentSearches() = writeSettings { it.copy(recentSearches = emptyList()) }

    private fun rememberSearch(query: String) {
        if (query.isNotBlank()) writeSettings { it.withRecentSearch(query) }
    }

    private fun writeSettings(transform: (AppSettings) -> AppSettings) {
        viewModelScope.launch {
            val outcome = settingsRepository.update(transform)
            if (outcome is Outcome.Failure) appMessages.post(UiMessage(outcome.error.toUiText()))
        }
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}

/**
 * Visible labels per live group, in display order, then those of "Khác"; empty rows are left out.
 */
internal fun labelRows(groups: List<LabelGroup>, labels: List<Label>): List<SearchLabelRow> {
    val live = labels.filter { it.deletedAt == null && !it.isHidden }.sortedBy { it.sortOrder }
    val groupIds = groups.map { it.id }.toSet()
    val grouped = groups.map { group ->
        SearchLabelRow(group.id, group, live.filter { it.groupId == group.id })
    }
    val other =
        SearchLabelRow(null, null, live.filter { it.groupId == null || it.groupId !in groupIds })
    return (grouped + other).filter { it.labels.isNotEmpty() }
}

/** Distinct emojis, the most used first; ties keep the first one seen. */
internal fun usedEmojis(emojis: List<String>): List<String> =
    emojis.groupingBy { it }.eachCount().entries.sortedByDescending { it.value }.map { it.key }
