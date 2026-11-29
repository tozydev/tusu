package vn.id.tozydev.tusu.ui.feature.trash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import kotlin.time.Clock
import kotlin.uuid.Uuid
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource
import vn.id.tozydev.tusu.domain.error.EntryError
import vn.id.tozydev.tusu.domain.error.Outcome
import vn.id.tozydev.tusu.domain.model.Entry
import vn.id.tozydev.tusu.domain.model.MediaType
import vn.id.tozydev.tusu.domain.model.trashDaysLeft
import vn.id.tozydev.tusu.domain.repository.EntryRepository
import vn.id.tozydev.tusu.domain.repository.MediaFileStore
import vn.id.tozydev.tusu.generated.resources.Res
import vn.id.tozydev.tusu.generated.resources.trash_deleted
import vn.id.tozydev.tusu.generated.resources.trash_emptied
import vn.id.tozydev.tusu.generated.resources.trash_restored
import vn.id.tozydev.tusu.ui.component.media.toUi
import vn.id.tozydev.tusu.ui.format.UiText
import vn.id.tozydev.tusu.ui.format.toUiText
import vn.id.tozydev.tusu.ui.message.AppMessages
import vn.id.tozydev.tusu.ui.message.UiMessage

/** The trash: restore one entry, delete one for good, or empty it. Results are posted. */
@ContributesIntoMap(AppScope::class)
@ViewModelKey
@Inject
class TrashViewModel(
    private val entryRepository: EntryRepository,
    private val files: MediaFileStore,
    private val clock: Clock,
    private val appMessages: AppMessages,
) : ViewModel() {
    val uiState: StateFlow<TrashUiState> =
        entryRepository
            .observeTrash()
            .map { entries -> TrashUiState(isLoading = false, items = entries.map { it.toItem() }) }
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                TrashUiState(),
            )

    fun onRestore(id: Uuid) =
        run(Res.string.trash_restored) { entryRepository.restoreFromTrash(id) }

    fun onDeletePermanently(id: Uuid) =
        run(Res.string.trash_deleted) { entryRepository.deletePermanently(id) }

    fun onEmptyTrash() = run(Res.string.trash_emptied) { entryRepository.deleteTrashed() }

    private fun run(
        done: StringResource,
        action: suspend () -> Outcome<*, EntryError>,
    ) {
        viewModelScope.launch {
            val text =
                when (val outcome = action()) {
                    is Outcome.Success -> UiText.of(done)
                    is Outcome.Failure -> outcome.error.toUiText()
                }
            appMessages.post(UiMessage(text))
        }
    }

    private fun Entry.toItem(): TrashItem =
        TrashItem(
            entry = this,
            thumbnail =
                media
                    .filter { it.deletedAt == null && it.type == MediaType.PHOTO }
                    .minByOrNull { it.position }
                    ?.toUi(files),
            daysLeft = context(clock) { trashDaysLeft() } ?: 0,
        )

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
