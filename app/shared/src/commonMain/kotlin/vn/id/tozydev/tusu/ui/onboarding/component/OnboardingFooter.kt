package vn.id.tozydev.tusu.ui.onboarding.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import vn.id.tozydev.tusu.core.designsystem.theme.AppTheme
import vn.id.tozydev.tusu.domain.error.SettingsError
import vn.id.tozydev.tusu.generated.resources.Res
import vn.id.tozydev.tusu.generated.resources.action_retry
import vn.id.tozydev.tusu.generated.resources.error_settings_storage_failed
import vn.id.tozydev.tusu.generated.resources.ic_chevron_right_24px
import vn.id.tozydev.tusu.generated.resources.onboarding_continue
import vn.id.tozydev.tusu.generated.resources.onboarding_start
import vn.id.tozydev.tusu.generated.resources.onboarding_steps
import vn.id.tozydev.tusu.ui.onboarding.OnboardingPage

@Composable
internal fun OnboardingFooter(
    page: OnboardingPage,
    isSaving: Boolean,
    error: SettingsError?,
    onNext: () -> Unit,
    onFinish: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isLast = page == OnboardingPage.entries.last()
    Column(
        modifier = modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        StepDots(current = page.ordinal, count = OnboardingPage.entries.size)
        if (error != null) {
            Text(
                text =
                    when (error) {
                        SettingsError.StorageFailed ->
                            stringResource(Res.string.error_settings_storage_failed)
                    },
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
            )
        }
        Button(
            // A failed save can come from Skip on an earlier page; retry saves again.
            onClick = if (isLast || error != null) onFinish else onNext,
            enabled = !isSaving,
            modifier = Modifier.fillMaxWidth().height(64.dp),
        ) {
            val label =
                when {
                    error != null -> Res.string.action_retry
                    isLast -> Res.string.onboarding_start
                    else -> Res.string.onboarding_continue
                }
            Text(text = stringResource(label), style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.width(8.dp))
            Icon(
                painter = painterResource(Res.drawable.ic_chevron_right_24px),
                contentDescription = null,
            )
        }
    }
}

@Composable
private fun StepDots(current: Int, count: Int, modifier: Modifier = Modifier) {
    val description = stringResource(Res.string.onboarding_steps, current + 1, count)
    Row(
        modifier = modifier.clearAndSetSemantics { contentDescription = description },
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        repeat(count) { index ->
            val selected = index == current
            Box(
                Modifier.height(8.dp)
                    .width(if (selected) 24.dp else 8.dp)
                    .clip(CircleShape)
                    .background(
                        if (selected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.outlineVariant,
                    ),
            )
        }
    }
}

@Preview
@Composable
private fun OnboardingFooterPreview() {
    AppTheme {
        Surface {
            OnboardingFooter(
                page = OnboardingPage.Welcome,
                isSaving = false,
                error = null,
                onNext = {},
                onFinish = {},
            )
        }
    }
}
