package vn.id.tozydev.tusu.data.backup

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * `tusu.json`: every row of every table, trashed ones included, so an import can merge by
 * `updatedAt`. Ids and times are text (UUID and ISO-8601) so the file reads without the app.
 */
@Serializable
internal data class BackupPayload(
    @SerialName("schemaVersion") val schemaVersion: Int,
    @SerialName("exportedAt") val exportedAt: String,
    @SerialName("appVersion") val appVersion: String,
    @SerialName("labelGroups") val labelGroups: List<LabelGroupRecord> = emptyList(),
    @SerialName("labels") val labels: List<LabelRecord> = emptyList(),
    @SerialName("entries") val entries: List<EntryRecord> = emptyList(),
    @SerialName("entryLabels") val entryLabels: List<EntryLabelRecord> = emptyList(),
    @SerialName("media") val media: List<MediaRecord> = emptyList(),
    @SerialName("places") val places: List<PlaceRecord> = emptyList(),
) {
    companion object {
        /** Raised whenever the shape of the file changes in a way older readers cannot follow. */
        const val SCHEMA_VERSION = 1
    }
}

@Serializable
internal data class LabelGroupRecord(
    val id: String,
    val name: String,
    val color: Int,
    val selection: String,
    val showInComposer: Boolean,
    val isDefault: Boolean,
    val sortOrder: Int,
    val updatedAt: String,
    val deletedAt: String? = null,
)

@Serializable
internal data class LabelRecord(
    val id: String,
    val groupId: String? = null,
    val name: String,
    val isHidden: Boolean,
    val isDefault: Boolean,
    val sortOrder: Int,
    val updatedAt: String,
    val deletedAt: String? = null,
)

@Serializable
internal data class EntryRecord(
    val id: String,
    /** Compose Rich Editor JSON, as stored. */
    val body: String,
    val textPlain: String,
    val textSearch: String,
    val emoji: String? = null,
    val occurredAt: String,
    val timezone: String,
    val localDate: String,
    val placeName: String? = null,
    val placeAddress: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val mapSnapshotPath: String? = null,
    val createdAt: String,
    val updatedAt: String,
    val deletedAt: String? = null,
)

@Serializable
internal data class EntryLabelRecord(
    val entryId: String,
    val labelId: String,
    val updatedAt: String,
    val deletedAt: String? = null,
)

@Serializable
internal data class MediaRecord(
    val id: String,
    val entryId: String,
    val type: String,
    /** Path inside the media folder; the archive holds the file at `media/<localPath>`. */
    val localPath: String,
    val remoteKey: String? = null,
    val width: Int? = null,
    val height: Int? = null,
    val durationMs: Long? = null,
    val position: Int,
    val takenAt: String? = null,
    val status: String,
    val waveform: List<Float> = emptyList(),
    val updatedAt: String,
    val deletedAt: String? = null,
)

@Serializable
internal data class PlaceRecord(
    val id: String,
    val name: String,
    val address: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val sortOrder: Int,
    val updatedAt: String,
    val deletedAt: String? = null,
)
