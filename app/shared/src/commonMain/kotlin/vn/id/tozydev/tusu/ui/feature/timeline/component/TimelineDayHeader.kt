package vn.id.tozydev.tusu.ui.feature.timeline.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.stringResource
import vn.id.tozydev.tusu.generated.resources.Res
import vn.id.tozydev.tusu.generated.resources.timeline_day_more_emojis
import vn.id.tozydev.tusu.ui.theme.AppTheme
import vn.id.tozydev.tusu.ui.theme.PillShape

private const val MaxHeaderEmojis = 5

/**
 * Sticky header of one day: a big [title] ("Today" or the weekday) over the [subtitle] date, and
 * the day's emojis in a pill. It is opaque so the entries scroll under it.
 */
@Composable
fun TimelineDayHeader(
    title: String,
    subtitle: String,
    emojis: List<String>,
    modifier: Modifier = Modifier,
) {
    Surface(modifier = modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.surfaceContainerLow) {
        Row(
            modifier =
                Modifier.fillMaxWidth()
                    .padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            Column(Modifier.weight(1f).semantics(mergeDescendants = true) { heading() }) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium,
                    fontSize = 30.sp,
                    letterSpacing = (-0.6).sp,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (emojis.isNotEmpty()) DayEmojis(emojis = emojis)
        }
    }
}

@Composable
private fun DayEmojis(emojis: List<String>, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = PillShape,
        color = MaterialTheme.colorScheme.surfaceContainerHighest,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            emojis.take(MaxHeaderEmojis).forEach { emoji ->
                Text(text = emoji, fontSize = 18.sp)
            }
            val hidden = emojis.size - MaxHeaderEmojis
            if (hidden > 0) {
                Text(
                    text = stringResource(Res.string.timeline_day_more_emojis, hidden),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 4.dp),
                )
            }
        }
    }
}

@Preview
@Composable
private fun TimelineDayHeaderFewEmojisPreview() {
    AppTheme {
        TimelineDayHeader(title = "Today", subtitle = "Thu, Nov 12", emojis = listOf("☕", "🌙"))
    }
}

@Preview
@Composable
private fun TimelineDayHeaderManyEmojisPreview() {
    AppTheme {
        TimelineDayHeader(
            title = "Yesterday",
            subtitle = "Wed, Nov 11",
            emojis = listOf("☕", "🌙", "🌱", "📚", "🎉", "🍜", "🌧️", "🚲", "🎵"),
        )
    }
}

@Preview
@Composable
private fun TimelineDayHeaderNoEmojisPreview() {
    AppTheme { TimelineDayHeader(title = "Monday", subtitle = "11/9", emojis = emptyList()) }
}
