package vn.id.tozydev.tusu.ui.feature.composer.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import vn.id.tozydev.tusu.domain.model.EntryLocation
import vn.id.tozydev.tusu.domain.model.Place
import vn.id.tozydev.tusu.generated.resources.Res
import vn.id.tozydev.tusu.generated.resources.action_close
import vn.id.tozydev.tusu.generated.resources.ic_check_24px
import vn.id.tozydev.tusu.generated.resources.ic_close_24px
import vn.id.tozydev.tusu.generated.resources.ic_location_on_24px
import vn.id.tozydev.tusu.generated.resources.ic_my_location_24px
import vn.id.tozydev.tusu.generated.resources.ic_search_24px
import vn.id.tozydev.tusu.generated.resources.location_attached
import vn.id.tozydev.tusu.generated.resources.location_current_hint
import vn.id.tozydev.tusu.generated.resources.location_free_name
import vn.id.tozydev.tusu.generated.resources.location_free_name_hint
import vn.id.tozydev.tusu.generated.resources.location_none
import vn.id.tozydev.tusu.generated.resources.location_pick_one
import vn.id.tozydev.tusu.generated.resources.location_recent
import vn.id.tozydev.tusu.generated.resources.location_search_hint
import vn.id.tozydev.tusu.generated.resources.location_sheet_title
import vn.id.tozydev.tusu.generated.resources.location_suggested
import vn.id.tozydev.tusu.generated.resources.location_use_current
import vn.id.tozydev.tusu.generated.resources.location_use_this
import vn.id.tozydev.tusu.generated.resources.places_title
import vn.id.tozydev.tusu.text.foldDiacritics
import vn.id.tozydev.tusu.ui.component.TonalIconButton
import vn.id.tozydev.tusu.ui.component.groupedItemShape
import vn.id.tozydev.tusu.ui.theme.AppTheme
import vn.id.tozydev.tusu.ui.theme.PillShape

/** What is ticked in the list; saved as a string so it survives rotation. */
private const val PickCurrent = "current"
private const val PickAttached = "attached"
private const val PickFree = "free"
private const val PickRecent = "recent:"
private const val PickSaved = "saved:"

/**
 * Sets the place of an entry on a full screen: a search field that also takes a free name, then the
 * current location, the place attached now and recent places as one choice each. "Use this place"
 * applies the choice and "No place" removes it; both close the picker.
 */
@Composable
fun LocationPicker(
    current: EntryLocation?,
    recent: List<EntryLocation>,
    onUseCurrent: () -> Unit,
    onPick: (EntryLocation?) -> Unit,
    onDismiss: () -> Unit,
    saved: List<Place> = emptyList(),
) {
    var query by rememberSaveable { mutableStateOf("") }
    var picked by rememberSaveable {
        mutableStateOf(if (current != null) PickAttached else PickCurrent)
    }
    val trimmed = query.trim()
    val folded = trimmed.foldDiacritics()
    val places =
        recent
            .filter { it != current }
            .filter {
                folded.isEmpty() ||
                    "${it.name} ${it.address.orEmpty()}".foldDiacritics().contains(folded)
            }
    val savedPlaces = saved.filter {
        folded.isEmpty() || "${it.name} ${it.address.orEmpty()}".foldDiacritics().contains(folded)
    }
    fun apply() {
        when {
            picked == PickCurrent -> onUseCurrent()
            picked == PickAttached -> onPick(current)
            picked == PickFree && trimmed.isNotEmpty() -> onPick(EntryLocation(name = trimmed))
            picked.startsWith(PickRecent) ->
                places.getOrNull(picked.removePrefix(PickRecent).toInt())?.let(onPick)
            picked.startsWith(PickSaved) ->
                savedPlaces.getOrNull(picked.removePrefix(PickSaved).toInt())?.let {
                    onPick(
                        EntryLocation(
                            name = it.name,
                            address = it.address,
                            coordinates = it.coordinates,
                        ),
                    )
                }
        }
        onDismiss()
    }
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surfaceContainerLow) {
            Column(Modifier.fillMaxSize().safeDrawingPadding()) {
                PickerHeader(onClose = onDismiss)
                SearchField(
                    value = query,
                    onValueChange = {
                        query = it
                        picked = if (it.isBlank()) PickCurrent else PickFree
                    },
                )
                LazyColumn(
                    modifier = Modifier.weight(1f).selectableGroup(),
                    contentPadding =
                        PaddingValues(start = 8.dp, end = 8.dp, top = 14.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    placeSections(trimmed, current, savedPlaces, places, picked) { picked = it }
                }
                PickerActions(
                    canApply = picked != PickFree || trimmed.isNotEmpty(),
                    onNone = {
                        onPick(null)
                        onDismiss()
                    },
                    onApply = ::apply,
                )
            }
        }
    }
}

