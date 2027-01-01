package vn.id.tozydev.tusu.ui.composer.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import vn.id.tozydev.tusu.core.designsystem.theme.AppTheme
import vn.id.tozydev.tusu.generated.resources.Res
import vn.id.tozydev.tusu.generated.resources.action_redo
import vn.id.tozydev.tusu.generated.resources.action_undo
import vn.id.tozydev.tusu.generated.resources.ic_redo_24px
import vn.id.tozydev.tusu.generated.resources.ic_undo_24px

/** Undo and redo as one connected button group; neither takes focus from the editor. */
@Composable
fun HistoryButtons(
    canUndo: Boolean,
    canRedo: Boolean,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // As wide as the touch target, so the two halves of the group stay connected.
    val button = Modifier.size(width = 48.dp, height = 40.dp).focusProperties { canFocus = false }
    Row(
        modifier = modifier.padding(end = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
    ) {
        FilledTonalIconButton(
            onClick = onUndo,
            shapes =
                IconButtonDefaults.shapes(
                    shape = ButtonGroupDefaults.connectedLeadingButtonShape,
                    pressedShape = ButtonGroupDefaults.connectedLeadingButtonPressShape,
                ),
            modifier = button,
            enabled = canUndo,
        ) {
            Icon(
                painterResource(Res.drawable.ic_undo_24px),
                contentDescription = stringResource(Res.string.action_undo),
            )
        }
        FilledTonalIconButton(
            onClick = onRedo,
            shapes =
                IconButtonDefaults.shapes(
                    shape = ButtonGroupDefaults.connectedTrailingButtonShape,
                    pressedShape = ButtonGroupDefaults.connectedTrailingButtonPressShape,
                ),
            modifier = button,
            enabled = canRedo,
        ) {
            Icon(
                painterResource(Res.drawable.ic_redo_24px),
                contentDescription = stringResource(Res.string.action_redo),
            )
        }
    }
}

@Preview
@Composable
private fun HistoryButtonsPreview() {
    AppTheme { Surface { HistoryButtons(canUndo = true, canRedo = false, {}, {}) } }
}
