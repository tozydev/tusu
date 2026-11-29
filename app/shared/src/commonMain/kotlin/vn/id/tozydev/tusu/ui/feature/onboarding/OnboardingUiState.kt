package vn.id.tozydev.tusu.ui.feature.onboarding

import vn.id.tozydev.tusu.ui.component.WritingPrompt
import vn.id.tozydev.tusu.ui.component.pin.PinEntry

data class OnboardingUiState(
    val step: OnboardingStep = OnboardingStep.WELCOME,
    /** New entries get the current location; read from the settings. */
    val isLocationOn: Boolean = true,
    /** Read from the app lock settings. */
    val isLockOn: Boolean = false,
    /** A fingerprint or face is set up, so the lock also turns on biometric unlock. */
    val biometricsAvailable: Boolean = false,
    val prompt: WritingPrompt = WritingPrompt.DAY,
    /** The PIN dialog that turns the lock on, while it is open: a new PIN, then once more. */
    val pinSetup: PinEntry? = null,
    /** Onboarding is being marked as done; the buttons wait for it. */
    val isFinishing: Boolean = false,
)
