package vn.id.tozydev.tusu.ui.feature.search.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import vn.id.tozydev.tusu.generated.resources.Res
import vn.id.tozydev.tusu.generated.resources.ic_schedule_24px
import vn.id.tozydev.tusu.generated.resources.search_recent
import vn.id.tozydev.tusu.generated.resources.search_recent_clear
import vn.id.tozydev.tusu.generated.resources.search_recent_clear_description
import vn.id.tozydev.tusu.ui.theme.AppTheme

/** "Recent searches" with a chip per search; tapping one runs it again, Clear forgets them all. */
@Composable
fun RecentSearches(
    searches: List<String>,
    onSearch: (String) -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(Res.string.search_recent),
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.weight(1f).padding(start = 4.dp).semantics { heading() },
            )
            val clearDescription = stringResource(Res.string.search_recent_clear_description)
            TextButton(
                onClick = onClear,
                modifier = Modifier.semantics { contentDescription = clearDescription },
            ) {
                Text(stringResource(Res.string.search_recent_clear))
            }
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            searches.forEach { search ->
                AssistChip(
                    onClick = { onSearch(search) },
                    label = { Text(search, style = MaterialTheme.typography.labelLarge) },
                    leadingIcon = {
                        Icon(
                            painter = painterResource(Res.drawable.ic_schedule_24px),
                            contentDescription = null,
                            modifier = Modifier.size(AssistChipDefaults.IconSize),
                        )
                    },
                    shape = RoundedCornerShape(18.dp),
                    border = null,
                    colors =
                        AssistChipDefaults.assistChipColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                        ),
                )
            }
        }
    }
}

@Preview
@Composable
private fun RecentSearchesPreview() {
    AppTheme {
        Surface {
            RecentSearches(
                searches = listOf("công viên", "demo", "mẹ"),
                onSearch = {},
                onClear = {},
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}
