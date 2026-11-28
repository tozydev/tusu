package vn.id.tozydev.tusu.ui.feature.trash

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlin.uuid.Uuid
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import vn.id.tozydev.tusu.generated.resources.Res
import vn.id.tozydev.tusu.generated.resources.action_back
import vn.id.tozydev.tusu.generated.resources.ic_arrow_back_24px
import vn.id.tozydev.tusu.generated.resources.ic_delete_24px
import vn.id.tozydev.tusu.generated.resources.ic_info_24px
import vn.id.tozydev.tusu.generated.resources.trash_confirm_delete_message
import vn.id.tozydev.tusu.generated.resources.trash_confirm_delete_title
import vn.id.tozydev.tusu.generated.resources.trash_confirm_empty_message
import vn.id.tozydev.tusu.generated.resources.trash_confirm_empty_title
import vn.id.tozydev.tusu.generated.resources.trash_empty_all
import vn.id.tozydev.tusu.generated.resources.trash_empty_description
import vn.id.tozydev.tusu.generated.resources.trash_empty_title
import vn.id.tozydev.tusu.generated.resources.trash_notice
import vn.id.tozydev.tusu.generated.resources.trash_title
import vn.id.tozydev.tusu.ui.component.EmptyState
import vn.id.tozydev.tusu.ui.component.groupedItemShape
import vn.id.tozydev.tusu.ui.feature.trash.component.TrashConfirmDialog
import vn.id.tozydev.tusu.ui.feature.trash.component.TrashEntryCard
import vn.id.tozydev.tusu.ui.feature.trash.component.previewTrashedEntry
import vn.id.tozydev.tusu.ui.format.ProvideAppDateTimeFormatter
import vn.id.tozydev.tusu.ui.theme.AppTheme

/** Trashed entries with restore and permanent delete; every permanent delete is confirmed. */
@Composable
fun TrashScreen(
    state: TrashUiState,
    onBack: () -> Unit,
    onRestore: (Uuid) -> Unit,
    onDelete: (Uuid) -> Unit,
    onEmpty: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // The id to delete, or EMPTY_ALL for the whole trash; saved as a string across rotation.
    var confirming by rememberSaveable { mutableStateOf<String?>(null) }
    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surfaceContainer) {
        Column(Modifier.fillMaxSize().safeDrawingPadding()) {
            TrashTopBar(
                onBack = onBack,
                onEmpty = { confirming = EMPTY_ALL },
                showEmpty = state.items.isNotEmpty(),
            )
            TrashNotice(Modifier.padding(horizontal = 16.dp, vertical = 4.dp))
            if (!state.isLoading && state.items.isEmpty()) {
                EmptyState(
                    title = stringResource(Res.string.trash_empty_title),
                    description = stringResource(Res.string.trash_empty_description),
                    illustration = {
                        Icon(
                            painter = painterResource(Res.drawable.ic_delete_24px),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(40.dp),
                        )
                    },
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                TrashList(
                    items = state.items,
                    onRestore = onRestore,
                    onDelete = { confirming = it.toString() },
                )
            }
        }
    }
    confirming?.let { target ->
        TrashConfirm(
            target = target,
            count = state.items.size,
            onConfirm = {
                confirming = null
                if (target == EMPTY_ALL) onEmpty() else onDelete(Uuid.parse(target))
            },
            onDismiss = { confirming = null },
        )
    }
}

private const val EMPTY_ALL = "all"

@Composable
private fun TrashConfirm(
    target: String,
    count: Int,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    if (target == EMPTY_ALL) {
        TrashConfirmDialog(
            title = stringResource(Res.string.trash_confirm_empty_title),
            message = pluralStringResource(Res.plurals.trash_confirm_empty_message, count, count),
            onConfirm = onConfirm,
            onDismiss = onDismiss,
        )
    } else {
        TrashConfirmDialog(
            title = stringResource(Res.string.trash_confirm_delete_title),
            message = stringResource(Res.string.trash_confirm_delete_message),
            onConfirm = onConfirm,
            onDismiss = onDismiss,
        )
    }
}

@Composable
private fun TrashTopBar(
    onBack: () -> Unit,
    onEmpty: () -> Unit,
    showEmpty: Boolean,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        FilledTonalIconButton(onClick = onBack) {
            Icon(
                painter = painterResource(Res.drawable.ic_arrow_back_24px),
                contentDescription = stringResource(Res.string.action_back),
            )
        }
        Text(
            text = stringResource(Res.string.trash_title),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.weight(1f),
        )
        if (showEmpty) {
            TextButton(onClick = onEmpty) {
                Text(
                    text = stringResource(Res.string.trash_empty_all),
                    color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
private fun TrashNotice(modifier: Modifier = Modifier) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerHighest,
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(
                painter = painterResource(Res.drawable.ic_info_24px),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = stringResource(Res.string.trash_notice),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun TrashList(
    items: List<TrashItem>,
    onRestore: (Uuid) -> Unit,
    onDelete: (Uuid) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        itemsIndexed(items, key = { _, item -> item.entry.id.toString() }) { index, item ->
            TrashEntryCard(
                entry = item.entry,
                thumbnail = item.thumbnail,
                daysLeft = item.daysLeft,
                onRestore = { onRestore(item.entry.id) },
                onDelete = { onDelete(item.entry.id) },
                shape = groupedItemShape(index, items.size),
            )
        }
    }
}

@Preview
@Composable
private fun TrashScreenPreview() {
    AppTheme {
        ProvideAppDateTimeFormatter {
            TrashScreen(
                state =
                    TrashUiState(
                        isLoading = false,
                        items =
                            listOf(
                                TrashItem(previewTrashedEntry("Dậy muộn.", "😴"), null, 27),
                                TrashItem(previewTrashedEntry("Bản nháp.", "🤔"), null, 2),
                            ),
                    ),
                onBack = {},
                onRestore = {},
                onDelete = {},
                onEmpty = {},
            )
        }
    }
}

@Preview
@Composable
private fun TrashScreenEmptyPreview() {
    AppTheme {
        TrashScreen(
            state = TrashUiState(isLoading = false),
            onBack = {},
            onRestore = {},
            onDelete = {},
            onEmpty = {},
        )
    }
}
