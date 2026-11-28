package vn.id.tozydev.tusu.ui.feature.lock

import kotlin.time.Instant
import vn.id.tozydev.tusu.ui.format.UiText

data class LockUiState(
    /** Digits typed so far. */
    val pin: String = "",
    val isChecking: Boolean = false,
    /** Set right after a wrong PIN, until the next digit. */
    val isWrong: Boolean = false,
    /** Tries are refused until this time, after too many wrong PINs. */
    val blockedUntil: Instant? = null,
    val canUseBiometrics: Boolean = false,
    /** A biometric failure to show; a cancelled prompt shows nothing. */
    val message: UiText? = null,
)
