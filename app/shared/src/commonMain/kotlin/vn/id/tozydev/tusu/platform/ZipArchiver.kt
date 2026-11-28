package vn.id.tozydev.tusu.platform

import kotlinx.io.RawSink
import kotlinx.io.RawSource
import kotlinx.io.Source

/**
 * Writes and reads ZIP archives one entry at a time, so media never has to fit in memory. I/O and
 * format problems are thrown as `IOException`; the backup repository turns them into errors.
 */
interface ZipArchiver {
    /** Writes the entries [block] adds, in order, then closes [sink]. */
    suspend fun write(sink: RawSink, block: suspend ZipWriter.() -> Unit)

    /** Calls [onEntry] for each file entry in archive order, then closes [source]. */
    suspend fun read(source: RawSource, onEntry: suspend (name: String, content: Source) -> Unit)
}

interface ZipWriter {
    /** Adds [content] under [name] and closes [content]. */
    suspend fun add(name: String, content: RawSource)

    suspend fun add(name: String, bytes: ByteArray)
}
