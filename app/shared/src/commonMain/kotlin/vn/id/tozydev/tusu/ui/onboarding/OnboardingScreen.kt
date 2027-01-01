package vn.id.tozydev.tusu.ui.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import vn.id.tozydev.tusu.core.designsystem.theme.AppTheme
import vn.id.tozydev.tusu.domain.error.SettingsError
import vn.id.tozydev.tusu.ui.onboarding.component.OnboardingFooter
import vn.id.tozydev.tusu.ui.onboarding.component.OnboardingTopBar
import vn.id.tozydev.tusu.ui.onboarding.component.PrivacyPage
import vn.id.tozydev.tusu.ui.onboarding.component.WelcomePage

@Composable
fun OnboardingScreen(
    state: OnboardingUiState,
    onAction: (OnboardingAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().safeDrawingPadding()) {
            OnboardingTopBar(
                showBack = state.page != OnboardingPage.Welcome,
                showSkip = state.page == OnboardingPage.Welcome,
                isSaving = state.isSaving,
                onBack = { onAction(OnboardingAction.Back) },
                onSkip = { onAction(OnboardingAction.Finish) },
            )
            Box(Modifier.weight(1f).fillMaxWidth()) {
                AnimatedContent(targetState = state.page) { page ->
                    val pageModifier = Modifier.fillMaxSize()
                    when (page) {
                        OnboardingPage.Welcome -> WelcomePage(pageModifier)
                        OnboardingPage.Privacy -> PrivacyPage(pageModifier)
                    }
                }
            }
            OnboardingFooter(
                page = state.page,
                isSaving = state.isSaving,
                error = state.error,
                onNext = { onAction(OnboardingAction.Next) },
                onFinish = { onAction(OnboardingAction.Finish) },
            )
        }
    }
}

@Preview
@Composable
private fun OnboardingWelcomePreview() {
    AppTheme {
        OnboardingScreen(state = OnboardingUiState(), onAction = {})
    }
}

@Preview
@Composable
private fun OnboardingPrivacyPreview() {
    AppTheme {
        OnboardingScreen(
            state = OnboardingUiState(page = OnboardingPage.Privacy),
            onAction = {},
        )
    }
}

@Preview
@Composable
private fun OnboardingSaveFailedPreview() {
    AppTheme {
        OnboardingScreen(
            state =
                OnboardingUiState(
                    page = OnboardingPage.Privacy,
                    error = SettingsError.StorageFailed,
                ),
            onAction = {},
        )
    }
}
