package vn.id.tozydev.tusu.ui.feature.timeline.component

import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlin.uuid.Uuid
import org.jetbrains.compose.resources.stringResource
import vn.id.tozydev.tusu.domain.model.Entry
import vn.id.tozydev.tusu.domain.model.EntryLocation
import vn.id.tozydev.tusu.domain.model.Label
import vn.id.tozydev.tusu.domain.model.LabelGroup
import vn.id.tozydev.tusu.generated.resources.Res
import vn.id.tozydev.tusu.generated.resources.timeline_change_emoji
import vn.id.tozydev.tusu.ui.component.EmojiBadge
import vn.id.tozydev.tusu.ui.component.LabelChipRow
import vn.id.tozydev.tusu.ui.component.MediaUi
import vn.id.tozydev.tusu.ui.component.RichTextContent
import vn.id.tozydev.tusu.ui.component.VoicePlayer
import vn.id.tozydev.tusu.ui.component.groupedItemShape
import vn.id.tozydev.tusu.ui.component.labelChipsOf
import vn.id.tozydev.tusu.ui.format.LocalAppDateTimeFormatter
import vn.id.tozydev.tusu.ui.format.ProvideAppDateTimeFormatter
import vn.id.tozydev.tusu.ui.theme.AppTheme
import vn.id.tozydev.tusu.ui.theme.PillShape

private const val MaxTextLines = 6
private val PhotoOnlyCorner = 22.dp

/**
 * One entry of the feed as a card: the emoji, time and place, then the text, the photos, the voice
 * notes and the labels. The cards of a day stack with tight inner corners, so [shape] comes from
 * the card's place in its day. The whole card opens the entry; a long press calls [onLongClick],
 * which the feed uses to change the emoji. An entry of photos alone shows only them, with the time
 * on top.
 */
@Composable
fun TimelineEntryRow(
    entry: Entry,
    photos: List<MediaUi>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = groupedItemShape(0, 1, outer = 28.dp, inner = 8.dp),
    onLongClick: (() -> Unit)? = null,
    labelGroups: List<LabelGroup> = emptyList(),
    voices: List<MediaUi> = emptyList(),
) {
    val formatter = LocalAppDateTimeFormatter.current
    val haptics = LocalHapticFeedback.current
    val longClickLabel = stringResource(Res.string.timeline_change_emoji)
    // Each entry keeps the zone it was written in, so travelling does not shift its time.
    val time =
        remember(entry.occurredAt, entry.timeZone) {
            context(entry.timeZone) { formatter.time(entry.occurredAt) }
        }
    val photosOnly =
        entry.textPlain.isBlank() &&
            voices.isEmpty() &&
            photos.isNotEmpty() &&
            entry.labels.isEmpty()
    Surface(
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        modifier = modifier.fillMaxWidth().padding(horizontal = 12.dp),
    ) {
        val clickable =
            Modifier.combinedClickable(
                onClick = onClick,
                onLongClickLabel = onLongClick?.let { longClickLabel },
                onLongClick =
                    onLongClick?.let {
                        {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            it()
                        }
                    },
            )
        if (photosOnly) {
            Box(clickable.padding(6.dp)) {
                TimelinePhotoGrid(photos = photos, outer = PhotoOnlyCorner)
                PhotoTimeChip(
                    time = time,
                    emoji = entry.emoji,
                    place = entry.location?.name,
                    modifier = Modifier.padding(12.dp),
                )
            }
        } else {
            EntryCardContent(entry, time, photos, voices, labelGroups, clickable.padding(16.dp))
        }
    }
}

@Composable
private fun EntryCardContent(
    entry: Entry,
    time: String,
    photos: List<MediaUi>,
    voices: List<MediaUi>,
    labelGroups: List<LabelGroup>,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        EntryCardHeader(emoji = entry.emoji, time = time, place = entry.location?.name)
        // The stored body of an empty entry is not blank, so only the plain text decides.
        if (entry.textPlain.isNotBlank()) {
            RichTextContent(
                body = entry.body,
                fallbackText = entry.textPlain,
                maxLines = MaxTextLines,
            )
        }
        voices.forEach { voice -> VoicePlayer(voice = voice, modifier = Modifier.fillMaxWidth()) }
        if (photos.isNotEmpty()) TimelinePhotoGrid(photos = photos)
        EntryCardLabels(labels = entry.labels, labelGroups = labelGroups)
    }
}

