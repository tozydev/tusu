package vn.id.tozydev.tusu.domain.model

/**
 * What an export wrote or an import took in. [missingMedia] counts media an import left out because
 * the archive had no file for them.
 */
data class BackupSummary(val entries: Int, val media: Int, val missingMedia: Int = 0)
