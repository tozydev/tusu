package vn.id.tozydev.tusu.ui.feature.entry.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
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
import vn.id.tozydev.tusu.ui.component.emoji.EmojiBadge
import vn.id.tozydev.tusu.ui.theme.AppTheme

/** The entry's emoji in its cookie, the [day] as a heading and the [timeAndYear] under it. */
@Composable
fun EntryDetailHeader(
    day: String,
    timeAndYear: String,
    modifier: Modifier = Modifier,
    emoji: String? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (emoji != null) EmojiBadge(emoji = emoji, size = 64.dp)
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = day,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-0.5).sp,
                modifier = Modifier.semantics { heading() },
            )
            Text(
                text = timeAndYear,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Preview
@Composable
private fun EntryDetailHeaderPreview() {
    AppTheme {
        Surface {
            EntryDetailHeader(
                emoji = "🌱",
                day = "Thứ Năm, 12 tháng 11",
                timeAndYear = "07:15 · 2026",
            )
        }
    }
}

@Preview
@Composable
private fun EntryDetailHeaderWithoutEmojiPreview() {
    AppTheme {
        Surface { EntryDetailHeader(day = "Thursday, November 12", timeAndYear = "7:15 AM · 2026") }
    }
}
