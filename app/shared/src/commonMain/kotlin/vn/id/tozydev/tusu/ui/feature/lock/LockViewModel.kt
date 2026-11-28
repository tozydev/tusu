package vn.id.tozydev.tusu.ui.feature.lock

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import kotlin.time.Clock
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import vn.id.tozydev.tusu.domain.error.AppLockError
import vn.id.tozydev.tusu.domain.error.Outcome
import vn.id.tozydev.tusu.domain.model.PIN_LENGTH
import vn.id.tozydev.tusu.domain.repository.AppLockRepository
import vn.id.tozydev.tusu.platform.AppLock
import vn.id.tozydev.tusu.ui.format.toUiText

/** Wrong PINs allowed before tries pause for [BLOCK_FOR]. */
internal const val MAX_ATTEMPTS = 5
internal val BLOCK_FOR = 30.seconds

/** The lock screen: a PIN pad and, when set up, the fingerprint or face prompt. */
@ContributesIntoMap(AppScope::class)
@ViewModelKey
@Inject
class LockViewModel(
    private val repository: AppLockRepository,
    private val appLock: AppLock,
    private val gate: AppLockGate,
    private val clock: Clock,
) : ViewModel() {
    private val _uiState = MutableStateFlow(LockUiState())
    val uiState: StateFlow<LockUiState> = _uiState.asStateFlow()

    private var wrongAttempts = 0

    init {
        // The view model lives as long as the app window, so it follows later setting changes.
        viewModelScope.launch {
            repository.config.collect { config ->
                val canUse = config.useBiometrics && appLock.isAvailable()
                _uiState.update { it.copy(canUseBiometrics = canUse) }
            }
        }
    }

    fun onDigit(digit: Char) {
        val state = _uiState.value
        if (state.isChecking || state.pin.length >= PIN_LENGTH || isBlocked()) return
        val pin = state.pin + digit
        _uiState.update { it.copy(pin = pin, isWrong = false, message = null) }
        if (pin.length == PIN_LENGTH) check(pin)
    }

    fun onDelete() {
        if (_uiState.value.isChecking) return
        _uiState.update { it.copy(pin = it.pin.dropLast(1), isWrong = false) }
    }

    fun onBiometric() {
        if (!_uiState.value.canUseBiometrics) return
        viewModelScope.launch {
            when (val outcome = appLock.authenticate()) {
                is Outcome.Success -> gate.onUnlocked()
                is Outcome.Failure ->
                    // A dismissed prompt leaves the PIN pad as the way in, without a message.
                    if (outcome.error != AppLockError.Cancelled) {
                        _uiState.update { it.copy(message = outcome.error.toUiText()) }
                    }
            }
        }
    }

    private fun check(pin: String) {
        _uiState.update { it.copy(isChecking = true) }
        viewModelScope.launch {
            if (repository.verifyPin(pin)) {
                wrongAttempts = 0
                _uiState.update { it.copy(pin = "", isChecking = false) }
                gate.onUnlocked()
                return@launch
            }
            wrongAttempts++
            val blockedUntil =
                if (wrongAttempts >= MAX_ATTEMPTS) {
                    wrongAttempts = 0
                    clock.now() + BLOCK_FOR
                } else {
                    null
                }
            _uiState.update {
                it.copy(pin = "", isChecking = false, isWrong = true, blockedUntil = blockedUntil)
            }
        }
    }

    private fun isBlocked(): Boolean {
        val until = _uiState.value.blockedUntil ?: return false
        if (clock.now() < until) return true
        _uiState.update { it.copy(blockedUntil = null) }
        return false
    }
}
