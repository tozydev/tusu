package vn.id.tozydev.tusu.ui.feature.composer.component

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlin.time.Instant
import kotlin.uuid.Uuid
import vn.id.tozydev.tusu.domain.model.EntryLocation
import vn.id.tozydev.tusu.domain.model.GeoPoint
import vn.id.tozydev.tusu.domain.model.Place

private val hoGuom = EntryLocation(name = "Hồ Gươm", address = "Hoàn Kiếm, Hà Nội")
private val cauRong = EntryLocation(name = "Cầu Rồng", address = "Hải Châu, Đà Nẵng")
private val home =
    Place(
        id = Uuid.random(),
        name = "Nhà",
        address = "Đống Đa",
        coordinates = GeoPoint(21.0, 105.8),
        sortOrder = 0,
        updatedAt = Instant.parse("2026-11-11T03:00:00Z"),
    )

class PlaceChoiceTest :
    FunSpec(
        {
            test("places match the query without case or diacritics, in name or address") {
                val options =
                    PlaceOptions.of(listOf(hoGuom, cauRong), current = null, emptyList(), "da nang")
                options.recent shouldBe listOf(cauRong)
            }

            test("the attached place is not offered again among the recent ones") {
                PlaceOptions.of(listOf(hoGuom, cauRong), current = hoGuom, emptyList(), "")
                    .recent shouldBe listOf(cauRong)
            }

            test("each choice resolves to the place it names") {
                val options = PlaceOptions.of(listOf(hoGuom), current = cauRong, listOf(home), "")
                options.locationOf(PlaceChoice.Attached, freeName = "") shouldBe cauRong
                options.locationOf(PlaceChoice.Recent(0), freeName = "") shouldBe hoGuom
                options.locationOf(PlaceChoice.Saved(0), freeName = "") shouldBe
                    EntryLocation(name = "Nhà", address = "Đống Đa", coordinates = home.coordinates)
                options.locationOf(PlaceChoice.Free, freeName = "Quán cà phê") shouldBe
                    EntryLocation(name = "Quán cà phê")
                options.locationOf(PlaceChoice.Free, freeName = "") shouldBe null
                options.locationOf(PlaceChoice.Recent(5), freeName = "") shouldBe null
            }

            test("a choice survives being saved as text") {
                val choices =
                    listOf(
                        PlaceChoice.Current,
                        PlaceChoice.Attached,
                        PlaceChoice.Free,
                        PlaceChoice.Recent(2),
                        PlaceChoice.Saved(1),
                    )
                for (choice in choices) PlaceChoice.fromKey(choice.key) shouldBe choice
            }
        },
    )
