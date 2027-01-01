package vn.id.tozydev.tusu.ui.onboarding.component

import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import vn.id.tozydev.tusu.core.designsystem.theme.AppTheme
import vn.id.tozydev.tusu.generated.resources.Res
import vn.id.tozydev.tusu.generated.resources.app_name
import vn.id.tozydev.tusu.generated.resources.onboarding_welcome_body
import vn.id.tozydev.tusu.generated.resources.onboarding_welcome_title

private val WelcomeBlobs =
    listOf(
        Blob("🌿", MaterialShapes.Cookie9Sided, BlobTone.Primary, 12.dp, 12.dp, 144.dp),
        Blob("📷", MaterialShapes.Cookie7Sided, BlobTone.Tertiary, 208.dp, 0.dp, 116.dp),
        Blob("✍️", MaterialShapes.Pill, BlobTone.Secondary, 142.dp, 118.dp, 80.dp),
        Blob("😌", MaterialShapes.Circle, BlobTone.Neutral, 44.dp, 190.dp, 112.dp),
        Blob("🏷️", MaterialShapes.Cookie4Sided, BlobTone.PrimaryDim, 210.dp, 170.dp, 128.dp),
    )

/** The first page: what Tusu is for. */
@Composable
internal fun WelcomePage(modifier: Modifier = Modifier) {
    OnboardingPageLayout(
        blobs = WelcomeBlobs,
        wordmark = stringResource(Res.string.app_name).lowercase(),
        title = Res.string.onboarding_welcome_title,
        body = Res.string.onboarding_welcome_body,
        modifier = modifier,
    )
}

@Preview
@Composable
private fun WelcomePagePreview() {
    AppTheme {
        Surface {
            WelcomePage()
        }
    }
}
