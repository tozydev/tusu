package vn.id.tozydev.tusu

import dev.zacsweers.metrox.viewmodel.ViewModelGraph
import kotlinx.coroutines.CoroutineScope
import kotlinx.io.files.Path
import vn.id.tozydev.tusu.core.di.AppDir
import vn.id.tozydev.tusu.core.di.CacheDir
import vn.id.tozydev.tusu.core.di.MediaDir
import vn.id.tozydev.tusu.domain.repository.BackupRepository
import vn.id.tozydev.tusu.domain.repository.EntryRepository
import vn.id.tozydev.tusu.domain.repository.LabelRepository
import vn.id.tozydev.tusu.domain.repository.MediaRepository
import vn.id.tozydev.tusu.domain.repository.SettingsRepository

/**
 * The accessors keep every platform graph validating the whole data layer, because Metro only
 * checks bindings that are reachable from a graph.
 */
interface AppGraph : ViewModelGraph {
    @AppDir val appDir: Path
    @MediaDir val mediaDir: Path
    @CacheDir val cacheDir: Path

    val entryRepository: EntryRepository
    val mediaRepository: MediaRepository
    val labelRepository: LabelRepository
    val settingsRepository: SettingsRepository
    val backupRepository: BackupRepository

    /** The app-wide scope; the platform entry point starts background work on it. */
    val appScope: CoroutineScope
}
