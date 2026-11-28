package vn.id.tozydev.tusu.ui.feature.viewer.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import vn.id.tozydev.tusu.generated.resources.Res
import vn.id.tozydev.tusu.generated.resources.media_open_entry
import vn.id.tozydev.tusu.ui.theme.AppTheme

private const val MaxCaptionLines = 2

/** The entry behind the photo on screen: its emoji and text, and a button that opens it. */
@Composable
fun LibraryCaption(
    emoji: String?,
    text: String,
    onOpenEntry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = Color.Black.copy(alpha = 0.6f),
        contentColor = Color.White,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (emoji != null || text.isNotBlank()) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    emoji?.let { Text(text = it, style = MaterialTheme.typography.titleMedium) }
                    Text(
                        text = text,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = MaxCaptionLines,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            FilledTonalButton(onClick = onOpenEntry, modifier = Modifier.align(Alignment.End)) {
                Text(stringResource(Res.string.media_open_entry), fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Preview
@Composable
private fun LibraryCaptionPreview() {
    AppTheme {
        LibraryCaption(
            emoji = "🌿",
            text = "Sáng nay trời mát, đi bộ một vòng quanh công viên.",
            onOpenEntry = {},
        )
    }
}
