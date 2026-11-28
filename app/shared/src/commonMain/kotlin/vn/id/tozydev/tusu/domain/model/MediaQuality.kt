package vn.id.tozydev.tusu.domain.model

/** How strongly new photos and voice notes are compressed; smaller files lose more detail. */
enum class MediaQuality(
    val photoLongEdgePx: Int,
    val photoJpegQuality: Int,
    val audioBitRate: Int,
) {
    HIGH(photoLongEdgePx = 3072, photoJpegQuality = 92, audioBitRate = 128_000),
    BALANCED(photoLongEdgePx = 2048, photoJpegQuality = 85, audioBitRate = 64_000),
    COMPACT(photoLongEdgePx = 1440, photoJpegQuality = 75, audioBitRate = 32_000),
}
