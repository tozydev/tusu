package vn.id.tozydev.tusu.ui.feature.settings

import vn.id.tozydev.tusu.domain.model.AppLockConfig

data class PrivacyUiState(
    val config: AppLockConfig = AppLockConfig(),
    /** A fingerprint or face is set up on the device. */
    val biometricsAvailable: Boolean = false,
    /** The PIN dialog, while one is open. */
    val pinFlow: PinFlow? = null,
)
