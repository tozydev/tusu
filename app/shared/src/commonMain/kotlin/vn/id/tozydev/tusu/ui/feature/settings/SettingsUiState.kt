package vn.id.tozydev.tusu.ui.feature.settings

import vn.id.tozydev.tusu.domain.model.AppSettings

data class SettingsUiState(
    val settings: AppSettings = AppSettings(),
    /** Live labels, for the summary of the Labels row. */
    val labelCount: Int = 0,
    val versionName: String = "",
    val isAppLockEnabled: Boolean = false,
)
