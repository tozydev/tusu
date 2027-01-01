package vn.id.tozydev.tusu.ui.composer

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class CloseDecisionTest : FunSpec() {
    init {
        test("keeps a page that has content") {
            decideOnClose(isEmpty = false, isNew = true, isStored = true) shouldBe
                CloseDecision.Keep
        }

        test("writes nothing for a new page that was never saved") {
            decideOnClose(isEmpty = true, isNew = true, isStored = false) shouldBe
                CloseDecision.Keep
        }

        test("deletes a new page that was saved and then emptied") {
            decideOnClose(isEmpty = true, isNew = true, isStored = true) shouldBe
                CloseDecision.DeletePermanently
        }

        test("keeps an older page that was emptied") {
            decideOnClose(isEmpty = true, isNew = false, isStored = true) shouldBe
                CloseDecision.Keep
        }
    }
}
