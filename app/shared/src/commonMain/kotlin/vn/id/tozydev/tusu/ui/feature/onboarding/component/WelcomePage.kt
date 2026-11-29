package vn.id.tozydev.tusu.ui.feature.onboarding.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.stringResource
import vn.id.tozydev.tusu.generated.resources.Res
import vn.id.tozydev.tusu.generated.resources.app_name
import vn.id.tozydev.tusu.generated.resources.onboarding_welcome_body
import vn.id.tozydev.tusu.generated.resources.onboarding_welcome_title
import vn.id.tozydev.tusu.ui.theme.AppTheme

/** The first page: floating emojis, the wordmark and what Tusu is for. */
@Composable
fun WelcomePage(modifier: Modifier = Modifier) {
    Column(modifier.padding(horizontal = 28.dp)) {
        FloatingEmojis()
        Text(
            // The design sets the wordmark in lower case.
            text = stringResource(Res.string.app_name).lowercase(),
            style = MaterialTheme.typography.displayMedium,
            letterSpacing = (-1.5).sp,
            color = MaterialTheme.colorScheme.primary,
        )
        Spacer(Modifier.height(14.dp))
        Text(
            text = stringResource(Res.string.onboarding_welcome_title),
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.semantics { heading() },
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = stringResource(Res.string.onboarding_welcome_body),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Preview
@Composable
private fun WelcomePagePreview() {
    AppTheme { Surface { WelcomePage() } }
}
