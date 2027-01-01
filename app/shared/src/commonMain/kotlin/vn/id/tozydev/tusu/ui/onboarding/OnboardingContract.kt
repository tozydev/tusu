package vn.id.tozydev.tusu.ui.onboarding

import vn.id.tozydev.tusu.domain.error.SettingsError

/** The pages of onboarding, in order. */
enum class OnboardingPage {
    Welcome,
    Privacy,
}

data class OnboardingUiState(
    val page: OnboardingPage = OnboardingPage.Welcome,
    val isSaving: Boolean = false,
    val error: SettingsError? = null,
)

sealed interface OnboardingAction {
    data object Next : OnboardingAction

    data object Back : OnboardingAction

    /** Get started, Skip, and the retry after a failed save. */
    data object Finish : OnboardingAction
}
