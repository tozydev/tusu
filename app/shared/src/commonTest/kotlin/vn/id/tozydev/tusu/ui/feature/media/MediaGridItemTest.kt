package vn.id.tozydev.tusu.ui.feature.media

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlin.time.Instant
import kotlin.uuid.Uuid
import kotlinx.datetime.TimeZone
import kotlinx.datetime.YearMonth
import vn.id.tozydev.tusu.domain.model.Media
import vn.id.tozydev.tusu.domain.model.MediaStatus
import vn.id.tozydev.tusu.domain.model.MediaType
import vn.id.tozydev.tusu.ui.component.media.MediaUi

private val HCM = TimeZone.of("Asia/Ho_Chi_Minh")

private fun media(takenAt: String?, updatedAt: String = "2026-01-01T00:00:00Z") =
    Media(
        id = Uuid.random(),
        entryId = Uuid.random(),
        type = MediaType.PHOTO,
        localPath = "a.jpg",
        position = 0,
        takenAt = takenAt?.let(Instant::parse),
        status = MediaStatus.READY,
        updatedAt = Instant.parse(updatedAt),
    )

class MediaGridItemTest :
    FunSpec(
        {
            test("a month with three tiles opens with them as its mosaic") {
                val month = YearMonth(2026, 11)
                val tiles = List(4) { tile(month) }
                val rows = listOf(MediaGridItem.Month(month)) + tiles
                heroTilesAfter(0, rows.size, rows::getOrNull) shouldBe tiles.take(3)
            }

            test("a month with fewer than three tiles has no mosaic") {
                val month = YearMonth(2026, 11)
                val next = YearMonth(2026, 10)
                val rows =
                    listOf(MediaGridItem.Month(month), tile(month), tile(month)) +
                        listOf(MediaGridItem.Month(next), tile(next))
                heroTilesAfter(0, rows.size, rows::getOrNull) shouldBe null
                heroTilesAfter(3, rows.size, rows::getOrNull) shouldBe null
            }

            test("items not loaded yet give no mosaic") {
                val month = YearMonth(2026, 11)
                val rows =
                    listOf(MediaGridItem.Month(month), tile(month), null, tile(month), tile(month))
                heroTilesAfter(0, rows.size, rows::getOrNull) shouldBe null
            }

            test("the month comes from the capture time in the device zone") {
                // 18:00 UTC on 30 November is already 1 December in Ho Chi Minh.
                context(HCM) {
                    media("2026-11-30T18:00:00Z").libraryMonth() shouldBe YearMonth(2026, 12)
                }
            }

            test("media without a capture time fall back to when they were stored") {
                context(HCM) {
                    media(null, updatedAt = "2026-10-05T00:00:00Z").libraryMonth() shouldBe
                        YearMonth(2026, 10)
                }
            }

            test("a month header goes before the first tile and wherever the month changes") {
                val nov = YearMonth(2026, 11)
                val oct = YearMonth(2026, 10)

                monthHeaderBefore(null, nov) shouldBe nov
                monthHeaderBefore(nov, nov) shouldBe null
                monthHeaderBefore(nov, oct) shouldBe oct
                monthHeaderBefore(oct, null) shouldBe null
            }
        },
    )

private fun tile(month: YearMonth) =
    MediaGridItem.Tile(
        media =
            MediaUi(
                Uuid.random(),
                "a.jpg",
                MediaType.PHOTO,
                MediaStatus.READY,
                null,
                null,
            ),
        entryId = Uuid.random(),
        month = month,
    )
