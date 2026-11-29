package vn.id.tozydev.tusu.ui.feature.labels

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class LabelOrderTest :
    FunSpec(
        {
            test("an item moves down and the ones it passes move up") {
                listOf("a", "b", "c", "d").moved(0, 2) shouldBe listOf("b", "c", "a", "d")
            }

            test("an item moves up") {
                listOf("a", "b", "c").moved(2, 0) shouldBe listOf("c", "a", "b")
            }

            test("a move outside the list changes nothing") {
                listOf("a", "b").moved(1, 2) shouldBe listOf("a", "b")
                listOf("a", "b").moved(-1, 0) shouldBe listOf("a", "b")
            }
        },
    )
