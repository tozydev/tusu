package vn.id.tozydev.tusu.data.storage

import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import com.github.michaelbull.result.Result
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlin.time.Clock
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.io.IOException
import kotlinx.io.buffered
import kotlinx.io.files.Path
import kotlinx.io.files.SystemFileSystem
import vn.id.tozydev.tusu.core.di.MediaDir
import vn.id.tozydev.tusu.core.util.newUuid
import vn.id.tozydev.tusu.domain.error.MediaError
import vn.id.tozydev.tusu.domain.model.MediaImport
import vn.id.tozydev.tusu.domain.model.StoredFile
import vn.id.tozydev.tusu.domain.repository.MediaFileStore

private val logger = KotlinLogging.logger {}

private val EXTENSION_MIME_TYPES =
    mapOf(
        "jpg" to "image/jpeg",
        "jpeg" to "image/jpeg",
        "png" to "image/png",
        "webp" to "image/webp",
        "gif" to "image/gif",
        "heic" to "image/heic",
        "heif" to "image/heif",
        "avif" to "image/avif",
    )

private val SAFE_EXTENSION = Regex("[a-z0-9]{1,8}")

@ContributesBinding(AppScope::class)
@SingleIn(AppScope::class)
@Inject
class MediaFileStoreImpl(
    @MediaDir private val mediaDir: Path,
    private val clock: Clock,
) : MediaFileStore {
    override suspend fun save(source: MediaImport): Result<StoredFile, MediaError> =
        withContext(Dispatchers.IO) {
            val name = clock.newUuid().toString()
            val extension = extensionOf(source)
            // The last characters are random; a UUIDv7 starts with the time, which would fill one
            // folder for weeks.
            val shard = name.takeLast(4)
            val folder = "${shard.take(2)}/${shard.drop(2)}"
            val path = "$folder/$name.$extension"
            val target = Path(mediaDir, path)
            val temp = Path(mediaDir, "$path.tmp")
            try {
                SystemFileSystem.createDirectories(Path(mediaDir, folder))
                val size =
                    source.open().use { input ->
                        SystemFileSystem.sink(temp).buffered().use { it.transferFrom(input) }
                    }
                SystemFileSystem.atomicMove(temp, target)
                Ok(StoredFile(path, source.mimeType ?: EXTENSION_MIME_TYPES[extension], size))
            } catch (e: IOException) {
                logger.error(e) { "Media copy failed" }
                Err(MediaError.ImportFailed)
            } finally {
                // Gone after a successful move; left over after a failure or a cancellation.
                remove(temp)
            }
        }

    override suspend fun delete(paths: List<String>): Int =
        withContext(Dispatchers.IO) { paths.count { !remove(Path(mediaDir, it)) } }

    private fun remove(file: Path): Boolean =
        try {
            SystemFileSystem.delete(file, mustExist = false)
            true
        } catch (e: IOException) {
            logger.error(e) { "Media file delete failed" }
            false
        }

    private fun extensionOf(source: MediaImport): String {
        val fromName = source.fileName.substringAfterLast('.', "").lowercase()
        if (SAFE_EXTENSION.matches(fromName)) return fromName
        return EXTENSION_MIME_TYPES.entries.firstOrNull { it.value == source.mimeType }?.key
            ?: "bin"
    }
}
