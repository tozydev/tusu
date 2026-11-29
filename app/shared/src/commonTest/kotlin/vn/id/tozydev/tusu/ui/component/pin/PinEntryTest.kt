package vn.id.tozydev.tusu.ui.component.pin

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

private fun PinEntry.typeAll(digits: String): PinEntry.Result {
    var entry = this
    var result: PinEntry.Result = PinEntry.Result.Typing(entry)
    for (digit in digits) {
        result = entry.type(digit)
        entry = (result as? PinEntry.Result.Typing)?.entry ?: return result
    }
    return result
}

class PinEntryTest :
    FunSpec(
        {
            test("digits are collected until the PIN is complete") {
                val result = PinEntry(PinStep.NEW).typeAll("12")
                result.shouldBeInstanceOf<PinEntry.Result.Typing>().entry.entered shouldBe "12"
            }

            test("a new PIN asks for itself again") {
                val result = PinEntry(PinStep.NEW).typeAll("1234")
                val next = result.shouldBeInstanceOf<PinEntry.Result.Typing>().entry
                next.step shouldBe PinStep.CONFIRM
                next.entered shouldBe ""
                next.newPin shouldBe "1234"
            }

            test("the same PIN twice is confirmed") {
                val confirm = PinEntry(PinStep.CONFIRM, newPin = "1234")
                confirm.typeAll("1234").shouldBeInstanceOf<PinEntry.Result.Confirmed>().pin shouldBe
                    "1234"
            }

            test("a different PIN starts over at a new PIN, with an error") {
                val confirm = PinEntry(PinStep.CONFIRM, newPin = "1234")
                val next =
                    confirm.typeAll("4321").shouldBeInstanceOf<PinEntry.Result.Typing>().entry
                next.step shouldBe PinStep.NEW
                next.newPin shouldBe null
                next.error.shouldNotBeNull()
            }

            test("the current PIN is handed over for checking") {
                PinEntry(PinStep.CURRENT)
                    .typeAll("0000")
                    .shouldBeInstanceOf<PinEntry.Result.CheckCurrent>()
                    .pin shouldBe "0000"
            }

            test("typing clears the error, and nothing is taken while working") {
                val withError =
                    PinEntry(PinStep.NEW, error = PinEntry(PinStep.NEW).mismatch().error)
                withError
                    .type('1')
                    .shouldBeInstanceOf<PinEntry.Result.Typing>()
                    .entry
                    .error shouldBe null
                PinEntry(PinStep.NEW, isWorking = true).type('1') shouldBe PinEntry.Result.Ignored
            }

            test("delete removes the last digit") {
                PinEntry(PinStep.NEW, entered = "12").deleted().entered shouldBe "1"
            }
        },
    )
