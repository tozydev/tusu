package vn.id.tozydev.tusu.ui.feature.lock

import kotlinx.coroutines.flow.MutableStateFlow
import vn.id.tozydev.tusu.domain.error.AppLockError
import vn.id.tozydev.tusu.domain.error.Outcome
import vn.id.tozydev.tusu.domain.error.SettingsError
import vn.id.tozydev.tusu.domain.model.AppLockConfig
import vn.id.tozydev.tusu.domain.repository.AppLockRepository
import vn.id.tozydev.tusu.platform.AppLock

/** Lock settings kept in memory; [pin] is the one PIN that verifies. */
class FakeAppLockRepository(initial: AppLockConfig = AppLockConfig(), var pin: String? = null) :
    AppLockRepository {
    override val config = MutableStateFlow(initial)

    override suspend fun setPin(pin: String): Outcome<Unit, SettingsError> {
        this.pin = pin
        config.value = config.value.copy(isEnabled = true)
        return Outcome.Success(Unit)
    }

    override suspend fun disable(): Outcome<Unit, SettingsError> {
        pin = null
        config.value = AppLockConfig()
        return Outcome.Success(Unit)
    }

    override suspend fun setUseBiometrics(enabled: Boolean): Outcome<Unit, SettingsError> {
        config.value = config.value.copy(useBiometrics = enabled)
        return Outcome.Success(Unit)
    }

    override suspend fun verifyPin(pin: String): Boolean = pin == this.pin
}

/** A biometric prompt that answers with [result]. */
class FakeAppLock(
    var available: Boolean = true,
    var result: Outcome<Unit, AppLockError> = Outcome.Success(Unit),
) : AppLock {
    var prompts = 0

    override suspend fun isAvailable(): Boolean = available

    override suspend fun authenticate(): Outcome<Unit, AppLockError> {
        prompts++
        return result
    }
}
