package vn.id.tozydev.tusu.ui.feature.timeline.component

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private fun layout(
    text: Boolean = false,
    emoji: Boolean = false,
    photos: Int = 0,
    voices: Int = 0,
    labels: Int = 0,
) = entryCardLayout(text, emoji, photos, voices, labels)

class EntryCardLayoutTest :
    FunSpec(
        {
            test("photos with nothing else fill the card") {
                layout(photos = 1) shouldBe EntryCardLayout.Photos
                layout(photos = 12, emoji = true) shouldBe EntryCardLayout.Photos
            }

            test("photos with text, a voice note or labels stay in a full card") {
                layout(photos = 3, text = true) shouldBe EntryCardLayout.Standard
                layout(photos = 1, voices = 1) shouldBe EntryCardLayout.Standard
                layout(photos = 1, labels = 1) shouldBe EntryCardLayout.Standard
            }

            test("text or a voice note without emoji, photos or labels is compact") {
                layout(text = true) shouldBe EntryCardLayout.Compact
                layout(voices = 1) shouldBe EntryCardLayout.Compact
                layout(text = true, voices = 1) shouldBe EntryCardLayout.Compact
            }

            test("an emoji or labels make a full card") {
                layout(text = true, emoji = true) shouldBe EntryCardLayout.Standard
                layout(text = true, labels = 2) shouldBe EntryCardLayout.Standard
            }
        },
    )
