package vn.id.tozydev.tusu.ui.feature.lock

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import kotlin.time.Clock
import kotlin.time.Instant
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import vn.id.tozydev.tusu.domain.error.AppLockError
import vn.id.tozydev.tusu.domain.error.Outcome
import vn.id.tozydev.tusu.domain.model.AppLockConfig

private class StepClock(var now: Instant = Instant.parse("2026-11-01T00:00:00Z")) : Clock {
    override fun now(): Instant = now
}

private class Fixture(config: AppLockConfig, appLock: FakeAppLock = FakeAppLock()) {
    val scope = TestScope(UnconfinedTestDispatcher())
    val clock = StepClock()
    val repository = FakeAppLockRepository(config, pin = "2468")
    val lock = appLock
    val gate = AppLockGate(repository, clock, scope)
    val viewModel = LockViewModel(repository, appLock, gate, clock)

    fun type(pin: String) = pin.forEach(viewModel::onDigit)
}

@OptIn(ExperimentalCoroutinesApi::class)
private fun withFixture(
    config: AppLockConfig = AppLockConfig(isEnabled = true),
    appLock: FakeAppLock = FakeAppLock(),
    block: Fixture.() -> Unit,
) {
    Dispatchers.setMain(UnconfinedTestDispatcher())
    val fixture = Fixture(config, appLock)
    try {
        fixture.block()
    } finally {
        fixture.scope.cancel()
        Dispatchers.resetMain()
    }
}

class LockViewModelTest :
    FunSpec(
        {
            test("the right PIN unlocks the app") {
                withFixture {
                    type("2468")
                    gate.isLocked.value shouldBe false
                    viewModel.uiState.value.pin shouldBe ""
                }
            }

            test("a wrong PIN is cleared and marked, and the app stays locked") {
                withFixture {
                    type("1111")
                    gate.isLocked.value shouldBe true
                    viewModel.uiState.value.isWrong shouldBe true
                    viewModel.uiState.value.pin shouldBe ""

                    viewModel.onDigit('2')
                    viewModel.uiState.value.isWrong shouldBe false
                }
            }

            test("too many wrong PINs pause the tries for a while") {
                withFixture {
                    repeat(MAX_ATTEMPTS) { type("0000") }
                    viewModel.uiState.value.blockedUntil shouldNotBe null

                    type("2468")
                    gate.isLocked.value shouldBe true

                    clock.now += BLOCK_FOR
                    type("2468")
                    gate.isLocked.value shouldBe false
                }
            }

            test("biometrics are offered only when chosen and available") {
                withFixture(AppLockConfig(isEnabled = true, useBiometrics = true)) {
                    viewModel.uiState.value.canUseBiometrics shouldBe true
                }
                withFixture(
                    AppLockConfig(isEnabled = true, useBiometrics = true),
                    FakeAppLock(available = false),
                ) {
                    viewModel.uiState.value.canUseBiometrics shouldBe false
                }
                withFixture(AppLockConfig(isEnabled = true, useBiometrics = false)) {
                    viewModel.uiState.value.canUseBiometrics shouldBe false
                }
            }

            test("a successful prompt unlocks; a cancelled one shows nothing") {
                withFixture(AppLockConfig(isEnabled = true, useBiometrics = true)) {
                    lock.result = Outcome.Failure(AppLockError.Cancelled)
                    viewModel.onBiometric()
                    gate.isLocked.value shouldBe true
                    viewModel.uiState.value.message shouldBe null

                    lock.result = Outcome.Failure(AppLockError.Failed)
                    viewModel.onBiometric()
                    viewModel.uiState.value.message shouldNotBe null

                    lock.result = Outcome.Success(Unit)
                    viewModel.onBiometric()
                    gate.isLocked.value shouldBe false
                }
            }
        },
    )
