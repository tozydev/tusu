package vn.id.tozydev.tusu.ui.feature.timeline.component

import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.uuid.Uuid
import org.jetbrains.compose.resources.stringResource
import vn.id.tozydev.tusu.domain.model.Entry
import vn.id.tozydev.tusu.domain.model.EntryLocation
import vn.id.tozydev.tusu.domain.model.Label
import vn.id.tozydev.tusu.domain.model.LabelGroup
import vn.id.tozydev.tusu.generated.resources.Res
import vn.id.tozydev.tusu.generated.resources.timeline_change_emoji
import vn.id.tozydev.tusu.generated.resources.timeline_read_more
import vn.id.tozydev.tusu.ui.component.RichTextContent
import vn.id.tozydev.tusu.ui.component.emoji.EmojiBadge
import vn.id.tozydev.tusu.ui.component.label.LabelChipRow
import vn.id.tozydev.tusu.ui.component.label.labelChipsOf
import vn.id.tozydev.tusu.ui.component.media.MediaUi
import vn.id.tozydev.tusu.ui.component.media.VoicePlayer
import vn.id.tozydev.tusu.ui.format.LocalAppDateTimeFormatter
import vn.id.tozydev.tusu.ui.format.ProvideAppDateTimeFormatter
import vn.id.tozydev.tusu.ui.theme.AppTheme
import vn.id.tozydev.tusu.ui.theme.PillShape

private const val MaxTextLines = 6
private val CardOuter = 28.dp
private val CardInner = 8.dp
/** Photos-only cards keep a thin frame, so the photos' corners sit this much inside the card's. */
private val PhotoInset = 6.dp
private val SinglePhotoHeight = 220.dp

/**
 * One entry of the feed as a card whose layout follows what the entry holds (see
 * [EntryCardLayout]): photos alone fill the card with the time on a chip; text or voice without
 * emoji, photos or labels is a compact card; everything else shows the emoji, time and place over
 * the voice notes, text, photos and labels. The cards of a day stack, so [first] and [last] round
 * the outer corners of the stack. The whole card opens the entry; a long press calls [onLongClick],
 * which the feed uses to change the emoji.
 */
@Composable
fun TimelineEntryRow(
    entry: Entry,
    photos: List<MediaUi>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    first: Boolean = true,
    last: Boolean = true,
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
    val layout =
        entryCardLayout(
            hasText = entry.textPlain.isNotBlank(),
            hasEmoji = entry.emoji != null,
            photos = photos.size,
            voices = voices.size,
            labels = entry.labels.size,
        )
    val top = if (first) CardOuter else CardInner
    val bottom = if (last) CardOuter else CardInner
    Surface(
        shape = RoundedCornerShape(top, top, bottom, bottom),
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
        val place = entry.location?.name
        when (layout) {
            EntryCardLayout.Photos ->
                PhotosCard(entry.emoji, time, place, photos, top, bottom, clickable)
            EntryCardLayout.Compact ->
                Column(
                    clickable
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 16.dp),
                    verticalArrangement =
                        Arrangement.spacedBy(if (voices.isEmpty()) 6.dp else 10.dp),
                ) {
                    EntryCardHeader(emoji = null, time = time, place = place)
                    EntryBody(entry, voices)
                }
            EntryCardLayout.Standard ->
                Column(
                    clickable.fillMaxWidth().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    EntryCardHeader(emoji = entry.emoji, time = time, place = place)
                    EntryBody(entry, voices)
                    if (photos.isNotEmpty()) {
                        TimelinePhotoGrid(photos = photos, singleHeight = SinglePhotoHeight)
                    }
                    EntryCardLabels(labels = entry.labels, labelGroups = labelGroups)
                }
        }
    }
}

/** Photos alone, inset a little so their corners follow the card, with the time on top. */
@Composable
private fun PhotosCard(
    emoji: String?,
    time: String,
    place: String?,
    photos: List<MediaUi>,
    top: Dp,
    bottom: Dp,
    modifier: Modifier,
) {
    Box(modifier.padding(PhotoInset)) {
        TimelinePhotoGrid(
            photos = photos,
            top = top - PhotoInset,
            bottom = bottom - PhotoInset,
            album = true,
            singleHeight = SinglePhotoHeight,
        )
        PhotoTimeChip(time = time, emoji = emoji, place = place, modifier = Modifier.padding(12.dp))
    }
}

/** Voice notes first, as the design reads them, then the text with "Read more" when it is cut. */
@Composable
private fun EntryBody(entry: Entry, voices: List<MediaUi>) {
    voices.forEach { voice -> VoicePlayer(voice = voice, modifier = Modifier.fillMaxWidth()) }
    // The stored body of an empty entry is not blank, so only the plain text decides.
    if (entry.textPlain.isBlank()) return
    var cut by remember(entry.body) { mutableStateOf(false) }
    RichTextContent(
        body = entry.body,
        fallbackText = entry.textPlain,
        maxLines = MaxTextLines,
        onOverflowChange = { cut = it },
    )
    if (cut) {
        // The whole card opens the entry, so this is a hint rather than a button of its own.
        Text(
            text = stringResource(Res.string.timeline_read_more),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
        )
    }
}

/** The emoji in its cookie, the time, and "· place" when the entry has one. */
@Composable
private fun EntryCardHeader(emoji: String?, time: String, place: String?) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(if (emoji != null) 10.dp else 6.dp),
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
private fun TimelineEntryRowLayoutsPreview() {
    val entries = sampleTimelineEntries()
    AppTheme {
        ProvideAppDateTimeFormatter {
            Surface(color = MaterialTheme.colorScheme.surfaceContainerLow) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    // Standard, compact, single photo and album, top to bottom.
                    TimelineEntryRow(entries[0].copy(emoji = "😌"), emptyList(), {}, last = false)
                    TimelineEntryRow(
                        entries[1].copy(emoji = null),
                        emptyList(),
                        {},
                        first = false,
                        last = false,
                    )
                    TimelineEntryRow(
                        entries[0].copy(textPlain = "", body = ""),
                        samplePhotos(1),
                        {},
                        first = false,
                        last = false,
                    )
                    TimelineEntryRow(
                        entries[0].copy(textPlain = "", body = "", emoji = "🎉"),
                        samplePhotos(12),
                        {},
                        first = false,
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
                photos = samplePhotos(3),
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
                    entry =
                        sampleTimelineEntries()
                            .first()
                            .copy(textPlain = "", body = "", emoji = null),
                    photos = emptyList(),
                    voices = listOf(sampleVoice(42)),
                    onClick = {},
                )
            }
        }
    }
}