/** The emoji in its cookie, the time, and "· place" when the entry has one. */
@Composable
private fun EntryCardHeader(emoji: String?, time: String, place: String?) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (emoji != null) EmojiBadge(emoji = emoji, size = 40.dp)
        Text(text = time, style = MaterialTheme.typography.titleSmall)
        if (!place.isNullOrBlank()) {
            Text(
                text = "· $place",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** A translucent chip over a photos-only card, so the time stays readable on any photo. */
@Composable
private fun PhotoTimeChip(
    time: String,
    emoji: String?,
    place: String?,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = PillShape,
        color = Color.White.copy(alpha = 0.88f),
        contentColor = Color(0xFF171D1A),
    ) {
        Row(
            modifier = Modifier.padding(start = if (emoji != null) 4.dp else 12.dp, end = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (emoji != null) EmojiBadge(emoji = emoji, size = 28.dp)
            Text(
                text = time,
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.padding(vertical = 7.dp),
            )
            if (!place.isNullOrBlank()) {
                Text(
                    text = "· $place",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF3F4945),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/** Up to two label chips, the rest as "+N"; nothing without labels. */
@Composable
private fun EntryCardLabels(labels: List<Label>, labelGroups: List<LabelGroup>) {
    if (labels.isEmpty()) return
    val otherColor = MaterialTheme.colorScheme.outline
    val chips =
        remember(labels, labelGroups, otherColor) { labelChipsOf(labels, labelGroups, otherColor) }
    LabelChipRow(labels = chips)
}

@Preview
@Composable
private fun TimelineEntryRowTextPreview() {
    AppTheme {
        Surface(color = MaterialTheme.colorScheme.surfaceContainerLow) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                val entries = sampleTimelineEntries()
                entries.forEachIndexed { index, entry ->
                    TimelineEntryRow(
                        entry = entry,
                        photos = emptyList(),
                        onClick = {},
                        shape = groupedItemShape(index, entries.size, 28.dp, 8.dp),
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun TimelineEntryRowLongTextPreview() {
    AppTheme {
        Surface(color = MaterialTheme.colorScheme.surfaceContainerLow) {
            TimelineEntryRow(entry = sampleLongTimelineEntry(), photos = emptyList(), onClick = {})
        }
    }
}

@Preview
@Composable
private fun TimelineEntryRowPhotosPreview() {
    AppTheme {
        Surface(color = MaterialTheme.colorScheme.surfaceContainerLow) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                listOf(1, 3, 7).forEach { count ->
                    TimelineEntryRow(
                        entry = sampleTimelineEntries().first(),
                        photos = samplePhotos(count),
                        onClick = {},
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun TimelineEntryRowLabelsPreview() {
    val entry = sampleTimelineEntries().first()
    val group =
        LabelGroup(
            id = Uuid.random(),
            name = "Kind",
            color = 0xFF68A500.toInt(),
            sortOrder = 0,
            updatedAt = entry.updatedAt,
        )
    fun label(name: String, order: Int) =
        Label(
            id = Uuid.random(),
            groupId = group.id,
            name = name,
            sortOrder = order,
            updatedAt = entry.updatedAt,
        )
    AppTheme {
        Surface(color = MaterialTheme.colorScheme.surfaceContainerLow) {
            TimelineEntryRow(
                entry =
                    entry.copy(
                        emoji = "😌",
                        labels =
                            listOf(label("Memory", 0), label("Gratitude", 1), label("Trip", 2)),
                        location = EntryLocation(name = "Hồ Gươm"),
                    ),
                photos = emptyList(),
                onClick = {},
                labelGroups = listOf(group),
            )
        }
    }
}

@Preview
@Composable
private fun TimelineEntryRowVoicePreview() {
    AppTheme {
        ProvideAppDateTimeFormatter {
            Surface(color = MaterialTheme.colorScheme.surfaceContainerLow) {
                TimelineEntryRow(
                    entry = sampleTimelineEntries().first(),
                    photos = emptyList(),
                    voices = listOf(sampleVoice(42)),
                    onClick = {},
                )
            }
        }
    }
}
