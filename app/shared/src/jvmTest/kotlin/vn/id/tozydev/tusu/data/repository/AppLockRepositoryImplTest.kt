package vn.id.tozydev.tusu.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldNotContain
import kotlin.uuid.Uuid
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import okio.FileSystem
import okio.Path
import vn.id.tozydev.tusu.domain.error.Outcome
import vn.id.tozydev.tusu.domain.model.AppLockConfig
import vn.id.tozydev.tusu.platform.Pbkdf2PinHasher

class AppLockRepositoryImplTest :
    FunSpec(
        {
            val storeScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
            val tempDirectories = mutableListOf<Path>()

            fun newStore(): Pair<DataStore<Preferences>, Path> {
                val dir = FileSystem.SYSTEM_TEMPORARY_DIRECTORY / "tusu-lock-${Uuid.random()}"
                FileSystem.SYSTEM.createDirectories(dir)
                tempDirectories += dir
                val file = dir / "settings.preferences_pb"
                return PreferenceDataStoreFactory.createWithPath(scope = storeScope) { file } to
                    file
            }

            afterSpec {
                tempDirectories.forEach { FileSystem.SYSTEM.deleteRecursively(it) }
                storeScope.cancel()
            }

            test("the lock starts off and no PIN is accepted") {
                val repo = AppLockRepositoryImpl(newStore().first, Pbkdf2PinHasher())

                repo.config.first() shouldBe AppLockConfig()
                repo.verifyPin("1234") shouldBe false
            }

            test("setting a PIN turns the lock on and only that PIN verifies") {
                val repo = AppLockRepositoryImpl(newStore().first, Pbkdf2PinHasher())

                repo.setPin("2468") shouldBe Outcome.Success(Unit)

                repo.config.first().isEnabled shouldBe true
                repo.verifyPin("2468") shouldBe true
                repo.verifyPin("2469") shouldBe false
            }

            test("changing the PIN forgets the old one") {
                val repo = AppLockRepositoryImpl(newStore().first, Pbkdf2PinHasher())
                repo.setPin("1111")

                repo.setPin("2222")

                repo.verifyPin("1111") shouldBe false
                repo.verifyPin("2222") shouldBe true
            }

            test("disabling forgets the PIN and the biometric choice") {
                val repo = AppLockRepositoryImpl(newStore().first, Pbkdf2PinHasher())
                repo.setPin("1357")
                repo.setUseBiometrics(true)

                repo.disable() shouldBe Outcome.Success(Unit)

                repo.config.first() shouldBe AppLockConfig()
                repo.verifyPin("1357") shouldBe false
            }

            test("biometrics can be switched while the lock is on") {
                val repo = AppLockRepositoryImpl(newStore().first, Pbkdf2PinHasher())
                repo.setPin("1357")

                repo.setUseBiometrics(true)
                repo.config.first() shouldBe AppLockConfig(isEnabled = true, useBiometrics = true)
                repo.setUseBiometrics(false)
                repo.config.first() shouldBe AppLockConfig(isEnabled = true, useBiometrics = false)
            }

            test("the PIN itself never reaches the file") {
                val (store, file) = newStore()
                val repo = AppLockRepositoryImpl(store, Pbkdf2PinHasher())

                repo.setPin("9753")

                FileSystem.SYSTEM.read(file) { readByteArray().decodeToString() } shouldNotContain
                    "9753"
            }
        },
    )
