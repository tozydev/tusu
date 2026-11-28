package vn.id.tozydev.tusu.ui.feature.settings.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import vn.id.tozydev.tusu.ui.theme.AppTheme

/** One option of a single-choice setting; the whole row selects it. */
@Composable
fun SettingsChoiceRow(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    description: String? = null,
    shape: Shape = RoundedCornerShape(24.dp),
) {
    Surface(
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier =
                Modifier.selectable(selected = selected, onClick = onClick, role = Role.RadioButton)
                    .heightIn(min = 56.dp)
                    .padding(start = 8.dp, end = 16.dp, top = 6.dp, bottom = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // The row handles the click, so the radio only shows the state.
            RadioButton(selected = selected, onClick = null, modifier = Modifier.padding(12.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                if (description != null) {
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

/**
 * A titled single-choice list over [options]; [label] and [description] give each option's text.
 */
@Composable
fun <T> SettingsChoiceSection(
    title: String,
    options: List<T>,
    selected: T,
    onSelect: (T) -> Unit,
    label: @Composable (T) -> String,
    modifier: Modifier = Modifier,
    description: @Composable (T) -> String? = { null },
    footer: String? = null,
) {
    SettingsSection(count = options.size, title = title, footer = footer, modifier = modifier) {
        index,
        shape ->
        val option = options[index]
        SettingsChoiceRow(
            title = label(option),
            description = description(option),
            selected = option == selected,
            onClick = { onSelect(option) },
            shape = shape,
        )
    }
}

@Preview
@Composable
private fun SettingsChoiceRowPreview() {
    AppTheme {
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            SettingsChoiceRow(
                title = "Luôn gắn",
                description = "Tự gắn vị trí hiện tại vào entry.",
                selected = true,
                onClick = {},
            )
            SettingsChoiceRow(title = "Tắt", selected = false, onClick = {})
        }
    }
}
