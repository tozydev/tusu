package vn.id.tozydev.tusu.ui.feature.search

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlin.uuid.Uuid
import vn.id.tozydev.tusu.domain.model.EntryFilter
import vn.id.tozydev.tusu.domain.model.MediaType

class SearchSelectionTest :
    FunSpec(
        {
            test("nothing picked is idle and searches nothing") {
                SearchSelection().isIdle shouldBe true
                SearchSelection(query = "   ").isIdle shouldBe true
            }

            test("toggling a chip twice removes it again") {
                val group = Uuid.random()
                val label = Uuid.random()
                val once =
                    SearchSelection()
                        .toggleKind(SearchKind.PHOTO)
                        .toggleLabel(group, label)
                        .toggleEmoji("🌿")

                once.isIdle shouldBe false
                once
                    .toggleKind(SearchKind.PHOTO)
                    .toggleLabel(group, label)
                    .toggleEmoji("🌿")
                    .isIdle shouldBe true
            }

            test("labels of one group are kept together and groups stay apart") {
                val people = Uuid.random()
                val mom = Uuid.random()
                val lan = Uuid.random()
                val kind = Uuid.random()
                val memory = Uuid.random()
                val selection =
                    SearchSelection()
                        .toggleLabel(people, mom)
                        .toggleLabel(people, lan)
                        .toggleLabel(kind, memory)
                        .toggleLabel(null, memory)

                selection.toFilter().labelIdsByGroup shouldBe
                    mapOf(people to setOf(mom, lan), kind to setOf(memory), null to setOf(memory))
            }

            test("media kinds become media types and the location flag") {
                val filter =
                    SearchSelection(query = " cà phê ")
                        .toggleKind(SearchKind.PHOTO)
                        .toggleKind(SearchKind.VOICE)
                        .toggleKind(SearchKind.PLACE)
                        .toFilter()

                filter shouldBe
                    EntryFilter(
                        query = "cà phê",
                        mediaTypes = setOf(MediaType.PHOTO, MediaType.AUDIO),
                        hasLocation = true,
                    )
            }

            test("clearing keeps nothing") {
                SearchSelection(query = "x").toggleEmoji("🙏").cleared() shouldBe SearchSelection()
            }
        },
    )
