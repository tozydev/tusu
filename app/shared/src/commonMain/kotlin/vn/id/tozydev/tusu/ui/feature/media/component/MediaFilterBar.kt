package vn.id.tozydev.tusu.ui.feature.media.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import vn.id.tozydev.tusu.generated.resources.Res
import vn.id.tozydev.tusu.generated.resources.media_filter_all
import vn.id.tozydev.tusu.generated.resources.media_filter_photo
import vn.id.tozydev.tusu.generated.resources.media_filter_voice
import vn.id.tozydev.tusu.ui.feature.media.MediaFilter
import vn.id.tozydev.tusu.ui.theme.AppTheme

/** A connected button group that picks one [MediaFilter]. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MediaFilterBar(
    selected: MediaFilter,
    onSelect: (MediaFilter) -> Unit,
    modifier: Modifier = Modifier,
) {
    val filters = MediaFilter.entries
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
    ) {
        filters.forEachIndexed { index, filter ->
            ToggleButton(
                checked = filter == selected,
                onCheckedChange = { onSelect(filter) },
                shapes =
                    when (index) {
                        0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                        filters.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                        else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                    },
                colors =
                    ToggleButtonDefaults.toggleButtonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                    ),
                modifier =
                    Modifier.weight(1f).heightIn(min = 40.dp).semantics { role = Role.RadioButton },
            ) {
                Text(stringResource(filter.label), fontWeight = FontWeight.Bold)
            }
        }
    }
}

private val MediaFilter.label
    get() =
        when (this) {
            MediaFilter.ALL -> Res.string.media_filter_all
            MediaFilter.PHOTO -> Res.string.media_filter_photo
            MediaFilter.VOICE -> Res.string.media_filter_voice
        }

@Preview
@Composable
private fun MediaFilterBarPreview() {
    AppTheme { MediaFilterBar(selected = MediaFilter.ALL, onSelect = {}) }
}
