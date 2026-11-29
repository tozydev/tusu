package vn.id.tozydev.tusu.ui.feature.search.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlin.time.Instant
import kotlin.uuid.Uuid
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.stringResource
import vn.id.tozydev.tusu.domain.model.Entry
import vn.id.tozydev.tusu.domain.model.EntryLocation
import vn.id.tozydev.tusu.domain.model.LabelGroup
import vn.id.tozydev.tusu.domain.model.MediaType
import vn.id.tozydev.tusu.generated.resources.Res
import vn.id.tozydev.tusu.generated.resources.search_meta_photo
import vn.id.tozydev.tusu.generated.resources.search_meta_voice
import vn.id.tozydev.tusu.text.highlightRanges
import vn.id.tozydev.tusu.ui.component.label.LabelChipRow
import vn.id.tozydev.tusu.ui.component.label.labelChipsOf
import vn.id.tozydev.tusu.ui.format.LocalAppDateTimeFormatter
import vn.id.tozydev.tusu.ui.format.ProvideAppDateTimeFormatter
import vn.id.tozydev.tusu.ui.theme.AppTheme

private const val MaxTextLines = 3
private const val MaxLabels = 3

/** One result: emoji, date and time, place and media, the text with matches marked, labels. */
@Composable
fun SearchResultRow(
    entry: Entry,
    query: String,
    labelGroups: List<LabelGroup>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(20.dp),
) {
    Surface(
        onClick = onClick,
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            SearchResultHeader(entry)
            if (entry.textPlain.isNotBlank()) {
                val highlight = MaterialTheme.colorScheme.primaryContainer
                val text =
                    remember(entry.textPlain, query, highlight) {
                        highlighted(entry.textPlain, query, highlight)
                    }
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodyLarge,
                    maxLines = MaxTextLines,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            val chips = labelChipsOf(entry.labels, labelGroups, MaterialTheme.colorScheme.outline)
            if (chips.isNotEmpty()) LabelChipRow(labels = chips, maxVisible = MaxLabels)
        }
    }
}

@Composable
private fun SearchResultHeader(entry: Entry, modifier: Modifier = Modifier) {
    val formatter = LocalAppDateTimeFormatter.current
    val date = entry.occurredAt.toLocalDateTime(entry.timeZone).date
    val time = context(entry.timeZone) { formatter.time(entry.occurredAt) }
    val meta = resultMeta(entry)
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        entry.emoji?.let { Text(text = it, style = MaterialTheme.typography.titleMedium) }
        Text(
            text = "${formatter.numericDate(date)} · $time",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
        )
        if (meta.isNotEmpty()) {
            Text(
                text = meta,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** The place name and the kinds of media the entry holds, for example `Quận 3 · ảnh, voice`. */
@Composable
private fun resultMeta(entry: Entry): String {
    val types = entry.media.filter { it.deletedAt == null }.map { it.type }.toSet()
    val kinds = buildList {
        if (MediaType.PHOTO in types) add(stringResource(Res.string.search_meta_photo))
        if (MediaType.AUDIO in types) add(stringResource(Res.string.search_meta_voice))
    }
    return listOfNotNull(entry.location?.name, kinds.joinToString(", ").ifEmpty { null })
        .joinToString(" · ")
}

private fun highlighted(text: String, query: String, color: Color): AnnotatedString =
    buildAnnotatedString {
        append(text)
        for (range in highlightRanges(text, query)) {
            addStyle(
                SpanStyle(background = color, fontWeight = FontWeight.Bold),
                range.first,
                range.last + 1,
            )
        }
    }

@Preview
@Composable
private fun SearchResultRowPreview() {
    val at = Instant.parse("2026-11-12T00:15:00Z")
    AppTheme {
        ProvideAppDateTimeFormatter {
            SearchResultRow(
                entry =
                    Entry(
                        id = Uuid.random(),
                        body = "",
                        textPlain = "Sáng nay trời mát, đi bộ một vòng quanh công viên.",
                        emoji = "🌿",
                        occurredAt = at,
                        timeZone = TimeZone.of("Asia/Ho_Chi_Minh"),
                        location = EntryLocation(name = "Công viên gần nhà", coordinates = null),
                        createdAt = at,
                        updatedAt = at,
                    ),
                query = "cong vien",
                labelGroups = emptyList(),
                onClick = {},
            )
        }
    }
}
