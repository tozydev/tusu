package vn.id.tozydev.tusu.domain.model

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant
import kotlin.uuid.Uuid
import kotlinx.datetime.TimeZone

private val T0 = Instant.parse("2026-11-01T00:00:00Z")

private fun clockAt(elapsed: Duration) =
    object : Clock {
        override fun now(): Instant = T0 + elapsed
    }

private fun trashedAt(deletedAt: Instant?) =
    Entry(
        id = Uuid.random(),
        body = "",
        textPlain = "",
        occurredAt = T0,
        timeZone = TimeZone.UTC,
        createdAt = T0,
        updatedAt = T0,
        deletedAt = deletedAt,
    )

class TrashTest :
    FunSpec(
        {
            val entry = trashedAt(T0)

            test("a freshly trashed entry has the whole retention left") {
                context(clockAt(Duration.ZERO)) { entry.trashDaysLeft() shouldBe 30 }
            }

            test("a started day still counts as left") {
                context(clockAt(1.hours)) { entry.trashDaysLeft() shouldBe 30 }
                context(clockAt(1.days)) { entry.trashDaysLeft() shouldBe 29 }
                context(clockAt(29.days + 23.hours)) { entry.trashDaysLeft() shouldBe 1 }
            }

            test("an expired entry has no day left, never a negative count") {
                context(clockAt(30.days)) { entry.trashDaysLeft() shouldBe 0 }
                context(clockAt(45.days + 5.minutes)) { entry.trashDaysLeft() shouldBe 0 }
            }

            test("an entry outside the trash has no count") {
                context(clockAt(Duration.ZERO)) { trashedAt(null).trashDaysLeft() shouldBe null }
            }
        },
    )
