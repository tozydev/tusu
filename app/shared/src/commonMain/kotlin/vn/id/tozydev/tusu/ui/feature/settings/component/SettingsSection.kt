package vn.id.tozydev.tusu.ui.feature.settings.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import vn.id.tozydev.tusu.ui.component.groupedItemShape
import vn.id.tozydev.tusu.ui.theme.AppTheme

/**
 * A titled stack of [count] rows that read as one card; [row] draws item `index` with the shape it
 * gets in the stack.
 */
@Composable
fun SettingsSection(
    count: Int,
    modifier: Modifier = Modifier,
    title: String? = null,
    footer: String? = null,
    row: @Composable (index: Int, shape: Shape) -> Unit,
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (title != null) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 10.dp),
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            repeat(count) { index -> row(index, groupedItemShape(index, count)) }
        }
        if (footer != null) {
            Text(
                text = footer,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 10.dp),
            )
        }
    }
}

@Preview
@Composable
private fun SettingsSectionPreview() {
    AppTheme {
        SettingsSection(count = 2, title = "Hiển thị", footer = "Ghi chú") { index, shape ->
            SettingsChoiceRow(
                title = "Lựa chọn ${index + 1}",
                selected = index == 0,
                onClick = {},
                shape = shape,
            )
        }
    }
}