private fun LazyListScope.placeSections(
    query: String,
    current: EntryLocation?,
    saved: List<Place>,
    places: List<EntryLocation>,
    picked: String,
    onPick: (String) -> Unit,
) {
    if (query.isNotEmpty()) {
        item { SectionTitle(Res.string.location_free_name) }
        item {
            PlaceRow(
                icon = Res.drawable.ic_location_on_24px,
                name = "“$query”",
                detail = stringResource(Res.string.location_free_name_hint),
                selected = picked == PickFree,
                shape = RoundedCornerShape(24.dp),
                onClick = { onPick(PickFree) },
            )
        }
    }
    val suggested = if (current != null) 2 else 1
    item { SectionTitle(Res.string.location_suggested) }
    item {
        PlaceRow(
            icon = Res.drawable.ic_my_location_24px,
            name = stringResource(Res.string.location_use_current),
            detail = stringResource(Res.string.location_current_hint),
            selected = picked == PickCurrent,
            shape = groupedItemShape(0, suggested),
            onClick = { onPick(PickCurrent) },
            tone = MaterialTheme.colorScheme.primaryContainer,
        )
    }
    if (current != null) {
        item {
            PlaceRow(
                icon = Res.drawable.ic_location_on_24px,
                name = current.name,
                detail = current.address ?: stringResource(Res.string.location_attached),
                selected = picked == PickAttached,
                shape = groupedItemShape(1, suggested),
                onClick = { onPick(PickAttached) },
                tone = MaterialTheme.colorScheme.tertiaryContainer,
            )
        }
    }
    if (saved.isNotEmpty()) {
        item { SectionTitle(Res.string.places_title) }
        saved.forEachIndexed { index, place ->
            item {
                PlaceRow(
                    icon = Res.drawable.ic_location_on_24px,
                    name = place.name,
                    detail = place.address,
                    selected = picked == "$PickSaved$index",
                    shape = groupedItemShape(index, saved.size),
                    onClick = { onPick("$PickSaved$index") },
                    tone = MaterialTheme.colorScheme.tertiaryContainer,
                )
            }
        }
    }
    if (places.isNotEmpty()) {
        item { SectionTitle(Res.string.location_recent) }
        places.forEachIndexed { index, place ->
            item {
                PlaceRow(
                    icon = Res.drawable.ic_location_on_24px,
                    name = place.name,
                    detail = place.address,
                    selected = picked == "$PickRecent$index",
                    shape = groupedItemShape(index, places.size),
                    onClick = { onPick("$PickRecent$index") },
                )
            }
        }
    }
}

@Composable
private fun PickerHeader(onClose: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TonalIconButton(
            icon = painterResource(Res.drawable.ic_close_24px),
            contentDescription = stringResource(Res.string.action_close),
            onClick = onClose,
        )
        Text(
            text = stringResource(Res.string.location_sheet_title),
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(1f).semantics { heading() },
        )
        Spacer(Modifier.size(48.dp))
    }
}

@Composable
private fun SearchField(value: String, onValueChange: (String) -> Unit) {
    val hint = stringResource(Res.string.location_search_hint)
    Surface(
        shape = PillShape,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        modifier =
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp).height(52.dp),
    ) {
        Row(
            Modifier.padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                painterResource(Res.drawable.ic_search_24px),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle =
                    MaterialTheme.typography.bodyLarge.copy(
                        color = MaterialTheme.colorScheme.onSurface,
                    ),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                modifier = Modifier.weight(1f).semantics { contentDescription = hint },
                decorationBox = { field ->
                    Box {
                        if (value.isEmpty()) {
                            Text(
                                hint,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        field()
                    }
                },
            )
        }
    }
}

@Composable
private fun SectionTitle(title: StringResource) {
    Text(
        text = stringResource(title),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier =
            Modifier.padding(start = 12.dp, top = 11.dp, bottom = 4.dp).semantics { heading() },
    )
}

/** One choice: an icon tile, the name over its detail, and a radio button on the right. */
@Composable
private fun PlaceRow(
    icon: DrawableResource,
    name: String,
    detail: String?,
    selected: Boolean,
    shape: Shape,
    onClick: () -> Unit,
    tone: Color = MaterialTheme.colorScheme.secondaryContainer,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = shape,
        color =
            if (selected) colors.secondaryContainer.copy(alpha = 0.6f)
            else colors.surfaceContainerLowest,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            Modifier.selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
                .heightIn(min = 64.dp)
                .padding(start = 12.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = tone,
                modifier = Modifier.size(40.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        painterResource(icon),
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            Column(Modifier.weight(1f)) {
                Text(
                    name,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (detail != null) {
                    Text(
                        detail,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            // The row handles the click, so the radio only shows the state.
            RadioButton(selected = selected, onClick = null)
        }
    }
}

@Composable
private fun PickerActions(canApply: Boolean, onNone: () -> Unit, onApply: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        FilledTonalButton(onClick = onNone, modifier = Modifier.height(56.dp)) {
            Text(stringResource(Res.string.location_none))
        }
        Button(
            onClick = onApply,
            enabled = canApply,
            modifier = Modifier.weight(1f).height(56.dp),
        ) {
            Icon(
                painterResource(Res.drawable.ic_check_24px),
                contentDescription = null,
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.size(8.dp))
            Text(
                stringResource(
                    if (canApply) Res.string.location_use_this else Res.string.location_pick_one,
                ),
            )
        }
    }
}

@Preview
@Composable
private fun LocationPickerPreview() {
    AppTheme {
        LocationPicker(
            current = EntryLocation(name = "Nhà ngoại"),
            recent =
                listOf(
                    EntryLocation(name = "Hồ Gươm", address = "Hoàn Kiếm, Hà Nội"),
                    EntryLocation(name = "Cầu Rồng", address = "Hải Châu, Đà Nẵng"),
                ),
            onUseCurrent = {},
            onPick = {},
            onDismiss = {},
        )
    }
}
