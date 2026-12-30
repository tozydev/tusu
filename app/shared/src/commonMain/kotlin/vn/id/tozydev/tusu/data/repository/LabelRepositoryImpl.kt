package vn.id.tozydev.tusu.data.repository

import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import com.github.michaelbull.result.Result
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlin.time.Clock
import kotlin.uuid.Uuid
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import vn.id.tozydev.tusu.core.text.foldDiacritics
import vn.id.tozydev.tusu.core.util.newUuid
import vn.id.tozydev.tusu.data.db.TransactionScope
import vn.id.tozydev.tusu.data.db.TusuDatabase
import vn.id.tozydev.tusu.data.db.entry.reindex
import vn.id.tozydev.tusu.data.db.label.LabelEntity
import vn.id.tozydev.tusu.data.db.label.LabelGroupEntity
import vn.id.tozydev.tusu.data.db.label.toDomain
import vn.id.tozydev.tusu.domain.error.LabelError
import vn.id.tozydev.tusu.domain.model.Label
import vn.id.tozydev.tusu.domain.model.LabelGroup
import vn.id.tozydev.tusu.domain.model.LabelSelection
import vn.id.tozydev.tusu.domain.repository.LabelRepository

@ContributesBinding(AppScope::class)
@SingleIn(AppScope::class)
@Inject
class LabelRepositoryImpl(
    private val database: TusuDatabase,
    private val clock: Clock,
) : LabelRepository {
    private val dao = database.labelDao()

    override fun observeGroups(): Flow<List<LabelGroup>> =
        dao.observeGroups().map { rows -> rows.map { it.toDomain() } }

    override fun observeLabels(): Flow<List<Label>> =
        dao.observeLabels().map { rows -> rows.map { it.toDomain() } }

    override suspend fun createGroup(
        name: String,
        color: Int,
        selection: LabelSelection,
    ): Result<Uuid, LabelError> = write {
        val trimmed = name.trim()
        val groups = dao.groups()
        nameError(trimmed, groups.map { it.name })?.let {
            return@write Err(it)
        }
        val group =
            LabelGroupEntity(
                id = clock.newUuid(),
                name = trimmed,
                color = color,
                selection = selection,
                isDefault = false,
                sortOrder = (groups.maxOfOrNull { it.sortOrder } ?: -1) + 1,
                updatedAt = clock.now(),
                deletedAt = null,
            )
        dao.upsertGroups(listOf(group))
        Ok(group.id)
    }

    override suspend fun renameGroup(id: Uuid, name: String): Result<Unit, LabelError> = write {
        val trimmed = name.trim()
        val groups = dao.groups()
        val group = groups.find { it.id == id } ?: return@write Err(LabelError.GroupNotFound)
        nameError(trimmed, groups.filter { it.id != id }.map { it.name })?.let {
            return@write Err(it)
        }
        dao.upsertGroups(listOf(group.copy(name = trimmed, updatedAt = clock.now())))
        Ok(Unit)
    }

    override suspend fun deleteGroup(id: Uuid): Result<Unit, LabelError> = write {
        val group = dao.groups().find { it.id == id } ?: return@write Err(LabelError.GroupNotFound)
        val now = clock.now()
        dao.upsertLabels(
            dao.labels()
                .filter { it.groupId == id }
                .map { it.copy(groupId = null, updatedAt = now) },
        )
        dao.upsertGroups(listOf(group.copy(updatedAt = now, deletedAt = now)))
        Ok(Unit)
    }

    override suspend fun reorderGroups(ids: List<Uuid>): Result<Unit, LabelError> = write {
        val groups = dao.groups().associateBy { it.id }
        if (!ids.all(groups::containsKey)) return@write Err(LabelError.GroupNotFound)
        val now = clock.now()
        dao.upsertGroups(
            ids.mapIndexedNotNull { index, id ->
                groups[id]
                    ?.takeIf { it.sortOrder != index }
                    ?.copy(sortOrder = index, updatedAt = now)
            },
        )
        Ok(Unit)
    }

    override suspend fun createLabel(name: String, groupId: Uuid?): Result<Uuid, LabelError> =
        write {
            val trimmed = name.trim()
            val labels = dao.labels()
            if (groupId != null && dao.groups().none { it.id == groupId }) {
                return@write Err(LabelError.GroupNotFound)
            }
            nameError(trimmed, labels.map { it.name })?.let {
                return@write Err(it)
            }
            val label =
                LabelEntity(
                    id = clock.newUuid(),
                    groupId = groupId,
                    name = trimmed,
                    isHidden = false,
                    isDefault = false,
                    sortOrder = (labels.maxOfOrNull { it.sortOrder } ?: -1) + 1,
                    updatedAt = clock.now(),
                    deletedAt = null,
                )
            dao.upsertLabels(listOf(label))
            Ok(label.id)
        }

    override suspend fun renameLabel(id: Uuid, name: String): Result<Unit, LabelError> = write {
        val trimmed = name.trim()
        val labels = dao.labels()
        val label = labels.find { it.id == id } ?: return@write Err(LabelError.NotFound)
        nameError(trimmed, labels.filter { it.id != id }.map { it.name })?.let {
            return@write Err(it)
        }
        dao.upsertLabels(listOf(label.copy(name = trimmed, updatedAt = clock.now())))
        database.reindex(dao.linksOfLabel(id).map { it.entryId })
        Ok(Unit)
    }

    override suspend fun deleteLabel(id: Uuid): Result<Unit, LabelError> = write {
        val label = dao.labels().find { it.id == id } ?: return@write Err(LabelError.NotFound)
        val now = clock.now()
        val links = dao.linksOfLabel(id)
        dao.upsertLabels(listOf(label.copy(updatedAt = now, deletedAt = now)))
        dao.upsertLinks(links.map { it.copy(updatedAt = now, deletedAt = now) })
        database.reindex(links.map { it.entryId })
        Ok(Unit)
    }

    override suspend fun reorderLabels(ids: List<Uuid>): Result<Unit, LabelError> = write {
        val labels = dao.labels().associateBy { it.id }
        if (!ids.all(labels::containsKey)) return@write Err(LabelError.NotFound)
        val now = clock.now()
        dao.upsertLabels(
            ids.mapIndexedNotNull { index, id ->
                labels[id]
                    ?.takeIf { it.sortOrder != index }
                    ?.copy(sortOrder = index, updatedAt = now)
            },
        )
        Ok(Unit)
    }

    private fun nameError(name: String, others: List<String>): LabelError? {
        if (name.isEmpty()) return LabelError.BlankName
        val key = foldDiacritics(name)
        return LabelError.DuplicateName.takeIf { others.any { foldDiacritics(it) == key } }
    }

    private suspend fun <V> write(
        block: suspend context(TransactionScope) () -> Result<V, LabelError>,
    ): Result<V, LabelError> = database.write(LabelError.StorageFailed, block)
}
