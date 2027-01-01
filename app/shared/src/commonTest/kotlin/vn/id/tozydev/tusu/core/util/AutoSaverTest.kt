package vn.id.tozydev.tusu.core.util

import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import com.github.michaelbull.result.Result
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest

@OptIn(ExperimentalCoroutinesApi::class)
class AutoSaverTest : FunSpec() {
    private val saved = mutableListOf<String>()
    private var result: Result<Unit, String> = Ok(Unit)
    private var saveTakes = 0.seconds

    private fun TestScope.saver(): AutoSaver<String, String> =
        AutoSaver(backgroundScope) { value ->
            delay(saveTakes)
            saved += value
            result
        }

    init {
        beforeTest {
            saved.clear()
            result = Ok(Unit)
            saveTakes = 0.seconds
        }

        test("saves only the last value once the debounce has passed") {
            runTest {
                val saver = saver()
                saver.submit("a")
                advanceTimeBy(499)
                saver.submit("ab")
                advanceTimeBy(499)
                saved.shouldBeEmpty()

                advanceTimeBy(2)
                saved.shouldContainExactly("ab")
                saver.state.value shouldBe SaveState.Saved
            }
        }

        test("saves during typing that never pauses for the debounce") {
            runTest {
                val saver = saver()
                repeat(60) {
                    saver.submit("$it")
                    advanceTimeBy(100)
                }

                saved.size shouldBe 1
            }
        }

        test("flush saves the pending value at once") {
            runTest {
                val saver = saver()
                saver.submit("a")
                saver.flush()
                runCurrent()

                saved.shouldContainExactly("a")
            }
        }

        test("keeps a failed value and saves it again on retry") {
            runTest {
                val saver = saver()
                result = Err("disk full")
                saver.submit("a")
                saver.awaitIdle()
                saver.state.value shouldBe SaveState.Failed("disk full")

                // Neither of these retries a failed value.
                saver.flush()
                saver.awaitIdle()
                saved.shouldContainExactly("a")

                result = Ok(Unit)
                saver.retry()
                runCurrent()
                saved.shouldContainExactly("a", "a")
                saver.state.value shouldBe SaveState.Saved
            }
        }

        test("awaitIdle returns after the running and the pending saves") {
            runTest {
                val saver = saver()
                saveTakes = 1.seconds
                saver.submit("a")
                advanceTimeBy(600)
                saver.submit("ab")
                saver.awaitIdle()

                saved.shouldContainExactly("a", "ab")
                saver.state.value shouldBe SaveState.Saved
            }
        }

        test("does not report saved while a newer value is queued") {
            runTest {
                val saver = saver()
                saveTakes = 1.seconds
                val states = mutableListOf<SaveState<String>>()
                backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
                    saver.state.collect { states += it }
                }
                saver.submit("a")
                advanceTimeBy(600)
                saver.submit("ab")
                advanceTimeBy(5_000)

                states.count { it == SaveState.Saved } shouldBe 1
                saved.shouldContainExactly("a", "ab")
            }
        }
    }
}
