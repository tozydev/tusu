package vn.id.tozydev.tusu.domain.repository

import kotlinx.coroutines.flow.Flow
import vn.id.tozydev.tusu.domain.model.AppSettings

interface SettingsRepository {
    val settings: Flow<AppSettings>
}
