package vn.id.tozydev.tusu.ui.onboarding.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import vn.id.tozydev.tusu.core.designsystem.theme.AppTheme
import vn.id.tozydev.tusu.generated.resources.Res
import vn.id.tozydev.tusu.generated.resources.action_back
import vn.id.tozydev.tusu.generated.resources.ic_arrow_back_24px
import vn.id.tozydev.tusu.generated.resources.onboarding_skip

/** Keeps its height with either button hidden, so the page below does not jump. */
@Composable
internal fun OnboardingTopBar(
    showBack: Boolean,
    showSkip: Boolean,
    isSaving: Boolean,
    onBack: () -> Unit,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxWidth().height(64.dp).padding(horizontal = 8.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        if (showBack) {
            IconButton(onClick = onBack) {
                Icon(
                    painter = painterResource(Res.drawable.ic_arrow_back_24px),
                    contentDescription = stringResource(Res.string.action_back),
                )
            }
        }
        if (showSkip) {
            TextButton(
                onClick = onSkip,
                enabled = !isSaving,
                modifier = Modifier.align(Alignment.CenterEnd),
            ) {
                Text(stringResource(Res.string.onboarding_skip))
            }
        }
    }
}

@Preview
@Composable
private fun OnboardingTopBarPreview() {
    AppTheme {
        Surface {
            OnboardingTopBar(
                showBack = false,
                showSkip = true,
                isSaving = false,
                onBack = {},
                onSkip = {},
            )
        }
    }
}
