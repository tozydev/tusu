package vn.id.tozydev.tusu.data.backup

import kotlin.time.Instant
import kotlin.uuid.Uuid
import kotlinx.datetime.LocalDate
import vn.id.tozydev.tusu.data.db.entry.EntryEntity
import vn.id.tozydev.tusu.data.db.label.EntryLabelEntity
import vn.id.tozydev.tusu.data.db.label.LabelEntity
import vn.id.tozydev.tusu.data.db.label.LabelGroupEntity
import vn.id.tozydev.tusu.data.db.media.MediaEntity
import vn.id.tozydev.tusu.data.db.place.PlaceEntity
import vn.id.tozydev.tusu.domain.model.LabelSelection
import vn.id.tozydev.tusu.domain.model.MediaStatus
import vn.id.tozydev.tusu.domain.model.MediaType

// Rows map to records field by field, so an export followed by an import gives the same rows.
// Parsing a malformed record throws IllegalArgumentException, which the importer reports as an
// invalid archive.

internal fun LabelGroupEntity.toRecord() =
    LabelGroupRecord(
        id = id.toString(),
        name = name,
        color = color,
        selection = selection.name,
        showInComposer = showInComposer,
        isDefault = isDefault,
        sortOrder = sortOrder,
        updatedAt = updatedAt.toString(),
        deletedAt = deletedAt?.toString(),
    )

internal fun LabelGroupRecord.toEntity() =
    LabelGroupEntity(
        id = Uuid.parse(id),
        name = name,
        color = color,
        selection = LabelSelection.valueOf(selection),
        showInComposer = showInComposer,
        isDefault = isDefault,
        sortOrder = sortOrder,
        updatedAt = Instant.parse(updatedAt),
        deletedAt = deletedAt?.let(Instant::parse),
    )

internal fun LabelEntity.toRecord() =
    LabelRecord(
        id = id.toString(),
        groupId = groupId?.toString(),
        name = name,
        isHidden = isHidden,
        isDefault = isDefault,
        sortOrder = sortOrder,
        updatedAt = updatedAt.toString(),
        deletedAt = deletedAt?.toString(),
    )

internal fun LabelRecord.toEntity() =
    LabelEntity(
        id = Uuid.parse(id),
        groupId = groupId?.let(Uuid::parse),
        name = name,
        isHidden = isHidden,
        isDefault = isDefault,
        sortOrder = sortOrder,
        updatedAt = Instant.parse(updatedAt),
        deletedAt = deletedAt?.let(Instant::parse),
    )

internal fun EntryEntity.toRecord() =
    EntryRecord(
        id = id.toString(),
        body = body,
        textPlain = textPlain,
        textSearch = textSearch,
        emoji = emoji,
        occurredAt = occurredAt.toString(),
        timezone = timezone,
        localDate = localDate.toString(),
        placeName = placeName,
        placeAddress = placeAddress,
        latitude = latitude,
        longitude = longitude,
        mapSnapshotPath = mapSnapshotPath,
        createdAt = createdAt.toString(),
        updatedAt = updatedAt.toString(),
        deletedAt = deletedAt?.toString(),
    )

internal fun EntryRecord.toEntity() =
    EntryEntity(
        id = Uuid.parse(id),
        body = body,
        textPlain = textPlain,
        textSearch = textSearch,
        emoji = emoji,
        occurredAt = Instant.parse(occurredAt),
        timezone = timezone,
        localDate = LocalDate.parse(localDate),
        placeName = placeName,
        placeAddress = placeAddress,
        latitude = latitude,
        longitude = longitude,
        mapSnapshotPath = mapSnapshotPath,
        createdAt = Instant.parse(createdAt),
        updatedAt = Instant.parse(updatedAt),
        deletedAt = deletedAt?.let(Instant::parse),
    )

internal fun EntryLabelEntity.toRecord() =
    EntryLabelRecord(
        entryId = entryId.toString(),
        labelId = labelId.toString(),
        updatedAt = updatedAt.toString(),
        deletedAt = deletedAt?.toString(),
    )

internal fun EntryLabelRecord.toEntity() =
    EntryLabelEntity(
        entryId = Uuid.parse(entryId),
        labelId = Uuid.parse(labelId),
        updatedAt = Instant.parse(updatedAt),
        deletedAt = deletedAt?.let(Instant::parse),
    )

internal fun MediaEntity.toRecord() =
    MediaRecord(
        id = id.toString(),
        entryId = entryId.toString(),
        type = type.name,
        localPath = localPath,
        remoteKey = remoteKey,
        width = width,
        height = height,
        durationMs = durationMs,
        position = position,
        takenAt = takenAt?.toString(),
        status = status.name,
        waveform = waveform,
        updatedAt = updatedAt.toString(),
        deletedAt = deletedAt?.toString(),
    )

internal fun MediaRecord.toEntity() =
    MediaEntity(
        id = Uuid.parse(id),
        entryId = Uuid.parse(entryId),
        type = MediaType.valueOf(type),
        localPath = localPath,
        remoteKey = remoteKey,
        width = width,
        height = height,
        durationMs = durationMs,
        position = position,
        takenAt = takenAt?.let(Instant::parse),
        status = MediaStatus.valueOf(status),
        waveform = waveform,
        updatedAt = Instant.parse(updatedAt),
        deletedAt = deletedAt?.let(Instant::parse),
    )

internal fun PlaceEntity.toRecord() =
    PlaceRecord(
        id = id.toString(),
        name = name,
        address = address,
        latitude = latitude,
        longitude = longitude,
        sortOrder = sortOrder,
        updatedAt = updatedAt.toString(),
        deletedAt = deletedAt?.toString(),
    )

internal fun PlaceRecord.toEntity() =
    PlaceEntity(
        id = Uuid.parse(id),
        name = name,
        address = address,
        latitude = latitude,
        longitude = longitude,
        sortOrder = sortOrder,
        updatedAt = Instant.parse(updatedAt),
        deletedAt = deletedAt?.let(Instant::parse),
    )
