package vn.id.tozydev.tusu.ui.timeline.component

import androidx.compose.foundation.clickable
import androidx.compose.material3.ListItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import kotlin.uuid.Uuid
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.format.char
import org.jetbrains.compose.resources.stringResource
import vn.id.tozydev.tusu.core.designsystem.theme.AppTheme
import vn.id.tozydev.tusu.generated.resources.Res
import vn.id.tozydev.tusu.generated.resources.timeline_empty_page
import vn.id.tozydev.tusu.ui.timeline.TimelineItem

private val writtenAtFormat = LocalDateTime.Format {
    day()
    char('/')
    monthNumber()
    char('/')
    year()
    char(' ')
    hour()
    char(':')
    minute()
}

@Composable
fun TimelineRow(item: TimelineItem, onClick: () -> Unit, modifier: Modifier = Modifier) {
    ListItem(
        headlineContent = {
            Text(
                text = item.firstLine ?: stringResource(Res.string.timeline_empty_page),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        supportingContent = { Text(writtenAtFormat.format(item.writtenAt)) },
        modifier = modifier.clickable(onClick = onClick),
    )
}

@Preview
@Composable
private fun TimelineRowPreview() {
    AppTheme {
        Surface {
            TimelineRow(
                item =
                    TimelineItem(
                        id = Uuid.fromLongs(0, 1),
                        firstLine = "Bài học hôm nay: đi chậm lại.",
                        writtenAt = LocalDateTime(2027, 1, 1, 21, 5),
                    ),
                onClick = {},
            )
        }
    }
}
