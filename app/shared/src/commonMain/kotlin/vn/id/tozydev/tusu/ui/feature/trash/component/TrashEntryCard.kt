package vn.id.tozydev.tusu.ui.feature.trash.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlin.time.Instant
import kotlin.uuid.Uuid
import kotlinx.datetime.TimeZone
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import vn.id.tozydev.tusu.domain.model.Entry
import vn.id.tozydev.tusu.generated.resources.Res
import vn.id.tozydev.tusu.generated.resources.ic_restore_24px
import vn.id.tozydev.tusu.generated.resources.trash_days_left
import vn.id.tozydev.tusu.generated.resources.trash_days_left_soon
import vn.id.tozydev.tusu.generated.resources.trash_delete_forever
import vn.id.tozydev.tusu.generated.resources.trash_due
import vn.id.tozydev.tusu.generated.resources.trash_no_text
import vn.id.tozydev.tusu.generated.resources.trash_restore
import vn.id.tozydev.tusu.ui.component.MediaThumbnail
import vn.id.tozydev.tusu.ui.component.MediaUi
import vn.id.tozydev.tusu.ui.format.LocalAppDateTimeFormatter
import vn.id.tozydev.tusu.ui.format.ProvideAppDateTimeFormatter
import vn.id.tozydev.tusu.ui.theme.AppTheme

/** An entry counts as soon to go when this many days or fewer are left. */
private const val SOON_DAYS = 3

/** One trashed entry: when it was written, a preview, the days left and its two actions. */
@Composable
fun TrashEntryCard(
    entry: Entry,
    thumbnail: MediaUi?,
    daysLeft: Int,
    onRestore: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
) {
    Surface(
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            TrashEntryPreview(entry = entry, thumbnail = thumbnail)
            Row(verticalAlignment = Alignment.CenterVertically) {
                DaysLeft(daysLeft = daysLeft, modifier = Modifier.weight(1f))
                TextButton(onClick = onDelete) {
                    Text(
                        text = stringResource(Res.string.trash_delete_forever),
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Bold,
                    )
                }
                FilledTonalButton(onClick = onRestore) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_restore_24px),
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = stringResource(Res.string.trash_restore),
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(start = 6.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun TrashEntryPreview(entry: Entry, thumbnail: MediaUi?, modifier: Modifier = Modifier) {
    val formatter = LocalAppDateTimeFormatter.current
    val zone = entry.timeZone
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        if (thumbnail != null) {
            MediaThumbnail(
                model = thumbnail.path,
                type = thumbnail.type,
                status = thumbnail.status,
                modifier = Modifier.size(56.dp),
            )
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                entry.emoji?.let { Text(text = it, style = MaterialTheme.typography.titleMedium) }
                Text(
                    text = context(zone) { formatter.fullDateTime(entry.occurredAt) },
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                )
            }
            Text(
                text = entry.textPlain.ifBlank { stringResource(Res.string.trash_no_text) },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun DaysLeft(daysLeft: Int, modifier: Modifier = Modifier) {
    val soon = daysLeft <= SOON_DAYS
    val text =
        when {
            daysLeft <= 0 -> stringResource(Res.string.trash_due)
            soon -> pluralStringResource(Res.plurals.trash_days_left_soon, daysLeft, daysLeft)
            else -> pluralStringResource(Res.plurals.trash_days_left, daysLeft, daysLeft)
        }
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color =
            if (soon) MaterialTheme.colorScheme.error
            else MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier,
    )
}

@Preview
@Composable
private fun TrashEntryCardPreview() {
    AppTheme {
        ProvideAppDateTimeFormatter {
            TrashEntryCard(
                entry = previewTrashedEntry("Dậy muộn, bỏ buổi đi bộ. Mai thử lại.", "😴"),
                thumbnail = null,
                daysLeft = 2,
                onRestore = {},
                onDelete = {},
            )
        }
    }
}

internal fun previewTrashedEntry(text: String, emoji: String?): Entry {
    val at = Instant.parse("2026-11-09T06:40:00Z")
    return Entry(
        id = Uuid.random(),
        body = "",
        textPlain = text,
        emoji = emoji,
        occurredAt = at,
        timeZone = TimeZone.UTC,
        createdAt = at,
        updatedAt = at,
        deletedAt = at,
    )
}
