package vn.id.tozydev.tusu.ui.feature.settings

import androidx.lifecycle.ViewModel
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import io.github.vinceglb.filekit.PlatformFile
import kotlin.time.Clock
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import vn.id.tozydev.tusu.domain.error.BackupError
import vn.id.tozydev.tusu.domain.error.Outcome
import vn.id.tozydev.tusu.domain.model.BackupSummary
import vn.id.tozydev.tusu.domain.repository.BackupRepository
import vn.id.tozydev.tusu.generated.resources.Res
import vn.id.tozydev.tusu.generated.resources.backup_exported
import vn.id.tozydev.tusu.generated.resources.backup_imported
import vn.id.tozydev.tusu.generated.resources.backup_imported_missing
import vn.id.tozydev.tusu.platform.openBackupSink
import vn.id.tozydev.tusu.platform.openBackupSource
import vn.id.tozydev.tusu.ui.component.AppMessages
import vn.id.tozydev.tusu.ui.component.UiMessage
import vn.id.tozydev.tusu.ui.format.UiText
import vn.id.tozydev.tusu.ui.format.toUiText

/** What the backup is busy with, if anything. */
enum class BackupTask {
    EXPORT,
    IMPORT,
}

/**
 * Export and import of the ZIP backup. They run on the app scope, so leaving the page does not stop
 * one halfway; the result is posted as a message, with a retry on failure.
 */
@ContributesIntoMap(AppScope::class)
@ViewModelKey
@Inject
class BackupViewModel(
    private val backup: BackupRepository,
    private val appMessages: AppMessages,
    private val appScope: CoroutineScope,
    private val clock: Clock,
    private val timeZone: TimeZone,
) : ViewModel() {
    private val _running = MutableStateFlow<BackupTask?>(null)
    val running: StateFlow<BackupTask?> = _running.asStateFlow()

    /** The day stamp for the suggested file name, for example `2026-11-28`. */
    fun fileStamp(): String = clock.now().toLocalDateTime(timeZone).date.toString()

    fun onExport(file: PlatformFile): Unit =
        run(BackupTask.EXPORT, retry = { onExport(file) }) {
            when (val sink = file.openBackupSink()) {
                is Outcome.Success -> backup.exportTo(sink.value)
                is Outcome.Failure -> sink
            }
        }

    fun onImport(file: PlatformFile): Unit =
        run(BackupTask.IMPORT, retry = { onImport(file) }) {
            when (val source = file.openBackupSource()) {
                is Outcome.Success -> backup.importFrom(source.value)
                is Outcome.Failure -> source
            }
        }

    private fun run(
        task: BackupTask,
        retry: () -> Unit,
        work: suspend () -> Outcome<BackupSummary, BackupError>,
    ) {
        // One backup at a time: a second tap while one runs is ignored.
        if (!_running.compareAndSet(null, task)) return
        appScope.launch {
            try {
                val message =
                    when (val outcome = work()) {
                        is Outcome.Success -> UiMessage(outcome.value.describe(task))
                        is Outcome.Failure -> UiMessage.retryable(outcome.error.toUiText(), retry)
                    }
                appMessages.post(message)
            } finally {
                _running.value = null
            }
        }
    }
}

private fun BackupSummary.describe(task: BackupTask): UiText =
    when {
        task == BackupTask.EXPORT -> UiText.of(Res.string.backup_exported, entries, media)
        missingMedia > 0 ->
            UiText.of(Res.string.backup_imported_missing, entries, media, missingMedia)
        else -> UiText.of(Res.string.backup_imported, entries, media)
    }
