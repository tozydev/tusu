package vn.id.tozydev.tusu.ui.onboarding.component

import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import vn.id.tozydev.tusu.core.designsystem.icon.AppIcons
import vn.id.tozydev.tusu.core.designsystem.theme.AppTheme
import vn.id.tozydev.tusu.generated.resources.Res
import vn.id.tozydev.tusu.generated.resources.onboarding_privacy_body
import vn.id.tozydev.tusu.generated.resources.onboarding_privacy_free
import vn.id.tozydev.tusu.generated.resources.onboarding_privacy_no_account
import vn.id.tozydev.tusu.generated.resources.onboarding_privacy_no_ads
import vn.id.tozydev.tusu.generated.resources.onboarding_privacy_title

private val PrivacyBlobs =
    listOf(
        Blob("🔒", MaterialShapes.Cookie9Sided, BlobTone.Primary, 96.dp, 70.dp, 160.dp),
        Blob("📱", MaterialShapes.Cookie7Sided, BlobTone.Tertiary, 222.dp, 4.dp, 108.dp),
        Blob("🌿", MaterialShapes.Circle, BlobTone.Secondary, 16.dp, 196.dp, 112.dp),
    )

/** The second page: where the journal is kept. */
@Composable
internal fun PrivacyPage(modifier: Modifier = Modifier) {
    OnboardingPageLayout(
        blobs = PrivacyBlobs,
        title = Res.string.onboarding_privacy_title,
        body = Res.string.onboarding_privacy_body,
        points =
            listOf(
                OnboardingPoint(
                    AppIcons.AccountCircleOff,
                    Res.string.onboarding_privacy_no_account,
                ),
                OnboardingPoint(AppIcons.AdOff, Res.string.onboarding_privacy_no_ads),
                OnboardingPoint(AppIcons.MoneyOff, Res.string.onboarding_privacy_free),
            ),
        modifier = modifier,
    )
}

@Preview
@Composable
private fun PrivacyPagePreview() {
    AppTheme {
        Surface {
            PrivacyPage()
        }
    }
}
