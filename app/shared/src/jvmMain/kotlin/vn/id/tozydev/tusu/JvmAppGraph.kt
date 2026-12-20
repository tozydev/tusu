package vn.id.tozydev.tusu

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.DependencyGraph
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.createGraphFactory
import io.github.vinceglb.filekit.FileKit
import io.github.vinceglb.filekit.filesDir
import io.github.vinceglb.filekit.toKotlinxIoPath
import kotlinx.io.files.Path
import vn.id.tozydev.tusu.core.di.AppDir
import vn.id.tozydev.tusu.data.db.TusuDatabase

@DependencyGraph(AppScope::class)
interface JvmAppGraph : AppGraph {
    val database: TusuDatabase

    @DependencyGraph.Factory
    fun interface Factory {
        fun create(
            @Provides @AppDir appDir: Path,
        ): JvmAppGraph
    }
}

/**
 * Builds the desktop graph over [appDir]; tests pass a temporary folder and fixed label names
 * instead of the defaults.
 */
fun createJvmAppGraph(
    appDir: Path = defaultJvmAppDir(),
): JvmAppGraph = createGraphFactory<JvmAppGraph.Factory>().create(appDir)

/**
 * FileKit's per-user folder: `%APPDATA%\Tusu` on Windows, and the equivalent on macOS and Linux.
 * FileKit has to know the app id before it can resolve that folder.
 */
private fun defaultJvmAppDir(): Path {
    FileKit.init(appId = "Tusu")
    return FileKit.filesDir.toKotlinxIoPath()
}
