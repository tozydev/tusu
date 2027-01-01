package vn.id.tozydev.tusu.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import com.github.michaelbull.result.Result
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.io.IOException
import vn.id.tozydev.tusu.domain.error.SettingsError
import vn.id.tozydev.tusu.domain.model.AppSettings
import vn.id.tozydev.tusu.domain.repository.SettingsRepository

private val logger = KotlinLogging.logger {}

private val OnboardingCompleted = booleanPreferencesKey("onboarding_completed")

@ContributesBinding(AppScope::class)
@SingleIn(AppScope::class)
@Inject
class SettingsRepositoryImpl(private val dataStore: DataStore<Preferences>) : SettingsRepository {
    override val settings: Flow<AppSettings> =
        dataStore.data
            .catch { e ->
                if (e !is IOException) throw e
                logger.error(e) { "Settings read failed" }
                emit(emptyPreferences())
            }
            .map { AppSettings(isOnboardingCompleted = it[OnboardingCompleted] ?: false) }

    override suspend fun completeOnboarding(): Result<Unit, SettingsError> =
        try {
            dataStore.edit { it[OnboardingCompleted] = true }
            Ok(Unit)
        } catch (e: IOException) {
            logger.error(e) { "Settings write failed" }
            Err(SettingsError.StorageFailed)
        }
}
