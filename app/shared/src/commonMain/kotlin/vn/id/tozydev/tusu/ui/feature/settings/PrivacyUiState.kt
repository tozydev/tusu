package vn.id.tozydev.tusu.ui.feature.settings

import vn.id.tozydev.tusu.domain.model.AppLockConfig
import vn.id.tozydev.tusu.ui.format.UiText

data class PrivacyUiState(
    val config: AppLockConfig = AppLockConfig(),
    /** A fingerprint or face is set up on the device. */
    val biometricsAvailable: Boolean = false,
    /** The PIN dialog, while one is open. */
    val pinFlow: PinFlow? = null,
)

/** Why the PIN dialog is open. */
enum class PinPurpose {
    ENABLE,
    DISABLE,
    CHANGE,
}

/** Which PIN the dialog asks for. */
enum class PinStep {
    CURRENT,
    NEW,
    CONFIRM,
}

data class PinFlow(
    val purpose: PinPurpose,
    val step: PinStep,
    val entered: String = "",
    /** The new PIN typed at [PinStep.NEW], waiting to be confirmed. */
    val newPin: String? = null,
    val error: UiText? = null,
    val isWorking: Boolean = false,
)
