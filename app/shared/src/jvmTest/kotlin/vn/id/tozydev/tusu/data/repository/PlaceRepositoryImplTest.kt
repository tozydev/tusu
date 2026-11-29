package vn.id.tozydev.tusu.data.repository

import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant
import kotlin.uuid.Uuid
import kotlinx.coroutines.flow.first
import vn.id.tozydev.tusu.data.db.TusuDatabase
import vn.id.tozydev.tusu.data.db.TusuDatabaseConstructor
import vn.id.tozydev.tusu.domain.error.Outcome
import vn.id.tozydev.tusu.domain.error.PlaceError
import vn.id.tozydev.tusu.domain.model.GeoPoint
import vn.id.tozydev.tusu.domain.model.Place

private val start: Instant = Instant.parse("2026-11-14T01:00:00Z")

private class PlaceFixture(
    val repo: PlaceRepositoryImpl,
    val db: TusuDatabase,
    val clock: TestClock,
)

private suspend fun withPlaces(block: suspend PlaceFixture.() -> Unit) {
    val clock = TestClock(start)
    val db =
        Room.inMemoryDatabaseBuilder<TusuDatabase>(factory = TusuDatabaseConstructor::initialize)
            .setDriver(BundledSQLiteDriver())
            .build()
    try {
        PlaceFixture(PlaceRepositoryImpl(db, clock), db, clock).block()
    } finally {
        db.close()
    }
}

private fun <T> Outcome<T, PlaceError>.value(): T =
    (this as? Outcome.Success)?.value ?: error("expected success, got $this")

class PlaceRepositoryImplTest :
    FunSpec(
        {
            test("created places come back in the order they were added, trimmed") {
                withPlaces {
                    repo.create("  Nhà ", "Quận 3", GeoPoint(10.78, 106.68)).value()
                    repo.create("Công ty", null, null).value()

                    val places = repo.observePlaces().first()
                    places.map(Place::name) shouldBe listOf("Nhà", "Công ty")
                    places.first().coordinates shouldBe GeoPoint(10.78, 106.68)
                }
            }

            test("a blank name is refused") {
                withPlaces {
                    repo.create("   ", null, null) shouldBe Outcome.Failure(PlaceError.BlankName)
                    repo.observePlaces().first().shouldBeEmpty()
                }
            }

            test("an update changes the fields and the time, not the order") {
                withPlaces {
                    val home = repo.create("Nhà", null, null).value()
                    repo.create("Công ty", null, null).value()
                    clock.instant = start + 5.minutes

                    repo
                        .update(home.copy(name = "Nhà mới", address = "Quận 7", sortOrder = 9))
                        .value()

                    val first = repo.observePlaces().first().first()
                    first.name shouldBe "Nhà mới"
                    first.address shouldBe "Quận 7"
                    first.updatedAt shouldBe start + 5.minutes
                }
            }

            test("a deleted place leaves the list but stays as a tombstone") {
                withPlaces {
                    val home = repo.create("Nhà", null, null).value()
                    repo.delete(home.id).value()

                    repo.observePlaces().first().shouldBeEmpty()
                    db.placeDao().getById(home.id)?.deletedAt shouldBe start
                }
            }

            test("reorder stores the new order") {
                withPlaces {
                    val a = repo.create("A", null, null).value()
                    val b = repo.create("B", null, null).value()
                    val c = repo.create("C", null, null).value()

                    repo.reorder(listOf(c.id, a.id, b.id)).value()

                    repo.observePlaces().first().map(Place::name) shouldBe listOf("C", "A", "B")
                }
            }

            test("missing places are reported") {
                withPlaces {
                    val ghost = Place(Uuid.random(), "Ma", sortOrder = 0, updatedAt = start)
                    repo.update(ghost) shouldBe Outcome.Failure(PlaceError.NotFound)
                    repo.delete(ghost.id) shouldBe Outcome.Failure(PlaceError.NotFound)
                    repo.reorder(listOf(ghost.id)) shouldBe Outcome.Failure(PlaceError.NotFound)
                }
            }
        },
    )
