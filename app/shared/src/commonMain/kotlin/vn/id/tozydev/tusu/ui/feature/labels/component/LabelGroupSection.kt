package vn.id.tozydev.tusu.ui.feature.labels.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlin.time.Instant
import kotlin.uuid.Uuid
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import vn.id.tozydev.tusu.domain.model.Label
import vn.id.tozydev.tusu.domain.model.LabelGroup
import vn.id.tozydev.tusu.domain.model.LabelSelection
import vn.id.tozydev.tusu.generated.resources.Res
import vn.id.tozydev.tusu.generated.resources.ic_add_24px
import vn.id.tozydev.tusu.generated.resources.ic_filled_edit_24px
import vn.id.tozydev.tusu.generated.resources.label_group_edit
import vn.id.tozydev.tusu.generated.resources.label_group_other
import vn.id.tozydev.tusu.generated.resources.label_hidden_badge
import vn.id.tozydev.tusu.generated.resources.label_new
import vn.id.tozydev.tusu.generated.resources.label_selection_single
import vn.id.tozydev.tusu.ui.component.EmojiBadgeShape
import vn.id.tozydev.tusu.ui.component.LabelChip
import vn.id.tozydev.tusu.ui.component.LabelChipData
import vn.id.tozydev.tusu.ui.component.groupedItemShape
import vn.id.tozydev.tusu.ui.theme.AppTheme
import vn.id.tozydev.tusu.ui.theme.PillShape

/**
 * One group of the label screen ("Khác" when [group] is null): a header with the group's colour,
 * name and a pencil that opens the group editor when [onGroupClick] is set, then its labels as rows
 * of one white card, ending with a row that adds a label.
 */
@Composable
fun LabelGroupSection(
    group: LabelGroup?,
    labels: List<Label>,
    onLabelClick: (Label) -> Unit,
    onNewLabel: () -> Unit,
    modifier: Modifier = Modifier,
    onGroupClick: (() -> Unit)? = null,
) {
    val color = group?.let { Color(it.color) } ?: MaterialTheme.colorScheme.outline
    Column(modifier.fillMaxWidth().padding(horizontal = 12.dp)) {
        GroupHeader(group = group, color = color, onEdit = onGroupClick)
        val rows = labels.size + 1
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            labels.forEachIndexed { index, label ->
                LabelRow(
                    label = label,
                    color = color,
                    index = index,
                    count = rows,
                    onClick = { onLabelClick(label) },
                )
            }
            NewLabelRow(index = labels.size, count = rows, onClick = onNewLabel)
        }
    }
}

@Composable
private fun GroupHeader(group: LabelGroup?, color: Color, onEdit: (() -> Unit)?) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 48.dp).padding(start = 8.dp, top = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(Modifier.size(20.dp).clip(EmojiBadgeShape).background(color.copy(alpha = 0.45f)))
        Text(
            text = group?.name ?: stringResource(Res.string.label_group_other),
            style = MaterialTheme.typography.titleMedium,
            modifier =
                Modifier.alpha(if (group?.showInComposer == false) 0.6f else 1f).semantics {
                    heading()
                },
        )
        if (group?.selection == LabelSelection.SINGLE) {
            Surface(shape = PillShape, color = MaterialTheme.colorScheme.surfaceContainerHighest) {
                Text(
                    text = stringResource(Res.string.label_selection_single),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                )
            }
        }
        Box(Modifier.weight(1f))
        if (onEdit != null) {
            IconButton(onClick = onEdit) {
                Icon(
                    painter = painterResource(Res.drawable.ic_filled_edit_24px),
                    contentDescription = stringResource(Res.string.label_group_edit),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@Composable
private fun LabelRow(label: Label, color: Color, index: Int, count: Int, onClick: () -> Unit) {
    val hidden = stringResource(Res.string.label_hidden_badge)
    Surface(
        shape = groupedItemShape(index, count),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            Modifier.clickable(role = Role.Button, onClick = onClick)
                .heightIn(min = 52.dp)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            LabelChip(
                LabelChipData(label.name, color),
                modifier = Modifier.alpha(if (label.isHidden) 0.6f else 1f),
            )
            if (label.isHidden) {
                Text(
                    text = hidden,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun NewLabelRow(index: Int, count: Int, onClick: () -> Unit) {
    Surface(
        shape = groupedItemShape(index, count),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            Modifier.clickable(role = Role.Button, onClick = onClick)
                .heightIn(min = 52.dp)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                painter = painterResource(Res.drawable.ic_add_24px),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp),
            )
            Text(
                text = stringResource(Res.string.label_new),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Preview
@Composable
private fun LabelGroupSectionPreview() {
    val at = Instant.parse("2026-11-11T03:00:00Z")
    val group =
        LabelGroup(
            id = Uuid.random(),
            name = "Loại",
            color = 0xFF68A500.toInt(),
            selection = LabelSelection.SINGLE,
            sortOrder = 0,
            updatedAt = at,
        )
    AppTheme {
        Surface(color = MaterialTheme.colorScheme.surfaceContainerLow) {
            LabelGroupSection(
                group = group,
                labels =
                    listOf(
                        Label(
                            id = Uuid.random(),
                            groupId = group.id,
                            name = "Kỷ niệm",
                            sortOrder = 0,
                            updatedAt = at,
                        ),
                        Label(
                            id = Uuid.random(),
                            groupId = group.id,
                            name = "Bài học",
                            isHidden = true,
                            sortOrder = 1,
                            updatedAt = at,
                        ),
                    ),
                onLabelClick = {},
                onNewLabel = {},
                onGroupClick = {},
            )
        }
    }
}
