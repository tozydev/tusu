package vn.id.tozydev.tusu.ui.feature.settings

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import vn.id.tozydev.tusu.domain.model.AppLockConfig
import vn.id.tozydev.tusu.ui.component.pin.PinStep
import vn.id.tozydev.tusu.ui.feature.lock.FakeAppLock
import vn.id.tozydev.tusu.ui.feature.lock.FakeAppLockRepository
import vn.id.tozydev.tusu.ui.message.AppMessages

@OptIn(ExperimentalCoroutinesApi::class)
private fun withViewModel(
    repository: FakeAppLockRepository = FakeAppLockRepository(),
    block: (PrivacyViewModel, FakeAppLockRepository) -> Unit,
) {
    Dispatchers.setMain(UnconfinedTestDispatcher())
    try {
        block(PrivacyViewModel(repository, FakeAppLock(), AppMessages()), repository)
    } finally {
        Dispatchers.resetMain()
    }
}

private fun PrivacyViewModel.type(pin: String) = pin.forEach(::onPinDigit)

class PrivacyViewModelTest :
    FunSpec(
        {
            test("turning the lock on asks for a new PIN twice and stores it") {
                withViewModel { vm, repo ->
                    vm.onLockToggle(true)
                    vm.uiState.value.pinFlow?.entry?.step shouldBe PinStep.NEW

                    vm.type("1234")
                    vm.uiState.value.pinFlow?.entry?.step shouldBe PinStep.CONFIRM
                    vm.type("1234")

                    vm.uiState.value.pinFlow shouldBe null
                    repo.pin shouldBe "1234"
                    repo.config.value.isEnabled shouldBe true
                }
            }

            test("a confirmation that differs starts the new PIN again") {
                withViewModel { vm, repo ->
                    vm.onLockToggle(true)
                    vm.type("1234")
                    vm.type("4321")

                    val flow = vm.uiState.value.pinFlow
                    flow?.entry?.step shouldBe PinStep.NEW
                    flow?.entry?.error shouldNotBe null
                    repo.pin shouldBe null
                }
            }

            test("turning the lock off needs the current PIN") {
                val repo = FakeAppLockRepository(AppLockConfig(isEnabled = true), pin = "2468")
                withViewModel(repo) { vm, _ ->
                    vm.onLockToggle(false)
                    vm.uiState.value.pinFlow?.entry?.step shouldBe PinStep.CURRENT

                    vm.type("0000")
                    vm.uiState.value.pinFlow?.entry?.error shouldNotBe null
                    repo.config.value.isEnabled shouldBe true

                    vm.type("2468")
                    vm.uiState.value.pinFlow shouldBe null
                    repo.config.value.isEnabled shouldBe false
                }
            }

            test("changing the PIN checks the current one, then sets the new one") {
                val repo = FakeAppLockRepository(AppLockConfig(isEnabled = true), pin = "2468")
                withViewModel(repo) { vm, _ ->
                    vm.onChangePin()
                    vm.type("2468")
                    vm.uiState.value.pinFlow?.entry?.step shouldBe PinStep.NEW
                    vm.type("1357")
                    vm.type("1357")

                    vm.uiState.value.pinFlow shouldBe null
                    repo.pin shouldBe "1357"
                }
            }

            test("cancelling leaves everything as it was") {
                withViewModel { vm, repo ->
                    vm.onLockToggle(true)
                    vm.type("12")
                    vm.onPinCancel()

                    vm.uiState.value.pinFlow shouldBe null
                    repo.config.value.isEnabled shouldBe false
                }
            }

            test("deleting removes the last digit") {
                withViewModel { vm, _ ->
                    vm.onLockToggle(true)
                    vm.type("12")
                    vm.onPinDelete()
                    vm.uiState.value.pinFlow?.entry?.entered shouldBe "1"
                }
            }
        },
    )
