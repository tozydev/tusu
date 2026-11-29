package vn.id.tozydev.tusu.ui.feature.composer.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlin.time.Clock
import kotlin.time.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import vn.id.tozydev.tusu.generated.resources.Res
import vn.id.tozydev.tusu.generated.resources.action_close
import vn.id.tozydev.tusu.generated.resources.action_redo
import vn.id.tozydev.tusu.generated.resources.action_undo
import vn.id.tozydev.tusu.generated.resources.composer_change_date_label
import vn.id.tozydev.tusu.generated.resources.composer_change_time_label
import vn.id.tozydev.tusu.generated.resources.ic_chevron_right_24px
import vn.id.tozydev.tusu.generated.resources.ic_close_24px
import vn.id.tozydev.tusu.generated.resources.ic_redo_24px
import vn.id.tozydev.tusu.generated.resources.ic_undo_24px
import vn.id.tozydev.tusu.ui.component.TonalIconButton
import vn.id.tozydev.tusu.ui.feature.composer.SaveIndicator
import vn.id.tozydev.tusu.ui.format.LocalAppDateTimeFormatter
import vn.id.tozydev.tusu.ui.format.ProvideAppDateTimeFormatter
import vn.id.tozydev.tusu.ui.theme.AppTheme

/**
 * The bar above the editor: close, the day ("Today ▾") and the time as two buttons in the middle,
 * then undo and redo once something changed. Both date and time work only when [timeEnabled].
 */
@Composable
fun ComposerTopBar(
    occurredAt: Instant?,
    timeZone: TimeZone?,
    saveIndicator: SaveIndicator,
    onClose: () -> Unit,
    onRetrySave: () -> Unit,
    onDateClick: () -> Unit,
    onTimeClick: () -> Unit,
    timeEnabled: Boolean,
    modifier: Modifier = Modifier,
    canUndo: Boolean = false,
    canRedo: Boolean = false,
    onUndo: () -> Unit = {},
    onRedo: () -> Unit = {},
) {
    Row(
        modifier = modifier.padding(start = 16.dp, end = 12.dp, top = 10.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        TonalIconButton(
            icon = painterResource(Res.drawable.ic_close_24px),
            contentDescription = stringResource(Res.string.action_close),
            onClick = onClose,
            modifier = Modifier.size(44.dp),
        )
        Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
            if (occurredAt != null && timeZone != null) {
                DateAndTime(occurredAt, timeZone, timeEnabled, onDateClick, onTimeClick)
            }
        }
        // Shown from the first change on, so an untouched entry keeps a quiet bar.
        if (canUndo || canRedo) {
            HistoryButton(Res.drawable.ic_undo_24px, Res.string.action_undo, canUndo, onUndo)
            HistoryButton(Res.drawable.ic_redo_24px, Res.string.action_redo, canRedo, onRedo)
        }
        SaveIndicatorIcon(indicator = saveIndicator, onRetry = onRetrySave)
    }
}

@Composable
private fun DateAndTime(
    occurredAt: Instant,
    timeZone: TimeZone,
    enabled: Boolean,
    onDateClick: () -> Unit,
    onTimeClick: () -> Unit,
) {
    val formatter = LocalAppDateTimeFormatter.current
    val clock = remember { Clock.System }
    val date = occurredAt.toLocalDateTime(timeZone).date
    val day = context(clock, timeZone) { formatter.dayHeader(date) }
    val time = context(timeZone) { formatter.time(occurredAt) }
    val dateLabel = stringResource(Res.string.composer_change_date_label, day)
    val timeLabel = stringResource(Res.string.composer_change_time_label, time)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        TextButton(
            onClick = onDateClick,
            enabled = enabled,
            modifier = Modifier.semantics { contentDescription = dateLabel },
        ) {
            Text(
                text = day,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Icon(
                painter = painterResource(Res.drawable.ic_chevron_right_24px),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(18.dp).rotate(90f),
            )
        }
        Surface(
            onClick = onTimeClick,
            enabled = enabled,
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHighest,
            modifier = Modifier.height(36.dp).semantics { contentDescription = timeLabel },
        ) {
            Box(Modifier.padding(horizontal = 10.dp), contentAlignment = Alignment.Center) {
                Text(text = time, style = MaterialTheme.typography.titleSmall)
            }
        }
    }
}

@Composable
private fun HistoryButton(
    icon: DrawableResource,
    label: StringResource,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // Taking focus would close the keyboard in the middle of typing.
    IconButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.size(40.dp).focusProperties { canFocus = false },
    ) {
        Icon(painter = painterResource(icon), contentDescription = stringResource(label))
    }
}

@Preview
@Composable
private fun ComposerTopBarPreview() {
    AppTheme {
        ProvideAppDateTimeFormatter {
            Surface {
                ComposerTopBar(
                    occurredAt = Instant.parse("2026-11-11T03:00:00Z"),
                    timeZone = TimeZone.of("Asia/Ho_Chi_Minh"),
                    saveIndicator = SaveIndicator.Saved,
                    onClose = {},
                    onRetrySave = {},
                    onDateClick = {},
                    onTimeClick = {},
                    timeEnabled = true,
                    canUndo = true,
                )
            }
        }
    }
}
