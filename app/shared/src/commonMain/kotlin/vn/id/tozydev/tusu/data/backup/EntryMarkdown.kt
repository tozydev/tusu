package vn.id.tozydev.tusu.data.backup

import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import vn.id.tozydev.tusu.data.db.entry.EntryEntity
import vn.id.tozydev.tusu.data.db.media.MediaEntity
import vn.id.tozydev.tusu.domain.error.getOrNull
import vn.id.tozydev.tusu.domain.model.MediaType
import vn.id.tozydev.tusu.text.richTextToMarkdown

/** Where the Markdown of [entry] goes in the archive: `entries/<day>-<id>.md`. */
internal fun markdownPathOf(entry: EntryEntity): String =
    "entries/${entry.localDate}-${entry.id}.md"

/**
 * A readable copy of one entry: a front matter block with its time, emoji, labels and place, the
 * text as Markdown, then links to its media. A body that cannot be read falls back to plain text.
 */
internal fun entryMarkdown(
    entry: EntryEntity,
    labels: List<String>,
    media: List<MediaEntity>,
): String = buildString {
    appendLine("---")
    val zone = zoneOrUtc(entry.timezone)
    appendLine("date: ${entry.occurredAt.toLocalDateTime(zone)} (${entry.timezone})")
    entry.emoji?.let { appendLine("emoji: $it") }
    if (labels.isNotEmpty()) appendLine("labels: [${labels.joinToString(", ")}]")
    entry.placeName?.let { appendLine("place: $it") }
    entry.placeAddress?.let { appendLine("address: $it") }
    appendLine("---")
    appendLine()
    val body = richTextToMarkdown(entry.body).getOrNull() ?: entry.textPlain
    if (body.isNotBlank()) {
        appendLine(body)
        appendLine()
    }
    media
        .sortedBy { it.position }
        .forEach { item ->
            val link = "../media/${item.localPath}"
            when (item.type) {
                MediaType.PHOTO -> appendLine("![]($link)")
                MediaType.AUDIO,
                MediaType.VIDEO -> appendLine("[${item.type.name.lowercase()}]($link)")
            }
        }
}

/** A zone id that is no longer known falls back to UTC, so the export still runs. */
private fun zoneOrUtc(id: String): TimeZone =
    try {
        TimeZone.of(id)
    } catch (e: IllegalArgumentException) {
        TimeZone.UTC
    }
