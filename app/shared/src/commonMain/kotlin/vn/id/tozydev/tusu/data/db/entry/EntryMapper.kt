package vn.id.tozydev.tusu.data.db.entry

import vn.id.tozydev.tusu.data.db.label.toDomain
import vn.id.tozydev.tusu.data.db.media.toDomain
import vn.id.tozydev.tusu.domain.model.Entry

/** Drops removed media, links and labels, which `@Relation` returns along with the live ones. */
fun EntryWithRelations.toDomain(): Entry =
    Entry(
        id = entry.id,
        body = entry.body,
        textPlain = entry.textPlain,
        emoji = entry.emoji,
        occurredAt = entry.occurredAt,
        timeZone = entry.timezone,
        localDate = entry.localDate,
        createdAt = entry.createdAt,
        updatedAt = entry.updatedAt,
        deletedAt = entry.deletedAt,
        media =
            media.filter { it.deletedAt == null }.sortedBy { it.sortOrder }.map { it.toDomain() },
        labels =
            labelLinks
                .asSequence()
                .filter { it.link.deletedAt == null }
                .mapNotNull { it.label }
                .filter { it.deletedAt == null }
                .sortedWith(compareBy({ it.sortOrder }, { it.name }))
                .map { it.toDomain() }
                .toList(),
    )
