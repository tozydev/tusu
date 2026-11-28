package vn.id.tozydev.tusu.ui.feature.timeline.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import vn.id.tozydev.tusu.generated.resources.Res
import vn.id.tozydev.tusu.generated.resources.action_open_settings
import vn.id.tozydev.tusu.generated.resources.action_search
import vn.id.tozydev.tusu.generated.resources.app_name
import vn.id.tozydev.tusu.generated.resources.ic_search_24px
import vn.id.tozydev.tusu.generated.resources.ic_settings_24px
import vn.id.tozydev.tusu.ui.theme.AppTheme

/** The wordmark with the search and settings buttons; search shows only when it can open. */
@Composable
fun TimelineTopBar(
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier,
    onSearchClick: (() -> Unit)? = null,
) {
    Row(
        modifier =
            modifier.fillMaxWidth().padding(start = 20.dp, end = 16.dp, top = 12.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = stringResource(Res.string.app_name).lowercase(),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.weight(1f),
        )
        if (onSearchClick != null) {
            FilledTonalIconButton(
                onClick = onSearchClick,
                shape = CircleShape,
                colors = IconButtonDefaults.filledTonalIconButtonColors(),
            ) {
                Icon(
                    painter = painterResource(Res.drawable.ic_search_24px),
                    contentDescription = stringResource(Res.string.action_search),
                )
            }
        }
        FilledTonalIconButton(onClick = onSettingsClick, shape = RoundedCornerShape(16.dp)) {
            Icon(
                painter = painterResource(Res.drawable.ic_settings_24px),
                contentDescription = stringResource(Res.string.action_open_settings),
            )
        }
    }
}

@Preview
@Composable
private fun TimelineTopBarPreview() {
    AppTheme { TimelineTopBar(onSettingsClick = {}, onSearchClick = {}) }
}
