package vn.id.tozydev.tusu.domain.repository

import com.github.michaelbull.result.Result
import kotlinx.coroutines.flow.Flow
import vn.id.tozydev.tusu.domain.error.SettingsError
import vn.id.tozydev.tusu.domain.model.AppSettings

interface SettingsRepository {
    val settings: Flow<AppSettings>

    suspend fun completeOnboarding(): Result<Unit, SettingsError>
}
