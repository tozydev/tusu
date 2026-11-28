package vn.id.tozydev.tusu.ui.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import vn.id.tozydev.tusu.domain.error.onFailure
import vn.id.tozydev.tusu.domain.model.AppLanguage
import vn.id.tozydev.tusu.domain.model.AppSettings
import vn.id.tozydev.tusu.domain.model.DateFormat
import vn.id.tozydev.tusu.domain.model.LocationMode
import vn.id.tozydev.tusu.domain.model.MediaQuality
import vn.id.tozydev.tusu.domain.model.ThemeMode
import vn.id.tozydev.tusu.domain.model.TimeFormat
import vn.id.tozydev.tusu.domain.repository.AppLockRepository
import vn.id.tozydev.tusu.domain.repository.LabelRepository
import vn.id.tozydev.tusu.domain.repository.SettingsRepository
import vn.id.tozydev.tusu.platform.AppInfo
import vn.id.tozydev.tusu.ui.component.AppMessages
import vn.id.tozydev.tusu.ui.component.UiMessage
import vn.id.tozydev.tusu.ui.format.toUiText

/** Every settings page reads and writes through this; a failed write is posted as a message. */
@ContributesIntoMap(AppScope::class)
@ViewModelKey(SettingsViewModel::class)
@Inject
class SettingsViewModel(
    private val settingsRepository: SettingsRepository,
    labelRepository: LabelRepository,
    appLockRepository: AppLockRepository,
    appInfo: AppInfo,
    private val appMessages: AppMessages,
) : ViewModel() {
    val uiState: StateFlow<SettingsUiState> =
        combine(
                settingsRepository.settings,
                labelRepository.observeLabels(),
                appLockRepository.config,
            ) { settings, labels, lock ->
                SettingsUiState(
                    settings = settings,
                    labelCount = labels.count { it.deletedAt == null },
                    versionName = appInfo.versionName,
                    isAppLockEnabled = lock.isEnabled,
                )
            }
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                SettingsUiState(versionName = appInfo.versionName),
            )

    fun onThemeModeChange(mode: ThemeMode) = update { it.copy(themeMode = mode) }

    /** Null follows the wallpaper colour. */
    fun onSeedColorChange(argb: Int?) = update { it.copy(seedColor = argb) }

    fun onLanguageChange(language: AppLanguage) = update { it.copy(language = language) }

    fun onTimeFormatChange(format: TimeFormat) = update { it.copy(timeFormat = format) }

    fun onDateFormatChange(format: DateFormat) = update { it.copy(dateFormat = format) }

    fun onLocationModeChange(mode: LocationMode) = update { it.copy(locationMode = mode) }

    fun onMediaQualityChange(quality: MediaQuality) = update { it.copy(mediaQuality = quality) }

    private fun update(transform: (AppSettings) -> AppSettings) {
        viewModelScope.launch {
            settingsRepository.update(transform).onFailure {
                appMessages.post(UiMessage(it.toUiText()))
            }
        }
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
