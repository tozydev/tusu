package vn.id.tozydev.tusu.domain.repository

import kotlinx.coroutines.flow.Flow
import vn.id.tozydev.tusu.domain.error.Outcome
import vn.id.tozydev.tusu.domain.error.SettingsError
import vn.id.tozydev.tusu.domain.model.AppLockConfig

/** The app lock and its PIN; only a salted hash of the PIN is stored. */
interface AppLockRepository {
    val config: Flow<AppLockConfig>

    /** Turns the lock on with [pin], or replaces the PIN when it is already on. */
    suspend fun setPin(pin: String): Outcome<Unit, SettingsError>

    /** Turns the lock off and forgets the PIN. */
    suspend fun disable(): Outcome<Unit, SettingsError>

    suspend fun setUseBiometrics(enabled: Boolean): Outcome<Unit, SettingsError>

    /** False when [pin] is wrong or no PIN is set. */
    suspend fun verifyPin(pin: String): Boolean
}
