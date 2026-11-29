package vn.id.tozydev.tusu.ui.component

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.painterResource
import vn.id.tozydev.tusu.generated.resources.Res
import vn.id.tozydev.tusu.generated.resources.ic_arrow_back_24px
import vn.id.tozydev.tusu.generated.resources.ic_settings_24px
import vn.id.tozydev.tusu.ui.theme.AppTheme

/**
 * The 48 dp tonal button the design uses in every top bar: back, close, search and the like.
 * Neighbouring buttons may take different [shape]s, as on the timeline.
 */
@Composable
fun TonalIconButton(
    icon: Painter,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = CircleShape,
    enabled: Boolean = true,
) {
    FilledTonalIconButton(
        onClick = onClick,
        enabled = enabled,
        shape = shape,
        modifier = modifier.size(48.dp),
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
private fun TonalIconButtonPreview() {
    AppTheme {
        Surface {
            Row(Modifier.padding(16.dp)) {
                TonalIconButton(painterResource(Res.drawable.ic_arrow_back_24px), null, {})
                TonalIconButton(
                    painterResource(Res.drawable.ic_settings_24px),
                    null,
                    {},
                    Modifier.padding(start = 8.dp),
                    shape = RoundedCornerShape(16.dp),
                )
            }
        }
    }
}
