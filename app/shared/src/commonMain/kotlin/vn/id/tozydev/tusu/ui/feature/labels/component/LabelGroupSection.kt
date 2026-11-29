package vn.id.tozydev.tusu.ui.feature.labels.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import kotlin.time.Instant
import kotlin.uuid.Uuid
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import vn.id.tozydev.tusu.domain.model.Label
import vn.id.tozydev.tusu.domain.model.LabelGroup
import vn.id.tozydev.tusu.domain.model.LabelSelection
import vn.id.tozydev.tusu.generated.resources.Res
import vn.id.tozydev.tusu.generated.resources.ic_add_24px
import vn.id.tozydev.tusu.generated.resources.ic_drag_indicator_24px
import vn.id.tozydev.tusu.generated.resources.ic_filled_edit_24px
import vn.id.tozydev.tusu.generated.resources.label_drag
import vn.id.tozydev.tusu.generated.resources.label_group_edit
import vn.id.tozydev.tusu.generated.resources.label_group_other
import vn.id.tozydev.tusu.generated.resources.label_hidden_badge
import vn.id.tozydev.tusu.generated.resources.label_move_down
import vn.id.tozydev.tusu.generated.resources.label_move_up
import vn.id.tozydev.tusu.generated.resources.label_new
import vn.id.tozydev.tusu.generated.resources.label_selection_single
import vn.id.tozydev.tusu.ui.component.emoji.EmojiBadgeShape
import vn.id.tozydev.tusu.ui.component.groupedItemShape
import vn.id.tozydev.tusu.ui.component.label.LabelChip
import vn.id.tozydev.tusu.ui.component.label.LabelChipData
import vn.id.tozydev.tusu.ui.feature.labels.moved
import vn.id.tozydev.tusu.ui.theme.AppTheme
import vn.id.tozydev.tusu.ui.theme.PillShape

private val RowHeight = 52.dp
private val RowGap = 3.dp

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
    onReorder: (List<Uuid>) -> Unit = {},
) {
    val color = group?.let { Color(it.color) } ?: MaterialTheme.colorScheme.outline
    // The order on screen while a row is dragged; the stored order comes back with [labels].
    var order by remember(labels) { mutableStateOf(labels) }
    var dragged by remember { mutableStateOf<Uuid?>(null) }
    var offset by remember { mutableFloatStateOf(0f) }
    val step = with(LocalDensity.current) { (RowHeight + RowGap).toPx() }
    fun commit(next: List<Label>) {
        order = next
        if (next.map { it.id } != labels.map { it.id }) onReorder(next.map { it.id })
    }
    Column(modifier.fillMaxWidth().padding(horizontal = 12.dp)) {
        GroupHeader(group = group, color = color, onEdit = onGroupClick)
        val rows = order.size + 1
        Column(verticalArrangement = Arrangement.spacedBy(RowGap)) {
            order.forEachIndexed { index, label ->
                val drag =
                    Modifier.pointerInput(label.id) {
                        detectVerticalDragGestures(
                            onDragStart = {
                                dragged = label.id
                                offset = 0f
                            },
                            onDragEnd = {
                                dragged = null
                                offset = 0f
                                commit(order)
                            },
                            onDragCancel = {
                                dragged = null
                                offset = 0f
                                order = labels
                            },
                        ) { change, amount ->
                            change.consume()
                            offset += amount
                            val at = order.indexOfFirst { it.id == label.id }
                            // Passing half a row swaps places; the offset keeps the row under the
                            // finger.
                            if (offset > step / 2 && at < order.lastIndex) {
                                order = order.moved(at, at + 1)
                                offset -= step
                            } else if (offset < -step / 2 && at > 0) {
                                order = order.moved(at, at - 1)
                                offset += step
                            }
                        }
                    }
                LabelRow(
                    label = label,
                    color = color,
                    index = index,
                    count = rows,
                    onClick = { onLabelClick(label) },
                    dragHandle = drag,
                    lift = if (dragged == label.id) offset else null,
                    onMoveUp = if (index > 0) ({ commit(order.moved(index, index - 1)) }) else null,
                    onMoveDown =
                        if (index < order.lastIndex) ({ commit(order.moved(index, index + 1)) })
                        else null,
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
private fun LabelRow(
    label: Label,
    color: Color,
    index: Int,
    count: Int,
    onClick: () -> Unit,
    dragHandle: Modifier,
    lift: Float?,
    onMoveUp: (() -> Unit)?,
    onMoveDown: (() -> Unit)?,
) {
    val hidden = stringResource(Res.string.label_hidden_badge)
    val moveUp = stringResource(Res.string.label_move_up)
    val moveDown = stringResource(Res.string.label_move_down)
    Surface(
        shape = if (lift != null) RoundedCornerShape(16.dp) else groupedItemShape(index, count),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shadowElevation = if (lift != null) 6.dp else 0.dp,
        modifier =
            Modifier.fillMaxWidth()
                .zIndex(if (lift != null) 1f else 0f)
                .graphicsLayer { translationY = lift ?: 0f }
                .semantics {
                    customActions =
                        listOfNotNull(
                            onMoveUp?.let {
                                CustomAccessibilityAction(moveUp) {
                                    it()
                                    true
                                }
                            },
                            onMoveDown?.let {
                                CustomAccessibilityAction(moveDown) {
                                    it()
                                    true
                                }
                            },
                        )
                },
    ) {
        Row(
            Modifier.clickable(role = Role.Button, onClick = onClick)
                .height(RowHeight)
                .padding(start = 4.dp, end = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                painter = painterResource(Res.drawable.ic_drag_indicator_24px),
                contentDescription = stringResource(Res.string.label_drag, label.name),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = dragHandle.size(44.dp).padding(10.dp),
            )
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
