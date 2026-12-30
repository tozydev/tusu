package vn.id.tozydev.tusu.data.db.entry

import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import com.mohamedrejeb.richeditor.json.toJson
import com.mohamedrejeb.richeditor.model.RichTextState
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import vn.id.tozydev.tusu.domain.error.EntryError

class DeriveTextTest : FunSpec() {
    init {
        test("reads headings, lists and paragraphs of real editor JSON") {
            val state = RichTextState()
            state.setHtml("<h1>Đà Lạt</h1><ul><li>Bài học</li><li>Cà phê</li></ul>")

            deriveText(state.toJson()) shouldBe
                Ok(DerivedText("Đà Lạt\nBài học\nCà phê", "da lat\nbai hoc\nca phe"))
        }

        test("rejects bodies that are not readable rich text JSON") {
            listOf(
                    "",
                    "Đà Lạt",
                    "[]",
                    """{"v":3,"blocks":[]}""",
                    """{"v":1}""",
                    """{"v":1,"blocks":[{"type":"paragraph"}]}""",
                )
                .forEach { deriveText(it) shouldBe Err(EntryError.UnreadableBody) }
        }
    }
}
