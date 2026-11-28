package vn.id.tozydev.tusu.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.core.IOException
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlin.io.encoding.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import vn.id.tozydev.tusu.domain.error.Outcome
import vn.id.tozydev.tusu.domain.error.SettingsError
import vn.id.tozydev.tusu.domain.model.AppLockConfig
import vn.id.tozydev.tusu.domain.repository.AppLockRepository
import vn.id.tozydev.tusu.platform.PinHasher

private val logger = KotlinLogging.logger {}

// On-disk names in the settings file; renaming one turns the lock off for existing users.
private val ENABLED = booleanPreferencesKey("app_lock_enabled")
private val USE_BIOMETRICS = booleanPreferencesKey("app_lock_biometrics")
private val PIN_HASH = stringPreferencesKey("app_lock_pin_hash")
private val PIN_SALT = stringPreferencesKey("app_lock_pin_salt")

@ContributesBinding(AppScope::class)
@SingleIn(AppScope::class)
@Inject
class AppLockRepositoryImpl(
    private val dataStore: DataStore<Preferences>,
    private val hasher: PinHasher,
) : AppLockRepository {
    override val config: Flow<AppLockConfig> =
        dataStore.data
            .map { prefs ->
                val enabled = prefs[ENABLED] == true && prefs[PIN_HASH] != null
                AppLockConfig(
                    isEnabled = enabled,
                    useBiometrics = enabled && prefs[USE_BIOMETRICS] == true,
                )
            }
            // An unreadable file would leave the app on a lock screen it can never open, since
            // the PIN cannot be read either; the app stays usable and writes still report errors.
            .catch { e ->
                if (e !is IOException) throw e
                logger.warn(e) { "Could not read the app lock settings" }
                emit(AppLockConfig())
            }
            .distinctUntilChanged()

    override suspend fun setPin(pin: String): Outcome<Unit, SettingsError> {
        // Hashing is slow on purpose, so it stays off the caller's thread.
        val (salt, hash) =
            withContext(Dispatchers.Default) {
                val salt = hasher.newSalt()
                salt to hasher.hash(pin, salt)
            }
        return write {
            it[PIN_SALT] = Base64.encode(salt)
            it[PIN_HASH] = Base64.encode(hash)
            it[ENABLED] = true
        }
    }

    override suspend fun disable(): Outcome<Unit, SettingsError> = write {
        it.remove(PIN_HASH)
        it.remove(PIN_SALT)
        it[ENABLED] = false
        it[USE_BIOMETRICS] = false
    }

    override suspend fun setUseBiometrics(enabled: Boolean): Outcome<Unit, SettingsError> = write {
        it[USE_BIOMETRICS] = enabled
    }

    override suspend fun verifyPin(pin: String): Boolean {
        val prefs =
            try {
                dataStore.data.first()
            } catch (e: IOException) {
                logger.warn(e) { "Could not read the app lock PIN" }
                return false
            }
        val salt = prefs[PIN_SALT]?.let(Base64::decode) ?: return false
        val expected = prefs[PIN_HASH]?.let(Base64::decode) ?: return false
        val actual = withContext(Dispatchers.Default) { hasher.hash(pin, salt) }
        return constantTimeEquals(expected, actual)
    }

    private suspend fun write(block: (MutablePreferences) -> Unit): Outcome<Unit, SettingsError> =
        try {
            dataStore.edit(block)
            Outcome.Success(Unit)
        } catch (e: IOException) {
            logger.warn(e) { "Could not write the app lock settings" }
            Outcome.Failure(SettingsError.StorageFailed)
        }
}

/** Compares every byte, so the time taken does not tell how much of a guess was right. */
private fun constantTimeEquals(a: ByteArray, b: ByteArray): Boolean {
    if (a.size != b.size) return false
    var diff = 0
    for (i in a.indices) diff = diff or (a[i].toInt() xor b[i].toInt())
    return diff == 0
}
