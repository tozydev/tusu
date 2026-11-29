package vn.id.tozydev.tusu.ui.feature.onboarding.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import vn.id.tozydev.tusu.generated.resources.Res
import vn.id.tozydev.tusu.generated.resources.onboarding_step
import vn.id.tozydev.tusu.generated.resources.onboarding_steps
import vn.id.tozydev.tusu.ui.theme.AppTheme

private val DotSize = 10.dp
private val SelectedDotWidth = 32.dp

/** One dot per page, the current one stretched into a pill; tapping a dot opens its page. */
@Composable
fun StepIndicator(
    current: Int,
    count: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val description = stringResource(Res.string.onboarding_steps, current + 1, count)
    Row(
        modifier = modifier.selectableGroup().semantics { contentDescription = description },
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(count) { index ->
            StepDot(selected = index == current, number = index + 1, onClick = { onSelect(index) })
        }
    }
}

@Composable
private fun StepDot(selected: Boolean, number: Int, onClick: () -> Unit) {
    val width by
        animateDpAsState(
            targetValue = if (selected) SelectedDotWidth else DotSize,
            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        )
    val color by
        animateColorAsState(
            if (selected) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.outlineVariant,
        )
    val label = stringResource(Res.string.onboarding_step, number)
    // The dot is small, so the tap area around it is taller than the dot itself.
    Box(
        modifier =
            Modifier.clip(CircleShape)
                .selectable(selected = selected, role = Role.Tab, onClick = onClick)
                .semantics { contentDescription = label }
                .height(32.dp)
                .padding(horizontal = 3.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.size(width = width, height = DotSize).background(color, CircleShape))
    }
}

@Preview
@Composable
private fun StepIndicatorPreview() {
    AppTheme { Surface { StepIndicator(current = 1, count = 4, onSelect = {}) } }
}
