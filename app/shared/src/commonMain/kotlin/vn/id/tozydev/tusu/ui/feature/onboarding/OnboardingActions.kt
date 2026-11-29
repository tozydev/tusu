package vn.id.tozydev.tusu.ui.feature.onboarding

import vn.id.tozydev.tusu.ui.component.WritingPrompt

/** Everything the onboarding screen can ask for. */
class OnboardingActions(
    val onBack: () -> Unit,
    val onSkip: () -> Unit,
    val onNext: () -> Unit,
    val onStepSelect: (OnboardingStep) -> Unit,
    val onLocationToggle: (Boolean) -> Unit,
    val onLockToggle: (Boolean) -> Unit,
    val onPromptSelect: (WritingPrompt) -> Unit,
    val onWriteFirst: () -> Unit,
    val onLater: () -> Unit,
    val onPinDigit: (Char) -> Unit,
    val onPinDelete: () -> Unit,
    val onPinCancel: () -> Unit,
) {
    companion object {
        val NoOp = OnboardingActions({}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {})
    }
}
