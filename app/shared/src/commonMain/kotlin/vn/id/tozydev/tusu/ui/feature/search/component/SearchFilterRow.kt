package vn.id.tozydev.tusu.ui.feature.search.component

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import vn.id.tozydev.tusu.generated.resources.Res
import vn.id.tozydev.tusu.generated.resources.ic_check_24px
import vn.id.tozydev.tusu.generated.resources.search_filter_description
import vn.id.tozydev.tusu.ui.theme.AppTheme

/** One chip of a filter row; [tint] colours it while selected, as label groups do. */
data class SearchChip(
    val key: String,
    val text: String,
    val selected: Boolean,
    val tint: Color? = null,
)

/** A titled row of chips that scrolls sideways; picks in one row match any of them. */
@Composable
fun SearchFilterRow(
    title: String,
    chips: List<SearchChip>,
    onToggle: (key: String) -> Unit,
    modifier: Modifier = Modifier,
    large: Boolean = false,
) {
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(PaddingValues(horizontal = 16.dp)),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.width(64.dp),
        )
        chips.forEach { chip ->
            val description = stringResource(Res.string.search_filter_description, title, chip.text)
            FilterChip(
                selected = chip.selected,
                onClick = { onToggle(chip.key) },
                label = {
                    Text(
                        text = chip.text,
                        style =
                            if (large) MaterialTheme.typography.titleMedium
                            else MaterialTheme.typography.labelLarge,
                    )
                },
                leadingIcon =
                    if (chip.selected && !large) {
                        {
                            Icon(
                                painter = painterResource(Res.drawable.ic_check_24px),
                                contentDescription = null,
                                modifier = Modifier.size(FilterChipDefaults.IconSize),
                            )
                        }
                    } else {
                        null
                    },
                // Filled white chips with small corners, as in the design; emoji chips are round.
                shape = if (large) CircleShape else RoundedCornerShape(10.dp),
                border = null,
                colors =
                    FilterChipDefaults.filterChipColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                        selectedContainerColor =
                            chip.tint?.copy(alpha = 0.35f)
                                ?: MaterialTheme.colorScheme.secondaryContainer,
                    ),
                modifier = Modifier.semantics { contentDescription = description },
            )
        }
    }
}

@Preview
@Composable
private fun SearchFilterRowPreview() {
    AppTheme {
        SearchFilterRow(
            title = "Media",
            chips =
                listOf(
                    SearchChip("photo", "Ảnh", selected = true),
                    SearchChip("voice", "Voice", selected = false),
                    SearchChip("place", "Có vị trí", selected = false),
                ),
            onToggle = {},
        )
    }
}
