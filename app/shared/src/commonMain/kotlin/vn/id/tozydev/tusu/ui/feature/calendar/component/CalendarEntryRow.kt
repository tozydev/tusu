package vn.id.tozydev.tusu.ui.feature.calendar.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.time.Instant
import kotlin.uuid.Uuid
import kotlinx.datetime.TimeZone
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import vn.id.tozydev.tusu.domain.model.Entry
import vn.id.tozydev.tusu.domain.model.EntryLocation
import vn.id.tozydev.tusu.domain.model.LabelGroup
import vn.id.tozydev.tusu.domain.model.MediaType
import vn.id.tozydev.tusu.generated.resources.Res
import vn.id.tozydev.tusu.generated.resources.ic_play_arrow_24px
import vn.id.tozydev.tusu.generated.resources.timeline_more_photos
import vn.id.tozydev.tusu.ui.component.label.LabelChipRow
import vn.id.tozydev.tusu.ui.component.label.labelChipsOf
import vn.id.tozydev.tusu.ui.component.media.MediaThumbnail
import vn.id.tozydev.tusu.ui.component.media.MediaUi
import vn.id.tozydev.tusu.ui.component.media.Waveform
import vn.id.tozydev.tusu.ui.feature.calendar.CalendarEntry
import vn.id.tozydev.tusu.ui.format.LocalAppDateTimeFormatter
import vn.id.tozydev.tusu.ui.format.ProvideAppDateTimeFormatter
import vn.id.tozydev.tusu.ui.theme.AppTheme
import vn.id.tozydev.tusu.ui.theme.PillShape

private const val CollapsedLines = 2
private const val ExpandedLines = 8
private const val MaxThumbs = 3
private val ThumbSize = 64.dp

/**
 * One entry of the selected day as a compact card: emoji, time and place, the start of the text, a
 * few photo thumbnails, the first voice note and the labels. The text shows more lines while the
 * panel is [expanded]. The whole card opens the entry.
 */
@Composable
fun CalendarEntryRow(
    item: CalendarEntry,
    labelGroups: List<LabelGroup>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(20.dp),
    expanded: Boolean = false,
) {
    val entry = item.entry
    val formatter = LocalAppDateTimeFormatter.current
    val time =
        remember(entry.occurredAt, entry.timeZone) {
            context(entry.timeZone) { formatter.time(entry.occurredAt) }
        }
    Surface(
        onClick = onClick,
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            EntryHeader(emoji = entry.emoji, time = time, place = entry.location?.name)
            if (entry.textPlain.isNotBlank()) {
                Text(
                    text = entry.textPlain,
                    style = MaterialTheme.typography.bodyLarge,
                    fontSize = 15.sp,
                    maxLines = if (expanded) ExpandedLines else CollapsedLines,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (item.photos.isNotEmpty()) PhotoThumbs(item.photos)
            item.voices.firstOrNull()?.let { VoiceChip(it) }
            if (entry.labels.isNotEmpty()) {
                val other = MaterialTheme.colorScheme.outline
                val chips =
                    remember(entry.labels, labelGroups, other) {
                        labelChipsOf(entry.labels, labelGroups, other)
                    }
                LabelChipRow(labels = chips)
            }
        }
    }
}

@Composable
private fun EntryHeader(emoji: String?, time: String, place: String?) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (emoji != null) Text(text = emoji, fontSize = 18.sp)
        Text(text = time, style = MaterialTheme.typography.labelLarge)
        if (!place.isNullOrBlank()) {
            Text(
                text = "· $place",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** Up to three square thumbnails joined as one strip; the last counts the photos left out. */
@Composable
private fun PhotoThumbs(photos: List<MediaUi>) {
    val shown = photos.take(MaxThumbs)
    val hidden = photos.size - shown.size
    Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        shown.forEachIndexed { index, photo ->
            val shape = thumbShape(index, shown.size)
            Box(Modifier.size(ThumbSize)) {
                MediaThumbnail(
                    model = photo.path,
                    type = MediaType.PHOTO,
                    status = photo.status,
                    shape = shape,
                    modifier = Modifier.size(ThumbSize),
                )
                if (hidden > 0 && index == shown.lastIndex) {
                    Box(
                        Modifier.matchParentSize().clip(shape).background(Color.Black.copy(0.42f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = stringResource(Res.string.timeline_more_photos, hidden + 1),
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White,
                        )
                    }
                }
            }
        }
    }
}

private fun thumbShape(index: Int, count: Int): Shape {
    val outer = 16.dp
    val inner = 4.dp
    fun side(isEdge: Boolean): Dp = if (isEdge) outer else inner
    return RoundedCornerShape(
        topStart = side(index == 0),
        bottomStart = side(index == 0),
        topEnd = side(index == count - 1),
        bottomEnd = side(index == count - 1),
    )
}

/** A small read-only chip for the first voice note; the card itself opens the entry to play it. */
@Composable
private fun VoiceChip(voice: MediaUi) {
    Surface(
        shape = PillShape,
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
    ) {
        Row(
            modifier = Modifier.height(36.dp).padding(start = 4.dp, end = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                Modifier.size(28.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(Res.drawable.ic_play_arrow_24px),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(16.dp),
                )
            }
            Waveform(
                levels = voice.waveform,
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.55f),
                modifier = Modifier.width(72.dp).height(18.dp),
            )
            voice.duration?.let {
                Text(
                    text = LocalAppDateTimeFormatter.current.duration(it),
                    style = MaterialTheme.typography.labelMedium,
                )
            }
        }
    }
}

@Preview
@Composable
private fun CalendarEntryRowPreview() {
    val zone = TimeZone.of("Asia/Ho_Chi_Minh")
    val at = Instant.parse("2026-11-05T01:15:00Z")
    AppTheme {
        ProvideAppDateTimeFormatter {
            Surface {
                CalendarEntryRow(
                    item =
                        CalendarEntry(
                            Entry(
                                id = Uuid.random(),
                                body = "",
                                textPlain = "Buổi sáng đi bộ quanh hồ, trời mát và yên.",
                                emoji = "☀️",
                                occurredAt = at,
                                timeZone = zone,
                                createdAt = at,
                                updatedAt = at,
                                location = EntryLocation(name = "Hồ Gươm"),
                            ),
                        ),
                    labelGroups = emptyList(),
                    onClick = {},
                    modifier = Modifier.padding(16.dp),
                )
            }
        }
    }
}
