package vn.id.tozydev.tusu.ui.feature.timeline.component

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class PhotoGridLayoutTest :
    FunSpec(
        {
            test("no photo shows no grid") { photoGridLayout(0) shouldBe null }

            test("one photo fills the card") { photoGridLayout(1) shouldBe PhotoGridLayout.Single }

            test("two photos sit side by side") { photoGridLayout(2) shouldBe PhotoGridLayout.Pair }

            test("three photos are one large and two stacked, with nothing hidden") {
                photoGridLayout(3) shouldBe PhotoGridLayout.Mosaic(hidden = 0)
            }

            test("from four photos the last stacked cell counts the rest") {
                photoGridLayout(4) shouldBe PhotoGridLayout.Mosaic(hidden = 1)
                photoGridLayout(8) shouldBe PhotoGridLayout.Mosaic(hidden = 5)
            }

            test("an album of photos alone shows five cells from five photos on") {
                photoGridLayout(4, album = true) shouldBe PhotoGridLayout.Mosaic(hidden = 1)
                photoGridLayout(5, album = true) shouldBe PhotoGridLayout.Album(hidden = 0)
                photoGridLayout(12, album = true) shouldBe PhotoGridLayout.Album(hidden = 7)
            }
        },
    )
