package vn.id.tozydev.tusu.ui.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.github.michaelbull.result.onErr
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import vn.id.tozydev.tusu.domain.repository.SettingsRepository

@ContributesIntoMap(AppScope::class)
@ViewModelKey
@Inject
class OnboardingViewModel(private val settingsRepository: SettingsRepository) : ViewModel() {
    private val state = MutableStateFlow(OnboardingUiState())
    val uiState: StateFlow<OnboardingUiState> = state.asStateFlow()

    fun onAction(action: OnboardingAction) {
        when (action) {
            OnboardingAction.Next -> state.update { it.copy(page = OnboardingPage.Privacy) }
            OnboardingAction.Back -> state.update { it.copy(page = OnboardingPage.Welcome) }
            OnboardingAction.Finish -> finish()
        }
    }

    private fun finish() {
        if (state.value.isSaving) {
            return
        }

        state.update { it.copy(isSaving = true, error = null) }
        // On success the app leaves onboarding by itself, because it observes the setting.
        viewModelScope.launch {
            settingsRepository.completeOnboarding().onErr { error ->
                state.update { it.copy(isSaving = false, error = error) }
            }
        }
    }
}
