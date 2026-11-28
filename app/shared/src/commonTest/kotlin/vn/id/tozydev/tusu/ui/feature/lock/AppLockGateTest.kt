package vn.id.tozydev.tusu.ui.feature.lock

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlin.time.Clock
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import vn.id.tozydev.tusu.domain.model.AppLockConfig

private class MovableClock(var now: Instant) : Clock {
    override fun now(): Instant = now
}

@OptIn(ExperimentalCoroutinesApi::class)
private fun gate(
    config: AppLockConfig,
    block: (AppLockGate, FakeAppLockRepository, MovableClock) -> Unit,
) {
    val scope = TestScope(UnconfinedTestDispatcher())
    val repo = FakeAppLockRepository(config)
    val clock = MovableClock(Instant.parse("2026-11-01T00:00:00Z"))
    try {
        block(AppLockGate(repo, clock, scope), repo, clock)
    } finally {
        scope.cancel()
    }
}

private val ON = AppLockConfig(isEnabled = true)

class AppLockGateTest :
    FunSpec(
        {
            test("an enabled lock covers the app at start until it is unlocked") {
                gate(ON) { gate, _, _ ->
                    gate.isLocked.value shouldBe true
                    gate.onUnlocked()
                    gate.isLocked.value shouldBe false
                }
            }

            test("a disabled lock never covers the app") {
                gate(AppLockConfig()) { gate, _, _ -> gate.isLocked.value shouldBe false }
            }

            test("turning the lock on from settings does not lock the open app") {
                gate(AppLockConfig()) { gate, repo, _ ->
                    repo.config.value = ON
                    gate.isLocked.value shouldBe false
                }
            }

            test("a short trip to the background, such as the camera, keeps the app open") {
                gate(ON) { gate, _, clock ->
                    gate.onUnlocked()
                    gate.onBackground()
                    clock.now += 10.seconds
                    gate.onForeground()
                    gate.isLocked.value shouldBe false
                }
            }

            test("coming back after a while in the background locks again") {
                gate(ON) { gate, _, clock ->
                    gate.onUnlocked()
                    gate.onBackground()
                    clock.now += 30.seconds
                    gate.onForeground()
                    gate.isLocked.value shouldBe true
                }
            }

            test("coming to the foreground without leaving it changes nothing") {
                gate(ON) { gate, _, _ ->
                    gate.onUnlocked()
                    gate.onForeground()
                    gate.isLocked.value shouldBe false
                }
            }
        },
    )
