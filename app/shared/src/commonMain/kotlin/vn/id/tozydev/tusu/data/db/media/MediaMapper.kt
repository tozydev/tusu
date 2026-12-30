package vn.id.tozydev.tusu.data.db.media

import vn.id.tozydev.tusu.domain.model.Media

fun MediaEntity.toDomain(): Media =
    Media(
        id = id,
        entryId = entryId,
        type = type,
        localPath = localPath,
        mimeType = mimeType,
        fileSize = fileSize,
        width = width,
        height = height,
        sortOrder = sortOrder,
        takenAt = takenAt,
    )
