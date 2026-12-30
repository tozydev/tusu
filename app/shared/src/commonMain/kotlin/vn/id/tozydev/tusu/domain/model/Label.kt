package vn.id.tozydev.tusu.domain.model

import kotlin.uuid.Uuid

data class Label(
    val id: Uuid,
    /** Null for the built-in bucket of ungrouped labels. */
    val groupId: Uuid?,
    val name: String,
    val isHidden: Boolean,
    val isDefault: Boolean,
    val sortOrder: Int,
)

data class LabelGroup(
    val id: Uuid,
    val name: String,
    /** ARGB. */
    val color: Int,
    val selection: LabelSelection,
    val isDefault: Boolean,
    val sortOrder: Int,
)
