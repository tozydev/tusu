package vn.id.tozydev.tusu.data.backup

import kotlinx.io.IOException
import kotlinx.serialization.json.Json
import vn.id.tozydev.tusu.domain.error.BackupError

/** The layout of a backup ZIP, shared by [BackupExporter] and [BackupImporter]. */
internal object BackupArchive {
    /** The data the import reads; it comes first in every archive the app writes. */
    const val PAYLOAD_NAME = "tusu.json"

    /** Media files sit under this folder, at their path inside the media folder. */
    const val MEDIA_PREFIX = "media/"

    val json = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
    }
}

internal fun IOException.toBackupError(fallback: BackupError): BackupError =
    if (
        message.orEmpty().contains("ENOSPC") ||
            message.orEmpty().contains("No space", ignoreCase = true)
    ) {
        BackupError.InsufficientStorage
    } else {
        fallback
    }
