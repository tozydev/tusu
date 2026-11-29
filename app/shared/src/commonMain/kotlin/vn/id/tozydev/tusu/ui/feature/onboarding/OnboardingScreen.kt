package vn.id.tozydev.tusu.ui.feature.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import vn.id.tozydev.tusu.ui.component.pin.PinDialog
import vn.id.tozydev.tusu.ui.feature.onboarding.component.EntryPage
import vn.id.tozydev.tusu.ui.feature.onboarding.component.OnboardingFooter
import vn.id.tozydev.tusu.ui.feature.onboarding.component.OnboardingTopBar
import vn.id.tozydev.tusu.ui.feature.onboarding.component.PrivacyPage
import vn.id.tozydev.tusu.ui.feature.onboarding.component.PromptPage
import vn.id.tozydev.tusu.ui.feature.onboarding.component.WelcomePage
import vn.id.tozydev.tusu.ui.theme.AppTheme

/** Four pages between a top bar and a footer; each page rises into place as it opens. */
@Composable
fun OnboardingScreen(
    state: OnboardingUiState,
    actions: OnboardingActions,
    modifier: Modifier = Modifier,
) {
    Surface(modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surfaceContainerLow) {
        Column(Modifier.fillMaxSize().safeDrawingPadding()) {
            OnboardingTopBar(
                showBack = state.step != OnboardingStep.WELCOME,
                showSkip = state.step != OnboardingStep.PROMPT,
                onBack = actions.onBack,
                onSkip = actions.onSkip,
            )
            Box(Modifier.weight(1f).fillMaxWidth()) { OnboardingPages(state, actions) }
            OnboardingFooter(
                step = state.step,
                enabled = !state.isFinishing,
                onStepSelect = actions.onStepSelect,
                onNext = actions.onNext,
                onWriteFirst = actions.onWriteFirst,
                onLater = actions.onLater,
            )
        }
    }
    state.pinSetup?.let { setup ->
        PinDialog(
            step = setup.step,
            entered = setup.entered,
            error = setup.error,
            isWorking = setup.isWorking,
            onDigit = actions.onPinDigit,
            onDelete = actions.onPinDelete,
            onCancel = actions.onPinCancel,
        )
    }
}

@Composable
private fun OnboardingPages(state: OnboardingUiState, actions: OnboardingActions) {
    val rise = with(LocalDensity.current) { 14.dp.roundToPx() }
    AnimatedContent(
        targetState = state.step,
        transitionSpec = {
            (fadeIn(tween(320)) +
                    slideInVertically(tween(320)) { rise } +
                    scaleIn(initialScale = 0.96f))
                .togetherWith(fadeOut(tween(120)))
        },
    ) { step ->
        // Pages scroll on short screens instead of pushing the footer away.
        val pageModifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())
        when (step) {
            OnboardingStep.WELCOME -> WelcomePage(pageModifier)
            OnboardingStep.ENTRY -> EntryPage(pageModifier)
            OnboardingStep.PRIVACY ->
                PrivacyPage(
                    isLocationOn = state.isLocationOn,
                    isLockOn = state.isLockOn,
                    biometricsAvailable = state.biometricsAvailable,
                    onLocationToggle = actions.onLocationToggle,
                    onLockToggle = actions.onLockToggle,
                    modifier = pageModifier,
                )
            OnboardingStep.PROMPT ->
                PromptPage(
                    selected = state.prompt,
                    onSelect = actions.onPromptSelect,
                    modifier = pageModifier,
                )
        }
    }
}

@Preview
@Composable
private fun OnboardingWelcomePreview() {
    AppTheme { OnboardingScreen(OnboardingUiState(), OnboardingActions.NoOp) }
}

@Preview
@Composable
private fun OnboardingEntryPreview() {
    AppTheme {
        OnboardingScreen(OnboardingUiState(step = OnboardingStep.ENTRY), OnboardingActions.NoOp)
    }
}

@Preview
@Composable
private fun OnboardingPrivacyPreview() {
    AppTheme {
        OnboardingScreen(
            OnboardingUiState(step = OnboardingStep.PRIVACY, biometricsAvailable = true),
            OnboardingActions.NoOp,
        )
    }
}

@Preview
@Composable
private fun OnboardingPromptPreview() {
    AppTheme {
        OnboardingScreen(OnboardingUiState(step = OnboardingStep.PROMPT), OnboardingActions.NoOp)
    }
}
