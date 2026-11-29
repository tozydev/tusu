package vn.id.tozydev.tusu.data.repository

import androidx.sqlite.SQLiteException
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlin.time.Clock
import kotlin.uuid.Uuid
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import vn.id.tozydev.tusu.data.db.TransactionScope
import vn.id.tozydev.tusu.data.db.TusuDatabase
import vn.id.tozydev.tusu.data.db.place.PlaceEntity
import vn.id.tozydev.tusu.data.db.place.toDomain
import vn.id.tozydev.tusu.data.db.transaction
import vn.id.tozydev.tusu.domain.error.Outcome
import vn.id.tozydev.tusu.domain.error.PlaceError
import vn.id.tozydev.tusu.domain.error.Raise
import vn.id.tozydev.tusu.domain.error.ensure
import vn.id.tozydev.tusu.domain.error.ensureNotNull
import vn.id.tozydev.tusu.domain.error.outcome
import vn.id.tozydev.tusu.domain.model.GeoPoint
import vn.id.tozydev.tusu.domain.model.Place
import vn.id.tozydev.tusu.domain.repository.PlaceRepository

private val logger = KotlinLogging.logger {}

@ContributesBinding(AppScope::class)
@SingleIn(AppScope::class)
@Inject
class PlaceRepositoryImpl(private val database: TusuDatabase, private val clock: Clock) :
    PlaceRepository {
    private val dao = database.placeDao()

    override fun observePlaces(): Flow<List<Place>> =
        dao.observeAll().map { places -> places.map(PlaceEntity::toDomain) }

    override suspend fun create(
        name: String,
        address: String?,
        coordinates: GeoPoint?,
    ): Outcome<Place, PlaceError> = write {
        val live = dao.getAll().filter { it.deletedAt == null }
        val entity =
            PlaceEntity(
                id = Uuid.random(),
                name = cleanName(name),
                address = address?.trim()?.ifEmpty { null },
                latitude = coordinates?.latitude,
                longitude = coordinates?.longitude,
                sortOrder = (live.maxOfOrNull { it.sortOrder } ?: -1) + 1,
                updatedAt = clock.now(),
                deletedAt = null,
            )
        dao.upsert(entity)
        entity.toDomain()
    }

    /** Changes name, address and coordinates; the order changes only through [reorder]. */
    override suspend fun update(place: Place): Outcome<Unit, PlaceError> = write {
        val stored = livePlace(place.id)
        dao.upsert(
            stored.copy(
                name = cleanName(place.name),
                address = place.address?.trim()?.ifEmpty { null },
                latitude = place.coordinates?.latitude,
                longitude = place.coordinates?.longitude,
                updatedAt = clock.now(),
            ),
        )
    }

    override suspend fun delete(id: Uuid): Outcome<Unit, PlaceError> = write {
        val stored = livePlace(id)
        val now = clock.now()
        // A tombstone, so sync and backups learn the place is gone.
        dao.upsert(stored.copy(updatedAt = now, deletedAt = now))
    }

    override suspend fun reorder(orderedIds: List<Uuid>): Outcome<Unit, PlaceError> = write {
        val live = dao.getAll().filter { it.deletedAt == null }.associateBy(PlaceEntity::id)
        ensure(orderedIds.toSet() == live.keys && orderedIds.size == live.size) {
            PlaceError.NotFound
        }
        val now = clock.now()
        orderedIds.forEachIndexed { index, id ->
            dao.upsert(live.getValue(id).copy(sortOrder = index, updatedAt = now))
        }
    }

    private suspend fun <T> write(
        block: suspend context(TransactionScope, Raise<PlaceError>) () -> T,
    ): Outcome<T, PlaceError> =
        try {
            outcome<T, PlaceError> { database.transaction { block() } }
        } catch (e: SQLiteException) {
            logger.error(e) { "Place write failed" }
            Outcome.Failure(PlaceError.StorageFailed)
        }

    context(raise: Raise<PlaceError>)
    private fun cleanName(name: String): String {
        val trimmed = name.trim()
        ensure(trimmed.isNotEmpty()) { PlaceError.BlankName }
        return trimmed
    }

    context(raise: Raise<PlaceError>)
    private suspend fun livePlace(id: Uuid): PlaceEntity {
        val stored = dao.getById(id)?.takeIf { it.deletedAt == null }
        return ensureNotNull(stored) { PlaceError.NotFound }
    }
}
