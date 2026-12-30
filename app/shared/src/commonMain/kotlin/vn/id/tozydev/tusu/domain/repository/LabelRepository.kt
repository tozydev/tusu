package vn.id.tozydev.tusu.domain.repository

import com.github.michaelbull.result.Result
import kotlin.uuid.Uuid
import kotlinx.coroutines.flow.Flow
import vn.id.tozydev.tusu.domain.error.LabelError
import vn.id.tozydev.tusu.domain.model.Label
import vn.id.tozydev.tusu.domain.model.LabelGroup
import vn.id.tozydev.tusu.domain.model.LabelSelection

/** Names are unique among labels, and among groups, ignoring case and diacritics. */
interface LabelRepository {
    fun observeGroups(): Flow<List<LabelGroup>>

    fun observeLabels(): Flow<List<Label>>

    suspend fun createGroup(
        name: String,
        color: Int,
        selection: LabelSelection,
    ): Result<Uuid, LabelError>

    suspend fun renameGroup(id: Uuid, name: String): Result<Unit, LabelError>

    /** The group's labels become ungrouped. */
    suspend fun deleteGroup(id: Uuid): Result<Unit, LabelError>

    suspend fun reorderGroups(ids: List<Uuid>): Result<Unit, LabelError>

    suspend fun createLabel(name: String, groupId: Uuid?): Result<Uuid, LabelError>

    suspend fun renameLabel(id: Uuid, name: String): Result<Unit, LabelError>

    suspend fun deleteLabel(id: Uuid): Result<Unit, LabelError>

    suspend fun reorderLabels(ids: List<Uuid>): Result<Unit, LabelError>
}
