package vn.id.tozydev.tusu.ui.feature.entry.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import vn.id.tozydev.tusu.generated.resources.Res
import vn.id.tozydev.tusu.generated.resources.action_back
import vn.id.tozydev.tusu.generated.resources.entry_action_edit
import vn.id.tozydev.tusu.generated.resources.entry_more_actions
import vn.id.tozydev.tusu.generated.resources.ic_arrow_back_24px
import vn.id.tozydev.tusu.generated.resources.ic_filled_edit_24px
import vn.id.tozydev.tusu.generated.resources.ic_more_vert_24px
import vn.id.tozydev.tusu.ui.component.TonalIconButton
import vn.id.tozydev.tusu.ui.theme.AppTheme

/**
 * A round back button, an optional [title] (shown once the content is scrolled), and Edit and More
 * joined as one button group. The actions show only when [onEdit] and [onMore] are set.
 */
@Composable
fun EntryDetailTopBar(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    title: (@Composable RowScope.() -> Unit)? = null,
    onEdit: (() -> Unit)? = null,
    onMore: (() -> Unit)? = null,
) {
    Row(
        modifier =
            modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        TonalIconButton(
            icon = painterResource(Res.drawable.ic_arrow_back_24px),
            contentDescription = stringResource(Res.string.action_back),
            onClick = onBack,
        )
        if (title != null) {
            Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) { title() }
        } else {
            Spacer(Modifier.weight(1f))
        }
        if (onEdit != null && onMore != null) {
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                GroupButton(
                    icon = painterResource(Res.drawable.ic_filled_edit_24px),
                    contentDescription = stringResource(Res.string.entry_action_edit),
                    shape = RoundedCornerShape(24.dp, 8.dp, 8.dp, 24.dp),
                    onClick = onEdit,
                )
                GroupButton(
                    icon = painterResource(Res.drawable.ic_more_vert_24px),
                    contentDescription = stringResource(Res.string.entry_more_actions),
                    shape = RoundedCornerShape(8.dp, 24.dp, 24.dp, 8.dp),
                    onClick = onMore,
                )
            }
        }
    }
}

@Composable
private fun GroupButton(
    icon: Painter,
    contentDescription: String,
    shape: Shape,
    onClick: () -> Unit,
) {
    FilledTonalIconButton(
        onClick = onClick,
        shape = shape,
        modifier = Modifier.width(52.dp).size(width = 52.dp, height = 48.dp),
        colors =
            IconButtonDefaults.filledTonalIconButtonColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                contentColor = MaterialTheme.colorScheme.onSurface,
            ),
    ) {
        Icon(icon, contentDescription = contentDescription, modifier = Modifier.size(22.dp))
    }
}

@Preview
@Composable
private fun EntryDetailTopBarPreview() {
    AppTheme { Surface { EntryDetailTopBar(onBack = {}, onEdit = {}, onMore = {}) } }
}
