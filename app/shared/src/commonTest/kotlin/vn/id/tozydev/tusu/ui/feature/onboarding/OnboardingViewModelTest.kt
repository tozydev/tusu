package vn.id.tozydev.tusu.ui.feature.onboarding

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import vn.id.tozydev.tusu.domain.error.PermissionError
import vn.id.tozydev.tusu.domain.model.AppPermission
import vn.id.tozydev.tusu.domain.model.LocationMode
import vn.id.tozydev.tusu.ui.component.pin.PinStep
import vn.id.tozydev.tusu.ui.feature.composer.FakeSettingsRepository
import vn.id.tozydev.tusu.ui.feature.lock.FakeAppLock
import vn.id.tozydev.tusu.ui.feature.lock.FakeAppLockRepository
import vn.id.tozydev.tusu.ui.message.AppMessages

private class Fixture(biometrics: Boolean) {
    val settings = FakeSettingsRepository()
    val lock = FakeAppLockRepository()
    val viewModel = OnboardingViewModel(settings, lock, FakeAppLock(biometrics), AppMessages())
}

@OptIn(ExperimentalCoroutinesApi::class)
private fun withFixture(biometrics: Boolean = false, block: Fixture.() -> Unit) {
    Dispatchers.setMain(UnconfinedTestDispatcher())
    try {
        Fixture(biometrics).block()
    } finally {
        Dispatchers.resetMain()
    }
}

private fun OnboardingViewModel.type(pin: String) = pin.forEach(::onPinDigit)

class OnboardingViewModelTest :
    FunSpec(
        {
            test("next and back walk the pages and stop at both ends") {
                withFixture {
                    viewModel.onBack() shouldBe false
                    repeat(5) { viewModel.onNext() }
                    viewModel.uiState.value.step shouldBe OnboardingStep.PROMPT

                    viewModel.onBack() shouldBe true
                    viewModel.uiState.value.step shouldBe OnboardingStep.PRIVACY
                }
            }

            test("the location switch writes the location setting") {
                withFixture {
                    viewModel.uiState.value.isLocationOn shouldBe true

                    viewModel.onLocationToggle(false)
                    settings.state.value.locationMode shouldBe LocationMode.OFF
                    viewModel.uiState.value.isLocationOn shouldBe false

                    viewModel.onLocationToggle(true)
                    settings.state.value.locationMode shouldBe LocationMode.ALWAYS
                }
            }

            test("a refused location permission turns the location off") {
                withFixture {
                    viewModel.onLocationPermissionResult(
                        PermissionError.Denied(AppPermission.LOCATION),
                        openSettings = {},
                    )
                    settings.state.value.locationMode shouldBe LocationMode.OFF
                }
            }

            test("a granted location permission keeps the setting") {
                withFixture {
                    viewModel.onLocationPermissionResult(null, openSettings = {})
                    settings.state.value.locationMode shouldBe LocationMode.ALWAYS
                }
            }

            test("turning the lock on asks for a PIN twice, then stores it with biometrics") {
                withFixture(biometrics = true) {
                    viewModel.onLockToggle(true)
                    viewModel.uiState.value.pinSetup?.step shouldBe PinStep.NEW

                    viewModel.type("1234")
                    viewModel.uiState.value.pinSetup?.step shouldBe PinStep.CONFIRM
                    viewModel.type("1234")

                    viewModel.uiState.value.pinSetup shouldBe null
                    lock.pin shouldBe "1234"
                    lock.config.value.isEnabled shouldBe true
                    lock.config.value.useBiometrics shouldBe true
                    viewModel.uiState.value.isLockOn shouldBe true
                }
            }

            test("without biometrics the lock only uses the PIN") {
                withFixture(biometrics = false) {
                    viewModel.onLockToggle(true)
                    viewModel.type("1234")
                    viewModel.type("1234")

                    lock.config.value.isEnabled shouldBe true
                    lock.config.value.useBiometrics shouldBe false
                }
            }

            test("a confirmation that differs starts the PIN again") {
                withFixture {
                    viewModel.onLockToggle(true)
                    viewModel.type("1234")
                    viewModel.type("4321")

                    val setup = viewModel.uiState.value.pinSetup
                    setup?.step shouldBe PinStep.NEW
                    setup?.error shouldNotBe null
                    lock.pin shouldBe null
                }
            }

            test("cancelling the PIN leaves the lock off") {
                withFixture {
                    viewModel.onLockToggle(true)
                    viewModel.type("12")
                    viewModel.onPinCancel()

                    viewModel.uiState.value.pinSetup shouldBe null
                    lock.config.value.isEnabled shouldBe false
                }
            }

            test("turning the lock off again disables it") {
                withFixture {
                    viewModel.onLockToggle(true)
                    viewModel.type("1234")
                    viewModel.type("1234")
                    viewModel.onLockToggle(false)

                    lock.config.value.isEnabled shouldBe false
                    viewModel.uiState.value.isLockOn shouldBe false
                }
            }

            test("finishing marks onboarding as completed") {
                withFixture {
                    viewModel.onFinish()
                    settings.state.value.isOnboardingCompleted shouldBe true
                    viewModel.uiState.value.isFinishing shouldBe false
                }
            }
        },
    )
