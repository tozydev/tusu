package vn.id.tozydev.tusu.domain.model

/** Whether the app asks to unlock, and whether a fingerprint or face may stand in for the PIN. */
data class AppLockConfig(val isEnabled: Boolean = false, val useBiometrics: Boolean = false)

/** PINs are exactly this many digits. */
const val PIN_LENGTH = 4
