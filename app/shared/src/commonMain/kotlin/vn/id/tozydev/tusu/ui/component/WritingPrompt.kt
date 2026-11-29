package vn.id.tozydev.tusu.ui.component

import kotlinx.serialization.Serializable
import org.jetbrains.compose.resources.StringResource
import vn.id.tozydev.tusu.generated.resources.Res
import vn.id.tozydev.tusu.generated.resources.writing_prompt_day
import vn.id.tozydev.tusu.generated.resources.writing_prompt_grateful
import vn.id.tozydev.tusu.generated.resources.writing_prompt_on_mind
import vn.id.tozydev.tusu.generated.resources.writing_prompt_small_win

/** A question that helps start an entry; picked in onboarding and shown empty in the composer. */
@Serializable
enum class WritingPrompt(val emoji: String) {
    DAY("🌤️"),
    GRATEFUL("🙏"),
    SMALL_WIN("🏆"),
    ON_MIND("💭"),
}

val WritingPrompt.text: StringResource
    get() =
        when (this) {
            WritingPrompt.DAY -> Res.string.writing_prompt_day
            WritingPrompt.GRATEFUL -> Res.string.writing_prompt_grateful
            WritingPrompt.SMALL_WIN -> Res.string.writing_prompt_small_win
            WritingPrompt.ON_MIND -> Res.string.writing_prompt_on_mind
        }
