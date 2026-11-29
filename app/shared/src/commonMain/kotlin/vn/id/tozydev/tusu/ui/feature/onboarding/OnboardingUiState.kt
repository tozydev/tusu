package vn.id.tozydev.tusu.ui.feature.onboarding

import vn.id.tozydev.tusu.ui.component.WritingPrompt
import vn.id.tozydev.tusu.ui.component.pin.PinStep
import vn.id.tozydev.tusu.ui.format.UiText

data class OnboardingUiState(
    val step: OnboardingStep = OnboardingStep.WELCOME,
    /** New entries get the current location; read from the settings. */
    val isLocationOn: Boolean = true,
    /** Read from the app lock settings. */
    val isLockOn: Boolean = false,
    /** A fingerprint or face is set up, so the lock also turns on biometric unlock. */
    val biometricsAvailable: Boolean = false,
    val prompt: WritingPrompt = WritingPrompt.DAY,
    /** The PIN dialog that turns the lock on, while it is open. */
    val pinSetup: PinSetup? = null,
    /** Onboarding is being marked as done; the buttons wait for it. */
    val isFinishing: Boolean = false,
)

/**
 * Choosing the PIN that turns the lock on: typed at [PinStep.NEW], repeated at [PinStep.CONFIRM].
 */
data class PinSetup(
    val step: PinStep = PinStep.NEW,
    val entered: String = "",
    val newPin: String? = null,
    val error: UiText? = null,
    val isWorking: Boolean = false,
)
