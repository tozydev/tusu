package vn.id.tozydev.tusu.ui.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource
import vn.id.tozydev.tusu.domain.error.Outcome
import vn.id.tozydev.tusu.domain.error.SettingsError
import vn.id.tozydev.tusu.domain.repository.AppLockRepository
import vn.id.tozydev.tusu.generated.resources.Res
import vn.id.tozydev.tusu.generated.resources.lock_wrong_pin
import vn.id.tozydev.tusu.generated.resources.pin_changed
import vn.id.tozydev.tusu.generated.resources.pin_lock_off
import vn.id.tozydev.tusu.generated.resources.pin_set
import vn.id.tozydev.tusu.platform.AppLock
import vn.id.tozydev.tusu.ui.component.pin.PinEntry
import vn.id.tozydev.tusu.ui.component.pin.PinStep
import vn.id.tozydev.tusu.ui.format.UiText
import vn.id.tozydev.tusu.ui.format.toUiText
import vn.id.tozydev.tusu.ui.message.AppMessages
import vn.id.tozydev.tusu.ui.message.UiMessage

/** Settings → Privacy: the app lock, its PIN and biometric unlock. Results are posted. */
@ContributesIntoMap(AppScope::class)
@ViewModelKey
@Inject
class PrivacyViewModel(
    private val repository: AppLockRepository,
    private val appLock: AppLock,
    private val appMessages: AppMessages,
) : ViewModel() {
    private val _uiState = MutableStateFlow(PrivacyUiState())
    val uiState: StateFlow<PrivacyUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val available = appLock.isAvailable()
            repository.config.collect { config ->
                _uiState.update { it.copy(config = config, biometricsAvailable = available) }
            }
        }
    }

    /** Turning on asks for a new PIN; turning off asks for the current one. */
    fun onLockToggle(enabled: Boolean) {
        val flow =
            if (enabled) PinFlow(PinPurpose.ENABLE, PinEntry(PinStep.NEW))
            else PinFlow(PinPurpose.DISABLE, PinEntry(PinStep.CURRENT))
        _uiState.update { it.copy(pinFlow = flow) }
    }

    fun onChangePin() {
        _uiState.update { it.copy(pinFlow = PinFlow(PinPurpose.CHANGE, PinEntry(PinStep.CURRENT))) }
    }

    fun onBiometricsToggle(enabled: Boolean) {
        viewModelScope.launch { report(repository.setUseBiometrics(enabled), done = null) }
    }

    fun onPinDigit(digit: Char) {
        val flow = _uiState.value.pinFlow ?: return
        when (val result = flow.entry.type(digit)) {
            PinEntry.Result.Ignored -> Unit
            is PinEntry.Result.Typing -> updateEntry { result.entry }
            is PinEntry.Result.CheckCurrent -> checkCurrent(flow, result.pin)
            is PinEntry.Result.Confirmed -> {
                updateEntry { it.copy(entered = result.pin) }
                finish(flow) { repository.setPin(result.pin) }
            }
        }
    }

    fun onPinDelete() = updateEntry { it.deleted() }

    fun onPinCancel() = _uiState.update { it.copy(pinFlow = null) }

    private fun checkCurrent(flow: PinFlow, pin: String) {
        updateEntry { it.copy(entered = pin, isWorking = true) }
        viewModelScope.launch {
            if (!repository.verifyPin(pin)) {
                updateEntry {
                    it.copy(
                        entered = "",
                        isWorking = false,
                        error = UiText.of(Res.string.lock_wrong_pin),
                    )
                }
                return@launch
            }
            when (flow.purpose) {
                PinPurpose.DISABLE -> finish(flow) { repository.disable() }
                else -> updateEntry { PinEntry(PinStep.NEW) }
            }
        }
    }

    private fun finish(flow: PinFlow, write: suspend () -> Outcome<Unit, SettingsError>) {
        updateEntry { it.copy(isWorking = true) }
        viewModelScope.launch {
            val outcome = write()
            _uiState.update { it.copy(pinFlow = null) }
            val done =
                when (flow.purpose) {
                    PinPurpose.ENABLE -> Res.string.pin_set
                    PinPurpose.CHANGE -> Res.string.pin_changed
                    PinPurpose.DISABLE -> Res.string.pin_lock_off
                }
            report(outcome, done)
        }
    }

    private fun report(outcome: Outcome<Unit, SettingsError>, done: StringResource?) {
        when (outcome) {
            is Outcome.Success -> done?.let { appMessages.post(UiMessage(UiText.of(it))) }
            is Outcome.Failure -> appMessages.post(UiMessage(outcome.error.toUiText()))
        }
    }

    private fun updateEntry(transform: (PinEntry) -> PinEntry) = _uiState.update { state ->
        state.copy(pinFlow = state.pinFlow?.let { it.copy(entry = transform(it.entry)) })
    }
}
