package vn.id.tozydev.tusu.ui.feature.onboarding.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import vn.id.tozydev.tusu.generated.resources.Res
import vn.id.tozydev.tusu.generated.resources.ic_chevron_right_24px
import vn.id.tozydev.tusu.generated.resources.ic_filled_edit_24px
import vn.id.tozydev.tusu.generated.resources.onboarding_continue
import vn.id.tozydev.tusu.generated.resources.onboarding_later
import vn.id.tozydev.tusu.generated.resources.onboarding_start
import vn.id.tozydev.tusu.generated.resources.onboarding_write_first
import vn.id.tozydev.tusu.ui.feature.onboarding.OnboardingStep
import vn.id.tozydev.tusu.ui.theme.AppTheme
import vn.id.tozydev.tusu.ui.theme.PillShape

/** The step dots and the buttons that move on; the last page offers to write or to leave. */
@Composable
fun OnboardingFooter(
    step: OnboardingStep,
    enabled: Boolean,
    onStepSelect: (OnboardingStep) -> Unit,
    onNext: () -> Unit,
    onWriteFirst: () -> Unit,
    onLater: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        StepIndicator(
            current = step.ordinal,
            count = OnboardingStep.entries.size,
            onSelect = { onStepSelect(OnboardingStep.entries[it]) },
            modifier = Modifier.align(Alignment.CenterHorizontally),
        )
        if (step == OnboardingStep.PROMPT) {
            FooterButton(
                text = stringResource(Res.string.onboarding_write_first),
                leading = painterResource(Res.drawable.ic_filled_edit_24px),
                enabled = enabled,
                onClick = onWriteFirst,
            )
            TextButton(
                onClick = onLater,
                enabled = enabled,
                modifier = Modifier.fillMaxWidth().height(48.dp),
            ) {
                Text(stringResource(Res.string.onboarding_later))
            }
        } else {
            FooterButton(
                text =
                    stringResource(
                        if (step == OnboardingStep.WELCOME) Res.string.onboarding_start
                        else Res.string.onboarding_continue,
                    ),
                trailing = painterResource(Res.drawable.ic_chevron_right_24px),
                enabled = enabled,
                onClick = onNext,
            )
        }
    }
}

@Composable
private fun FooterButton(
    text: String,
    enabled: Boolean,
    onClick: () -> Unit,
    leading: Painter? = null,
    trailing: Painter? = null,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = PillShape,
        modifier = Modifier.fillMaxWidth().height(60.dp),
    ) {
        leading?.let { Icon(it, contentDescription = null, modifier = Modifier.size(20.dp)) }
        if (leading != null) Spacer(Modifier.width(8.dp))
        Text(text, style = MaterialTheme.typography.titleMedium)
        if (trailing != null) Spacer(Modifier.width(8.dp))
        trailing?.let { Icon(it, contentDescription = null, modifier = Modifier.size(20.dp)) }
    }
}

@Preview
@Composable
private fun OnboardingFooterPreview() {
    AppTheme {
        Surface {
            OnboardingFooter(
                step = OnboardingStep.PROMPT,
                enabled = true,
                onStepSelect = {},
                onNext = {},
                onWriteFirst = {},
                onLater = {},
            )
        }
    }
}
