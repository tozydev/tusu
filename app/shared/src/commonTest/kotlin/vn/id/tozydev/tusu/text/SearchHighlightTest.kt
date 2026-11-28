package vn.id.tozydev.tusu.text

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe

class SearchHighlightTest :
    FunSpec(
        {
            test("a query without diacritics marks the accented words of the text") {
                val text = "Sáng nay đi bộ quanh công viên"
                highlightRanges(text, "cong vien").map { text.substring(it) } shouldBe
                    listOf("công", "viên")
            }

            test("đ in the text matches d in the query and the other way round") {
                highlightRanges("Đà Lạt", "da").map { "Đà Lạt".substring(it) } shouldBe listOf("Đà")
                highlightRanges("Da Lat", "đà").map { "Da Lat".substring(it) } shouldBe listOf("Da")
            }

            test("every occurrence is marked and the case is ignored") {
                val text = "Mẹ gọi. Gọi lại cho mẹ."
                highlightRanges(text, "me").map { text.substring(it) } shouldBe listOf("Mẹ", "mẹ")
            }

            test("overlapping and touching matches merge into one range") {
                val text = "aaaa"
                highlightRanges(text, "aa a") shouldBe listOf(0..3)
            }

            test("combining marks of decomposed text stay inside the marked range") {
                // "hoc" with a dot below written as o + U+0323.
                val text = "học xong"
                highlightRanges(text, "hoc").map { text.substring(it) } shouldBe listOf("học")
            }

            test("a blank or punctuation-only query marks nothing") {
                highlightRanges("Hello", "  ").shouldBeEmpty()
                highlightRanges("Hello", "!!").shouldBeEmpty()
            }
        },
    )
