package vn.id.tozydev.tusu.data.db.label

import vn.id.tozydev.tusu.domain.model.Label
import vn.id.tozydev.tusu.domain.model.LabelGroup

fun LabelEntity.toDomain(): Label = Label(id, groupId, name, isHidden, isDefault, sortOrder)

fun LabelGroupEntity.toDomain(): LabelGroup =
    LabelGroup(id, name, color, selection, isDefault, sortOrder)
