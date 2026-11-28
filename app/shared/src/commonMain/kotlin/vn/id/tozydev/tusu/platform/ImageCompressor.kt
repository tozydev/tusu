package vn.id.tozydev.tusu.platform

import kotlinx.io.files.Path
import vn.id.tozydev.tusu.domain.error.MediaError
import vn.id.tozydev.tusu.domain.error.Outcome

interface ImageCompressor {
    /**
     * Writes a JPEG of [source] to [destination] whose long edge is at most [maxLongEdgePx],
     * encoded at [jpegQuality] (0..100).
     */
    suspend fun compress(
        source: Path,
        destination: Path,
        maxLongEdgePx: Int = 2048,
        jpegQuality: Int = 85,
    ): Outcome<ImageSize, MediaError>
}
