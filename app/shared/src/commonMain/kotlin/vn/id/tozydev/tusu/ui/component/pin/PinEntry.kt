package vn.id.tozydev.tusu.ui.component.pin

import vn.id.tozydev.tusu.domain.model.PIN_LENGTH
import vn.id.tozydev.tusu.generated.resources.Res
import vn.id.tozydev.tusu.generated.resources.pin_mismatch
import vn.id.tozydev.tusu.ui.format.UiText

/**
 * What a [PinDialog] shows: the digits typed at [step] and, while confirming, the new PIN they must
 * match. [type] decides what a finished PIN means, so every screen that asks for one behaves alike.
 */
data class PinEntry(
    val step: PinStep,
    val entered: String = "",
    /** The new PIN typed at [PinStep.NEW], waiting to be confirmed. */
    val newPin: String? = null,
    val error: UiText? = null,
    val isWorking: Boolean = false,
) {
    /** Takes one digit; a full PIN moves to the next step or comes back for the caller to use. */
    fun type(digit: Char): Result {
        if (isWorking || entered.length >= PIN_LENGTH) return Result.Ignored
        val typed = entered + digit
        if (typed.length < PIN_LENGTH) return Result.Typing(copy(entered = typed, error = null))
        return when (step) {
            PinStep.CURRENT -> Result.CheckCurrent(typed)
            PinStep.NEW -> Result.Typing(PinEntry(PinStep.CONFIRM, newPin = typed))
            PinStep.CONFIRM ->
                if (typed == newPin) Result.Confirmed(typed) else Result.Typing(mismatch())
        }
    }

    fun deleted(): PinEntry = copy(entered = entered.dropLast(1))

    /** Back to choosing a new PIN, since the confirmation did not match. */
    fun mismatch(): PinEntry = PinEntry(PinStep.NEW, error = UiText.of(Res.string.pin_mismatch))

    sealed interface Result {
        /** Busy or already full; nothing changed. */
        data object Ignored : Result

        /** Still typing, or moved on to the next step. */
        data class Typing(val entry: PinEntry) : Result

        /** The current PIN is complete and must be checked. */
        data class CheckCurrent(val pin: String) : Result

        /** The new PIN was typed twice and matches. */
        data class Confirmed(val pin: String) : Result
    }
}
