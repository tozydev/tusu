package vn.id.tozydev.tusu.ui.feature.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import vn.id.tozydev.tusu.domain.error.Outcome
import vn.id.tozydev.tusu.domain.error.PermissionError
import vn.id.tozydev.tusu.domain.error.SettingsError
import vn.id.tozydev.tusu.domain.model.LocationMode
import vn.id.tozydev.tusu.domain.model.PIN_LENGTH
import vn.id.tozydev.tusu.domain.repository.AppLockRepository
import vn.id.tozydev.tusu.domain.repository.SettingsRepository
import vn.id.tozydev.tusu.generated.resources.Res
import vn.id.tozydev.tusu.generated.resources.action_open_settings
import vn.id.tozydev.tusu.generated.resources.pin_mismatch
import vn.id.tozydev.tusu.generated.resources.pin_set
import vn.id.tozydev.tusu.platform.AppLock
import vn.id.tozydev.tusu.ui.component.AppMessages
import vn.id.tozydev.tusu.ui.component.PinStep
import vn.id.tozydev.tusu.ui.component.UiMessage
import vn.id.tozydev.tusu.ui.component.UiMessageAction
import vn.id.tozydev.tusu.ui.component.WritingPrompt
import vn.id.tozydev.tusu.ui.format.UiText
import vn.id.tozydev.tusu.ui.format.toUiText

/**
 * The first-run pages. The location and lock switches write the real settings at once, so the
 * settings screens show the same choices later.
 */
@ContributesIntoMap(AppScope::class)
@ViewModelKey
@Inject
class OnboardingViewModel(
    private val settingsRepository: SettingsRepository,
    private val appLockRepository: AppLockRepository,
    private val appLock: AppLock,
    private val appMessages: AppMessages,
) : ViewModel() {
    private val _uiState = MutableStateFlow(OnboardingUiState())
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val available = appLock.isAvailable()
            _uiState.update { it.copy(biometricsAvailable = available) }
        }
        viewModelScope.launch {
            combine(settingsRepository.settings, appLockRepository.config) { settings, lock ->
                    (settings.locationMode != LocationMode.OFF) to lock.isEnabled
                }
                .collect { (location, lock) ->
                    _uiState.update { it.copy(isLocationOn = location, isLockOn = lock) }
                }
        }
    }

    fun onStepSelect(step: OnboardingStep) = _uiState.update { it.copy(step = step) }

    fun onNext() = _uiState.update { state ->
        val next = OnboardingStep.entries.getOrNull(state.step.ordinal + 1) ?: state.step
        state.copy(step = next)
    }

    /** Returns false on the first page, where back leaves nothing to undo. */
    fun onBack(): Boolean {
        val step = _uiState.value.step
        if (step == OnboardingStep.WELCOME) return false
        _uiState.update { it.copy(step = OnboardingStep.entries[step.ordinal - 1]) }
        return true
    }

    fun onPromptSelect(prompt: WritingPrompt) = _uiState.update { it.copy(prompt = prompt) }

    fun onLocationToggle(enabled: Boolean) {
        viewModelScope.launch { report(setLocation(enabled)) }
    }

    /** A refused permission turns the location off, so the switch says what will happen. */
    fun onLocationPermissionResult(error: PermissionError?, openSettings: () -> Unit) {
        if (error == null) return
        viewModelScope.launch {
            report(setLocation(false))
            val text = error.toUiText()
            appMessages.post(
                if (error is PermissionError.DeniedPermanently) {
                    UiMessage(
                        text,
                        UiMessageAction(UiText.of(Res.string.action_open_settings), openSettings),
                    )
                } else {
                    UiMessage(text)
                },
            )
        }
    }

    /** Turning on asks for a new PIN. Turning off needs no PIN: the user has just unlocked. */
    fun onLockToggle(enabled: Boolean) {
        if (enabled) {
            _uiState.update { it.copy(pinSetup = PinSetup()) }
        } else {
            viewModelScope.launch { report(appLockRepository.disable()) }
        }
    }

    fun onPinDigit(digit: Char) {
        val setup = _uiState.value.pinSetup ?: return
        if (setup.isWorking || setup.entered.length >= PIN_LENGTH) return
        val entered = setup.entered + digit
        updateSetup { it.copy(entered = entered, error = null) }
        if (entered.length < PIN_LENGTH) return
        when (setup.step) {
            PinStep.CONFIRM ->
                if (entered == setup.newPin) {
                    savePin(entered)
                } else {
                    updateSetup { PinSetup(error = UiText.of(Res.string.pin_mismatch)) }
                }
            else -> updateSetup { PinSetup(step = PinStep.CONFIRM, newPin = entered) }
        }
    }

    fun onPinDelete() = updateSetup { it.copy(entered = it.entered.dropLast(1)) }

    fun onPinCancel() = _uiState.update { it.copy(pinSetup = null) }

    /** Marks onboarding as done; the app then shows the timeline in its place. */
    fun onFinish() {
        if (_uiState.value.isFinishing) return
        _uiState.update { it.copy(isFinishing = true) }
        viewModelScope.launch {
            val outcome = settingsRepository.update { it.copy(isOnboardingCompleted = true) }
            _uiState.update { it.copy(isFinishing = false) }
            if (outcome is Outcome.Failure) {
                appMessages.post(UiMessage.retryable(outcome.error.toUiText(), ::onFinish))
            }
        }
    }

    private fun savePin(pin: String) {
        updateSetup { it.copy(isWorking = true) }
        viewModelScope.launch {
            var outcome = appLockRepository.setPin(pin)
            if (outcome is Outcome.Success && _uiState.value.biometricsAvailable) {
                outcome = appLockRepository.setUseBiometrics(true)
            }
            _uiState.update { it.copy(pinSetup = null) }
            when (outcome) {
                is Outcome.Success -> appMessages.post(UiMessage(UiText.of(Res.string.pin_set)))
                is Outcome.Failure -> appMessages.post(UiMessage(outcome.error.toUiText()))
            }
        }
    }

    private suspend fun setLocation(enabled: Boolean): Outcome<Unit, SettingsError> =
        settingsRepository.update {
            it.copy(locationMode = if (enabled) LocationMode.ALWAYS else LocationMode.OFF)
        }

    private fun report(outcome: Outcome<Unit, SettingsError>) {
        if (outcome is Outcome.Failure) appMessages.post(UiMessage(outcome.error.toUiText()))
    }

    private fun updateSetup(transform: (PinSetup) -> PinSetup) = _uiState.update { state ->
        state.copy(pinSetup = state.pinSetup?.let(transform))
    }
}
