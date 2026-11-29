package vn.id.tozydev.tusu.ui.feature.onboarding.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import vn.id.tozydev.tusu.generated.resources.Res
import vn.id.tozydev.tusu.generated.resources.onboarding_prompt_body
import vn.id.tozydev.tusu.generated.resources.onboarding_prompt_title
import vn.id.tozydev.tusu.ui.component.WritingPrompt
import vn.id.tozydev.tusu.ui.component.text
import vn.id.tozydev.tusu.ui.theme.AppTheme

/** The last page: pick a prompt for the first entry. */
@Composable
fun PromptPage(
    selected: WritingPrompt,
    onSelect: (WritingPrompt) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.padding(horizontal = 24.dp)) {
        Text(
            text = stringResource(Res.string.onboarding_prompt_title),
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(top = 16.dp).semantics { heading() },
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = stringResource(Res.string.onboarding_prompt_body),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(20.dp))
        Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            WritingPrompt.entries.forEach { prompt ->
                PromptOption(prompt, selected = prompt == selected, onClick = { onSelect(prompt) })
            }
        }
    }
}

/** Selected, it fills with the primary container and rounds into a pill. */
@Composable
private fun PromptOption(prompt: WritingPrompt, selected: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val corner by animateDpAsState(if (selected) 30.dp else 16.dp)
    val container by
        animateColorAsState(
            if (selected) colors.primaryContainer else colors.surfaceContainerLowest,
        )
    Surface(
        shape = RoundedCornerShape(corner),
        color = container,
        contentColor = if (selected) colors.onPrimaryContainer else colors.onSurface,
        border = if (selected) null else BorderStroke(1.dp, colors.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier =
                Modifier.selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
                    .heightIn(min = 60.dp)
                    .padding(start = 14.dp, end = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(prompt.emoji, style = MaterialTheme.typography.titleLarge)
            Text(
                text = stringResource(prompt.text),
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Preview
@Composable
private fun PromptPagePreview() {
    AppTheme { Surface { PromptPage(selected = WritingPrompt.GRATEFUL, onSelect = {}) } }
}
