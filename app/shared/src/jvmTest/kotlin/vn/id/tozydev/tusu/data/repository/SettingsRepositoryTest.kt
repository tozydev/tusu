package vn.id.tozydev.tusu.data.repository

import com.github.michaelbull.result.Ok
import io.kotest.core.spec.style.FunSpec
import io.kotest.engine.spec.tempdir
import io.kotest.matchers.shouldBe
import java.io.File
import kotlinx.coroutines.flow.first
import kotlinx.io.files.Path
import vn.id.tozydev.tusu.core.di.DataBindings

class SettingsRepositoryTest : FunSpec() {
    init {
        test("remembers that onboarding was completed") {
            val appDir = tempdir("tusu-settings")
            val repository =
                SettingsRepositoryImpl(
                    DataBindings.provideSettingsDataStore(Path(appDir.absolutePath)),
                )

            repository.settings.first().isOnboardingCompleted shouldBe false
            repository.completeOnboarding() shouldBe Ok(Unit)

            repository.settings.first().isOnboardingCompleted shouldBe true
            File(appDir, "settings.preferences_pb").exists() shouldBe true
        }
    }
}
