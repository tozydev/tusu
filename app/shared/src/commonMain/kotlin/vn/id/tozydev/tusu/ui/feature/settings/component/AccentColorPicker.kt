package vn.id.tozydev.tusu.ui.feature.settings.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import vn.id.tozydev.tusu.generated.resources.Res
import vn.id.tozydev.tusu.generated.resources.accent_color_description
import vn.id.tozydev.tusu.generated.resources.ic_check_24px
import vn.id.tozydev.tusu.ui.theme.AppTheme
import vn.id.tozydev.tusu.ui.theme.SeedColor

/** Seeds offered as a custom accent; the first is the brand colour. */
val AccentSeeds: List<Color> =
    listOf(
        SeedColor,
        Color(0xFF3D5F90),
        Color(0xFF6B4F8C),
        Color(0xFFA23B5C),
        Color(0xFF8B4F2B),
        Color(0xFF5B6B2F),
    )

/** Swatches of [AccentSeeds]; [selected] is the stored ARGB seed, null when none is chosen. */
@Composable
fun AccentColorPicker(
    selected: Int?,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        modifier = modifier.fillMaxWidth(),
    ) {
        FlowRow(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            AccentSeeds.forEachIndexed { index, color ->
                AccentSwatch(
                    color = color,
                    selected = selected == color.toArgb(),
                    description = stringResource(Res.string.accent_color_description, index + 1),
                    onClick = { onSelect(color.toArgb()) },
                )
            }
        }
    }
}

@Composable
private fun AccentSwatch(
    color: Color,
    selected: Boolean,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier =
            modifier
                .size(48.dp)
                .clip(CircleShape)
                .then(
                    if (selected) {
                        Modifier.border(3.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                    } else {
                        Modifier
                    },
                )
                .padding(if (selected) 5.dp else 0.dp)
                .clip(CircleShape)
                .background(color)
                .selectable(selected = selected, onClick = onClick, role = Role.RadioButton)
                .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        if (selected) {
            Icon(
                painter = painterResource(Res.drawable.ic_check_24px),
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Preview
@Composable
private fun AccentColorPickerPreview() {
    AppTheme { AccentColorPicker(selected = AccentSeeds[1].toArgb(), onSelect = {}) }
}
