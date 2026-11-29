package vn.id.tozydev.tusu.ui.feature.composer.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import vn.id.tozydev.tusu.generated.resources.Res
import vn.id.tozydev.tusu.generated.resources.composer_emoji_description
import vn.id.tozydev.tusu.generated.resources.composer_labels
import vn.id.tozydev.tusu.generated.resources.ic_sell_24px
import vn.id.tozydev.tusu.ui.component.dashedBorder
import vn.id.tozydev.tusu.ui.component.emoji.EmojiBadge
import vn.id.tozydev.tusu.ui.component.label.LabelChip
import vn.id.tozydev.tusu.ui.component.label.LabelChipData
import vn.id.tozydev.tusu.ui.theme.AppTheme

private val AddShape = RoundedCornerShape(11.dp)

/**
 * The top of the writing card, in one row that scrolls sideways: the emoji in its cookie, a thin
 * divider, the attached labels and a dashed "+ Labels". [onClick] opens the emoji picker,
 * [onLabelsClick] the label sheet; tapping a label opens the sheet too.
 */
@Composable
fun ComposerEmojiRow(
    emoji: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    labels: List<LabelChipData> = emptyList(),
    onLabelsClick: (() -> Unit)? = null,
) {
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        EmojiBadge(
            emoji = emoji,
            size = 44.dp,
            onClick = onClick,
            contentDescription = stringResource(Res.string.composer_emoji_description),
        )
        if (onLabelsClick != null) {
            Box(
                Modifier.padding(horizontal = 2.dp)
                    .width(1.dp)
                    .height(22.dp)
                    .background(MaterialTheme.colorScheme.outlineVariant),
            )
            labels.forEach { LabelChip(it, onClick = onLabelsClick) }
            AddLabelsChip(onClick = onLabelsClick)
        }
    }
}

@Composable
private fun AddLabelsChip(onClick: () -> Unit) {
    Row(
        modifier =
            Modifier.height(34.dp)
                .clip(AddShape)
                .dashedBorder(AddShape, MaterialTheme.colorScheme.outlineVariant)
                .clickable(role = Role.Button, onClick = onClick)
                .padding(start = 9.dp, end = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Icon(
            painter = painterResource(Res.drawable.ic_sell_24px),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(16.dp),
        )
        Text(
            text = stringResource(Res.string.composer_labels),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Preview
@Composable
private fun ComposerEmojiRowEmptyPreview() {
    AppTheme { Surface { ComposerEmojiRow(emoji = null, onClick = {}, onLabelsClick = {}) } }
}

@Preview
@Composable
private fun ComposerEmojiRowChosenPreview() {
    AppTheme {
        Surface {
            ComposerEmojiRow(
                emoji = "🌱",
                onClick = {},
                labels = listOf(LabelChipData("Kỷ niệm", Color(0xFF68A500))),
                onLabelsClick = {},
            )
        }
    }
}
