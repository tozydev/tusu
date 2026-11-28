package vn.id.tozydev.tusu.platform

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.io.RawSink
import kotlinx.io.RawSource
import kotlinx.io.Source
import kotlinx.io.asInputStream
import kotlinx.io.asOutputStream
import kotlinx.io.asSource
import kotlinx.io.buffered

/** `java.util.zip`, which Android and the JVM both ship. */
@ContributesBinding(AppScope::class)
@Inject
class JavaZipArchiver : ZipArchiver {
    override suspend fun write(sink: RawSink, block: suspend ZipWriter.() -> Unit) =
        withContext(Dispatchers.IO) {
            ZipOutputStream(sink.buffered().asOutputStream()).use { zip ->
                val writer =
                    object : ZipWriter {
                        override suspend fun add(name: String, content: RawSource) {
                            zip.putNextEntry(ZipEntry(name))
                            content.buffered().use { it.asInputStream().copyTo(zip) }
                            zip.closeEntry()
                        }

                        override suspend fun add(name: String, bytes: ByteArray) {
                            zip.putNextEntry(ZipEntry(name))
                            zip.write(bytes)
                            zip.closeEntry()
                        }
                    }
                writer.block()
            }
        }

    override suspend fun read(
        source: RawSource,
        onEntry: suspend (name: String, content: Source) -> Unit,
    ) =
        withContext(Dispatchers.IO) {
            ZipInputStream(source.buffered().asInputStream()).use { zip ->
                while (true) {
                    val entry = zip.nextEntry ?: break
                    if (!entry.isDirectory) {
                        // The stream ends at the end of this entry; it must not close the archive.
                        val content = NonClosingInputStream(zip).asSource().buffered()
                        onEntry(entry.name, content)
                    }
                    zip.closeEntry()
                }
            }
        }
}

private class NonClosingInputStream(private val delegate: java.io.InputStream) :
    java.io.FilterInputStream(delegate) {
    override fun close() = Unit
}
