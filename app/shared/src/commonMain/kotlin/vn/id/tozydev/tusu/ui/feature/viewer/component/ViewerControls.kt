package vn.id.tozydev.tusu.ui.feature.viewer.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import vn.id.tozydev.tusu.generated.resources.Res
import vn.id.tozydev.tusu.generated.resources.action_close
import vn.id.tozydev.tusu.generated.resources.ic_close_24px
import vn.id.tozydev.tusu.ui.theme.AppTheme

/** The viewer is always dark, whatever the app theme, so photos keep their colours. */
internal val ViewerBackground = Color(0xFF0C1411)

/** Surfaces on the dark viewer: the caption card and the round buttons. */
internal val ViewerSurface = Color(0xFF1E2925)

/**
 * The round close button and, centred, the [title] (the entry's day) over the [subtitle] (its time
 * and the page). Without a title only the close button shows.
 */
@Composable
fun ViewerTopBar(
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    subtitle: String? = null,
) {
    Row(
        modifier =
            modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ViewerRoundButton(
            icon = painterResource(Res.drawable.ic_close_24px),
            contentDescription = stringResource(Res.string.action_close),
            onClick = onClose,
        )
        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
            if (title != null) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                )
            }
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White.copy(alpha = 0.75f),
                )
            }
        }
        // Balances the close button, so the title stays centred on the screen.
        Spacer(Modifier.size(48.dp))
    }
}

/** A 48 dp translucent round button for the dark viewer. */
@Composable
fun ViewerRoundButton(
    icon: Painter,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    FilledIconButton(
        onClick = onClick,
        modifier = modifier.size(48.dp),
        colors =
            IconButtonDefaults.filledIconButtonColors(
                containerColor = Color.White.copy(alpha = 0.14f),
                contentColor = Color.White,
            ),
    ) {
        Icon(icon, contentDescription = contentDescription, modifier = Modifier.size(22.dp))
    }
}

@Preview
@Composable
private fun ViewerTopBarPreview() {
    AppTheme {
        Box(Modifier.background(ViewerBackground)) {
            ViewerTopBar(onClose = {}, title = "Thứ Năm, 12/11", subtitle = "07:15 · 1/7")
        }
    }
}
