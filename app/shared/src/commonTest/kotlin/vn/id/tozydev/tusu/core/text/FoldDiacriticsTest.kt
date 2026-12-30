package vn.id.tozydev.tusu.core.text

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class FoldDiacriticsTest : FunSpec() {
    init {
        test("folds precomposed Vietnamese letters including đ") {
            foldDiacritics("Đà Lạt, Bài học ở Huế: ưỡn ỵ") shouldBe "da lat, bai hoc o hue: uon y"
        }

        test("folds decomposed input the same way") {
            foldDiacritics("Đa\u0300 La\u0323t ho\u031B\u0309") shouldBe "da lat ho"
        }

        test("keeps digits, emoji and non Latin text") {
            foldDiacritics("2026 🌄 日本") shouldBe "2026 🌄 日本"
        }
    }
}
